package com.clientconnect.plugin

import com.clientconnect.plugin.commands.ServerCommandHandler
import com.clientconnect.plugin.connection.ServerConnectionManager
import com.clientconnect.plugin.anticheat.ModExceptionManager
import com.clientconnect.plugin.music.ServerMusicManager
import io.papermc.paper.event.player.AsyncChatEvent
import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.java.JavaPlugin

class ClientConnectPlugin : JavaPlugin(), CommandExecutor, Listener {
    
    private lateinit var commandHandler: ServerCommandHandler
    private lateinit var connectionManager: ServerConnectionManager
    private lateinit var exceptionManager: ModExceptionManager
    private lateinit var musicManager: ServerMusicManager
    
    override fun onLoad() {
        println("╔═════════════════════════════════════════╗")
        println("║   CLIENT CONNECT PLUGIN - LOADING        ║")
        println("╚═════════════════════════════════════════╝")
    }
    
    override fun onEnable() {
        println("╔═════════════════════════════════════════╗")
        println("║   CLIENT CONNECT PLUGIN - ENABLING       ║")
        println("╚═════════════════════════════════════════╝")
        
        // Create config directory
        if (!dataFolder.exists()) {
            dataFolder.mkdirs()
        }
        
        // Initialize managers
        commandHandler = ServerCommandHandler()
        connectionManager = ServerConnectionManager.getInstance()
        exceptionManager = ModExceptionManager.getInstance()
        musicManager = ServerMusicManager.getInstance()
        
        // Register commands
        getCommand("server")?.setExecutor(this)
        
        // Register events
        server.pluginManager.registerEvents(this, this)
        
        println("✓ Connection Manager: READY")
        println("✓ Anticheat System: READY")
        println("✓ Music Manager: READY")
        println("✓ Commands registered: /server")
        println("Use /server help for command information")
        println("")
    }
    
    override fun onDisable() {
        println("═════════════════════════════════════════")
        println("   CLIENT CONNECT PLUGIN - DISABLING")
        println("═════════════════════════════════════════")
        println("Saving data...")
        println("Goodbye!")
    }
    
    override fun onCommand(
        sender: CommandSender,
        cmd: Command,
        label: String,
        args: Array<String>
    ): Boolean {
        if (cmd.name.equals("server", ignoreCase = true)) {
            val message = commandHandler.handleCommand(args.toList(), sender)
            sender.sendMessage(message)
            return true
        }
        return false
    }
    
    @EventHandler
    fun onPlayerJoin(event: PlayerJoinEvent) {
        val player = event.player
        println("${player.name} joined the server")
    }
    
    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {
        val player = event.player
        connectionManager.disconnectPlayer(player.uniqueId.toString())
        println("${player.name} left the server")
    }
}
