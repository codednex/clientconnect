package com.clientconnect.mod.music

import com.clientconnect.shared.PacketType
import com.clientconnect.mod.connection.ClientConnectionManager
import com.google.gson.Gson
import okhttp3.*
import java.io.File

class MusicManager {
    private val httpClient = OkHttpClient()
    private val gson = Gson()
    private val connectionManager = ClientConnectionManager.getInstance()
    
    private val musicDirectory = File(System.getProperty("user.home") + "\\.minecraft\\mods\\clientconnect\\music")
    private var currentTrack: String? = null
    private var isPlaying = false
    private val playlist = mutableListOf<String>()
    private var currentTrackIndex = 0
    
    companion object {
        private val instance = MusicManager()
        fun getInstance() = instance
    }
    
    init {
        if (!musicDirectory.exists()) {
            musicDirectory.mkdirs()
        }
    }
    
    fun uploadMusic(fileName: String): String {
        return try {
            if (!connectionManager.isConnected()) {
                return "Must be connected to server to upload music!"
            }
            
            val file = File(musicDirectory, fileName)
            if (!file.exists()) {
                return "Music file not found: $fileName"
            }
            
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", file.name, 
                    RequestBody.create(null, file.readBytes()))
                .addFormDataPart("type", PacketType.MUSIC_UPLOAD.name)
                .build()
            
            val request = Request.Builder()
                .url("http://${connectionManager.getServerAddress()}/api/music/upload")
                .post(requestBody)
                .build()
            
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    "Successfully uploaded: $fileName"
                } else {
                    "Upload failed: ${response.code}"
                }
            }
        } catch (e: Exception) {
            "Upload error: ${e.message}"
        }
    }
    
    fun playMusic(trackName: String): String {
        return try {
            if (!connectionManager.isConnected()) {
                return "Must be connected to server to play music!"
            }
            
            currentTrack = trackName
            isPlaying = true
            
            val body = RequestBody.create(
                null,
                gson.toJson(mapOf("track" to trackName, "type" to PacketType.MUSIC_PLAY.name))
            )
            
            val request = Request.Builder()
                .url("http://${connectionManager.getServerAddress()}/api/music/play")
                .post(body)
                .build()
            
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    "Now playing: $trackName"
                } else {
                    "Play failed: ${response.code}"
                }
            }
        } catch (e: Exception) {
            "Play error: ${e.message}"
        }
    }
    
    fun pauseMusic(): String {
        return try {
            if (!connectionManager.isConnected()) {
                return "Must be connected to server!"
            }
            
            isPlaying = false
            
            val body = RequestBody.create(
                null,
                gson.toJson(mapOf("type" to PacketType.MUSIC_PAUSE.name))
            )
            
            val request = Request.Builder()
                .url("http://${connectionManager.getServerAddress()}/api/music/pause")
                .post(body)
                .build()
            
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    "Music paused"
                } else {
                    "Pause failed: ${response.code}"
                }
            }
        } catch (e: Exception) {
            "Pause error: ${e.message}"
        }
    }
    
    fun deleteMusic(trackName: String): String {
        return try {
            if (!connectionManager.isConnected()) {
                return "Must be connected to server to delete music!"
            }
            
            val body = RequestBody.create(
                null,
                gson.toJson(mapOf("track" to trackName, "type" to PacketType.MUSIC_DELETE.name))
            )
            
            val request = Request.Builder()
                .url("http://${connectionManager.getServerAddress()}/api/music/delete")
                .post(body)
                .build()
            
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    "Successfully deleted: $trackName"
                } else {
                    "Delete failed: ${response.code}"
                }
            }
        } catch (e: Exception) {
            "Delete error: ${e.message}"
        }
    }
    
    fun nextTrack(): String {
        return try {
            if (playlist.isEmpty()) {
                return "Playlist is empty!"
            }
            
            currentTrackIndex = (currentTrackIndex + 1) % playlist.size
            val nextTrack = playlist[currentTrackIndex]
            playMusic(nextTrack)
        } catch (e: Exception) {
            "Next track error: ${e.message}"
        }
    }
    
    fun previousTrack(): String {
        return try {
            if (playlist.isEmpty()) {
                return "Playlist is empty!"
            }
            
            currentTrackIndex = if (currentTrackIndex == 0) {
                playlist.size - 1
            } else {
                currentTrackIndex - 1
            }
            val previousTrack = playlist[currentTrackIndex]
            playMusic(previousTrack)
        } catch (e: Exception) {
            "Previous track error: ${e.message}"
        }
    }
    
    fun getLocalMusicFiles(): List<String> {
        return musicDirectory.listFiles()?.map { it.name } ?: emptyList()
    }
    
    fun getMusicStatus(): String {
        return if (isPlaying && currentTrack != null) {
            "Now playing: $currentTrack"
        } else if (currentTrack != null) {
            "Paused: $currentTrack"
        } else {
            "No track playing"
        }
    }
}
