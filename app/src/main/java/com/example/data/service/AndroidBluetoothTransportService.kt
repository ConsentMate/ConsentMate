package com.example.data.service

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.util.Base64
import androidx.core.content.ContextCompat
import com.example.domain.model.ActivityCondition
import com.example.domain.model.BluetoothAdapterStatus
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConditionType
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PartnerProfileSummary
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.repository.BluetoothTransportService
import com.example.domain.repository.CryptographicSigningService
import com.example.domain.repository.IncomingParameterSyncEvent
import com.example.domain.repository.IncomingParameterSyncEnvelope
import com.example.domain.repository.IncomingSelfieDecision
import com.example.domain.repository.IncomingSelfieFrameEnvelope
import com.example.domain.repository.IncomingSelfieDecisionEnvelope
import com.example.domain.repository.IncomingSelfieResetEnvelope
import com.example.domain.repository.IncomingSelfiePayload
import com.example.ui.developer.DeveloperModeConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.IOException
import java.io.OutputStreamWriter
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Ephemeral ECDH P-256 + AES-256-GCM session cipher for post-handshake Bluetooth RFCOMM frames.
 */
internal object BluetoothSessionCipher {
    const val ENVELOPE_FORMAT = "AES-GCM-V2"

    fun helloPayload(
        protocolVersion: Int, installationId: String, nonce: String,
        signingPublicKeyBase64: String, signingPublicKeySha256: String,
        handshakeSignatureBase64: String, ecdhPublicKeyBase64: String
    ): JSONObject = JSONObject().apply {
        put("type", "HELLO")
        put("protocolVersion", protocolVersion)
        put("installationId", installationId)
        put("nonce", nonce)
        put("signingPublicKeyBase64", signingPublicKeyBase64)
        put("signingPublicKeySha256", signingPublicKeySha256)
        put("handshakeSignatureBase64", handshakeSignatureBase64)
        put("ecdhPubKeyBase64", ecdhPublicKeyBase64)
    }

    fun participantProfilePayload(
        profile: ParticipantProfile, wallClockMillis: Long,
        timezoneId: String, elapsedRealtimeMillis: Long
    ): JSONObject = JSONObject().apply {
        put("type", "PARTICIPANT_PROFILE")
        put("displayName", profile.displayName)
        put("age", profile.calculatedAgeYears() ?: 0)
        put("gender", profile.gender?.label ?: "")
        put("lat", profile.meetingLatitude ?: 0.0)
        put("lng", profile.meetingLongitude ?: 0.0)
        put("adultDeclared", profile.adultDeclarationConfirmed)
        put("wallClockMillis", wallClockMillis)
        put("timezoneId", timezoneId)
        put("elapsedRealtimeMillis", elapsedRealtimeMillis)
    }

    fun handshakeSignaturePayload(
        protocolVersion: Int,
        installationId: String,
        nonce: String,
        ecdhPublicKeyBase64: String
    ): ByteArray {
        require(protocolVersion > 0)
        require(installationId.isNotBlank())
        require(nonce.matches(Regex("[0-9a-f]{32}")))
        require(ecdhPublicKeyBase64.isNotBlank())
        return listOf(
            "ConsentMate-BT-HANDSHAKE-SIGNATURE-v1",
            protocolVersion.toString(),
            installationId,
            nonce,
            ecdhPublicKeyBase64
        ).joinToString("\n").toByteArray(Charsets.UTF_8)
    }

    fun publicKeySha256(publicKeyBase64: String): String? = runCatching {
        // This helper is also exercised by local JVM tests and runs on minSdk 24.
        // Avoid android.util.Base64 (which is a mockable Android stub in JVM tests)
        // and java.util.Base64 (not available on every supported Android API level).
        val encoded = decodeFingerprintPublicKeyBase64(publicKeyBase64)
        MessageDigest.getInstance("SHA-256").digest(encoded)
            .joinToString("") { "%02X".format(it) }
    }.getOrNull()

    private fun decodeFingerprintPublicKeyBase64(value: String): ByteArray {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        require(value.isNotEmpty() && value.none { it.isWhitespace() })
        val firstPadding = value.indexOf('=')
        val data = if (firstPadding >= 0) {
            require(value.substring(firstPadding).all { it == '=' })
            require(value.length - firstPadding <= 2)
            value.substring(0, firstPadding)
        } else value
        require(data.length % 4 != 1)
        if (firstPadding >= 0) {
            require(value.length % 4 == 0)
            require((value.length - firstPadding == 1 && data.length % 4 == 3) ||
                (value.length - firstPadding == 2 && data.length % 4 == 2))
        }

        val output = ByteArray(data.length * 3 / 4 + 2)
        var accumulator = 0
        var bits = 0
        var outputSize = 0
        data.forEach { character ->
            val digit = alphabet.indexOf(character)
            require(digit >= 0)
            accumulator = (accumulator shl 6) or digit
            bits += 6
            if (bits >= 8) {
                bits -= 8
                output[outputSize++] = ((accumulator shr bits) and 0xff).toByte()
            }
        }
        if (bits > 0) require((accumulator and ((1 shl bits) - 1)) == 0)
        return output.copyOf(outputSize)
    }

    fun generateEphemeralEcKeyPair(): KeyPair {
        val generator = KeyPairGenerator.getInstance("EC")
        generator.initialize(ECGenParameterSpec("secp256r1"))
        return generator.generateKeyPair()
    }

    fun deriveSessionAesKey(
        localPrivateKey: PrivateKey,
        peerPublicKeyBase64: String,
        localEcdhPublicKeyBase64: String,
        localInstallId: String,
        peerInstallId: String,
        localNonce: String,
        peerNonce: String
    ): SecretKey? = runCatching {
        val peerPubBytes = Base64.decode(peerPublicKeyBase64, Base64.NO_WRAP)
        val peerPubKey = KeyFactory.getInstance("EC")
            .generatePublic(X509EncodedKeySpec(peerPubBytes)) as? java.security.interfaces.ECPublicKey
            ?: error("Peer ECDH key is not an EC public key.")
        val localEcPrivateKey = localPrivateKey as? java.security.interfaces.ECPrivateKey
            ?: error("Local ECDH key is not an EC private key.")
        val localParams = localEcPrivateKey.params
        val peerParams = peerPubKey.params
        require(peerParams.curve == localParams.curve &&
            peerParams.generator == localParams.generator &&
            peerParams.order == localParams.order &&
            peerParams.cofactor == localParams.cofactor
        ) { "Peer ECDH key must use the negotiated P-256 curve." }
        val ka = KeyAgreement.getInstance("ECDH")
        ka.init(localPrivateKey)
        ka.doPhase(peerPubKey, true)
        val sharedSecret = ka.generateSecret()

        require(localInstallId.isNotBlank() && peerInstallId.isNotBlank() && localInstallId != peerInstallId)
        require(localNonce.matches(Regex("[0-9a-f]{32}")) && peerNonce.matches(Regex("[0-9a-f]{32}")))
        val sortedTranscript = listOf(
            Triple(localInstallId, localNonce, localEcdhPublicKeyBase64),
            Triple(peerInstallId, peerNonce, peerPublicKeyBase64)
        ).sortedBy { it.first }
        val context = sortedTranscript.joinToString("|") { "${it.first}:${it.second}:${it.third}" }
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update("ConsentMate-BT-AEAD-v2|".toByteArray(Charsets.UTF_8))
        digest.update(sharedSecret)
        digest.update("|$context".toByteArray(Charsets.UTF_8))
        SecretKeySpec(digest.digest(), "AES")
    }.getOrNull()

    fun encryptFrame(
        payloadJson: JSONObject,
        sessionKey: SecretKey,
        seq: Long,
        msgId: String
    ): JSONObject {
        val aad = "ConsentMate-BT-AEAD-v1|seq=$seq|msgId=$msgId".toByteArray(Charsets.UTF_8)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, sessionKey)
        cipher.updateAAD(aad)
        val ciphertext = cipher.doFinal(payloadJson.toString().toByteArray(Charsets.UTF_8))
        return JSONObject().apply {
            put("enc", ENVELOPE_FORMAT)
            put("seq", seq)
            put("msgId", msgId)
            put("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            put("ct", Base64.encodeToString(ciphertext, Base64.NO_WRAP))
        }
    }

    const val MAX_TRACKED_MESSAGE_IDS = 4096

    internal fun rememberAuthenticatedMessageId(seenMsgIds: MutableSet<String>, msgId: String) {
        synchronized(seenMsgIds) {
            seenMsgIds.add(msgId)
            while (seenMsgIds.size > MAX_TRACKED_MESSAGE_IDS) {
                val oldest = seenMsgIds.iterator()
                if (!oldest.hasNext()) break
                oldest.next()
                oldest.remove()
            }
        }
    }

    fun decryptFrame(
        envelope: JSONObject,
        sessionKey: SecretKey,
        lastAcceptedSeq: Long,
        seenMsgIds: MutableSet<String>
    ): Pair<Long, JSONObject>? = runCatching {
        if (envelope.opt("enc") !is String || envelope.opt("enc") != ENVELOPE_FORMAT) return null
        val seqValue = envelope.opt("seq") as? Number ?: return null
        val seq = seqValue.toLong()
        if (seq <= 0L || seqValue.toDouble() != seq.toDouble() || seq <= lastAcceptedSeq) return null
        val msgId = envelope.opt("msgId") as? String ?: return null
        if (!msgId.matches(Regex("(?i)^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$"))) return null
        synchronized(seenMsgIds) {
            if (seenMsgIds.contains(msgId)) return null
        }
        val ivEncoded = envelope.opt("iv") as? String ?: return null
        val ctEncoded = envelope.opt("ct") as? String ?: return null
        val iv = Base64.decode(ivEncoded, Base64.NO_WRAP)
        val ct = Base64.decode(ctEncoded, Base64.NO_WRAP)
        require(iv.size == 12) { "AES-GCM frame IV must be 96 bits." }
        require(ct.size >= 16) { "AES-GCM frame is missing its authentication tag." }
        val aad = "ConsentMate-BT-AEAD-v1|seq=$seq|msgId=$msgId".toByteArray(Charsets.UTF_8)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, sessionKey, GCMParameterSpec(128, iv))
        cipher.updateAAD(aad)
        val plainBytes = cipher.doFinal(ct)
        rememberAuthenticatedMessageId(seenMsgIds, msgId)
        seq to JSONObject(String(plainBytes, Charsets.UTF_8))
    }.getOrNull()
}

/**
 * Genuine Android Classic Bluetooth RFCOMM 1-to-1 transport service.
 * - Enforces strictly one active partner session per installation.
 * - Rejects any third-party incoming connection when locked to two participants.
 * - Performs a minimal cryptographic HELLO, ephemeral ECDH + ECDSA identity exchange and 6-digit SAS verification.
 * - Sends participant profile/context fields only after both SAS confirmations, inside AES-256-GCM protected frames.
 * - Applies sequence/msgId replay protection to authenticated frames.
 */
internal fun shouldSendBluetoothParticipantProfile(
    localSasConfirmed: Boolean,
    remoteSasConfirmed: Boolean,
    sessionCipherAvailable: Boolean,
    alreadySent: Boolean
): Boolean = localSasConfirmed && remoteSasConfirmed && sessionCipherAvailable && !alreadySent

internal fun shouldAuthenticateBluetoothSession(
    partnerProfileReceived: Boolean,
    localProfileSent: Boolean,
    localProfileAcknowledgedByPeer: Boolean
): Boolean = partnerProfileReceived && localProfileSent && localProfileAcknowledgedByPeer

internal fun strictBluetoothSessionId(value: Any?): String? =
    (value as? String)?.takeIf { candidate ->
        candidate.isNotBlank() &&
            candidate.length <= 128 &&
            candidate.none { it.isISOControl() }
    }

internal fun isValidBluetoothSha256(value: Any?): String? =
    (value as? String)?.takeIf { it.matches(Regex("(?i)^[a-f0-9]{64}$")) }

internal fun strictBluetoothPositiveInt(value: Any?): Int? {
    val number = value as? Number ?: return null
    val longValue = number.toLong()
    if (longValue <= 0L || longValue > Int.MAX_VALUE ||
        number.toDouble() != longValue.toDouble()
    ) return null
    return longValue.toInt()
}

internal fun strictBluetoothNonNegativeLong(value: Any?): Long? {
    val number = value as? Number ?: return null
    val longValue = number.toLong()
    if (longValue < 0L || number.toDouble() != longValue.toDouble()) return null
    return longValue
}

internal fun strictBluetoothFiniteDouble(value: Any?, min: Double, max: Double): Double? {
    val number = value as? Number ?: return null
    val result = number.toDouble()
    if (!result.isFinite() || result < min || result > max) return null
    return result
}

internal fun strictBluetoothText(value: Any?): String? =
    (value as? String)?.takeIf { it.isNotBlank() }

internal fun strictBluetoothBoundedText(
    value: Any?,
    maxChars: Int,
    allowEmpty: Boolean = false,
    allowLineBreaks: Boolean = false
): String? = (value as? String)?.takeIf { candidate ->
    (allowEmpty || candidate.isNotBlank()) &&
        candidate.length <= maxChars &&
        candidate.none { ch ->
            ch.isISOControl() && !(allowLineBreaks && (ch == '\n' || ch == '\t'))
        }
}

internal const val MAX_BLUETOOTH_SELFIE_IMAGE_BYTES = 8 * 1024 * 1024
internal const val MAX_BLUETOOTH_SELFIE_BASE64_CHARS =
    ((MAX_BLUETOOTH_SELFIE_IMAGE_BYTES + 2) / 3) * 4

internal fun isValidBluetoothSelfiePayload(
    jpegBytes: ByteArray,
    sha256: String,
    faceCount: Int
): Boolean = runCatching {
    if (jpegBytes.size < 5 || jpegBytes.size > MAX_BLUETOOTH_SELFIE_IMAGE_BYTES ||
        jpegBytes[0] != 0xFF.toByte() || jpegBytes[1] != 0xD8.toByte() ||
        jpegBytes[2] != 0xFF.toByte() ||
        jpegBytes[jpegBytes.lastIndex - 1] != 0xFF.toByte() ||
        jpegBytes[jpegBytes.lastIndex] != 0xD9.toByte() ||
        faceCount != 2 || !sha256.matches(Regex("(?i)^[a-f0-9]{64}$"))
    ) return false
    val actualSha256 = MessageDigest.getInstance("SHA-256").digest(jpegBytes)
        .joinToString("") { "%02x".format(it) }
    actualSha256.equals(sha256, ignoreCase = true)
}.getOrDefault(false)

internal fun isValidBluetoothEcdhPublicKey(publicKeyBase64: String): Boolean =
    runCatching {
        require(publicKeyBase64.isNotBlank())
        val encoded = Base64.decode(publicKeyBase64, Base64.NO_WRAP)
        val key = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(encoded))
        val ecKey = key as? java.security.interfaces.ECPublicKey ?: return false
        require(ecKey.params.curve.field.fieldSize == 256)
        true
    }.getOrDefault(false)

class AndroidBluetoothTransportService(
    private val context: Context,
    private val signingService: CryptographicSigningService? = null
) : BluetoothTransportService {

    companion object {
        private const val SERVICE_NAME = "ConsentMateOneToOneSession"
        private const val HANDSHAKE_PROTOCOL_VERSION = 6
        private const val HANDSHAKE_TIMEOUT_MILLIS = 120_000L
        private const val MAX_FRAME_CHARS = 12 * 1024 * 1024
        private val SERVICE_UUID: UUID = UUID.fromString("8a3b649c-7f20-4c9a-9e81-2a5b6f1940c2")
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val btAdapter: BluetoothAdapter? get() = btManager?.adapter

    private val _connectionState = MutableStateFlow(PartnerConnectionState())
    override val connectionState: StateFlow<PartnerConnectionState> = _connectionState.asStateFlow()

    private val _incomingSelfieFrame = MutableStateFlow<IncomingSelfiePayload?>(null)
    override val incomingSelfieFrame: StateFlow<IncomingSelfiePayload?> = _incomingSelfieFrame.asStateFlow()

    private val _incomingSelfieDecision = MutableStateFlow<IncomingSelfieDecision?>(null)
    override val incomingSelfieDecision: StateFlow<IncomingSelfieDecision?> = _incomingSelfieDecision.asStateFlow()

    private val _incomingSelfieReset = MutableStateFlow<String?>(null)
    override val incomingSelfieReset: StateFlow<String?> = _incomingSelfieReset.asStateFlow()

    // Bounded event queues avoid StateFlow conflation. Overflow is treated as a protocol
    // failure and disconnects the peer rather than silently losing a consent decision.
    private val _incomingSelfieFrameStream = MutableSharedFlow<IncomingSelfieFrameEnvelope>(extraBufferCapacity = 4)
    override val incomingSelfieFrameStream: Flow<IncomingSelfieFrameEnvelope> = _incomingSelfieFrameStream.asSharedFlow()
    private val _incomingSelfieDecisionStream = MutableSharedFlow<IncomingSelfieDecisionEnvelope>(extraBufferCapacity = 16)
    override val incomingSelfieDecisionStream: Flow<IncomingSelfieDecisionEnvelope> = _incomingSelfieDecisionStream.asSharedFlow()
    private val _incomingSelfieResetStream = MutableSharedFlow<IncomingSelfieResetEnvelope>(extraBufferCapacity = 16)
    override val incomingSelfieResetStream: Flow<IncomingSelfieResetEnvelope> = _incomingSelfieResetStream.asSharedFlow()

    private val _incomingParameterSyncEvents = MutableStateFlow<IncomingParameterSyncEvent?>(null)
    override val incomingParameterSyncEvents: StateFlow<IncomingParameterSyncEvent?> = _incomingParameterSyncEvents.asStateFlow()

    private val _incomingParameterSyncStream = MutableSharedFlow<IncomingParameterSyncEnvelope>(extraBufferCapacity = 256)
    override val incomingParameterSyncStream: Flow<IncomingParameterSyncEnvelope> = _incomingParameterSyncStream.asSharedFlow()

    private val _thirdPartyRejectionEvents = MutableStateFlow<String?>(null)
    override val thirdPartyRejectionEvents: StateFlow<String?> = _thirdPartyRejectionEvents.asStateFlow()

    @Volatile private var serverSocket: BluetoothServerSocket? = null
    @Volatile private var activeSocket: BluetoothSocket? = null
    @Volatile private var socketWriter: BufferedWriter? = null
    @Volatile private var lockedPeerAddress: String? = null
    @Volatile private var lockedPeerInstallationId: String? = null
    @Volatile private var localNonce: String = ""
    @Volatile private var localProfileSnapshot: ParticipantProfile? = null
    @Volatile private var ephemeralKeyPair: KeyPair? = null
    @Volatile private var sessionCipherKey: SecretKey? = null
    @Volatile private var peerSigningPublicKeyBase64: String? = null
    @Volatile private var peerSigningPublicKeySha256: String? = null
    @Volatile private var localProfileSentAfterSas: Boolean = false
    @Volatile private var localProfileAcknowledgedByPeer: Boolean = false
    private val outboundSeq = AtomicLong(0L)
    @Volatile private var lastInboundSeq: Long = 0L
    private val seenInboundMsgIds: MutableSet<String> = java.util.Collections.synchronizedSet(linkedSetOf())
    @Volatile private var isClosingIntentionally = false
    @Volatile private var receiverRegistered = false

    private val bluetoothReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(ctx: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                    val rssi = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE)
                        .takeIf { it != Short.MIN_VALUE }?.toInt()
                    device?.let { found ->
                        val name = if (hasConnectPermission()) {
                            found.name ?: "Bluetooth Device (${found.address.takeLast(5)})"
                        } else {
                            "Bluetooth Device"
                        }
                        val peer = BluetoothPeer(
                            address = found.address,
                            deviceName = name,
                            isBonded = hasConnectPermission() && found.bondState == BluetoothDevice.BOND_BONDED,
                            rssi = rssi
                        )
                        _connectionState.update { state ->
                            val merged = (state.discoveredPeers.filterNot { it.address == peer.address } + peer)
                                .sortedByDescending { it.isBonded }
                            state.copy(discoveredPeers = merged)
                        }
                    }
                }

                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    _connectionState.update { state ->
                        if (state.phase == ConnectionPhase.SCANNING) {
                            state.copy(
                                phase = ConnectionPhase.IDLE,
                                statusMessage = if (state.discoveredPeers.isEmpty()) {
                                    "Scan finished. No nearby ConsentMate devices detected."
                                } else {
                                    "Scan finished. Select a paired ConsentMate device or start Host Listening."
                                }
                            )
                        } else state
                    }
                }

                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    refreshAdapterAndBondedDevices()
                }
            }
        }
    }

    init {
        registerReceiversIfNeeded()
        refreshAdapterAndBondedDevices()
    }

    @SuppressLint("MissingPermission")
    override fun refreshAdapterAndBondedDevices() {
        val adapter = btAdapter
        val adapterStatus = when {
            adapter == null -> BluetoothAdapterStatus.UNAVAILABLE
            adapter.isEnabled -> BluetoothAdapterStatus.AVAILABLE_ENABLED
            else -> BluetoothAdapterStatus.AVAILABLE_DISABLED
        }

        val bonded = if (adapterStatus == BluetoothAdapterStatus.AVAILABLE_ENABLED && hasConnectPermission()) {
            runCatching {
                adapter?.bondedDevices?.map { dev ->
                    BluetoothPeer(
                        address = dev.address,
                        deviceName = dev.name ?: dev.address,
                        isBonded = true
                    )
                }.orEmpty()
            }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        _connectionState.update { current ->
            val merged = (bonded + current.discoveredPeers)
                .distinctBy { it.address }
            val statusMsg = when (adapterStatus) {
                BluetoothAdapterStatus.UNAVAILABLE ->
                    "No Bluetooth hardware radio is available on this device/emulator."
                BluetoothAdapterStatus.AVAILABLE_DISABLED ->
                    "Bluetooth is turned off. Enable Bluetooth to discover or listen for your partner."
                BluetoothAdapterStatus.AVAILABLE_ENABLED ->
                    if (current.phase == ConnectionPhase.IDLE) {
                        "Bluetooth active. ${bonded.size} paired device(s) available."
                    } else current.statusMessage
            }
            current.copy(
                adapterStatus = adapterStatus,
                discoveredPeers = merged,
                statusMessage = statusMsg
            )
        }
    }

    @SuppressLint("MissingPermission")
    override fun startDiscovery() {
        val adapter = btAdapter
        if (adapter == null || !adapter.isEnabled) {
            refreshAdapterAndBondedDevices()
            return
        }
        if (!hasScanPermission() || !hasConnectPermission()) {
            _connectionState.update {
                it.copy(
                    phase = ConnectionPhase.ERROR,
                    errorMessage = "Bluetooth scan/connect permissions are required."
                )
            }
            return
        }
        if (_connectionState.value.sessionLockedToTwoParticipants) {
            _connectionState.update {
                it.copy(errorMessage = "Session is locked to two participants. Close the active session to pair with someone else.")
            }
            return
        }

        runCatching {
            if (adapter.isDiscovering) adapter.cancelDiscovery()
            val started = adapter.startDiscovery()
            _connectionState.update {
                it.copy(
                    phase = if (started) ConnectionPhase.SCANNING else ConnectionPhase.ERROR,
                    statusMessage = if (started) {
                        "Scanning nearby Bluetooth devices..."
                    } else {
                        "Android could not start Bluetooth discovery."
                    },
                    errorMessage = null
                )
            }
        }.onFailure { err ->
            _connectionState.update {
                it.copy(
                    phase = ConnectionPhase.ERROR,
                    errorMessage = err.message ?: "Bluetooth discovery failed."
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    override fun stopDiscovery() {
        if (hasScanPermission()) {
            runCatching { btAdapter?.cancelDiscovery() }
        }
        _connectionState.update { state ->
            if (state.phase == ConnectionPhase.SCANNING) {
                state.copy(phase = ConnectionPhase.IDLE, statusMessage = "Bluetooth discovery stopped.")
            } else state
        }
    }

    @SuppressLint("MissingPermission")
    override fun startListeningAsHost(localProfile: ParticipantProfile) {
        val adapter = btAdapter
        if (adapter == null || !adapter.isEnabled) {
            refreshAdapterAndBondedDevices()
            return
        }
        if (!hasConnectPermission()) {
            _connectionState.update {
                it.copy(phase = ConnectionPhase.ERROR, errorMessage = "Bluetooth connect permission required.")
            }
            return
        }
        if (_connectionState.value.sessionLockedToTwoParticipants && activeSocket?.isConnected == true) {
            _connectionState.update {
                it.copy(errorMessage = "Active 1-to-1 session already locked. Third participants cannot join.")
            }
            return
        }

        localProfileSnapshot = localProfile
        isClosingIntentionally = false
        stopServerSocketOnly()

        scope.launch {
            runCatching {
                val srv = adapter.listenUsingRfcommWithServiceRecord(SERVICE_NAME, SERVICE_UUID)
                serverSocket = srv
                _connectionState.update {
                    it.copy(
                        phase = ConnectionPhase.LISTENING,
                        statusMessage = "Listening for one ConsentMate partner connection...",
                        errorMessage = null
                    )
                }

                while (!isClosingIntentionally) {
                    val incoming = try {
                        srv.accept()
                    } catch (_: Exception) {
                        break
                    } ?: continue

                    val incomingAddr = incoming.remoteDevice.address
                    val lockedAddr = lockedPeerAddress
                    val currentlyConnected = activeSocket?.isConnected == true

                    // Strict 1-to-1 session enforcement: reject any 3rd device or concurrent extra connection
                    if (currentlyConnected || (lockedAddr != null && lockedAddr != incomingAddr)) {
                        rejectThirdPartySocket(incoming, "Session locked to two participants.")
                        continue
                    }

                    val peer = BluetoothPeer(
                        address = incomingAddr,
                        deviceName = incoming.remoteDevice.name ?: incomingAddr,
                        isBonded = incoming.remoteDevice.bondState == BluetoothDevice.BOND_BONDED
                    )
                    handleConnectedSocket(incoming, peer, localProfile)
                }
            }.onFailure { err ->
                if (!isClosingIntentionally) {
                    _connectionState.update {
                        it.copy(
                            phase = ConnectionPhase.ERROR,
                            errorMessage = err.message ?: "Unable to open Bluetooth listener."
                        )
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    override fun connectToPeer(peer: BluetoothPeer, localProfile: ParticipantProfile) {
        val adapter = btAdapter
        if (adapter == null || !adapter.isEnabled) {
            refreshAdapterAndBondedDevices()
            return
        }
        if (!hasConnectPermission()) {
            _connectionState.update {
                it.copy(phase = ConnectionPhase.ERROR, errorMessage = "Bluetooth connect permission required.")
            }
            return
        }
        val lockedAddr = lockedPeerAddress
        if (_connectionState.value.sessionLockedToTwoParticipants && lockedAddr != null && lockedAddr != peer.address) {
            _connectionState.update {
                it.copy(
                    rejectedThirdPartyAttempts = it.rejectedThirdPartyAttempts + 1,
                    errorMessage = "Session locked to your active partner. Third participants are blocked."
                )
            }
            return
        }

        localProfileSnapshot = localProfile
        isClosingIntentionally = false
        stopDiscovery()

        scope.launch {
            _connectionState.update {
                it.copy(
                    phase = ConnectionPhase.CONNECTING,
                    statusMessage = "Connecting to ${peer.deviceName}...",
                    errorMessage = null
                )
            }
            runCatching {
                val device = adapter.getRemoteDevice(peer.address)
                val socket = device.createRfcommSocketToServiceRecord(SERVICE_UUID)
                socket.connect()
                handleConnectedSocket(socket, peer, localProfile)
            }.onFailure { err ->
                _connectionState.update {
                    it.copy(
                        phase = if (lockedPeerAddress != null) {
                            ConnectionPhase.DISCONNECTED_RECOVERABLE
                        } else {
                            ConnectionPhase.ERROR
                        },
                        errorMessage = "Connection failed: ${err.message ?: "Ensure partner is listening in ConsentMate and Bluetooth-paired."}"
                    )
                }
            }
        }
    }

    override fun reconnectLockedPartner(localProfile: ParticipantProfile) {
        val peer = _connectionState.value.connectedPeer ?: return
        connectToPeer(peer, localProfile)
    }

    override fun confirmSasMatch() {
        val current = _connectionState.value
        if (current.phase != ConnectionPhase.AWAITING_SAS_CONFIRMATION) return
        if (sessionCipherKey == null || ephemeralKeyPair == null) {
            _connectionState.update {
                it.copy(
                    phase = ConnectionPhase.ERROR,
                    sessionLockedToTwoParticipants = false,
                    errorMessage = "Secure Bluetooth key agreement is unavailable. Pairing was stopped."
                )
            }
            closeActiveSocketOnly()
            return
        }

        val acknowledgementSent = sendJsonFrame(JSONObject().apply {
            put("type", "SAS_ACK")
        })
        if (!acknowledgementSent) {
            closeActiveSocketOnly()
            _connectionState.update {
                it.copy(
                    phase = if (lockedPeerInstallationId != null) ConnectionPhase.DISCONNECTED_RECOVERABLE else ConnectionPhase.ERROR,
                    localSasConfirmed = false,
                    remoteSasConfirmed = false,
                    sasVerificationCode = null,
                    errorMessage = "Your SAS confirmation could not be transmitted. Pairing remains incomplete."
                )
            }
            return
        }

        _connectionState.update { state ->
            val bothConfirmed = state.remoteSasConfirmed
            state.copy(
                localSasConfirmed = true,
                phase = ConnectionPhase.AWAITING_SAS_CONFIRMATION,
                statusMessage = if (bothConfirmed) {
                    "Both participants confirmed the code. Exchanging encrypted participant profiles..."
                } else {
                    "Code confirmed locally. Waiting for partner to confirm on their phone..."
                }
            )
        }
        if (_connectionState.value.localSasConfirmed && _connectionState.value.remoteSasConfirmed) {
            sendDeferredParticipantProfile()
        }
    }

    override fun sendSelfieImage(
        sessionId: String,
        jpegBytes: ByteArray,
        sha256: String,
        faceCount: Int
    ): Boolean {
        if (!_connectionState.value.isAuthenticated || strictBluetoothSessionId(sessionId) == null ||
            !isValidBluetoothSelfiePayload(jpegBytes, sha256, faceCount)
        ) return false
        val encoded = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
        if (encoded.length > MAX_BLUETOOTH_SELFIE_BASE64_CHARS) return false
        return sendJsonFrame(JSONObject().apply {
            put("type", "SELFIE_IMAGE")
            put("sessionId", sessionId)
            put("sha256", sha256.lowercase())
            put("faceCount", faceCount)
            put("jpegBase64", encoded)
        })
    }

    override fun sendSelfieDecision(sessionId: String, imageSha256: String, approved: Boolean): Boolean {
        val digest = isValidBluetoothSha256(imageSha256) ?: return false
        if (!_connectionState.value.isAuthenticated || strictBluetoothSessionId(sessionId) == null) return false
        return sendJsonFrame(JSONObject().apply {
            put("type", "SELFIE_DECISION")
            put("sessionId", sessionId)
            put("imageSha256", digest.lowercase())
            put("approved", approved)
        })
    }

    override fun sendSelfieReset(sessionId: String): Boolean {
        if (!_connectionState.value.isAuthenticated || strictBluetoothSessionId(sessionId) == null) return false
        return sendJsonFrame(JSONObject().apply {
            put("type", "SELFIE_RESET")
            put("sessionId", sessionId)
        })
    }

    override fun sendParameterVote(
        sessionId: String,
        parameterId: String,
        vote: ParameterParticipantVote,
        note: String
    ): Boolean {
        if (!_connectionState.value.isAuthenticated || strictBluetoothSessionId(sessionId) == null ||
            strictBluetoothBoundedText(parameterId, 128) == null || note.length > 500 ||
            note.any { it.isISOControl() && it != '\n' && it != '\t' }
        ) return false
        return sendJsonFrame(JSONObject().apply {
            put("type", "PARAM_VOTE")
            put("sessionId", sessionId)
            put("parameterId", parameterId)
            put("vote", vote.name)
            put("note", note)
        })
    }

    override fun sendCustomParameterAdded(sessionId: String, parameter: ConsentParameter): Boolean {
        if (!_connectionState.value.isAuthenticated || strictBluetoothSessionId(sessionId) == null ||
            strictBluetoothBoundedText(parameter.id, 128) == null ||
            strictBluetoothBoundedText(parameter.title, 200) == null ||
            strictBluetoothBoundedText(parameter.description, 2_000, allowEmpty = true, allowLineBreaks = true) == null ||
            parameter.updatedAtMillis < 0L || parameter.versionIntroduced <= 0
        ) return false
        return sendJsonFrame(JSONObject().apply {
            put("type", "PARAM_ADD")
            put("sessionId", sessionId)
            put("id", parameter.id)
            put("category", parameter.category.name)
            put("title", parameter.title)
            put("description", parameter.description)
            put("localVote", parameter.localVote.name)
            put("updatedAtMillis", parameter.updatedAtMillis)
            put("versionIntroduced", parameter.versionIntroduced)
        })
    }

    override fun sendActivityConditionAdded(sessionId: String, parameterId: String, condition: ActivityCondition): Boolean {
        if (!_connectionState.value.isAuthenticated || strictBluetoothSessionId(sessionId) == null ||
            strictBluetoothBoundedText(parameterId, 128) == null ||
            strictBluetoothBoundedText(condition.id, 128) == null ||
            strictBluetoothBoundedText(condition.description, 1_000, allowEmpty = true, allowLineBreaks = true) == null ||
            condition.updatedAtMillis < 0L
        ) return false
        return sendJsonFrame(JSONObject().apply {
            put("type", "PARAM_COND_ADD")
            put("sessionId", sessionId)
            put("parameterId", parameterId)
            put("conditionId", condition.id)
            put("conditionType", condition.type.name)
            put("description", condition.description)
            put("senderAck", condition.localAck.name)
            put("updatedAtMillis", condition.updatedAtMillis)
        })
    }

    override fun sendActivityConditionAck(
        sessionId: String,
        parameterId: String,
        conditionId: String,
        ack: ConditionAckStatus
    ): Boolean {
        if (!_connectionState.value.isAuthenticated || strictBluetoothSessionId(sessionId) == null ||
            strictBluetoothBoundedText(parameterId, 128) == null ||
            strictBluetoothBoundedText(conditionId, 128) == null
        ) return false
        return sendJsonFrame(JSONObject().apply {
            put("type", "PARAM_COND_ACK")
            put("sessionId", sessionId)
            put("parameterId", parameterId)
            put("conditionId", conditionId)
            put("ack", ack.name)
        })
    }

    override fun sendParameterFinalConfirmation(
        sessionId: String,
        confirmed: Boolean,
        versionNumber: Int,
        canonicalDigest: String,
        signatureBase64: String?,
        signerPublicKeyBase64: String?,
        signerKeySha256: String?
    ): Boolean {
        if (!_connectionState.value.isAuthenticated || strictBluetoothSessionId(sessionId) == null ||
            versionNumber <= 0 || isValidBluetoothSha256(canonicalDigest) == null ||
            (confirmed && (signatureBase64.isNullOrBlank() || signatureBase64.length > 16_384 ||
                signerPublicKeyBase64.isNullOrBlank() || signerPublicKeyBase64.length > 4_096 ||
                signerKeySha256.isNullOrBlank() || signerKeySha256.length > 64))
        ) return false
        return sendJsonFrame(JSONObject().apply {
            put("type", "PARAM_FINAL_CONFIRM")
            put("sessionId", sessionId)
            put("confirmed", confirmed)
            put("versionNumber", versionNumber)
            put("canonicalDigest", canonicalDigest)
            if (!signatureBase64.isNullOrBlank()) put("signatureBase64", signatureBase64)
            if (!signerPublicKeyBase64.isNullOrBlank()) put("signerPublicKeyBase64", signerPublicKeyBase64)
            if (!signerKeySha256.isNullOrBlank()) put("signerKeySha256", signerKeySha256)
        })
    }

    override fun sendConsentWithdrawal(sessionId: String, reason: String): Boolean {
        if (!_connectionState.value.isAuthenticated || strictBluetoothSessionId(sessionId) == null ||
            reason.length > 500 || reason.any { it.isISOControl() && it != '\n' && it != '\t' }
        ) return false
        return sendJsonFrame(JSONObject().apply {
            put("type", "CONSENT_WITHDRAW")
            put("sessionId", sessionId)
            put("reason", reason)
        })
    }

    override fun sendVersionSyncSnapshot(
        sessionId: String,
        versionNumber: Int,
        status: SessionLifecycleStatus,
        withdrawalReason: String?,
        canonicalDigest: String,
        parameters: List<ConsentParameter>
    ): Boolean {
        if (!_connectionState.value.isAuthenticated || strictBluetoothSessionId(sessionId) == null ||
            versionNumber <= 0 || isValidBluetoothSha256(canonicalDigest) == null ||
            parameters.isEmpty() || parameters.size > 256 ||
            parameters.any { p ->
                strictBluetoothBoundedText(p.id, 128) == null ||
                    strictBluetoothBoundedText(p.title, 200) == null ||
                    strictBluetoothBoundedText(p.description, 2_000, allowEmpty = true, allowLineBreaks = true) == null ||
                    p.updatedAtMillis < 0L || p.versionIntroduced <= 0 || p.note.length > 500 ||
                    p.note.any { ch -> ch.isISOControl() && ch != '\n' && ch != '\t' } ||
                    p.conditions.size > 64 || p.conditions.any { c ->
                        strictBluetoothBoundedText(c.id, 128) == null ||
                            strictBluetoothBoundedText(c.description, 1_000, allowEmpty = true, allowLineBreaks = true) == null ||
                            c.updatedAtMillis < 0L
                    }
            }
        ) return false
        val paramsArray = JSONArray().apply {
            parameters.forEach { p ->
                val condArray = JSONArray().apply {
                    p.conditions.forEach { c ->
                        put(JSONObject().apply {
                            put("id", c.id)
                            put("type", c.type.name)
                            put("description", c.description)
                            put("proposedByLocal", c.proposedByLocal)
                            put("senderAck", c.localAck.name)
                            put("receiverAck", c.partnerAck.name)
                            put("updatedAtMillis", c.updatedAtMillis)
                        })
                    }
                }
                put(JSONObject().apply {
                    put("id", p.id)
                    put("category", p.category.name)
                    put("title", p.title)
                    put("description", p.description)
                    put("isStandard", p.isStandardCatalogueItem)
                    put("senderVote", p.localVote.name)
                    put("receiverVote", p.partnerVote.name)
                    put("senderResponded", p.hasLocalResponded)
                    put("receiverResponded", p.hasPartnerResponded)
                    put("note", p.note)
                    put("updatedAtMillis", p.updatedAtMillis)
                    put("versionIntroduced", p.versionIntroduced)
                    put("conditions", condArray)
                })
            }
        }
        return sendJsonFrame(JSONObject().apply {
            put("type", "VERSION_SYNC")
            put("sessionId", sessionId)
            put("versionNumber", versionNumber)
            put("status", status.name)
            put("withdrawalReason", withdrawalReason ?: "")
            put("canonicalDigest", canonicalDigest)
            put("parameters", paramsArray)
        })
    }

    override fun closePartnerSession() {
        closePartnerSession(notifyPeer = true)
    }

    @Synchronized
    private fun closePartnerSession(notifyPeer: Boolean) {
        isClosingIntentionally = true
        if (notifyPeer && _connectionState.value.isAuthenticated) {
            sendJsonFrame(JSONObject().apply { put("type", "SESSION_CLOSED") })
        }
        closeActiveSocketOnly()
        stopServerSocketOnly()
        lockedPeerAddress = null
        lockedPeerInstallationId = null
        localNonce = ""
        ephemeralKeyPair = null
        sessionCipherKey = null
        peerSigningPublicKeyBase64 = null
        peerSigningPublicKeySha256 = null
        localProfileSentAfterSas = false
        localProfileAcknowledgedByPeer = false
        outboundSeq.set(0L)
        lastInboundSeq = 0L
        seenInboundMsgIds.clear()
        _incomingSelfieFrame.value = null
        _incomingSelfieDecision.value = null
        _incomingSelfieReset.value = null
        _incomingParameterSyncEvents.value = null
        _connectionState.update { state ->
            PartnerConnectionState(
                adapterStatus = state.adapterStatus,
                phase = ConnectionPhase.IDLE,
                discoveredPeers = state.discoveredPeers,
                statusMessage = "Partner session closed."
            )
        }
    }

    @Synchronized
    private fun handleConnectedSocket(
        socket: BluetoothSocket,
        peer: BluetoothPeer,
        localProfile: ParticipantProfile
    ) {
        // A new socket always starts a fresh, unauthenticated transport generation.
        // Never carry SAS acknowledgements, partner metadata, or ephemeral keys across sockets.
        closeActiveSocketOnly()
        activeSocket = socket
        socketWriter = BufferedWriter(OutputStreamWriter(socket.outputStream, Charsets.UTF_8))
        localNonce = generateNonceHex()
        val ecdhPair = runCatching { BluetoothSessionCipher.generateEphemeralEcKeyPair() }.getOrNull()
        if (ecdhPair == null) {
            closeActiveSocketOnly()
            _connectionState.update {
                it.copy(
                    phase = ConnectionPhase.ERROR,
                    sessionLockedToTwoParticipants = false,
                    errorMessage = "This device could not create the temporary Bluetooth encryption key. Pairing was stopped."
                )
            }
            return
        }
        ephemeralKeyPair = ecdhPair
        sessionCipherKey = null
        peerSigningPublicKeyBase64 = null
        peerSigningPublicKeySha256 = null
        localProfileSentAfterSas = false
        localProfileAcknowledgedByPeer = false
        outboundSeq.set(0L)
        lastInboundSeq = 0L
        seenInboundMsgIds.clear()

        _connectionState.update {
            it.copy(
                phase = ConnectionPhase.HANDSHAKING,
                connectedPeer = peer,
                partnerSummary = null,
                sasVerificationCode = null,
                localSasConfirmed = false,
                remoteSasConfirmed = false,
                statusMessage = "Exchanging participant handshake with ${peer.deviceName}...",
                errorMessage = null
            )
        }

        val keyMeta = signingService?.generateDeviceSigningKeyIfNeeded()
        if (keyMeta == null || !keyMeta.keyGenerated ||
            keyMeta.publicKeyBase64.isBlank() ||
            keyMeta.publicKeySha256Preview.isBlank()
        ) {
            _connectionState.update {
                it.copy(
                    phase = ConnectionPhase.ERROR,
                    sessionLockedToTwoParticipants = false,
                    errorMessage = "A valid Android Keystore participant signing key is unavailable. Secure pairing was stopped."
                )
            }
            closeActiveSocketOnly()
            return
        }

        // Bind the persistent Android Keystore identity to this exact ephemeral ECDH
        // exchange. An unsigned HELLO must never establish a trusted partner identity.
        val localEcdhPublicKeyBase64 = Base64.encodeToString(ecdhPair.public.encoded, Base64.NO_WRAP)
        val handshakePayload = BluetoothSessionCipher.handshakeSignaturePayload(
            HANDSHAKE_PROTOCOL_VERSION,
            localProfile.installationId,
            localNonce,
            localEcdhPublicKeyBase64
        )
        val handshakeSignature = signingService?.signConfirmationPayload(handshakePayload)
        val localSigningFingerprint = handshakeSignature?.let {
            BluetoothSessionCipher.publicKeySha256(it.publicKeyBase64)
        }
        if (
            handshakeSignature == null ||
            handshakeSignature.publicKeyBase64 != keyMeta.publicKeyBase64 ||
            localSigningFingerprint.isNullOrBlank() ||
            localSigningFingerprint?.equals(handshakeSignature.publicKeySha256, ignoreCase = true) != true
        ) {
            _connectionState.update {
                it.copy(
                    phase = ConnectionPhase.ERROR,
                    sessionLockedToTwoParticipants = false,
                    errorMessage = "This device could not sign its Bluetooth handshake identity. Secure pairing was stopped."
                )
            }
            closeActiveSocketOnly(socket)
            return
        }
        val hello = BluetoothSessionCipher.helloPayload(
            protocolVersion = HANDSHAKE_PROTOCOL_VERSION,
            installationId = localProfile.installationId,
            nonce = localNonce,
            signingPublicKeyBase64 = handshakeSignature.publicKeyBase64,
            signingPublicKeySha256 = localSigningFingerprint.orEmpty(),
            handshakeSignatureBase64 = handshakeSignature.signatureBase64,
            ecdhPublicKeyBase64 = localEcdhPublicKeyBase64
        )
        if (!sendJsonFrame(hello)) {
            closeActiveSocketOnly(socket)
            _connectionState.update {
                it.copy(
                    phase = if (lockedPeerInstallationId != null) ConnectionPhase.DISCONNECTED_RECOVERABLE else ConnectionPhase.ERROR,
                    localSasConfirmed = false,
                    remoteSasConfirmed = false,
                    sasVerificationCode = null,
                    errorMessage = "The secure Bluetooth handshake could not be sent."
                )
            }
            return
        }

        // Bound the unauthenticated handshake lifetime.
        scope.launch {
            delay(HANDSHAKE_TIMEOUT_MILLIS)
            // Serialize timeout cleanup with socket replacement so stale timeouts
            // cannot overwrite the state of a newly connected socket.
            synchronized(this@AndroidBluetoothTransportService) {
                val state = _connectionState.value
                if (activeSocket === socket &&
                    (state.phase == ConnectionPhase.HANDSHAKING ||
                        state.phase == ConnectionPhase.AWAITING_SAS_CONFIRMATION)
                ) {
                    closeActiveSocketOnly(socket)
                    _connectionState.update {
                        it.copy(
                            phase = if (lockedPeerInstallationId != null) ConnectionPhase.DISCONNECTED_RECOVERABLE else ConnectionPhase.ERROR,
                            partnerSummary = null,
                            sasVerificationCode = null,
                            localSasConfirmed = false,
                            remoteSasConfirmed = false,
                            statusMessage = "Bluetooth security handshake timed out. Reconnect to the same trusted partner.",
                            errorMessage = "Secure pairing did not complete within the allowed time."
                        )
                    }
                }
            }
        }

        // A late EOF from an old socket must never close or downgrade a newer reconnect.
        scope.launch {
            runCatching {
                val reader = BufferedReader(InputStreamReader(socket.inputStream, Charsets.UTF_8))
                while (!isClosingIntentionally && activeSocket === socket) {
                    val line = readBoundedLine(reader, MAX_FRAME_CHARS) ?: break
                    if (activeSocket !== socket) break
                    handleIncomingJsonLine(line, peer, localProfile, socket)
                }
            }
            if (!isClosingIntentionally && activeSocket === socket) {
                closeActiveSocketOnly(socket)
                _connectionState.update { state ->
                    if (state.sessionLockedToTwoParticipants || lockedPeerInstallationId != null) {
                        state.copy(
                            phase = ConnectionPhase.DISCONNECTED_RECOVERABLE,
                            localSasConfirmed = false,
                            remoteSasConfirmed = false,
                            sasVerificationCode = null,
                            bluetoothInterruptionCount = state.bluetoothInterruptionCount + 1,
                            statusMessage = "Connection to ${peer.deviceName} dropped. Reconnect to the same partner or close session."
                        )
                    } else {
                        state.copy(
                            phase = ConnectionPhase.IDLE,
                            connectedPeer = null,
                            partnerSummary = null,
                            sasVerificationCode = null,
                            localSasConfirmed = false,
                            remoteSasConfirmed = false,
                            statusMessage = "Bluetooth connection closed before authentication."
                        )
                    }
                }
            }
        }
    }

    private fun readBoundedLine(reader: BufferedReader, maxChars: Int): String? {
        val line = StringBuilder(minOf(maxChars, 8_192))
        while (true) {
            val next = reader.read()
            if (next == -1) return if (line.isEmpty()) null else line.toString()
            if (next == '\n'.code) return line.toString().removeSuffix("\r")
            if (line.length >= maxChars) {
                throw IOException("Bluetooth frame exceeds the maximum permitted size.")
            }
            line.append(next.toChar())
        }
    }

    private fun authenticatedSelfieIdentity(): Triple<String?, String?, String?> {
        val summary = _connectionState.value.partnerSummary
        return Triple(
            summary?.installationId?.takeIf { it.isNotBlank() },
            summary?.signingPublicKeyBase64?.takeIf { it.isNotBlank() },
            summary?.signingPublicKeySha256?.takeIf { it.isNotBlank() }
        )
    }

    private fun failSelfieEventBackpressure(sourceSocket: BluetoothSocket) {
        closeActiveSocketOnly(sourceSocket)
        _connectionState.update {
            it.copy(
                phase = ConnectionPhase.DISCONNECTED_RECOVERABLE,
                errorMessage = "Secure selfie event processing fell behind. The Bluetooth session was closed to avoid silently losing a consent event."
            )
        }
    }

    private fun emitSyncEvent(sessionId: String, event: IncomingParameterSyncEvent) {
        _incomingParameterSyncEvents.value = event
        val partner = _connectionState.value.partnerSummary
        _incomingParameterSyncStream.tryEmit(
            IncomingParameterSyncEnvelope(
                event = event,
                sessionId = sessionId,
                authenticatedPartnerInstallationId = partner?.installationId,
                authenticatedPartnerSigningPublicKeyBase64 = partner?.signingPublicKeyBase64,
                authenticatedPartnerSigningKeyFingerprint = partner?.signingPublicKeySha256
            )
        )
    }

    @Synchronized
    private fun handleIncomingJsonLine(
        line: String,
        peer: BluetoothPeer,
        localProfile: ParticipantProfile,
        sourceSocket: BluetoothSocket
    ) {
        if (activeSocket !== sourceSocket) return
        val rawJson = runCatching { JSONObject(line) }.getOrNull() ?: return
        val activeKey = sessionCipherKey
        val json: JSONObject = if (rawJson.optString("enc") == BluetoothSessionCipher.ENVELOPE_FORMAT) {
            if (activeKey == null) return
            val decrypted = BluetoothSessionCipher.decryptFrame(
                envelope = rawJson,
                sessionKey = activeKey,
                lastAcceptedSeq = lastInboundSeq,
                seenMsgIds = seenInboundMsgIds
            ) ?: return
            lastInboundSeq = decrypted.first
            decrypted.second
        } else {
            // Before ECDH completes, HELLO is the only permitted plaintext frame.
            // Afterwards every frame, including close/reject controls, must be AEAD protected.
            if (activeKey != null || rawJson.optString("type") != "HELLO") return
            rawJson
        }
        val incomingType = json.optString("type")
        val phaseAtReceipt = _connectionState.value.phase
        val currentState = _connectionState.value
        val profileExchangeAllowed = incomingType in setOf("PARTICIPANT_PROFILE", "PROFILE_ACK") &&
            currentState.localSasConfirmed && currentState.remoteSasConfirmed &&
            phaseAtReceipt in setOf(ConnectionPhase.AWAITING_SAS_CONFIRMATION, ConnectionPhase.AUTHENTICATED)
        if (activeKey != null &&
            phaseAtReceipt != ConnectionPhase.AUTHENTICATED &&
            incomingType != "SAS_ACK" &&
            !profileExchangeAllowed
        ) {
            // ECDH possession alone is not user authentication. No session data or
            // lifecycle commands are accepted until both users confirm the SAS.
            return
        }
        when (incomingType) {
            "HELLO" -> {
                if (activeKey != null || phaseAtReceipt != ConnectionPhase.HANDSHAKING) return
                if (strictBluetoothPositiveInt(json.opt("protocolVersion")) != HANDSHAKE_PROTOCOL_VERSION) {
                    _connectionState.update {
                        it.copy(
                            phase = ConnectionPhase.ERROR,
                            sessionLockedToTwoParticipants = false,
                            errorMessage = "Partner uses an unsupported Bluetooth security protocol. Update both devices before pairing."
                        )
                    }
                    closeActiveSocketOnly(sourceSocket)
                    return
                }
                val profileFieldsInHello = listOf(
                    "displayName", "age", "gender", "lat", "lng", "adultDeclared",
                    "wallClockMillis", "timezoneId", "elapsedRealtimeMillis"
                )
                if (profileFieldsInHello.any(json::has)) {
                    _connectionState.update {
                        it.copy(
                            phase = ConnectionPhase.ERROR,
                            sessionLockedToTwoParticipants = false,
                            errorMessage = "Partner sent participant profile data before SAS confirmation. Secure pairing was stopped."
                        )
                    }
                    closeActiveSocketOnly(sourceSocket)
                    return
                }
                val peerInstallId = strictBluetoothText(json.opt("installationId")).orEmpty()
                val peerNonce = strictBluetoothText(json.opt("nonce")).orEmpty()
                val peerEcdhPub = strictBluetoothText(json.opt("ecdhPubKeyBase64")).orEmpty()
                val peerSigningPub = strictBluetoothText(json.opt("signingPublicKeyBase64")).orEmpty()
                val peerSigningFingerprint = strictBluetoothText(json.opt("signingPublicKeySha256")).orEmpty()
                val peerHandshakeSignature = strictBluetoothText(json.opt("handshakeSignatureBase64")).orEmpty()
                val computedPeerFingerprint = BluetoothSessionCipher.publicKeySha256(peerSigningPub)
                val peerHandshakePayload = runCatching {
                    BluetoothSessionCipher.handshakeSignaturePayload(
                        HANDSHAKE_PROTOCOL_VERSION,
                        peerInstallId,
                        peerNonce,
                        peerEcdhPub
                    )
                }.getOrNull()
                val peerIdentityAuthenticated =
                    computedPeerFingerprint != null &&
                    computedPeerFingerprint.equals(peerSigningFingerprint, ignoreCase = true) &&
                    peerHandshakePayload != null &&
                    !peerHandshakeSignature.isBlank() &&
                    signingService?.verifyConfirmationSignature(
                        peerHandshakePayload,
                        peerHandshakeSignature,
                        peerSigningPub
                    ) == true
                val localSigningKey = signingService?.inspectDeviceSigningKey()
                if (localSigningKey == null || !localSigningKey.keyGenerated ||
                    !isValidSigningIdentity(peerSigningPub, peerSigningFingerprint) ||
                    !peerIdentityAuthenticated ||
                    localSigningKey.publicKeyBase64.isBlank()
                ) {
                    _connectionState.update {
                        it.copy(
                            phase = ConnectionPhase.ERROR,
                            sessionLockedToTwoParticipants = false,
                            errorMessage = "Partner signing identity is missing or invalid. Secure pairing was stopped."
                        )
                    }
                    closeActiveSocketOnly(sourceSocket)
                    return
                }
                val localPair = ephemeralKeyPair
                if (
                    peerInstallId.isBlank() ||
                    peerInstallId == localProfile.installationId ||
                    !peerNonce.matches(Regex("[0-9a-f]{32}")) ||
                    !isValidBluetoothEcdhPublicKey(peerEcdhPub) ||
                    localPair == null
                ) {
                    _connectionState.update {
                        it.copy(
                            phase = ConnectionPhase.ERROR,
                            sessionLockedToTwoParticipants = false,
                            errorMessage = "Partner handshake is incomplete or invalid. Secure pairing was stopped."
                        )
                    }
                    closeActiveSocketOnly(sourceSocket)
                    return
                }
                val expectedLockedId = lockedPeerInstallationId
                if (expectedLockedId != null && expectedLockedId != peerInstallId) {
                    rejectThirdPartySocket(activeSocket, "Installation ID mismatch for locked 1-to-1 session.")
                    return
                }
                // No participant profile or meeting context is accepted in plaintext HELLO.
                peerSigningPublicKeyBase64 = peerSigningPub
                peerSigningPublicKeySha256 = computedPeerFingerprint
                val localEcdhPub = Base64.encodeToString(localPair.public.encoded, Base64.NO_WRAP)
                sessionCipherKey = BluetoothSessionCipher.deriveSessionAesKey(
                    localPrivateKey = localPair.private,
                    peerPublicKeyBase64 = peerEcdhPub,
                    localEcdhPublicKeyBase64 = localEcdhPub,
                    localInstallId = localProfile.installationId,
                    peerInstallId = peerInstallId,
                    localNonce = localNonce,
                    peerNonce = peerNonce
                )
                if (sessionCipherKey == null) {
                    _connectionState.update {
                        it.copy(
                            phase = ConnectionPhase.ERROR,
                            sessionLockedToTwoParticipants = false,
                            errorMessage = "Secure Bluetooth key agreement failed. Pairing was stopped."
                        )
                    }
                    closeActiveSocketOnly(sourceSocket)
                    return
                }
                val sasCode = computeSasCode(
                    localProfile.installationId,
                    peerInstallId,
                    localNonce,
                    peerNonce,
                    localEcdhPub,
                    peerEcdhPub,
                    localSigningKey.publicKeyBase64,
                    peerSigningPub
                )

                lockedPeerAddress = peer.address
                lockedPeerInstallationId = peerInstallId

                _connectionState.update {
                    it.copy(
                        phase = ConnectionPhase.AWAITING_SAS_CONFIRMATION,
                        partnerSummary = null,
                        sasVerificationCode = sasCode,
                        clockSkewMillis = null,
                        sessionLockedToTwoParticipants = true,
                        statusMessage = "Verify 6-digit code matches partner's phone."
                    )
                }
            }

            "SAS_ACK" -> {
                _connectionState.update { state ->
                    // An acknowledgement is meaningful only for the current derived-key
                    // handshake while the human SAS comparison is pending.
                    if (state.phase != ConnectionPhase.AWAITING_SAS_CONFIRMATION ||
                        sessionCipherKey == null || ephemeralKeyPair == null
                    ) {
                        state
                    } else {
                        val bothConfirmed = state.localSasConfirmed
                        state.copy(
                            remoteSasConfirmed = true,
                            phase = ConnectionPhase.AWAITING_SAS_CONFIRMATION,
                            statusMessage = if (bothConfirmed) {
                                "Both participants confirmed the code. Exchanging encrypted participant profiles..."
                            } else {
                                "Partner confirmed the code. Confirm on this device to complete pairing."
                            }
                        )
                    }
                }
                if (_connectionState.value.localSasConfirmed && _connectionState.value.remoteSasConfirmed) {
                    sendDeferredParticipantProfile()
                }
            }

            "PARTICIPANT_PROFILE" -> {
                val state = _connectionState.value
                if (!state.localSasConfirmed || !state.remoteSasConfirmed ||
                    state.phase != ConnectionPhase.AWAITING_SAS_CONFIRMATION ||
                    state.partnerSummary != null
                ) return
                val declaredAge = json.opt("age") as? Number ?: return
                val ageValue = strictBluetoothPositiveInt(declaredAge) ?: return
                if (ageValue !in 18..130) {
                    _connectionState.update {
                        it.copy(
                            phase = ConnectionPhase.ERROR,
                            sessionLockedToTwoParticipants = false,
                            errorMessage = "Partner does not satisfy the 18+ age requirement. Pairing was stopped."
                        )
                    }
                    closeActiveSocketOnly(sourceSocket)
                    return
                }
                val adultDeclared = json.opt("adultDeclared") as? Boolean ?: return
                if (!adultDeclared) {
                    _connectionState.update {
                        it.copy(
                            phase = ConnectionPhase.ERROR,
                            sessionLockedToTwoParticipants = false,
                            errorMessage = "Partner has not independently confirmed the adult declaration. Pairing was stopped."
                        )
                    }
                    closeActiveSocketOnly(sourceSocket)
                    return
                }
                val latitude = strictBluetoothFiniteDouble(json.opt("lat"), -90.0, 90.0) ?: return
                val longitude = strictBluetoothFiniteDouble(json.opt("lng"), -180.0, 180.0) ?: return
                val partnerClock = strictBluetoothNonNegativeLong(json.opt("wallClockMillis")) ?: return
                val elapsedRealtime = strictBluetoothNonNegativeLong(json.opt("elapsedRealtimeMillis")) ?: return
                val displayName = (json.opt("displayName") as? String)?.takeIf { it.length <= 200 } ?: return
                val genderLabel = (json.opt("gender") as? String)?.takeIf { it.length <= 100 } ?: return
                val timezoneId = (json.opt("timezoneId") as? String)?.takeIf { it.length <= 100 } ?: return
                val installationId = lockedPeerInstallationId ?: return
                val signingPublicKey = peerSigningPublicKeyBase64 ?: return
                val signingFingerprint = peerSigningPublicKeySha256 ?: return
                val summary = PartnerProfileSummary(
                    installationId = installationId,
                    displayName = displayName.ifBlank { peer.deviceName },
                    calculatedAge = ageValue,
                    genderLabel = genderLabel,
                    latitude = latitude,
                    longitude = longitude,
                    adultDeclared = adultDeclared,
                    partnerWallClockMillis = partnerClock,
                    partnerTimezoneId = timezoneId.ifBlank { null },
                    partnerElapsedRealtimeMillis = elapsedRealtime,
                    signingPublicKeyBase64 = signingPublicKey,
                    signingPublicKeySha256 = signingFingerprint
                )
                val skewMillis = partnerClock - System.currentTimeMillis()
                if (!sendJsonFrame(JSONObject().put("type", "PROFILE_ACK"))) {
                    closeActiveSocketOnly(sourceSocket)
                    _connectionState.update {
                        it.copy(
                            phase = ConnectionPhase.ERROR,
                            sessionLockedToTwoParticipants = false,
                            errorMessage = "The encrypted participant-profile acknowledgement could not be sent."
                        )
                    }
                    return
                }
                _connectionState.update {
                    val authenticated = shouldAuthenticateBluetoothSession(
                        partnerProfileReceived = true,
                        localProfileSent = localProfileSentAfterSas,
                        localProfileAcknowledgedByPeer = localProfileAcknowledgedByPeer
                    )
                    it.copy(
                        phase = if (authenticated) ConnectionPhase.AUTHENTICATED else ConnectionPhase.AWAITING_SAS_CONFIRMATION,
                        partnerSummary = summary,
                        clockSkewMillis = skewMillis,
                        statusMessage = if (authenticated) {
                            "1-to-1 partner session authenticated and locked."
                        } else {
                            "Encrypted participant profile received. Waiting for partner acknowledgement..."
                        }
                    )
                }
            }

            "PROFILE_ACK" -> {
                val state = _connectionState.value
                if (!state.localSasConfirmed || !state.remoteSasConfirmed || !localProfileSentAfterSas) return
                localProfileAcknowledgedByPeer = true
                _connectionState.update {
                    val authenticated = shouldAuthenticateBluetoothSession(
                        partnerProfileReceived = it.partnerSummary != null,
                        localProfileSent = localProfileSentAfterSas,
                        localProfileAcknowledgedByPeer = true
                    )
                    it.copy(
                        phase = if (authenticated) ConnectionPhase.AUTHENTICATED else ConnectionPhase.AWAITING_SAS_CONFIRMATION,
                        statusMessage = if (authenticated) {
                            "1-to-1 partner session authenticated and locked."
                        } else {
                            "Partner acknowledged your encrypted profile. Waiting for their profile..."
                        }
                    )
                }
            }

            "SELFIE_IMAGE" -> {
                val sessionId = strictBluetoothSessionId(json.opt("sessionId")) ?: return
                val imageSha256 = strictBluetoothText(json.opt("sha256")) ?: return
                val faceCount = strictBluetoothPositiveInt(json.opt("faceCount")) ?: return
                val encoded = strictBluetoothText(json.opt("jpegBase64")) ?: return
                if (faceCount != 2 || encoded.length > MAX_BLUETOOTH_SELFIE_BASE64_CHARS) return
                val bytes = runCatching { Base64.decode(encoded, Base64.NO_WRAP) }.getOrNull() ?: return
                if (!isValidBluetoothSelfiePayload(bytes, imageSha256, faceCount)) return
                val payload = IncomingSelfiePayload(
                    sessionId = sessionId,
                    jpegBytes = bytes,
                    sha256 = imageSha256.lowercase(),
                    senderFaceCount = faceCount.toInt(),
                    receivedAtMillis = System.currentTimeMillis()
                )
                _incomingSelfieFrame.value = payload
                val identity = authenticatedSelfieIdentity()
                if (_incomingSelfieFrameStream.subscriptionCount.value == 0 || !_incomingSelfieFrameStream.tryEmit(
                    IncomingSelfieFrameEnvelope(payload, identity.first, identity.second, identity.third)
                )) {
                    failSelfieEventBackpressure(sourceSocket)
                    return
                }
            }

            "SELFIE_DECISION" -> {
                val sessionId = strictBluetoothSessionId(json.opt("sessionId")) ?: return
                val imageSha256 = isValidBluetoothSha256(json.opt("imageSha256")) ?: return
                val approved = json.opt("approved") as? Boolean ?: return
                val decision = IncomingSelfieDecision(
                    sessionId = sessionId,
                    imageSha256 = imageSha256.lowercase(),
                    approved = approved,
                    decidedAtMillis = System.currentTimeMillis()
                )
                _incomingSelfieDecision.value = decision
                val identity = authenticatedSelfieIdentity()
                if (_incomingSelfieDecisionStream.subscriptionCount.value == 0 || !_incomingSelfieDecisionStream.tryEmit(
                    IncomingSelfieDecisionEnvelope(decision, identity.first, identity.second, identity.third)
                )) {
                    failSelfieEventBackpressure(sourceSocket)
                    return
                }
            }

            "SELFIE_RESET" -> {
                val sessionId = strictBluetoothSessionId(json.opt("sessionId")) ?: return
                if (sessionId.isBlank()) return
                _incomingSelfieReset.value = sessionId
                val identity = authenticatedSelfieIdentity()
                if (_incomingSelfieResetStream.subscriptionCount.value == 0 || !_incomingSelfieResetStream.tryEmit(
                    IncomingSelfieResetEnvelope(sessionId, identity.first, identity.second, identity.third)
                )) {
                    failSelfieEventBackpressure(sourceSocket)
                    return
                }
            }

            "PARAM_VOTE" -> {
                val sessionId = strictBluetoothSessionId(json.opt("sessionId")) ?: return
                if (sessionId.isBlank()) return
                val parameterId = strictBluetoothBoundedText(json.opt("parameterId"), 128) ?: return
                val voteName = strictBluetoothBoundedText(json.opt("vote"), 64) ?: return
                val vote = ParameterParticipantVote.entries.firstOrNull { it.name == voteName }
                    ?: return
                val note = json.opt("note") as? String ?: return
                if (note.length > 500 || note.any { it.isISOControl() && it != '\n' && it != '\t' }) return
                emitSyncEvent(sessionId,
                    IncomingParameterSyncEvent.PartnerVoteUpdated(
                        parameterId = parameterId,
                        partnerVote = vote,
                        note = note.trim(),
                        receivedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            "PARAM_ADD" -> {
                val sessionId = strictBluetoothSessionId(json.opt("sessionId")) ?: return
                if (sessionId.isBlank()) return
                val parameterId = strictBluetoothBoundedText(json.opt("id"), 128) ?: return
                val categoryName = strictBluetoothBoundedText(json.opt("category"), 64) ?: return
                val category = ConsentParameterCategory.entries.firstOrNull { it.name == categoryName }
                    ?: return
                val voteName = strictBluetoothBoundedText(json.opt("localVote"), 64) ?: return
                val partnerVote = ParameterParticipantVote.entries.firstOrNull { it.name == voteName }
                    ?: return
                val title = strictBluetoothBoundedText(json.opt("title"), 200) ?: return
                val description = strictBluetoothBoundedText(json.opt("description"), 2_000, allowEmpty = true, allowLineBreaks = true) ?: return
                val updatedAt = strictBluetoothNonNegativeLong(json.opt("updatedAtMillis")) ?: return
                val introducedVersion = strictBluetoothPositiveInt(json.opt("versionIntroduced")) ?: return
                val param = ConsentParameter(
                    id = parameterId,
                    category = category,
                    title = title,
                    description = description,
                    localVote = ParameterParticipantVote.NOT_DECIDED,
                    partnerVote = partnerVote,
                    updatedAtMillis = updatedAt.toLong(),
                    versionIntroduced = introducedVersion.toInt(),
                    hasLocalResponded = false,
                    hasPartnerResponded = partnerVote != ParameterParticipantVote.NOT_DECIDED,
                    isStandardCatalogueItem = false
                )
                emitSyncEvent(sessionId,
                    IncomingParameterSyncEvent.CustomParameterAdded(
                        parameter = param,
                        receivedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            "PARAM_COND_ADD" -> {
                val sessionId = strictBluetoothSessionId(json.opt("sessionId")) ?: return
                if (sessionId.isBlank()) return
                val parameterId = strictBluetoothBoundedText(json.opt("parameterId"), 128) ?: return
                val conditionId = strictBluetoothBoundedText(json.opt("conditionId"), 128) ?: return
                val typeName = strictBluetoothBoundedText(json.opt("conditionType"), 64) ?: return
                val conditionType = ConditionType.entries.firstOrNull { it.name == typeName }
                    ?: return
                val description = strictBluetoothBoundedText(json.opt("description"), 1_000, allowEmpty = true, allowLineBreaks = true) ?: return
                val ackName = strictBluetoothBoundedText(json.opt("senderAck"), 64) ?: return
                val partnerAck = ConditionAckStatus.entries.firstOrNull { it.name == ackName }
                    ?: return
                val updatedAt = strictBluetoothNonNegativeLong(json.opt("updatedAtMillis")) ?: return
                val cond = ActivityCondition(
                    id = conditionId,
                    type = conditionType,
                    description = description,
                    proposedByLocal = false,
                    localAck = ConditionAckStatus.PENDING,
                    partnerAck = partnerAck,
                    updatedAtMillis = updatedAt.toLong()
                )
                emitSyncEvent(sessionId,
                    IncomingParameterSyncEvent.PartnerConditionAdded(
                        parameterId = parameterId,
                        condition = cond,
                        receivedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            "PARAM_COND_ACK" -> {
                val sessionId = strictBluetoothSessionId(json.opt("sessionId")) ?: return
                if (sessionId.isBlank()) return
                val parameterId = strictBluetoothBoundedText(json.opt("parameterId"), 128) ?: return
                val conditionId = strictBluetoothBoundedText(json.opt("conditionId"), 128) ?: return
                val ackName = strictBluetoothBoundedText(json.opt("ack"), 64) ?: return
                val ack = ConditionAckStatus.entries.firstOrNull { it.name == ackName }
                    ?: return
                emitSyncEvent(sessionId,
                    IncomingParameterSyncEvent.PartnerConditionAckUpdated(
                        parameterId = parameterId,
                        conditionId = conditionId,
                        partnerAck = ack,
                        receivedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            "PARAM_FINAL_CONFIRM" -> {
                val sessionId = strictBluetoothSessionId(json.opt("sessionId")) ?: return
                if (sessionId.isBlank()) return
                val confirmed = json.opt("confirmed") as? Boolean ?: return
                val versionNumber = strictBluetoothPositiveInt(json.opt("versionNumber")) ?: return
                val canonicalDigest = isValidBluetoothSha256(json.opt("canonicalDigest")) ?: return
                val signature = json.optString("signatureBase64", "").ifBlank { null }
                val signerKey = json.optString("signerPublicKeyBase64", "").ifBlank { null }
                val signerFingerprint = json.optString("signerKeySha256", "").ifBlank { null }
                if (confirmed && (signature == null || signerKey == null || signerFingerprint == null)) return
                emitSyncEvent(sessionId,
                    IncomingParameterSyncEvent.PartnerFinalConfirmationChanged(
                        confirmed = confirmed,
                        versionNumber = versionNumber,
                        canonicalDigest = canonicalDigest,
                        signatureBase64 = signature,
                        signerPublicKeyBase64 = signerKey,
                        signerKeySha256 = signerFingerprint,
                        receivedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            "CONSENT_WITHDRAW" -> {
                val sessionId = strictBluetoothSessionId(json.opt("sessionId")) ?: return
                if (sessionId.isBlank()) return
                if (!json.has("reason") || json.opt("reason") !is String) return
                val reason = json.optString("reason").trim().take(500)
                emitSyncEvent(sessionId,
                    IncomingParameterSyncEvent.PartnerWithdrewConsent(
                        reason = reason.ifBlank { "Consent withdrawn by partner" },
                        receivedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            "VERSION_SYNC" -> {
                // Reconciliation snapshots are security-sensitive state transitions.
                // Reject incomplete headers instead of silently coercing malformed values
                // into an ACTIVE session or an empty parameter set.
                val sessionId = strictBluetoothSessionId(json.opt("sessionId")) ?: return
                val versionNumber = strictBluetoothPositiveInt(json.opt("versionNumber")) ?: return
                val statusName = json.opt("status") as? String ?: return
                val status = SessionLifecycleStatus.entries.firstOrNull { it.name == statusName }
                    ?: return
                val paramsArray = json.optJSONArray("parameters") ?: return
                val canonicalDigest = json.opt("canonicalDigest") as? String ?: return
                if (sessionId.isBlank() || versionNumber <= 0 || paramsArray.length() == 0 ||
                    !canonicalDigest.matches(Regex("(?i)^[a-f0-9]{64}$"))
                ) return

                // Validate the complete snapshot before constructing any domain objects.
                // A malformed child must reject the entire snapshot, not silently disappear
                // or be coerced into a default vote/category/condition.
                val parameterIds = mutableSetOf<String>()
                for (i in 0 until paramsArray.length()) {
                    val obj = paramsArray.optJSONObject(i) ?: return
                    val parameterId = strictBluetoothBoundedText(obj.opt("id"), 128) ?: return
                    if (parameterId.length > 128 ||
                        !parameterIds.add(parameterId) ||
                        strictBluetoothBoundedText(obj.opt("category"), 64) == null ||
                        ConsentParameterCategory.entries.none { it.name == obj.optString("category") } ||
                        strictBluetoothBoundedText(obj.opt("senderVote"), 64) == null ||
                        ParameterParticipantVote.entries.none { it.name == obj.optString("senderVote") } ||
                        strictBluetoothBoundedText(obj.opt("receiverVote"), 64) == null ||
                        ParameterParticipantVote.entries.none { it.name == obj.optString("receiverVote") } ||
                        strictBluetoothBoundedText(obj.opt("title"), 200) == null ||
                        strictBluetoothBoundedText(obj.opt("description"), 2_000, allowEmpty = true, allowLineBreaks = true) == null ||
                        strictBluetoothNonNegativeLong(obj.opt("updatedAtMillis")) == null ||
                        strictBluetoothPositiveInt(obj.opt("versionIntroduced")) == null ||
                        (obj.has("note") && strictBluetoothBoundedText(obj.opt("note"), 500, allowEmpty = true, allowLineBreaks = true) == null) ||
                        obj.opt("senderResponded") !is Boolean ||
                        obj.opt("receiverResponded") !is Boolean ||
                        obj.opt("isStandard") !is Boolean
                    ) return
                    val condArr = obj.optJSONArray("conditions") ?: return
                    val conditionIds = mutableSetOf<String>()
                    for (j in 0 until condArr.length()) {
                        val condition = condArr.optJSONObject(j) ?: return
                        val conditionId = strictBluetoothText(condition.opt("id")) ?: return
                        if (conditionId.length > 128 ||
                            !conditionIds.add(conditionId) ||
                            strictBluetoothBoundedText(condition.opt("type"), 64) == null ||
                            ConditionType.entries.none { it.name == condition.optString("type") } ||
                            strictBluetoothBoundedText(condition.opt("senderAck"), 64) == null ||
                            ConditionAckStatus.entries.none { it.name == condition.optString("senderAck") } ||
                            strictBluetoothBoundedText(condition.opt("receiverAck"), 64) == null ||
                            ConditionAckStatus.entries.none { it.name == condition.optString("receiverAck") } ||
                            strictBluetoothBoundedText(condition.opt("description"), 1_000, allowEmpty = true, allowLineBreaks = true) == null ||
                            condition.opt("proposedByLocal") !is Boolean ||
                            strictBluetoothNonNegativeLong(condition.opt("updatedAtMillis")) == null
                        ) return
                    }
                }

                val parsedParams = buildList {
                    if (paramsArray != null) {
                        for (i in 0 until paramsArray.length()) {
                            val obj = paramsArray.optJSONObject(i) ?: continue
                            val cat = ConsentParameterCategory.fromSerializedName(obj.optString("category"))
                            val partnerSenderVote = ParameterParticipantVote.entries.firstOrNull {
                                it.name == obj.optString("senderVote")
                            } ?: ParameterParticipantVote.NOT_DECIDED
                            val partnerReceiverVote = ParameterParticipantVote.entries.firstOrNull {
                                it.name == obj.optString("receiverVote")
                            } ?: ParameterParticipantVote.NOT_DECIDED
                            val condArr = obj.optJSONArray("conditions")
                            val parsedConds = buildList {
                                if (condArr != null) {
                                    for (j in 0 until condArr.length()) {
                                        val cObj = condArr.optJSONObject(j) ?: continue
                                        add(
                                            ActivityCondition(
                                                id = cObj.optString("id"),
                                                type = ConditionType.fromName(cObj.optString("type")),
                                                description = cObj.optString("description", ""),
                                                proposedByLocal = !cObj.optBoolean("proposedByLocal", true),
                                                localAck = ConditionAckStatus.fromName(cObj.optString("receiverAck")),
                                                partnerAck = ConditionAckStatus.fromName(cObj.optString("senderAck")),
                                                updatedAtMillis = cObj.optLong("updatedAtMillis", System.currentTimeMillis())
                                            )
                                        )
                                    }
                                }
                            }
                            add(
                                ConsentParameter(
                                    id = obj.optString("id"),
                                    category = cat,
                                    title = obj.optString("title"),
                                    description = obj.optString("description"),
                                    localVote = partnerReceiverVote,
                                    partnerVote = partnerSenderVote,
                                    note = obj.optString("note", ""),
                                    updatedAtMillis = obj.optLong("updatedAtMillis", System.currentTimeMillis()),
                                    versionIntroduced = obj.optInt("versionIntroduced", 1),
                                    hasLocalResponded = obj.optBoolean("receiverResponded", partnerReceiverVote != ParameterParticipantVote.NOT_DECIDED),
                                    hasPartnerResponded = obj.optBoolean("senderResponded", partnerSenderVote != ParameterParticipantVote.NOT_DECIDED),
                                    isStandardCatalogueItem = obj.optBoolean("isStandard", true),
                                    conditions = parsedConds
                                )
                            )
                        }
                    }
                }
                emitSyncEvent(sessionId,
                    IncomingParameterSyncEvent.VersionReconciliationReceived(
                        sessionId = sessionId,
                        partnerVersionNumber = versionNumber,
                        partnerStatus = status,
                        partnerWithdrawalReason = json.optString("withdrawalReason", "").ifBlank { null },
                        partnerCanonicalDigest = canonicalDigest,
                        partnerParameters = parsedParams,
                        receivedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            "SESSION_LOCKED" -> {
                _connectionState.update {
                    it.copy(
                        phase = ConnectionPhase.ERROR,
                        errorMessage = "Partner's phone is already in a locked 1-to-1 session."
                    )
                }
                closeActiveSocketOnly(sourceSocket)
            }

            "SESSION_CLOSED" -> {
                // The peer already closed its side; do not echo another close frame.
                closePartnerSession(notifyPeer = false)
            }
        }
    }

    private fun rejectThirdPartySocket(socket: BluetoothSocket?, reason: String) {
        runCatching {
            if (socket != null) {
                val writer = BufferedWriter(OutputStreamWriter(socket.outputStream, Charsets.UTF_8))
                writer.write(JSONObject().apply {
                    put("type", "SESSION_LOCKED")
                    put("reason", reason)
                }.toString())
                writer.newLine()
                writer.flush()
                socket.close()
            }
        }
        _connectionState.update {
            it.copy(rejectedThirdPartyAttempts = it.rejectedThirdPartyAttempts + 1)
        }
        _thirdPartyRejectionEvents.value = "Blocked extra participant connection attempt ($reason)."
    }

    @Synchronized
    private fun sendDeferredParticipantProfile(): Boolean {
        if (localProfileSentAfterSas) return true
        val state = _connectionState.value
        if (!shouldSendBluetoothParticipantProfile(
                localSasConfirmed = state.localSasConfirmed,
                remoteSasConfirmed = state.remoteSasConfirmed,
                sessionCipherAvailable = sessionCipherKey != null,
                alreadySent = localProfileSentAfterSas
            )
        ) return false
        val profile = localProfileSnapshot ?: return false
        val payload = BluetoothSessionCipher.participantProfilePayload(
            profile = profile,
            wallClockMillis = System.currentTimeMillis(),
            timezoneId = java.util.TimeZone.getDefault().id,
            elapsedRealtimeMillis = SystemClock.elapsedRealtime()
        )
        // Set before writing so a fast peer ACK cannot race this state update.
        localProfileSentAfterSas = true
        val sent = sendJsonFrame(payload)
        if (!sent) {
            closeActiveSocketOnly()
            _connectionState.update {
                it.copy(
                    phase = ConnectionPhase.ERROR,
                    sessionLockedToTwoParticipants = false,
                    errorMessage = "The encrypted participant profile could not be sent. Pairing was stopped."
                )
            }
        }
        return sent
    }

    @Synchronized
    private fun sendJsonFrame(json: JSONObject): Boolean {
        val writer = socketWriter ?: return false
        val frameType = json.optString("type")
        val cipherKey = sessionCipherKey
        val wireJson = if (cipherKey != null && frameType != "HELLO") {
            val seq = outboundSeq.incrementAndGet()
            val msgId = UUID.randomUUID().toString()
            BluetoothSessionCipher.encryptFrame(json, cipherKey, seq, msgId)
        } else {
            json
        }
        return runCatching {
            writer.write(wireJson.toString())
            writer.newLine()
            writer.flush()
            true
        }.getOrDefault(false)
    }

    @Synchronized
    private fun closeActiveSocketOnly(expectedSocket: BluetoothSocket? = null) {
        val currentSocket = activeSocket ?: return
        if (expectedSocket != null && currentSocket !== expectedSocket) return
        val currentWriter = socketWriter
        runCatching { currentWriter?.close() }
        runCatching { currentSocket.close() }
        socketWriter = null
        activeSocket = null
        // Ephemeral transport secrets and replay state are scoped to one RFCOMM socket.
        localNonce = ""
        ephemeralKeyPair = null
        sessionCipherKey = null
        peerSigningPublicKeyBase64 = null
        peerSigningPublicKeySha256 = null
        localProfileSentAfterSas = false
        localProfileAcknowledgedByPeer = false
        outboundSeq.set(0L)
        lastInboundSeq = 0L
        seenInboundMsgIds.clear()
    }

    private fun stopServerSocketOnly() {
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    private fun computeSasCode(
        idA: String,
        idB: String,
        nonceA: String,
        nonceB: String,
        ecdhPublicKeyA: String,
        ecdhPublicKeyB: String,
        signingPublicKeyA: String,
        signingPublicKeyB: String
    ): String {
        require(idA.isNotBlank() && idB.isNotBlank() && idA != idB)
        require(nonceA.isNotBlank() && nonceB.isNotBlank())
        require(ecdhPublicKeyA.isNotBlank() && ecdhPublicKeyB.isNotBlank())
        require(signingPublicKeyA.isNotBlank() && signingPublicKeyB.isNotBlank())
        val transcript = listOf(
            listOf(idA, nonceA, ecdhPublicKeyA, signingPublicKeyA),
            listOf(idB, nonceB, ecdhPublicKeyB, signingPublicKeyB)
        ).sortedBy { it.first() }
        val canonicalTranscript = transcript.joinToString("|") { fields ->
            fields.joinToString(":")
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("ConsentMate-BT-SAS-v4|$canonicalTranscript".toByteArray(Charsets.UTF_8))
        val value = ((digest[0].toInt() and 0x7F) shl 24) or
            ((digest[1].toInt() and 0xFF) shl 16) or
            ((digest[2].toInt() and 0xFF) shl 8) or
            (digest[3].toInt() and 0xFF)
        return (value % 1_000_000).toString().padStart(6, '0')
    }

    private fun isValidSigningIdentity(publicKeyBase64: String, fingerprint: String): Boolean =
        runCatching {
            require(publicKeyBase64.isNotBlank() && fingerprint.matches(Regex("[A-Fa-f0-9]{64}")))
            val encoded = Base64.decode(publicKeyBase64, Base64.NO_WRAP)
            val publicKey = KeyFactory.getInstance("EC")
                .generatePublic(X509EncodedKeySpec(encoded))
            require(publicKey.algorithm.equals("EC", ignoreCase = true))
            val expectedFingerprint = MessageDigest.getInstance("SHA-256")
                .digest(encoded)
                .joinToString("") { "%02X".format(it) }
            expectedFingerprint.equals(fingerprint, ignoreCase = true)
        }.getOrDefault(false)

    private fun generateNonceHex(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hasScanPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH) ==
                PackageManager.PERMISSION_GRANTED
        }

    private fun hasConnectPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH) ==
                PackageManager.PERMISSION_GRANTED
        }

    private fun registerReceiversIfNeeded() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            bluetoothReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
        receiverRegistered = true
    }

    override fun simulateDeveloperAuthenticatedSession() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        val dummyPeer = BluetoothPeer("AA:BB:CC:DD:EE:FF", "Alex Taylor (Test Phone)", isBonded = true, rssi = -45)
        val dummySummary = PartnerProfileSummary(
            installationId = "dev_partner_inst_999",
            displayName = "Alex Taylor",
            calculatedAge = 27,
            genderLabel = "Male",
            latitude = 12.9718,
            longitude = 77.5948,
            adultDeclared = true,
            partnerWallClockMillis = System.currentTimeMillis(),
            partnerTimezoneId = "Asia/Kolkata",
            partnerElapsedRealtimeMillis = SystemClock.elapsedRealtime(),
            signingPublicKeyBase64 = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA0...",
            signingPublicKeySha256 = "dev_partner_sha256_preview"
        )
        _connectionState.value = PartnerConnectionState(
            adapterStatus = BluetoothAdapterStatus.AVAILABLE_ENABLED,
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = dummyPeer,
            partnerSummary = dummySummary,
            sasVerificationCode = "482910",
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true,
            statusMessage = "Developer Mode: Authenticated 1-to-1 Bluetooth link with Alex Taylor."
        )
    }

    override fun simulateDeveloperBluetoothDrop() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        _connectionState.update {
            it.copy(
                phase = ConnectionPhase.DISCONNECTED_RECOVERABLE,
                statusMessage = "Developer Mode: Bluetooth connection dropped. Shared edits paused."
            )
        }
    }
}
