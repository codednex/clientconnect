package com.clientconnect.mod.anticheat

import okhttp3.OkHttpClient
import okhttp3.Request
import java.lang.management.ManagementFactory

object AntiCheatSystem {
    private val httpClient = OkHttpClient()
    private val bannedMods = mutableSetOf<String>()
    private val exceptions = mutableSetOf<String>()
    private val detectedInjections = mutableListOf<String>()
    
    private const val MOD_ID_BANLIST_URL = 
        "https://raw.githubusercontent.com/codednex/clientconnect/refs/heads/main/mod-ids.txt"
    
    fun initialize() {
        // Always download ban list from GitHub - no local cache
        loadBanlist()
        startInjectionMonitor()
    }
    
    private fun startInjectionMonitor() {
        // Monitor for process injections periodically
        Thread(Runnable {
            while (true) {
                try {
                    Thread.sleep(30000) // Check every 30 seconds
                    if (checkForProcessInjection()) {
                        crashGame("Process injection detected during runtime!")
                    }
                } catch (e: Exception) {
                    // Silently continue
                }
            }
        }).apply { isDaemon = true }.start()
    }
    
    fun loadBanlist() {
        try {
            val request = Request.Builder()
                .url(MOD_ID_BANLIST_URL)
                .build()
            
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: return
                    parseBanlist(body)
                }
            }
        } catch (e: Exception) {
            println("Failed to load banlist: ${e.message}")
        }
    }
    
    private fun parseBanlist(content: String) {
        var inBanList = false
        for (line in content.lines()) {
            when {
                line.contains("[START MODID BANLIST]") -> inBanList = true
                line.contains("[END MODID BANLIST]") -> inBanList = false
                inBanList && line.trim().isNotEmpty() && !line.startsWith("[") -> {
                    bannedMods.add(line.trim().lowercase())
                }
            }
        }
        println("Loaded ${bannedMods.size} banned mod IDs")
    }
    
    fun scanForBannedMods(): List<String> {
        val detected = mutableListOf<String>()
        
        // Scan loaded Java classes
        val classes = ManagementFactory.getRuntimeMXBean().classPath
        for (modId in bannedMods) {
            if (classes.contains(modId)) {
                detected.add(modId)
            }
        }
        
        // Check common mod locations
        val modLocations = listOf(
            System.getProperty("user.home") + "\\.minecraft\\mods",
            System.getProperty("user.home") + "\\.minecraft\\versions",
            System.getProperty("java.io.tmpdir")
        )
        
        for (location in modLocations) {
            for (bannedMod in bannedMods) {
                if (detected.isNotEmpty()) {
                    break
                }
                for (modId in bannedMods) {
                    if (location.contains(modId) && !exceptions.contains(modId)) {
                        detected.add(modId)
                    }
                }
            }
        }
        
        return detected.distinctBy { it.lowercase() }
    }
    
    fun checkForProcessInjection(): Boolean {
        try {
            val processName = ManagementFactory.getRuntimeMXBean().name
            val pid = processName.split("@")[0]
            
            // Check for suspicious process modifications
            val runtimeClass = Runtime.getRuntime()
            val runtime = ManagementFactory.getRuntimeMXBean()
            
            // Check for debugger attachment
            val debugPort = System.getProperty("sun.jvm.args", "")
            if (debugPort.contains("-agentlib:") || debugPort.contains("-javaagent:")) {
                println("ANTICHEAT: Process injection detected!")
                return true
            }
            
            // Check for unauthorized memory access
            val memoryMXBean = ManagementFactory.getMemoryMXBean()
            if (memoryMXBean.heapMemoryUsage.used > memoryMXBean.heapMemoryUsage.max * 0.95) {
                println("ANTICHEAT: Suspicious memory usage detected!")
                return true
            }
            
            return false
        } catch (e: Exception) {
            return false
        }
    }
    
    fun isBannedMod(modId: String): Boolean {
        return bannedMods.contains(modId.lowercase()) && !exceptions.contains(modId.lowercase())
    }
    
    fun addException(modId: String) {
        exceptions.add(modId.lowercase())
        println("Exception added for mod: $modId")
    }
    
    fun removeException(modId: String) {
        exceptions.remove(modId.lowercase())
        println("Exception removed for mod: $modId")
    }
    
    fun crashGame(reason: String) {
        System.err.println("═══════════════════════════════════════════════════════════════")
        System.err.println("                    ANTICHEAT CRASH DETECTED")
        System.err.println("═══════════════════════════════════════════════════════════════")
        System.err.println("Reason: $reason")
        System.err.println("The game will now terminate to prevent cheating.")
        System.err.println("═══════════════════════════════════════════════════════════════")
        
        Thread.sleep(2000)
        Runtime.getRuntime().halt(1)
    }
}
