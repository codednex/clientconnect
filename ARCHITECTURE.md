# Architecture Overview

## System Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                          MINECRAFT NETWORK                          │
└─────────────────────────┬───────────────────────────────────────────┘
                          │
        ┌─────────────────┴─────────────────┐
        │                                   │
        ▼                                   ▼
    ┌────────────────┐            ┌──────────────────┐
    │   FABRIC MOD   │            │ PAPER/SPIGOT     │
    │   (Client)     │            │ PLUGIN (Server)  │
    └────┬───────────┘            └──────┬───────────┘
         │                               │
    ┌────▼──────────────────────────────▼────┐
    │   HTTP/JSON COMMUNICATION LAYER        │
    │   Port: 8080 (configurable)            │
    └─────────────────────────────────────────┘
```

## Component Architecture

### Client-Side Stack

```
┌──────────────────────────────────────────────────┐
│            Fabric Client Mod                      │
└──────────────────────────────────────────────────┘
         │
         ├─────────────────────────────┐
         │                             │
         ▼                             ▼
    ┌───────────────┐            ┌─────────────────┐
    │  ANTICHEAT    │            │    CONNECTION   │
    │  SYSTEM       │            │    MANAGER      │
    ├───────────────┤            ├─────────────────┤
    │• Ban List     │            │• Generate Codes │
    │• Mod Scanner  │            │• Connect Server │
    │• Injection    │            │• Status Check   │
    │  Detection    │            │• Disconnect     │
    │• Auto-Crash   │            └─────────────────┘
    └───────────────┘                   │
         │                              │
         │              ┌───────────────┘
         │              │
         ▼              ▼
    ┌─────────────────────────────────┐
    │    COMMAND HANDLER              │
    │ /client <subcommand> [args]    │
    └─────────────────────────────────┘
         │
    ┌────┴──────────────┬──────────────┐
    │                   │              │
    ▼                   ▼              ▼
┌─────────────┐  ┌──────────────┐  ┌──────────────┐
│  MUSIC      │  │ CONNECTION   │  │  ANTICHEAT   │
│  MANAGER    │  │  COMMANDS    │  │  (External)  │
├─────────────┤  ├──────────────┤  └──────────────┘
│• Upload     │  │• connectsrv  │
│• Play       │  │• status      │
│• Pause      │  │• disconnect  │
│• Delete     │  └──────────────┘
│• Next/Prev  │
└─────────────┘
```

### Server-Side Stack

```
┌──────────────────────────────────────────────────┐
│           Paper/Spigot Plugin                     │
└──────────────────────────────────────────────────┘
         │
         ├──────────────────────────────────┐
         │                                  │
         ▼                                  ▼
    ┌──────────────────┐            ┌───────────────┐
    │  CONNECTION      │            │  MOD EXCEPTION│
    │  MANAGER         │            │  MANAGER      │
    ├──────────────────┤            ├───────────────┤
    │• Accept Connect  │            │• Add Exception│
    │• Track Players   │            │• Remove       │
    │• Status Check    │            │• List         │
    │• Service Lock    │            │• Persistence │
    └──────────────────┘            └───────────────┘
         │                              │
    ┌────┴──────────────────┬───────────┘
    │                       │
    ▼                       ▼
┌──────────────────────────────────┐
│    COMMAND HANDLER               │
│ /server <subcommand> [args]     │
└──────────────────────────────────┘
    │
    ├──────────────┬──────────────┬──────────────┐
    │              │              │              │
    ▼              ▼              ▼              ▼
┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
│CONNECTION│ │EXCEPTION │ │  MUSIC   │ │  PLAYER  │
│ COMMANDS │ │ COMMANDS │ │ MANAGER  │ │  EVENTS  │
└──────────┘ └──────────┘ └──────────┘ └──────────┘
```

## Data Flow

### Connection Flow

```
Client                          Server
  │                              │
  ├─ generateConnectionCode()    │
  │  (generates: ABC123)          │
  │                              │
  ├────────────────────────────▶ │
  │  CONNECT_REQUEST             │
  │  {type: "...", code: "..."}  │
  │                              │
  │                    (validates code)
  │                              │
  │  ◀────────────────────────── │
  │   CONNECT_ACCEPT             │
  │   (connection established)    │
  │                              │
  ⚫ (isConnected = true)    ⚫ (player tracked)
```

### Music Upload Flow

```
Client File System          Client Mod           Server Plugin
      │                        │                      │
      │  .minecraft/mods/      │                      │
      │  clientconnect/        │                      │
      │  music/                │                      │
      │                        │                      │
      ├──────── file.mp3─────▶ │                      │
      │                        │                      │
      │                   HTTP POST (multipart)       │
      │                        ├─────────────────────▶│
      │                        │  /api/music/upload   │
      │                        │                      │
      │                        │              (stores in)
      │                        │              plugins/clientconnect/
      │                        │              music/<playerID>/
      │                        │                      │
      │                        │ ◀──────────────────┤
      │                        │  Response: Success  │
      │                        │                      │
      │ ◀───────────────────── │                      │
        "Upload complete"
```

### Anticheat Scan Flow

```
Client Startup
      │
      ├─ LoadBanList()
      │  (fetches from GitHub)
      │
      ├─ ScanForBannedMods()
      │  ├─ Check ClassPath
      │  ├─ Check FileSystem
      │  └─ Returns: [modId1, modId2, ...]
      │
      ├─ IF banned_mods.isEmpty()
      │  ⚫ Continue playing
      │
      └─ ELSE
         ├─ CheckForInjection()
         │  └─ IF injection detected
         │     └─ CrashGame("Injection detected")
         │
         └─ CrashGame("Banned mod: " + mod_id)
            ├─ Show error screen
            ├─ Log reason
            └─ terminate process
```

## Shared Data Models

```
ConnectionPacket (HTTP/JSON)
├─ type: String (PacketType enum)
├─ code: String? (connection code)
├─ playerId: String? (UUID)
└─ data: Map<String, Any?>? (payload)

PacketType Enum
├─ CONNECT_REQUEST
├─ CONNECT_ACCEPT
├─ CONNECT_REJECT
├─ DISCONNECT
├─ STATUS_CHECK
├─ ANTICHEAT_SCAN
├─ ANTICHEAT_RESULT
├─ MUSIC_UPLOAD
├─ MUSIC_PLAY
├─ MUSIC_PAUSE
├─ MUSIC_DELETE
├─ MUSIC_NEXT
├─ MUSIC_PREV
├─ PLAYER_BANNED
└─ EXCEPTION_UPDATE

ModDetectionResult
├─ modId: String
├─ isBanned: Boolean
└─ severity: String
```

## Network Protocol

### Connection Packet Structure

```json
{
  "type": "CONNECT_REQUEST",
  "code": "ABC12345",
  "playerId": "550e8400-e29b-41d4-a716-446655440000",
  "data": {
    "username": "Player",
    "version": "1.20.1",
    "timestamp": 1234567890
  }
}
```

### Music Upload Multipart

```
POST /api/music/upload HTTP/1.1
Content-Type: multipart/form-data; boundary=----

------
Content-Disposition: form-data; name="file"; filename="song.mp3"
Content-Type: audio/mpeg

[binary audio data]
------
Content-Disposition: form-data; name="type"

MUSIC_UPLOAD
------
```

## Storage Architecture

### Client Storage

```
.minecraft/
├── mods/
│   └── clientconnect/
│       ├── music/
│       │   ├── song1.mp3
│       │   ├── song2.mp3
│       │   └── playlist.txt
│       └── config.json
└── logs/
    └── clientconnect.log
```

### Server Storage

```
plugins/
└── clientconnect/
    ├── music/
    │   ├── [player-uuid-1]/
    │   │   ├── song1.mp3
    │   │   └── song2.mp3
    │   └── [player-uuid-2]/
    │       └── song3.mp3
    ├── mod-exceptions.txt
    ├── config.yml
    └── logs/
        └── plugin.log
```

## Class Hierarchy

### Client Mod Hierarchy

```
ClientConnectMod (Singleton)
├── ClientConnectModInitializer (Fabric Entry)
├── ClientConnectionManager (Singleton)
│   └── Uses: OkHttp, Gson
├── AntiCheatSystem (Singleton Object)
│   ├── GitHub Fetcher
│   ├── Mod Scanner
│   └── Injection Detector
├── MusicManager (Singleton)
│   └── Uses: OkHttp
└── ClientCommandHandler
```

### Server Plugin Hierarchy

```
ClientConnectPlugin extends JavaPlugin
├── ServerConnectionManager (Singleton)
├── ModExceptionManager (Singleton)
├── ServerMusicManager (Singleton)
├── ServerCommandHandler
└── Event Listeners
    ├── PlayerJoinEvent
    └── PlayerQuitEvent
```

## Concurrency Model

### Client (Single-threaded)
```
Minecraft Game Thread
├─ Command Input
├─ Anticheat Scan (Blocking)
├─ HTTP Requests (Blocking)
└─ Display Updates
```

### Server (Multi-threaded)
```
Primary Thread (Bukkit)
├─ Command Processing
├─ Event Handling
└─ Plugin Management

Connection Thread (HTTP)
├─ Accept Connections
└─ Handle Requests

Async Tasks
├─ File I/O (Music)
├─ Config Loading
└─ Optional Logging
```

## Integration Points

### Fabric Integration
- `fabric.mod.json` defines mod metadata
- `ModInitializer` for entry point
- Mixin support (if expanded)
- Client-side only

### Paper Integration
- `plugin.yml` defines plugin metadata
- `JavaPlugin` lifecycle hooks
- Bukkit command system
- Event listener registration
- Server-side only

### GitHub Integration
- Raw file serves ban list
- Format:
  ```
  [START MODID BANLIST]
  modid1
  modid2
  [END MODID BANLIST]
  ```
- Cached locally on client
- Refreshes on startup

## Performance Characteristics

### Memory
- Client: 10-20MB baseline + music buffer
- Server: 5-10MB per connected player + music storage

### Network
- Status check: ~1KB
- Music upload: Variable (file size)
- Connection: ~500 bytes

### CPU
- Mod scanning: Once on startup
- Music operations: Negligible
- HTTP: Async where possible

### Disk
- Client music: ~1GB typical
- Server music: ~10GB typical (per server setup)
- Exceptions file: Minimal (<1MB)

## Security Architecture

### Client Triple-Protection
```
1. Ban List Check
   ├─ GitHub-hosted official list
   └─ Auto-refresh on startup

2. Process Monitoring
   ├─ Detect JVM debugger
   ├─ Detect Java agents
   └─ Monitor memory state

3. Auto-Termination
   └─ Immediate game crash on violation
```

### Server Protection
```
1. Connection Code Validation
   ├─ 8-character unique codes
   └─ One-time use
   
2. Server-Side Exceptions
   ├─ Whitelist per server
   └─ Persistent file storage
   
3. Service Control
   ├─ Lock/unlock player features
   └─ Track connection state
```

---

This architecture ensures:
- **Modularity**: Each component handles one responsibility
- **Scalability**: Server can handle many clients
- **Security**: Multi-layer anticheat protection
- **Maintainability**: Clean separation of concerns
- **Extensibility**: Easy to add new features
