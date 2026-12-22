package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android Keystore-managed AES-256-GCM encryption manager for app-private storage.
 * The Android Keystore protects the key material; whether that protection is hardware-backed
 * depends on the device and is not asserted by this class.
 * All files remain inside app-private filesDir (`secure/`) and are never written
 * to external storage or public media galleries.
 */
open class LocalEncryptedStorageManager(baseDir: File) {

    constructor(context: Context) : this(File(context.filesDir, "secure"))

    private val secureDir = baseDir.apply { mkdirs() }
    private val keyAlias = "consentmate_master_aes_v1"

    open fun isKeystoreReady(): Boolean = runCatching {
        getOrCreateSecretKey()
        true
    }.getOrDefault(false)

    open fun writeEncryptedBytes(fileName: String, plainBytes: ByteArray): File {
        val target = resolveConfinedFile(fileName)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainBytes)

        // Format: [1 byte iv length][iv bytes][ciphertext + GCM tag]
        val output = ByteArray(1 + iv.size + cipherBytes.size)
        output[0] = iv.size.toByte()
        System.arraycopy(iv, 0, output, 1, iv.size)
        System.arraycopy(cipherBytes, 0, output, 1 + iv.size, cipherBytes.size)
        val atomicFile = AtomicFile(target)
        var outputStream: java.io.FileOutputStream? = null
        try {
            outputStream = atomicFile.startWrite()
            outputStream.write(output)
            outputStream.flush()
            outputStream.fd.sync()
            atomicFile.finishWrite(outputStream)
            outputStream = null
        } catch (failure: Throwable) {
            outputStream?.let { atomicFile.failWrite(it) }
            throw failure
        }
        return target
    }

    open fun readEncryptedBytes(fileName: String): ByteArray? = runCatching {
        val target = resolveConfinedFile(fileName)
        if (!target.exists()) return null
        val payload = AtomicFile(target).openRead().use { it.readBytes() }
        if (payload.size < 14) return null
        val ivLength = payload[0].toInt() and 0xFF
        if (payload.size <= 1 + ivLength) return null

        val iv = payload.copyOfRange(1, 1 + ivLength)
        val cipherBytes = payload.copyOfRange(1 + ivLength, payload.size)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(128, iv))
        cipher.doFinal(cipherBytes)
    }.getOrNull()

    open fun writeEncryptedText(fileName: String, plainText: String): File =
        writeEncryptedBytes(fileName, plainText.toByteArray(Charsets.UTF_8))

    open fun readEncryptedText(fileName: String): String? =
        readEncryptedBytes(fileName)?.toString(Charsets.UTF_8)

    open fun deleteFile(fileName: String) {
        val target = resolveConfinedFile(fileName)
        AtomicFile(target).delete()
    }

    fun wipeAllEncryptedFiles() {
        secureDir.listFiles()?.forEach { file ->
            if (!file.name.endsWith(".bak") && !file.name.endsWith(".new")) {
                AtomicFile(file).delete()
            }
        }
        // Remove orphaned AtomicFile recovery artefacts only as part of an explicit full wipe.
        secureDir.listFiles()?.filter {
            it.name.endsWith(".bak") || it.name.endsWith(".new")
        }?.forEach { it.delete() }
    }

    fun inspectEncryptedStorage(): Pair<Int, Long> {
        val files = secureDir.listFiles()?.filter { it.isFile }.orEmpty()
        return files.size to files.sumOf { it.length() }
    }

    private fun resolveConfinedFile(fileName: String): File {
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val candidate = File(secureDir, safeName)
        val baseCanonical = secureDir.canonicalPath
        val targetCanonical = candidate.canonicalPath
        require(targetCanonical.startsWith(baseCanonical + File.separator)) {
            "Invalid encrypted storage path"
        }
        return candidate
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }
}
