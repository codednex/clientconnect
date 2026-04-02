package com.clientconnect.plugin.commands

import com.clientconnect.plugin.connection.ServerConnectionManager
import com.clientconnect.plugin.anticheat.ModExceptionManager

class ServerCommandHandler {
    private val connectionManager = ServerConnectionManager.getInstance()
    private val exceptionManager = ModExceptionManager.getInstance()
    
    fun handleCommand(args: List<String>, commandSender: Any): String {
        if (args.isEmpty()) {
            return getHelpMessage()
        }
        
        return when (args[0].lowercase()) {
            "connectserver" -> handleConnectServer(args)
            "status" -> handleStatus(args)
            "disconnect" -> handleDisconnect(args)
            "connect" -> handleConnect(args)
            "exception" -> handleException(args)
            "lockservice" -> handleLockService(args)
            "unlockservice" -> handleUnlockService(args)
            "list" -> handleList(args)
            "help" -> getHelpMessage()
            else -> "Unknown command. Use /server help"
        }
    }
    
    private fun handleConnectServer(args: List<String>): String {
        if (args.size < 2) {
            return "Usage: /server connect <code>"
        }
        val code = args[1]
        return connectionManager.acceptConnection(code, "Player")
    }
    
    private fun handleConnect(args: List<String>): String {
        if (args.size < 2) {
            return "Usage: /server connect <code>"
        }
        val code = args[1]
        return connectionManager.acceptConnection(code, "Player")
    }
    
    private fun handleStatus(args: List<String>): String {
        if (args.size < 2) {
            return """
                |Connected Players: ${connectionManager.getConnectedPlayerCount()}
                |
                |Use: /server status <player> for detailed status
            """.trimMargin()
        }
        val playerId = args[1]
        return connectionManager.getConnectionStatus(playerId)
    }
    
    private fun handleDisconnect(args: List<String>): String {
        if (args.size < 2) {
            return "Usage: /server disconnect <player>"
        }
        val playerId = args[1]
        return connectionManager.disconnectPlayer(playerId)
    }
    
    private fun handleException(args: List<String>): String {
        if (args.size < 2) {
            return """
                |/server exception <add|remove|list> [mod-id]
                |
                |${exceptionManager.listExceptions()}
            """.trimMargin()
        }
        
        return when (args[1].lowercase()) {
            "add" -> {
                if (args.size < 3) {
                    "Usage: /server exception add <mod-id>"
                } else {
                    exceptionManager.addException(args[2])
                }
            }
            "remove" -> {
                if (args.size < 3) {
                    "Usage: /server exception remove <mod-id>"
                } else {
                    exceptionManager.removeException(args[2])
                }
            }
            "list" -> exceptionManager.listExceptions()
            else -> "Unknown exception command"
        }
    }
    
    private fun handleLockService(args: List<String>): String {
        if (args.size < 2) {
            return "Usage: /server lockservice <player>"
        }
        val playerId = args[1]
        return connectionManager.lockPlayerService(playerId)
    }
    
    private fun handleUnlockService(args: List<String>): String {
        if (args.size < 2) {
            return "Usage: /server unlockservice <player>"
        }
        val playerId = args[1]
        return connectionManager.unlockPlayerService(playerId)
    }
    
    private fun handleList(args: List<String>): String {
        val players = connectionManager.getAllConnectedPlayers()
        return if (players.isEmpty()) {
            "No players connected"
        } else {
            "Connected players (${players.size}):\n" + 
            players.joinToString("\n") { "  • $it" }
        }
    }
    
    private fun getHelpMessage(): String {
        return """
            |═══════════════════════════════════════════
            |       SERVER CONNECT PLUGIN - COMMANDS
            |═══════════════════════════════════════════
            |/server connect <code>
            |  → Accept connection from client
            |
            |/server status [player]
            |  → Show server or player status
            |
            |/server disconnect <player>
            |  → Disconnect a player
            |
            |/server exception <add|remove|list> [mod-id]
            |  → Manage mod exceptions
            |
            |/server lockservice <player>
            |  → Lock player's music service
            |
            |/server unlockservice <player>
            |  → Unlock player's music service
            |
            |/server list
            |  → List all connected players
            |
            |═══════════════════════════════════════════
        """.trimMargin()
    }
}
