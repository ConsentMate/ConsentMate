package com.example.data.service

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyInfo
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.BuildConfig
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.DeviceSignatureResult
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.SessionRecordVersion
import com.example.domain.repository.CryptographicSigningService
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec

/**
 * Provides genuine Android Keystore ECDSA participant key management, detached confirmation signing,
 * ECDSA signature verification, record hash-chain verification, and read-only APK publisher inspection.
 *
 * Never embeds any developer private key in the APK and never fabricates signed payloads.
 */
import com.example.domain.model.ConsentValidationService

class AndroidCryptographicSigningService(
    private val context: Context
) : CryptographicSigningService {

    private val keyAlias = "consentmate_participant_signing_ec_v1"

    override fun inspectDeviceSigningKey(): DeviceKeyMetadata {
        return runCatching {
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val cert = ks.getCertificate(keyAlias)
            if (cert != null) {
                val encodedPub = cert.publicKey.encoded
                val digestHex = sha256Hex(encodedPub).take(24).uppercase()
                val pubBase64 = Base64.encodeToString(encodedPub, Base64.NO_WRAP)
                val privateKey = ks.getKey(keyAlias, null) as? PrivateKey
                val securityNote = privateKey?.let { key ->
                    runCatching {
                        val keyInfo = KeyFactory.getInstance(key.algorithm, "AndroidKeyStore")
                            .getKeySpec(key, KeyInfo::class.java)
                        if (keyInfo.isInsideSecureHardware) {
                            "Android Keystore reports this EC P-256 key is protected by secure hardware. This does not independently establish a certified security level."
                        } else {
                            "Android Keystore reports this EC P-256 key is software-backed on this device."
                        }
                    }.getOrDefault(
                        "Key is stored in Android Keystore; hardware security level could not be determined on this device."
                    )
                } ?: "Key is stored in Android Keystore; hardware security level could not be determined."
                DeviceKeyMetadata(
                    keyAlias = keyAlias,
                    keyGenerated = true,
                    algorithm = "EC P-256 / SHA256withECDSA",
                    publicKeyBase64 = pubBase64,
                    publicKeySha256Preview = "PUB-SHA256-$digestHex",
                    hardwareBackedNote = securityNote
                )
            } else {
                DeviceKeyMetadata(keyAlias = keyAlias, keyGenerated = false)
            }
        }.getOrElse {
            DeviceKeyMetadata(keyAlias = keyAlias, keyGenerated = false)
        }
    }

    override fun generateDeviceSigningKeyIfNeeded(): DeviceKeyMetadata {
        val current = inspectDeviceSigningKey()
        if (current.keyGenerated) return current

        runCatching {
            val generator = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_EC,
                "AndroidKeyStore"
            )
            val spec = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
            )
                .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
                .setDigests(KeyProperties.DIGEST_SHA256)
                .build()
            generator.initialize(spec)
            generator.generateKeyPair()
        }
        return inspectDeviceSigningKey()
    }

    override fun signConfirmationPayload(payload: ByteArray): DeviceSignatureResult? {
        val meta = generateDeviceSigningKeyIfNeeded()
        if (!meta.keyGenerated) return null

        return runCatching {
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val privateKey = ks.getKey(keyAlias, null) as? PrivateKey ?: return null
            val cert = ks.getCertificate(keyAlias) ?: return null
            val sig = Signature.getInstance("SHA256withECDSA").apply {
                initSign(privateKey)
                update(payload)
            }.sign()
            val pubBytes = cert.publicKey.encoded
            DeviceSignatureResult(
                algorithm = "SHA256withECDSA",
                publicKeyBase64 = Base64.encodeToString(pubBytes, Base64.NO_WRAP),
                publicKeySha256 = sha256Hex(pubBytes).uppercase(),
                signatureBase64 = Base64.encodeToString(sig, Base64.NO_WRAP)
            )
        }.getOrNull()
    }

    override fun verifyConfirmationSignature(
        payload: ByteArray,
        signatureBase64: String,
        publicKeyBase64: String
    ): Boolean {
        if (signatureBase64.isBlank() || publicKeyBase64.isBlank()) return false
        return runCatching {
            val pubBytes = Base64.decode(publicKeyBase64, Base64.NO_WRAP)
            val sigBytes = Base64.decode(signatureBase64, Base64.NO_WRAP)
            val publicKey = KeyFactory.getInstance("EC")
                .generatePublic(X509EncodedKeySpec(pubBytes))
            Signature.getInstance("SHA256withECDSA").run {
                initVerify(publicKey)
                update(payload)
                verify(sigBytes)
            }
        }.getOrDefault(false)
    }

    override fun getPublisherAttestationInfo(): PublisherAttestationInfo {
        val certSha256 = readApkSigningCertSha256()
        return PublisherAttestationInfo(
            packageId = BuildConfig.APPLICATION_ID,
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE.toLong(),
            apkSigningCertSha256 = certSha256
        )
    }

    override fun verifyRecordChain(versions: List<SessionRecordVersion>): Boolean =
        ConsentValidationService.verifyRecordChain(versions)

    private fun readApkSigningCertSha256(): String {
        return runCatching {
            val pm = context.packageManager
            val bytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES
                )
                val signers = info.signingInfo?.apkContentsSigners
                signers?.firstOrNull()?.toByteArray()
            } else {
                @Suppress("DEPRECATION")
                val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
                @Suppress("DEPRECATION")
                info.signatures?.firstOrNull()?.toByteArray()
            }
            if (bytes != null) {
                sha256Hex(bytes).uppercase()
            } else {
                "Unavailable from PackageManager"
            }
        }.getOrElse { "Unavailable" }
    }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
}
