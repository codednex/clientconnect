package com.clientconnect.plugin.music

import java.io.File

class ServerMusicManager {
    private val musicDirectory = File("plugins/clientconnect/music")
    private val playerMusicStatus = mutableMapOf<String, String>()
    
    companion object {
        private val instance = ServerMusicManager()
        fun getInstance() = instance
    }
    
    init {
        if (!musicDirectory.exists()) {
            musicDirectory.mkdirs()
        }
    }
    
    fun storeUploadedMusic(playerId: String, fileName: String, fileData: ByteArray): String {
        return try {
            val playerDir = File(musicDirectory, playerId)
            if (!playerDir.exists()) {
                playerDir.mkdirs()
            }
            
            val targetFile = File(playerDir, fileName)
            targetFile.writeBytes(fileData)
            
            println("✓ Music file stored: $playerId/$fileName")
            "Music file uploaded successfully"
        } catch (e: Exception) {
            "Failed to store music file: ${e.message}"
        }
    }
    
    fun setPlayerMusicTrack(playerId: String, trackName: String): String {
        playerMusicStatus[playerId] = trackName
        println("✓ Player $playerId now playing: $trackName")
        return "Now playing: $trackName"
    }
    
    fun pausePlayerMusic(playerId: String): String {
        playerMusicStatus[playerId] = "PAUSED"
        println("✓ Player $playerId music paused")
        return "Music paused"
    }
    
    fun deletePlayerMusic(playerId: String, fileName: String): String {
        return try {
            val file = File(musicDirectory, "$playerId/$fileName")
            if (file.delete()) {
                println("✓ Music deleted: $playerId/$fileName")
                "Music file deleted"
            } else {
                "Failed to delete music file"
            }
        } catch (e: Exception) {
            "Failed to delete: ${e.message}"
        }
    }
    
    fun getPlayerMusicFiles(playerId: String): List<String> {
        val playerDir = File(musicDirectory, playerId)
        return if (playerDir.exists()) {
            playerDir.listFiles()?.map { it.name } ?: emptyList()
        } else {
            emptyList()
        }
    }
    
    fun getPlayerMusicStatus(playerId: String): String {
        return playerMusicStatus[playerId] ?: "No track playing"
    }
    
    fun getTotalStoredMusic(): Long {
        return musicDirectory.walk().filter { it.isFile }.count().toLong()
    }
}
