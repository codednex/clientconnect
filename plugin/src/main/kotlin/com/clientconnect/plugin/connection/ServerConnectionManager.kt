package com.clientconnect.plugin.connection

import com.google.gson.Gson
import java.util.*

data class ConnectedPlayer(
    val playerId: String,
    val connectionCode: String,
    val connectedAt: Long = System.currentTimeMillis(),
    var isLocked: Boolean = false,
    var musicEnabled: Boolean = true
)

class ServerConnectionManager {
    private val connections = mutableMapOf<String, ConnectedPlayer>()
    private val codeToPlayer = mutableMapOf<String, String>()
    private val gson = Gson()
    
    companion object {
        private val instance = ServerConnectionManager()
        fun getInstance() = instance
    }
    
    fun createConnection(playerId: String): String {
        val code = UUID.randomUUID().toString().take(8).uppercase()
        val player = ConnectedPlayer(playerId, code)
        connections[playerId] = player
        codeToPlayer[code] = playerId
        
        println("✓ Connection created for $playerId with code $code")
        return code
    }
    
    fun acceptConnection(code: String, playerName: String): String {
        return if (codeToPlayer.containsKey(code)) {
            val playerId = codeToPlayer[code] ?: return "Invalid code"
            val player = connections[playerId] ?: return "Player not found"
            
            println("✓ Connection accepted for $playerName with code $code")
            "Connection accepted! Welcome $playerName"
        } else {
            "Invalid or expired connection code"
        }
    }
    
    fun disconnectPlayer(playerId: String): String {
        val player = connections.remove(playerId)
        if (player != null) {
            codeToPlayer.remove(player.connectionCode)
            println("✓ Player $playerId disconnected")
            return "Player disconnected"
        }
        return "Player not found"
    }
    
    fun getConnectionStatus(playerId: String): String {
        val player = connections[playerId]
        return if (player != null) {
            val uptime = (System.currentTimeMillis() - player.connectedAt) / 1000
            """
                Player: $playerId
                Status: Connected
                Uptime: ${uptime}s
                Locked: ${if (player.isLocked) "YES" else "NO"}
                Music: ${if (player.musicEnabled) "ENABLED" else "DISABLED"}
            """.trimIndent()
        } else {
            "Player not connected"
        }
    }
    
    fun lockPlayerService(playerId: String): String {
        val player = connections[playerId]
        return if (player != null) {
            player.isLocked = true
            "Player $playerId service locked"
        } else {
            "Player not found"
        }
    }
    
    fun unlockPlayerService(playerId: String): String {
        val player = connections[playerId]
        return if (player != null) {
            player.isLocked = false
            "Player $playerId service unlocked"
        } else {
            "Player not found"
        }
    }
    
    fun isPlayerConnected(playerId: String): Boolean {
        return connections.containsKey(playerId)
    }
    
    fun getConnectedPlayerCount(): Int {
        return connections.size
    }
    
    fun getAllConnectedPlayers(): List<String> {
        return connections.keys.toList()
    }
    
    fun isPlayerLocked(playerId: String): Boolean {
        return connections[playerId]?.isLocked ?: false
    }
}
