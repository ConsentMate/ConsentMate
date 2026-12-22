package com.example.data.service

import android.util.Base64
import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BluetoothSessionCipherTest {

    @Test
    fun bothParticipantsDeriveTheSameSessionKey() {
        val participantA = BluetoothSessionCipher.generateEphemeralEcKeyPair()
        val participantB = BluetoothSessionCipher.generateEphemeralEcKeyPair()
        val publicA = Base64.encodeToString(participantA.public.encoded, Base64.NO_WRAP)
        val publicB = Base64.encodeToString(participantB.public.encoded, Base64.NO_WRAP)
        val nonceA = "0123456789abcdef0123456789abcdef"
        val nonceB = "fedcba9876543210fedcba9876543210"

        val keyA = BluetoothSessionCipher.deriveSessionAesKey(
            participantA.private, publicB, publicA,
            "installation-a", "installation-b", nonceA, nonceB
        )
        val keyB = BluetoothSessionCipher.deriveSessionAesKey(
            participantB.private, publicA, publicB,
            "installation-b", "installation-a", nonceB, nonceA
        )

        assertNotNull(keyA)
        assertNotNull(keyB)
        assertArrayEquals(keyA!!.encoded, keyB!!.encoded)
    }

    @Test
    fun sessionKeyIsBoundToTheCompleteHandshakeTranscript() {
        val participantA = BluetoothSessionCipher.generateEphemeralEcKeyPair()
        val participantB = BluetoothSessionCipher.generateEphemeralEcKeyPair()
        val publicA = Base64.encodeToString(participantA.public.encoded, Base64.NO_WRAP)
        val publicB = Base64.encodeToString(participantB.public.encoded, Base64.NO_WRAP)
        val first = BluetoothSessionCipher.deriveSessionAesKey(
            participantA.private, publicB, publicA,
            "installation-a", "installation-b",
            "0123456789abcdef0123456789abcdef",
            "fedcba9876543210fedcba9876543210"
        )
        val changedTranscript = BluetoothSessionCipher.deriveSessionAesKey(
            participantA.private, publicB, publicA,
            "installation-a", "installation-b",
            "1123456789abcdef0123456789abcdef",
            "fedcba9876543210fedcba9876543210"
        )

        assertNotNull(first)
        assertNotNull(changedTranscript)
        assertEquals(false, first!!.encoded.contentEquals(changedTranscript!!.encoded))
    }

    @Test
    fun handshakeSignaturePayloadBindsProtocolInstallationNonceAndEphemeralKey() {
        val base = BluetoothSessionCipher.handshakeSignaturePayload(
            3, "installation-a", "0123456789abcdef0123456789abcdef", "ecdh-public-a"
        )
        val changedId = BluetoothSessionCipher.handshakeSignaturePayload(
            3, "installation-b", "0123456789abcdef0123456789abcdef", "ecdh-public-a"
        )
        val changedNonce = BluetoothSessionCipher.handshakeSignaturePayload(
            3, "installation-a", "1123456789abcdef0123456789abcdef", "ecdh-public-a"
        )
        val changedKey = BluetoothSessionCipher.handshakeSignaturePayload(
            3, "installation-a", "0123456789abcdef0123456789abcdef", "ecdh-public-b"
        )
        val changedProtocol = BluetoothSessionCipher.handshakeSignaturePayload(
            4, "installation-a", "0123456789abcdef0123456789abcdef", "ecdh-public-a"
        )

        assertEquals(false, base.contentEquals(changedId))
        assertEquals(false, base.contentEquals(changedNonce))
        assertEquals(false, base.contentEquals(changedKey))
        assertEquals(false, base.contentEquals(changedProtocol))
    }

    @Test
    fun publicKeyFingerprintIsFullSha256OfEncodedKey() {
        val signingPair = java.security.KeyPairGenerator.getInstance("EC").apply {
            initialize(java.security.spec.ECGenParameterSpec("secp256r1"))
        }.generateKeyPair()
        val encoded = Base64.encodeToString(signingPair.public.encoded, Base64.NO_WRAP)
        val expected = java.security.MessageDigest.getInstance("SHA-256")
            .digest(signingPair.public.encoded)
            .joinToString("") { "%02X".format(it) }

        assertEquals(expected, BluetoothSessionCipher.publicKeySha256(encoded))
        assertEquals(64, BluetoothSessionCipher.publicKeySha256(encoded)?.length)
    }

    @Test
    fun encryptedFramesRejectReplay() {
        val participantA = BluetoothSessionCipher.generateEphemeralEcKeyPair()
        val participantB = BluetoothSessionCipher.generateEphemeralEcKeyPair()
        val publicA = Base64.encodeToString(participantA.public.encoded, Base64.NO_WRAP)
        val publicB = Base64.encodeToString(participantB.public.encoded, Base64.NO_WRAP)
        val key = BluetoothSessionCipher.deriveSessionAesKey(
            participantA.private, publicB, publicA,
            "installation-a", "installation-b",
            "0123456789abcdef0123456789abcdef",
            "fedcba9876543210fedcba9876543210"
        )!!
        val frame = BluetoothSessionCipher.encryptFrame(
            JSONObject().put("type", "TEST"),
            key,
            1L,
            "message-1"
        )
        val seen = mutableSetOf<String>()

        val firstRead = BluetoothSessionCipher.decryptFrame(frame, key, 0L, seen)
        val replay = BluetoothSessionCipher.decryptFrame(frame, key, 0L, seen)

        assertNotNull(firstRead)
        assertNull(replay)
    }
}
