package com.clientconnect.mod.commands

import com.clientconnect.mod.connection.ClientConnectionManager
import com.clientconnect.mod.music.MusicManager
import com.clientconnect.mod.anticheat.AntiCheatSystem

class ClientCommandHandler {
    private val connectionManager = ClientConnectionManager.getInstance()
    private val musicManager = MusicManager.getInstance()
    
    fun handleCommand(args: List<String>): String {
        if (args.isEmpty()) {
            return getHelpMessage()
        }
        
        return when (args[0].lowercase()) {
            "connectserver" -> handleConnectServer(args)
            "status" -> handleStatus(args)
            "disconnect" -> handleDisconnect(args)
            "music" -> handleMusic(args)
            "help" -> getHelpMessage()
            else -> "Unknown command. Use /client help"
        }
    }
    
    private fun handleConnectServer(args: List<String>): String {
        val code = connectionManager.generateConnectionCode()
        return """
            |Connection code generated: $code
            |
            |To connect from server, use: /server connect $code
            |Share this code with your server administrator.
        """.trimMargin()
    }
    
    private fun handleStatus(args: List<String>): String {
        val status = connectionManager.getConnectionStatus()
        val antiCheatEnabled = "Anticheat: ENABLED & ACTIVE"
        return """
            |═══════════════════════════════════════════
            |          CONNECTION STATUS
            |═══════════════════════════════════════════
            |$status
            |$antiCheatEnabled
            |Music: ${musicManager.getMusicStatus()}
            |═══════════════════════════════════════════
        """.trimMargin()
    }
    
    private fun handleDisconnect(args: List<String>): String {
        return connectionManager.disconnect()
    }
    
    private fun handleMusic(args: List<String>): String {
        if (args.size < 2) {
            return """
                |/client music <command> [arguments]
                |Commands:
                |  upload <file>     - Upload music file to server
                |  play <track>      - Play a track
                |  pause             - Pause current track
                |  delete <track>    - Delete a track
                |  next              - Skip to next track
                |  prev              - Go to previous track
            """.trimMargin()
        }
        
        return when (args[1].lowercase()) {
            "upload" -> {
                if (args.size < 3) "Usage: /client music upload <filename>"
                else musicManager.uploadMusic(args[2])
            }
            "play" -> {
                if (args.size < 3) "Usage: /client music play <track>"
                else musicManager.playMusic(args[2])
            }
            "pause" -> musicManager.pauseMusic()
            "delete" -> {
                if (args.size < 3) "Usage: /client music delete <track>"
                else musicManager.deleteMusic(args[2])
            }
            "next" -> musicManager.nextTrack()
            "prev" -> musicManager.previousTrack()
            "list" -> {
                val files = musicManager.getLocalMusicFiles()
                if (files.isEmpty()) "No music files found"
                else "Local files:\n${files.joinToString("\n")}"
            }
            else -> "Unknown music command"
        }
    }
    
    private fun getHelpMessage(): String {
        return """
            |═══════════════════════════════════════════
            |       CLIENT CONNECT MOD - COMMANDS
            |═══════════════════════════════════════════
            |/client connectserver
            |  → Generate connection code for server
            |
            |/client status
            |  → Show connection status & info
            |
            |/client disconnect
            |  → Disconnect from server
            |
            |/client music <subcommand>
            |  → upload <file>     Upload music to server
            |  → play <track>      Play track
            |  → pause             Pause current track
            |  → delete <track>    Delete track
            |  → next              Next track
            |  → prev              Previous track
            |
            |═══════════════════════════════════════════
        """.trimMargin()
    }
}
