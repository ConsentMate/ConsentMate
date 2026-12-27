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
import com.example.domain.model.ParticipantProfile
import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec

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
    fun ecdhRejectsPeerKeysOnAnotherCurve() {
        val local = BluetoothSessionCipher.generateEphemeralEcKeyPair()
        val otherCurveGenerator = KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp384r1"))
        }
        val peer = otherCurveGenerator.generateKeyPair()
        val localPublic = Base64.encodeToString(local.public.encoded, Base64.NO_WRAP)
        val peerPublic = Base64.encodeToString(peer.public.encoded, Base64.NO_WRAP)

        val derived = BluetoothSessionCipher.deriveSessionAesKey(
            local.private,
            peerPublic,
            localPublic,
            "installation-a",
            "installation-b",
            "0123456789abcdef0123456789abcdef",
            "fedcba9876543210fedcba9876543210"
        )

        assertNull(derived)
        assertEquals(false, isValidBluetoothEcdhPublicKey(peerPublic))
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
            5, "installation-a", "0123456789abcdef0123456789abcdef", "ecdh-public-a"
        )
        val changedId = BluetoothSessionCipher.handshakeSignaturePayload(
            5, "installation-b", "0123456789abcdef0123456789abcdef", "ecdh-public-a"
        )
        val changedNonce = BluetoothSessionCipher.handshakeSignaturePayload(
            5, "installation-a", "1123456789abcdef0123456789abcdef", "ecdh-public-a"
        )
        val changedKey = BluetoothSessionCipher.handshakeSignaturePayload(
            5, "installation-a", "0123456789abcdef0123456789abcdef", "ecdh-public-b"
        )
        val changedProtocol = BluetoothSessionCipher.handshakeSignaturePayload(
            6, "installation-a", "0123456789abcdef0123456789abcdef", "ecdh-public-a"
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
            "00000000-0000-4000-8000-000000000001"
        )
        val seen = mutableSetOf<String>()

        val firstRead = BluetoothSessionCipher.decryptFrame(frame, key, 0L, seen)
        val replay = BluetoothSessionCipher.decryptFrame(frame, key, 0L, seen)

        assertNotNull(firstRead)
        assertNull(replay)
    }

    @Test
    fun encryptedFramesRejectRepeatedMessageIdsAndSequenceRollback() {
        val (key, firstFrame) = createTestFrame("00000000-0000-4000-8000-000000000005")
        val seen = mutableSetOf<String>()
        assertNotNull(BluetoothSessionCipher.decryptFrame(firstFrame, key, 0L, seen))

        val sameIdAtNewSequence = BluetoothSessionCipher.encryptFrame(
            JSONObject().put("type", "TEST"),
            key,
            2L,
            "00000000-0000-4000-8000-000000000005"
        )
        val lowerSequence = BluetoothSessionCipher.encryptFrame(
            JSONObject().put("type", "TEST"),
            key,
            1L,
            "00000000-0000-4000-8000-000000000006"
        )

        assertNull(BluetoothSessionCipher.decryptFrame(sameIdAtNewSequence, key, 1L, seen))
        assertNull(BluetoothSessionCipher.decryptFrame(lowerSequence, key, 1L, mutableSetOf()))
    }

    @Test
    fun encryptedFramesRejectMalformedSequenceAndMessageIdentifiers() {
        val (key, valid) = createTestFrame("00000000-0000-4000-8000-000000000002")
        val stringSequence = JSONObject(valid.toString()).put("seq", "1")
        val fractionalSequence = JSONObject(valid.toString()).put("seq", 1.5)
        val malformedMessageId = JSONObject(valid.toString()).put("msgId", "not-a-uuid")
        val numericFormat = JSONObject(valid.toString()).put("enc", 123)

        assertNull(BluetoothSessionCipher.decryptFrame(stringSequence, key, 0L, mutableSetOf()))
        assertNull(BluetoothSessionCipher.decryptFrame(fractionalSequence, key, 0L, mutableSetOf()))
        assertNull(BluetoothSessionCipher.decryptFrame(malformedMessageId, key, 0L, mutableSetOf()))
        assertNull(BluetoothSessionCipher.decryptFrame(numericFormat, key, 0L, mutableSetOf()))
    }

    @Test
    fun encryptedFramesRejectTamperedCiphertext() {
        val (key, frame) = createTestFrame("00000000-0000-4000-8000-000000000003")
        val ciphertext = Base64.decode(frame.getString("ct"), Base64.NO_WRAP)
        ciphertext[0] = (ciphertext[0].toInt() xor 0x01).toByte()
        frame.put("ct", Base64.encodeToString(ciphertext, Base64.NO_WRAP))
        assertNull(BluetoothSessionCipher.decryptFrame(frame, key, 0L, mutableSetOf()))
    }

    @Test
    fun encryptedFramesRejectInvalidIvLengthAndMissingAuthenticationTag() {
        val (key, valid) = createTestFrame("00000000-0000-4000-8000-000000000004")
        val invalidIv = JSONObject(valid.toString()).put(
            "iv", Base64.encodeToString(byteArrayOf(1, 2, 3), Base64.NO_WRAP)
        )
        val missingTag = JSONObject(valid.toString()).put(
            "ct", Base64.encodeToString(byteArrayOf(1, 2, 3), Base64.NO_WRAP)
        )
        assertNull(BluetoothSessionCipher.decryptFrame(invalidIv, key, 0L, mutableSetOf()))
        assertNull(BluetoothSessionCipher.decryptFrame(missingTag, key, 0L, mutableSetOf()))
    }

    @Test
    fun replayIdentifierTrackingRemainsBoundedAndKeepsNewestIds() {
        val seen = java.util.Collections.synchronizedSet(linkedSetOf<String>())
        repeat(BluetoothSessionCipher.MAX_TRACKED_MESSAGE_IDS + 1) { index ->
            BluetoothSessionCipher.rememberAuthenticatedMessageId(
                seen,
                "00000000-0000-4000-8000-${index.toString().padStart(12, '0')}"
            )
        }

        assertEquals(BluetoothSessionCipher.MAX_TRACKED_MESSAGE_IDS, seen.size)
        assertEquals(false, seen.contains("00000000-0000-4000-8000-000000000000"))
        assertEquals(true, seen.contains("00000000-0000-4000-8000-000000004096"))
    }

    @Test
    fun sequenceMonotonicityRejectsReplayAfterMessageIdWindowEviction() {
        val (key, originalFrame) = createTestFrame("00000000-0000-4000-8000-000000000007")
        val seen = java.util.Collections.synchronizedSet(linkedSetOf<String>())
        BluetoothSessionCipher.rememberAuthenticatedMessageId(seen, "00000000-0000-4000-8000-000000000007")
        repeat(BluetoothSessionCipher.MAX_TRACKED_MESSAGE_IDS) { index ->
            BluetoothSessionCipher.rememberAuthenticatedMessageId(
                seen,
                "00000000-0000-4000-8000-${(index + 100).toString().padStart(12, '0')}"
            )
        }
        assertEquals(false, seen.contains("00000000-0000-4000-8000-000000000007"))
        assertNull(BluetoothSessionCipher.decryptFrame(originalFrame, key, 1L, seen))
    }


    @Test
    fun plaintextHelloContainsOnlyProtocolAndCryptographicHandshakeMaterial() {
        val hello = BluetoothSessionCipher.helloPayload(
            protocolVersion = 6,
            installationId = "installation-a",
            nonce = "0123456789abcdef0123456789abcdef",
            signingPublicKeyBase64 = "signing-public-key",
            signingPublicKeySha256 = "a".repeat(64),
            handshakeSignatureBase64 = "signature",
            ecdhPublicKeyBase64 = "ephemeral-public-key"
        )

        assertEquals("HELLO", hello.getString("type"))
        assertEquals(6, hello.getInt("protocolVersion"))
        assertEquals("installation-a", hello.getString("installationId"))
        assertEquals(8, hello.length())
        listOf(
            "displayName", "age", "gender", "lat", "lng",
            "adultDeclared", "wallClockMillis", "timezoneId", "elapsedRealtimeMillis"
        ).forEach { field -> assertEquals(false, hello.has(field)) }
    }

    @Test
    fun participantProfileIsSeparatedIntoPostSasPayload() {
        val profile = ParticipantProfile(
            firstName = "Participant",
            dateOfBirthMillis = 0L,
            meetingLatitude = 19.0760,
            meetingLongitude = 72.8777,
            adultDeclarationConfirmed = true,
            installationId = "installation-a"
        )
        val payload = BluetoothSessionCipher.participantProfilePayload(
            profile = profile,
            wallClockMillis = 1_800_000_000_000L,
            timezoneId = "Asia/Kolkata",
            elapsedRealtimeMillis = 42_000L
        )

        assertEquals("PARTICIPANT_PROFILE", payload.getString("type"))
        assertEquals("Participant", payload.getString("displayName"))
        assertEquals(true, payload.getBoolean("adultDeclared"))
        assertEquals(19.0760, payload.getDouble("lat"), 0.000001)
        assertEquals(72.8777, payload.getDouble("lng"), 0.000001)
        assertEquals("Asia/Kolkata", payload.getString("timezoneId"))
        assertEquals(true, payload.getInt("age") >= 18)
    }

    @Test
    fun sessionAuthenticationWaitsForProfileReceiptAndPeerAcknowledgement() {
        assertEquals(false, shouldAuthenticateBluetoothSession(false, true, true))
        assertEquals(false, shouldAuthenticateBluetoothSession(true, false, true))
        assertEquals(false, shouldAuthenticateBluetoothSession(true, true, false))
        assertEquals(true, shouldAuthenticateBluetoothSession(true, true, true))
    }

    @Test
    fun deferredProfileCannotBeSentUntilBothParticipantsConfirmSas() {
        assertEquals(false, shouldSendBluetoothParticipantProfile(false, false, true, false))
        assertEquals(false, shouldSendBluetoothParticipantProfile(true, false, true, false))
        assertEquals(false, shouldSendBluetoothParticipantProfile(false, true, true, false))
        assertEquals(false, shouldSendBluetoothParticipantProfile(true, true, false, false))
        assertEquals(false, shouldSendBluetoothParticipantProfile(true, true, true, true))
        assertEquals(true, shouldSendBluetoothParticipantProfile(true, true, true, false))
    }

    private fun createTestFrame(messageId: String): Pair<javax.crypto.SecretKey, JSONObject> {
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
            JSONObject().put("type", "TEST"), key, 1L, messageId
        )
        return key to frame
    }

}
