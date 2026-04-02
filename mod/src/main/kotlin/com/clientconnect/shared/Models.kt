package com.clientconnect.shared

data class ConnectionPacket(
    val type: String,
    val code: String? = null,
    val playerId: String? = null,
    val data: Map<String, Any?>? = null
)

data class ConnectionConfig(
    val serverId: String = "unknown",
    val port: Int = 25565,
    val host: String = "localhost"
)

enum class PacketType {
    CONNECT_REQUEST,
    CONNECT_ACCEPT,
    CONNECT_REJECT,
    DISCONNECT,
    STATUS_CHECK,
    ANTICHEAT_SCAN,
    ANTICHEAT_RESULT,
    MUSIC_UPLOAD,
    MUSIC_PLAY,
    MUSIC_PAUSE,
    MUSIC_DELETE,
    MUSIC_NEXT,
    MUSIC_PREV,
    PLAYER_BANNED,
    EXCEPTION_UPDATE
}

data class ModDetectionResult(
    val modId: String,
    val isBanned: Boolean,
    val severity: String = "HIGH"
)
