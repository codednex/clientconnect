package com.clientconnect.plugin.anticheat

import java.io.File

class ModExceptionManager {
    private val exceptions = mutableSetOf<String>()
    private val exceptionFile = File("plugins/clientconnect/mod-exceptions.txt")
    
    companion object {
        private val instance = ModExceptionManager()
        fun getInstance() = instance
    }
    
    init {
        loadExceptions()
    }
    
    fun addException(modId: String): String {
        val lowercaseId = modId.lowercase()
        exceptions.add(lowercaseId)
        saveExceptions()
        println("✓ Exception added for mod: $modId")
        return "Exception added for mod: $modId"
    }
    
    fun removeException(modId: String): String {
        val lowercaseId = modId.lowercase()
        val removed = exceptions.remove(lowercaseId)
        if (removed) {
            saveExceptions()
            println("✓ Exception removed for mod: $modId")
            return "Exception removed for mod: $modId"
        }
        return "Exception not found for mod: $modId"
    }
    
    fun isExcepted(modId: String): Boolean {
        return exceptions.contains(modId.lowercase())
    }
    
    fun getExceptions(): Set<String> {
        return exceptions.toSet()
    }
    
    fun getExceptionCount(): Int {
        return exceptions.size
    }
    
    private fun saveExceptions() {
        try {
            if (!exceptionFile.parentFile.exists()) {
                exceptionFile.parentFile.mkdirs()
            }
            exceptionFile.writeText(exceptions.sorted().joinToString("\n"))
        } catch (e: Exception) {
            System.err.println("Failed to save exceptions: ${e.message}")
        }
    }
    
    private fun loadExceptions() {
        try {
            if (exceptionFile.exists()) {
                exceptionFile.readLines().forEach { line ->
                    val trimmed = line.trim()
                    if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                        exceptions.add(trimmed.lowercase())
                    }
                }
                println("Loaded ${exceptions.size} mod exceptions")
            }
        } catch (e: Exception) {
            System.err.println("Failed to load exceptions: ${e.message}")
        }
    }
    
    fun listExceptions(): String {
        return if (exceptions.isEmpty()) {
            "No exceptions configured"
        } else {
            "Excepted mods:\n" + exceptions.sorted().joinToString("\n") { "  • $it" }
        }
    }
}
