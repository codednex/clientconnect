package com.clientconnect.mod

import com.clientconnect.mod.anticheat.AntiCheatSystem
import com.clientconnect.mod.commands.ClientCommandHandler
import com.clientconnect.mod.connection.ClientConnectionManager

object ClientConnectMod {
    private val commandHandler = ClientCommandHandler()
    
    fun initialize() {
        println("╔═════════════════════════════════════════╗")
        println("║     CLIENT CONNECT MOD - INITIALIZING    ║")
        println("╚═════════════════════════════════════════╝")
        
        // Initialize anticheat system
        AntiCheatSystem.initialize()
        println("✓ Anticheat system initialized")
        
        // Check for banned mods
        val bannedModsFound = AntiCheatSystem.scanForBannedMods()
        if (bannedModsFound.isNotEmpty()) {
            println("⚠ Banned mods detected: $bannedModsFound")
            AntiCheatSystem.crashGame("Banned mod detected: ${bannedModsFound.first()}")
        }
        
        // Check for process injection
        if (AntiCheatSystem.checkForProcessInjection()) {
            AntiCheatSystem.crashGame("Unauthorized process injection detected!")
        }
        
        println("✓ Client Connect Mod loaded successfully")
        println("Use /client help for commands")
    }
    
    fun handleClientCommand(args: Array<String>): String {
        return commandHandler.handleCommand(args.toList())
    }
    
    fun shutdown() {
        println("Shutting down Client Connect Mod...")
        ClientConnectionManager.getInstance().disconnect()
        println("Goodbye!")
    }
}

// Fabric mod entry point
fun main() {
    ClientConnectMod.initialize()
}
