# ClientConnect API Reference

## Overview

The ClientConnect system provides a comprehensive API for both client-side mods and server-side plugins to interact with each other. This documentation covers all available classes, methods, and data structures.

## Shared API

### com.clientconnect.shared.Models

#### ConnectionPacket
Represents a network packet sent between client and server.

```kotlin
data class ConnectionPacket(
    val type: String,
    val code: String? = null,
    val playerId: String? = null,
    val data: Map<String, Any?>? = null
)
```

**Properties:**
- `type`: Packet type (see PacketType enum)
- `code`: Connection code (for connection packets)
- `playerId`: UUID of the player
- `data`: Additional data payload

#### PacketType Enum
Defines all available packet types.

```kotlin
enum class PacketType {
    CONNECT_REQUEST,
    CONNECT_ACCEPT,
    CONNECT_REJECT,
    DISCONNECT,
    STATUS_CHECK,
    ANTICHEAT_SCAN,
    ANTICHEAT_RESULT,
    MUSIC_UPLOAD,
    MUSIC_PLAY,
    MUSIC_PAUSE,
    MUSIC_DELETE,
    MUSIC_NEXT,
    MUSIC_PREV,
    PLAYER_BANNED,
    EXCEPTION_UPDATE
}
```

#### ModDetectionResult
Result of a mod detection scan.

```kotlin
data class ModDetectionResult(
    val modId: String,
    val isBanned: Boolean,
    val severity: String = "HIGH"
)
```

## Client Mod API

### com.clientconnect.mod.connection.ClientConnectionManager

Manages client-side server connections.

#### Methods

**generateConnectionCode(): String**
```kotlin
Generates a unique 8-character connection code.
Returns: Connection code (uppercase alphanumeric)
```

**sendConnectionCode(code: String): String**
```kotlin
Sends generated code to the connected server.
Parameters:
  - code: The connection code to send
Returns: Status message
```

**connectToServer(code: String, host: String, port: Int): String**
```kotlin
Connects to a server using connection code.
Parameters:
  - code: Server connection code
  - host: Server hostname/IP (default: localhost)
  - port: Server port (default: 8080)
Returns: Connection status message
```

**getConnectionStatus(): String**
```kotlin
Gets current connection status.
Returns: Formatted status string
```

**disconnect(): String**
```kotlin
Disconnects from server.
Returns: Disconnect confirmation
```

**checkConnection(): Boolean**
```kotlin
Checks if connection is still active.
Returns: true if connected, false otherwise
```

**isConnected(): Boolean**
```kotlin
Returns current connection state.
```

**getServerAddress(): String**
```kotlin
Gets the connected server address.
Returns: "host:port" format
```

### com.clientconnect.mod.anticheat.AntiCheatSystem

Handles mod detection and process monitoring.

#### Methods

**initialize()**
```kotlin
Initializes anticheat system.
Loads ban list, starts monitoring.
```

**loadBanlist()**
```kotlin
Fetches latest ban list from GitHub.
```

**scanForBannedMods(): List<String>**
```kotlin
Scans for banned mods in system.
Returns: List of detected banned mod IDs
```

**checkForProcessInjection(): Boolean**
```kotlin
Detects unauthorized process modifications.
Returns: true if injection detected
```

**isBannedMod(modId: String): Boolean**
```kotlin
Checks if mod is banned.
Parameters:
  - modId: Mod identifier
Returns: true if banned (and not excepted)
```

**addException(modId: String)**
```kotlin
Adds server-side exception for mod.
Parameters:
  - modId: Mod to exception
```

**removeException(modId: String)**
```kotlin
Removes server-side exception.
Parameters:
  - modId: Mod to remove exception for
```

**crashGame(reason: String)**
```kotlin
Terminates game immediately.
Parameters:
  - reason: Crash reason message
Note: This cannot be caught - use with caution
```

### com.clientconnect.mod.music.MusicManager

Manages music uploads and playback.

#### Methods

**uploadMusic(fileName: String): String**
```kotlin
Uploads local music file to server.
Parameters:
  - fileName: Name of file in music directory
Returns: Upload status message
Requires: Active server connection
```

**playMusic(trackName: String): String**
```kotlin
Plays a track on server.
Parameters:
  - trackName: Name of track to play
Returns: Play status message
Requires: Active server connection
```

**pauseMusic(): String**
```kotlin
Pauses current playback.
Returns: Pause status message
Requires: Active server connection
```

**deleteMusic(trackName: String): String**
```kotlin
Deletes a track from server.
Parameters:
  - trackName: Track name to delete
Returns: Delete status message
Requires: Active server connection
```

**nextTrack(): String**
```kotlin
Skips to next track in playlist.
Returns: Next track status
```

**previousTrack(): String**
```kotlin
Goes to previous track in playlist.
Returns: Previous track status
```

**getLocalMusicFiles(): List<String>**
```kotlin
Lists local music files.
Returns: List of file names
```

**getMusicStatus(): String**
```kotlin
Gets current music status.
Returns: Formatted status string
```

### com.clientconnect.mod.commands.ClientCommandHandler

Processes client commands.

#### Methods

**handleCommand(args: List<String>): String**
```kotlin
Processes client command.
Parameters:
  - args: Command arguments
Returns: Command response message
```

## Server Plugin API

### com.clientconnect.plugin.connection.ServerConnectionManager

Manages server-side player connections.

#### Methods

**createConnection(playerId: String): String**
```kotlin
Creates new player connection entry.
Parameters:
  - playerId: Player UUID
Returns: Generated connection code
```

**acceptConnection(code: String, playerName: String): String**
```kotlin
Accepts incoming client connection.
Parameters:
  - code: Client connection code
  - playerName: Player name
Returns: Acceptance message
```

**disconnectPlayer(playerId: String): String**
```kotlin
Disconnects a player.
Parameters:
  - playerId: Player UUID
Returns: Disconnect confirmation
```

**getConnectionStatus(playerId: String): String**
```kotlin
Gets player connection status.
Parameters:
  - playerId: Player UUID
Returns: Formatted status
```

**lockPlayerService(playerId: String): String**
```kotlin
Locks player's music service.
Parameters:
  - playerId: Player UUID
Returns: Lock confirmation
```

**unlockPlayerService(playerId: String): String**
```kotlin
Unlocks player's music service.
Parameters:
  - playerId: Player UUID
Returns: Unlock confirmation
```

**isPlayerConnected(playerId: String): Boolean**
```kotlin
Checks if player is connected.
Parameters:
  - playerId: Player UUID
Returns: Connection status
```

**getConnectedPlayerCount(): Int**
```kotlin
Gets total connected players.
Returns: Player count
```

**getAllConnectedPlayers(): List<String>**
```kotlin
Gets list of all connected player IDs.
Returns: List of player UUIDs
```

**isPlayerLocked(playerId: String): Boolean**
```kotlin
Checks if player's service is locked.
Parameters:
  - playerId: Player UUID
Returns: Lock status
```

### com.clientconnect.plugin.anticheat.ModExceptionManager

Manages server mod exceptions.

#### Methods

**addException(modId: String): String**
```kotlin
Adds exception for mod on this server.
Parameters:
  - modId: Mod identifier
Returns: Confirmation message
```

**removeException(modId: String): String**
```kotlin
Removes exception.
Parameters:
  - modId: Mod identifier
Returns: Confirmation message
```

**isExcepted(modId: String): Boolean**
```kotlin
Checks if mod is excepted.
Parameters:
  - modId: Mod identifier
Returns: true if excepted
```

**getExceptions(): Set<String>**
```kotlin
Gets all excepted mod IDs.
Returns: Set of excepted mod IDs
```

**getExceptionCount(): Int**
```kotlin
Gets total exception count.
Returns: Number of exceptions
```

**listExceptions(): String**
```kotlin
Gets formatted exception list.
Returns: Formatted string
```

### com.clientconnect.plugin.music.ServerMusicManager

Manages server-side music storage.

#### Methods

**storeUploadedMusic(playerId: String, fileName: String, fileData: ByteArray): String**
```kotlin
Stores uploaded music file.
Parameters:
  - playerId: Player UUID
  - fileName: File name
  - fileData: File contents
Returns: Storage confirmation
```

**setPlayerMusicTrack(playerId: String, trackName: String): String**
```kotlin
Sets currently playing track.
Parameters:
  - playerId: Player UUID
  - trackName: Track name
Returns: Status message
```

**pausePlayerMusic(playerId: String): String**
```kotlin
Pauses player's music.
Parameters:
  - playerId: Player UUID
Returns: Pause confirmation
```

**deletePlayerMusic(playerId: String, fileName: String): String**
```kotlin
Deletes stored music file.
Parameters:
  - playerId: Player UUID
  - fileName: File name
Returns: Deletion confirmation
```

**getPlayerMusicFiles(playerId: String): List<String>**
```kotlin
Gets player's stored music files.
Parameters:
  - playerId: Player UUID
Returns: List of track names
```

**getPlayerMusicStatus(playerId: String): String**
```kotlin
Gets player's current music status.
Parameters:
  - playerId: Player UUID
Returns: Status message
```

**getTotalStoredMusic(): Long**
```kotlin
Gets total stored music files.
Returns: File count
```

### com.clientconnect.plugin.commands.ServerCommandHandler

Processes server commands.

#### Methods

**handleCommand(args: List<String>, commandSender: Any): String**
```kotlin
Processes server command.
Parameters:
  - args: Command arguments
  - commandSender: Bukkit CommandSender
Returns: Command response
```

## Examples

### Client Connection Example

```kotlin
val manager = ClientConnectionManager.getInstance()

// Generate connection code
val code = manager.generateConnectionCode()
println("Share this code: $code")

// Connect to server
val result = manager.connectToServer(code, "my.server.com", 8080)
println(result)

// Check status
if (manager.isConnected()) {
    println(manager.getConnectionStatus())
}

// Disconnect
manager.disconnect()
```

### Server Connection Example

```kotlin
val manager = ServerConnectionManager.getInstance()

// Create connection for new player
val code = manager.createConnection("player-uuid")
println("Connection code for new player: $code")

// Handle client connection
val acceptResult = manager.acceptConnection(code, "PlayerName")

// Get connection info
val status = manager.getConnectionStatus("player-uuid")
println(status)

// List all connected
val players = manager.getAllConnectedPlayers()
println("Connected: ${players.size} players")
```

### Anticheat Example

```kotlin
// Client side
AntiCheatSystem.initialize()
val bannedMods = AntiCheatSystem.scanForBannedMods()
if (bannedMods.isNotEmpty()) {
    AntiCheatSystem.crashGame("Banned mod detected: ${bannedMods[0]}")
}

// Server side - add exception
val exceptionManager = ModExceptionManager.getInstance()
exceptionManager.addException("mymodid")
```

### Music Example

```kotlin
val manager = MusicManager.getInstance()

// Upload music
val uploadResult = manager.uploadMusic("song.mp3")

// Play music
val playResult = manager.playMusic("song.mp3")

// Control playback
manager.pauseMusic()
manager.nextTrack()
manager.previousTrack()

// Delete track
manager.deleteMusic("song.mp3")
```

## Error Handling

All methods return String status messages or Boolean values. Check return values for operation success:

```kotlin
val result = manager.uploadMusic("file.mp3")
if (result.contains("successfully") || result.contains("Successfully")) {
    // Success
} else {
    // Failure - result contains error message
    println("Error: $result")
}
```

## Threading Model

- **Client Mod**: Single-threaded (Minecraft game thread)
- **Server Plugin**: Multi-threaded (Bukkit scheduler)

For async operations on server, use Bukkit's scheduler:
```kotlin
Bukkit.getScheduler().runTaskAsynchronously(plugin) {
    // Async work here
}
```

## Version Compatibility

- **Minecraft**: 1.20.1+
- **Fabric**: 0.14.22+
- **Paper/Spigot**: 1.20.1+
- **Kotlin**: 1.9.0+
- **Java**: 17+

## Best Practices

1. **Always check connection before operations**
   ```kotlin
   if (manager.isConnected()) {
       // Safe to proceed
   }
   ```

2. **Handle function returns gracefully**
   ```kotlin
   val result = manager.uploadMusic("file.mp3")
   // Result contains status or error message
   ```

3. **Use try-catch for network operations**
   ```kotlin
   try {
       val status = manager.getConnectionStatus()
   } catch (e: Exception) {
       println("Error: ${e.message}")
   }
   ```

4. **Validate user input before sending**
   ```kotlin
   if (modId.isNotEmpty() && modId.matches(Regex("[a-zA-Z0-9_]+"))) {
       exceptionManager.addException(modId)
   }
   ```

## Support

For issues with this API:
- Check console logs for errors
- Verify network connectivity
- Confirm mod/plugin versions
- See DEVELOPMENT.md for debugging
