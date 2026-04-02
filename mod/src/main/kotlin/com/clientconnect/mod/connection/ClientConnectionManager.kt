package com.clientconnect.mod.connection

import com.clientconnect.shared.ConnectionPacket
import com.clientconnect.shared.PacketType
import com.google.gson.Gson
import okhttp3.*
import java.util.*

class ClientConnectionManager {
    private var connectionCode: String? = null
    private var isConnected = false
    private var serverId: String? = null
    private val httpClient = OkHttpClient()
    private val gson = Gson()
    private var serverAddress: String = "localhost:8080"
    
    companion object {
        private val instance = ClientConnectionManager()
        fun getInstance() = instance
    }
    
    fun generateConnectionCode(): String {
        connectionCode = UUID.randomUUID().toString().take(8).uppercase()
        println("Generated connection code: $connectionCode")
        return connectionCode!!
    }
    
    fun sendConnectionCode(code: String): String {
        return try {
            val packet = ConnectionPacket(
                type = PacketType.CONNECT_REQUEST.name,
                code = code
            )
            
            sendPacket(packet)
            "Connection code sent to server. Use /server connect $code on the server."
        } catch (e: Exception) {
            "Failed to send connection code: ${e.message}"
        }
    }
    
    fun connectToServer(code: String, host: String = "localhost", port: Int = 8080): String {
        return try {
            serverAddress = "$host:$port"
            val packet = ConnectionPacket(
                type = PacketType.CONNECT_REQUEST.name,
                code = code
            )
            
            val response = sendPacket(packet)
            if (response.contains("accepted") || response.contains("success")) {
                isConnected = true
                "Connected to server successfully!"
            } else {
                "Failed to connect: $response"
            }
        } catch (e: Exception) {
            "Connection failed: ${e.message}"
        }
    }
    
    fun getConnectionStatus(): String {
        return if (isConnected) {
            "✓ Connected to server at $serverAddress\nCode: $connectionCode"
        } else {
            "✗ Not connected to server"
        }
    }
    
    fun disconnect(): String {
        return try {
            val packet = ConnectionPacket(
                type = PacketType.DISCONNECT.name,
                code = connectionCode
            )
            sendPacket(packet)
            isConnected = false
            connectionCode = null
            "Disconnected from server"
        } catch (e: Exception) {
            "Disconnect failed: ${e.message}"
        }
    }
    
    fun checkConnection(): Boolean {
        return try {
            val packet = ConnectionPacket(
                type = PacketType.STATUS_CHECK.name,
                code = connectionCode
            )
            val response = sendPacket(packet)
            response.contains("ok") || response.contains("active")
        } catch (e: Exception) {
            false
        }
    }
    
    private fun sendPacket(packet: ConnectionPacket): String {
        val jsonBody = gson.toJson(packet)
        val body = RequestBody.create(null, jsonBody)
        
        val request = Request.Builder()
            .url("http://$serverAddress/api/packet")
            .post(body)
            .build()
        
        httpClient.newCall(request).execute().use { response ->
            return response.body?.string() ?: "Empty response"
        }
    }
    
    fun isConnected(): Boolean = isConnected
    
    fun getServerAddress(): String = serverAddress
}
