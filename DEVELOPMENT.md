# Development Guide

## Getting Started

### Prerequisites
- Java Development Kit (JDK) 17 or higher
- Gradle 7.0 or higher
- Kotlin 1.9.0 or higher
- IntelliJ IDEA (recommended) or VSCode with Kotlin support

### Initial Setup

1. Clone the repository:
```bash
git clone https://github.com/codednex/clientconnect.git
cd ClientConnect
```

2. Build the project:
```bash
gradle build
```

3. Run tests:
```bash
gradle test
```

## Project Architecture

### Shared Layer
Located in: `mod/src/main/kotlin/com/clientconnect/shared/`

Contains shared data models and enums used by both client and server:
- `ConnectionPacket` - Network packet structure
- `PacketType` - Enum of all packet types
- `ModDetectionResult` - Anticheat detection results

### Client Mod (Fabric)

#### Structure
```
mod/src/main/kotlin/com/clientconnect/mod/
├── ClientConnectMod.kt              # Main entry point
├── ClientConnectModInitializer.kt   # Fabric initializer
├── anticheat/
│   └── AntiCheatSystem.kt           # Anticheat engine
├── connection/
│   └── ClientConnectionManager.kt   # Connection handling
├── music/
│   └── MusicManager.kt              # Music system
└── commands/
    └── ClientCommandHandler.kt      # Command processor
```

#### Key Classes

**ClientConnectMod**
- Initializes the mod
- Runs anticheat on startup
- Manages graceful shutdown

**AntiCheatSystem**
- Fetches ban list from GitHub
- Scans for banned mods
- Detects process injection
- Crashes game on violation

**ClientConnectionManager**
- Generates connection codes
- Manages server connection
- Sends/receives packets

**MusicManager**
- Manages local music files
- Uploads tracks to server
- Controls playback

**ClientCommandHandler**
- Processes `/client` commands
- Routes to appropriate manager
- Formats command responses

#### Extending the Client Mod

To add a new feature:

1. Create a manager class in appropriate subdirectory:
```kotlin
// features/MyFeature.kt
class MyFeatureManager {
    companion object {
        private val instance = MyFeatureManager()
        fun getInstance() = instance
    }
    
    fun doSomething(): String {
        return "Something done"
    }
}
```

2. Add command handler in `ClientCommandHandler`:
```kotlin
"mycommand" -> handleMyCommand(args)

private fun handleMyCommand(args: List<String>): String {
    // implementation
}
```

3. Update help message in `getHelpMessage()`

### Server Plugin (Paper/Spigot)

#### Structure
```
plugin/src/main/kotlin/com/clientconnect/plugin/
├── ClientConnectPlugin.kt           # Main plugin class
├── anticheat/
│   └── ModExceptionManager.kt       # Exception handling
├── connection/
│   └── ServerConnectionManager.kt   # Connection tracking
├── music/
│   └── ServerMusicManager.kt        # Music storage
└── commands/
    └── ServerCommandHandler.kt      # Command processor
```

#### Key Classes

**ClientConnectPlugin**
- Extends JavaPlugin (Paper API)
- Implements CommandExecutor
- Registers event listeners
- Manages plugin lifecycle

**ServerConnectionManager**
- Tracks connected players
- Validates connection codes
- Manages service locks

**ModExceptionManager**
- Persists mod exceptions
- Whitelists specific mods
- File-based storage

**ServerMusicManager**
- Stores uploaded music
- Tracks playback state
- Manages per-player storage

**ServerCommandHandler**
- Routes `/server` commands
- Manages player access
- Formats responses

#### Extending the Server Plugin

1. Create a manager class:
```kotlin
// services/MyService.kt
class MyServiceManager {
    companion object {
        private val instance = MyServiceManager()
        fun getInstance() = instance
    }
    
    fun execute(): String {
        return "Executed"
    }
}
```

2. Update `ServerCommandHandler`:
```kotlin
"mycommand" -> handleMyCommand(args, commandSender)

private fun handleMyCommand(args: List<String>, sender: Any): String {
    // implementation
}
```

3. Register in `plugin.yml` if needed

## Network Protocol

### Connection Sequence

1. **Client**: Generate code → `/client connectserver`
2. **Client**: Sends code to server → `/server connect <code>`
3. **Server**: Validates code → `ConnectionManager.acceptConnection()`
4. **Server**: Returns `CONNECT_ACCEPT` packet
5. **Client**: Receives acceptance → `isConnected = true`

### Packet Format

```json
{
  "type": "CONNECT_REQUEST",
  "code": "ABC12345",
  "playerId": "player-uuid",
  "data": {
    "key": "value"
  }
}
```

### Music Upload Workflow

1. Client: `/client music upload myfile.mp3`
2. Client: HTTP POST multipart to server
3. Server: Receives and stores in `plugins/clientconnect/music/<playerId>/`
4. Server: Returns success/failure

## Testing

### Running All Tests
```bash
gradle test
```

### Running Specific Test
```bash
gradle test --tests com.clientconnect.mod.commands.*
```

### Writing Tests

Example test:
```kotlin
class ClientCommandHandlerTest {
    private lateinit var handler: ClientCommandHandler
    
    @Before
    fun setup() {
        handler = ClientCommandHandler()
    }
    
    @Test
    fun testConnectServerCommand() {
        val result = handler.handleCommand(listOf("connectserver"))
        assertTrue(result.contains("code"))
    }
}
```

## Debugging

### Enable Debug Logging

Modify `AntiCheatSystem.kt`:
```kotlin
private val DEBUG = true

fun initialize() {
    if (DEBUG) println("DEBUG: Initializing anticheat")
    // ...
}
```

### Server Plugin Debugging

Add to `ClientConnectPlugin.onEnable()`:
```kotlin
if (Bukkit.getPluginManager().useTimings()) {
    println("DEBUG: Timings enabled")
}
```

### Network Debugging

Monitor HTTP requests:
```kotlin
// Add to OkHttpClient
.addNetworkInterceptor { chain ->
    println("DEBUG: ${chain.request().url()}")
    chain.proceed(chain.request())
}
```

## Building for Release

### Build Artifacts
```bash
gradle build

# Creates:
# mod/build/libs/clientconnect-mod-1.0.0.jar
# plugin/build/libs/clientconnect-plugin-1.0.0.jar
```

### Sign JARs (Optional)
```bash
jarsigner -keystore keystore.jks mod/build/libs/*.jar alias
```

### Create Release Package
```bash
mkdir -p release
cp mod/build/libs/*.jar release/
cp plugin/build/libs/*.jar release/
cp README.md release/
cp DEVELOPMENT.md release/
zip -r ClientConnect-v1.0.0.zip release/
```

## Coding Standards

### Kotlin Style Guide
- Use `camelCase` for variables and functions
- Use `PascalCase` for classes
- Use `UPPER_SNAKE_CASE` for constants
- Max line length: 120 characters
- Prefer `val` over `var`
- Use type inference when obvious

### Naming Conventions
- Managers end with `Manager`
- Systems end with `System`
- Event handlers start with `on`
- Private properties start with underscore (optional)

### Documentation
- Add KDoc comments for public functions
- Explain why, not what (code explains what)
- Keep comments up-to-date with code

Example:
```kotlin
/**
 * Determines if the specified mod is banned on this server.
 *
 * @param modId The mod identifier to check
 * @return true if mod is banned and not excepted, false otherwise
 */
fun isBannedMod(modId: String): Boolean {
    return bannedMods.contains(modId.lowercase()) && 
           !exceptions.contains(modId.lowercase())
}
```

## Dependency Management

### Current Dependencies

**Both:**
- Kotlin stdlib
- Gson 2.10.1
- OkHttp 4.11.0

**Client Mod:**
- Fabric Loader 0.14.22
- Fabric API 0.92.0+1.20.1
- Minecraft 1.20.1

**Server Plugin:**
- Paper API 1.20.1

### Adding New Dependencies

1. Add to appropriate `build.gradle.kts`:
```kotlin
dependencies {
    implementation("group:artifact:version")
}
```

2. Run `gradle refresh` in IDE
3. Update this document

## Common Issues & Solutions

### Issue: "Kotlin not found"
**Solution**: 
```bash
gradle clean
gradle build
```

### Issue: "Paper API version mismatch"
**Solution**: Update Paper version in `plugin/build.gradle.kts`

### Issue: "Mod fails to initialize"
**Solution**: Check `fabric.mod.json` dependencies match your Minecraft version

### Issue: "Connection timeout"
**Solution**: Verify server address in `ClientConnectionManager.serverAddress`

## Contributing

1. Create a feature branch: `git checkout -b feature/my-feature`
2. Make changes following coding standards
3. Test thoroughly: `gradle test`
4. Commit with clear messages: `git commit -am 'Add my feature'`
5. Push to branch: `git push origin feature/my-feature`
6. Submit pull request

## Version History

- **1.0.0** (Current)
  - Initial release
  - Basic connection system
  - Anticheat with GitHub integration
  - Music upload and playback
  - Server admin controls

## License

MIT License - See LICENSE file in root directory
