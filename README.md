# ClientConnect - Minecraft Mod & Plugin System

A comprehensive client-server connection system for Minecraft with advanced anticheat, music support, and secure communication.

## Features

### 🔗 Connection System
- **Secure Connection Codes**: Generate unique connection codes between client and server
- **Multi-player Support**: Handle multiple simultaneous connections
- **Connection Status**: Real-time connection monitoring and status checks
- **Service Control**: Lock/unlock player services with server-side control

### 🛡️ Anticheat System
- **GitHub Mod Database**: Automatically fetches banned mod list from GitHub
- **Real-time Scanning**: Detects and blocks banned mods on load
- **Process Injection Detection**: Monitors for unauthorized Java process modifications
- **Mod Exceptions**: Server admins can whitelist specific mods per server
- **Auto-Crash**: Automatically terminates game when banned mods are detected

### 🎵 Music System
- **Upload Support**: Upload music files to server storage
- **Playback Control**: Play, pause, skip tracks (next/prev)
- **Track Management**: Delete unwanted tracks
- **Per-Player Storage**: Organized music storage per player

### 🎮 Command System

#### Client Commands (`/client`)
```
/client connectserver          Generate connection code
/client status                 Show connection & mod status
/client disconnect             Disconnect from server
/client music upload <file>    Upload music to server
/client music play <track>     Play a track
/client music pause            Pause current track
/client music delete <track>   Delete a track
/client music next             Skip to next track
/client music prev             Go to previous track
```

#### Server Commands (`/server`)
```
/server connect <code>         Accept client connection
/server status [player]        Show connection status
/server disconnect <player>    Disconnect a player
/server exception add <id>     Add mod exception
/server exception remove <id>  Remove mod exception
/server lockservice <player>   Lock player's music service
/server unlockservice <player> Unlock player's music service
/server list                   List connected players
```

## Project Structure

```
ClientConnect/
├── mod/                        # Client Mod (Fabric)
│   ├── src/main/kotlin/
│   │   └── com/clientconnect/mod/
│   │       ├── ClientConnectMod.kt
│   │       ├── ClientConnectModInitializer.kt
│   │       ├── anticheat/
│   │       │   └── AntiCheatSystem.kt
│   │       ├── connection/
│   │       │   └── ClientConnectionManager.kt
│   │       ├── music/
│   │       │   └── MusicManager.kt
│   │       └── commands/
│   │           └── ClientCommandHandler.kt
│   ├── src/main/resources/
│   │   └── fabric.mod.json
│   └── build.gradle.kts
│
├── plugin/                     # Server Plugin (Paper/Spigot)
│   ├── src/main/kotlin/
│   │   └── com/clientconnect/plugin/
│   │       ├── ClientConnectPlugin.kt
│   │       ├── anticheat/
│   │       │   └── ModExceptionManager.kt
│   │       ├── connection/
│   │       │   └── ServerConnectionManager.kt
│   │       ├── music/
│   │       │   └── ServerMusicManager.kt
│   │       └── commands/
│   │           └── ServerCommandHandler.kt
│   ├── src/main/resources/
│   │   └── plugin.yml
│   └── build.gradle.kts
│
├── mod/src/main/kotlin/com/clientconnect/shared/
│   └── Models.kt               # Shared data models
│
├── build.gradle.kts            # Root project config
└── README.md
```

## Installation

### Client Mod (Fabric)
1. Ensure Fabric Loader is installed
2. Build the mod: `gradle :mod:build`
3. Copy the JAR from `mod/build/libs/` to `.minecraft/mods/`
4. Launch Minecraft with Fabric profile

### Server Plugin (Paper/Spigot)
1. Ensure you have a Paper/Spigot server (1.20.1+)
2. Build the plugin: `gradle :plugin:build`
3. Copy the JAR from `plugin/build/libs/` to `plugins/`
4. Restart the server

## Configuration

### Mod Ban List
The system automatically fetches the ban list from:
```
https://raw.githubusercontent.com/codednex/clientconnect/refs/heads/main/mod-ids.txt
```

Format:
```
[START MODID BANLIST]
wurst
meteor
xxcheats
ploumenu
[END MODID BANLIST]
```

### Server Exceptions
Store exceptions in `plugins/clientconnect/mod-exceptions.txt`

## Directories

### Client Mod
- **Music Storage**: `.minecraft/mods/clientconnect/music/`

### Server Plugin
- **Config**: `plugins/clientconnect/`
- **Music Storage**: `plugins/clientconnect/music/<playerId>/`
- **Exceptions**: `plugins/clientconnect/mod-exceptions.txt`

## Building

### Build All
```bash
gradle build
```

### Build Individual Components
```bash
gradle :mod:build
gradle :plugin:build
```

### Build and Run Tests
```bash
gradle test
```

## API Reference

### Connection Packet Types
- `CONNECT_REQUEST` - Client requests connection
- `CONNECT_ACCEPT` - Server accepts connection
- `DISCONNECT` - Close connection
- `STATUS_CHECK` - Check connection status
- `ANTICHEAT_SCAN` - Trigger anticheat scan
- `MUSIC_UPLOAD` - Upload music file
- `MUSIC_PLAY` - Play track
- `MUSIC_PAUSE` - Pause playback
- `MUSIC_DELETE` - Delete track
- `PLAYER_BANNED` - Player has banned mods

## Security Notes

⚠️ **Important Security Considerations:**
1. The anticheat system is designed to prevent casual cheating
2. Always keep the GitHub mod list updated
3. Use server-side exceptions carefully
4. Monitor logs for multiple anticheat triggers
5. Consider using additional anticheat plugins for production

## Performance

- **Memory**: ~10-20MB per connected player
- **Network**: ~1-5KB per status check
- **CPU**: Minimal overhead, scanning cached
- **Disk**: Music storage depends on uploaded files

## Troubleshooting

### Connection Failed
- Check server is running and accessible
- Verify firewall settings
- Confirm connection code is correct

### Anticheat False Positives
- Use `/server exception add <mod-id>` to whitelist
- Update ban list: `/client status` triggers reload
- Check logs for specific mod details

### Music Upload Issues
- Verify file format is supported
- Check disk space available
- Ensure permissions are correct

## Development

### Environment Requirements
- Java 17+
- Gradle 7.0+
- Kotlin 1.9.0+

### Dependencies
- Fabric API (Client Mod)
- Paper API (Server Plugin)
- OkHttp 4.11.0
- Gson 2.10.1

## License

MIT License - See LICENSE file

## Support

For issues, questions, or contributions:
- GitHub Issues: https://github.com/codednex/clientconnect/issues
- Pull Requests: https://github.com/codednex/clientconnect/pulls
