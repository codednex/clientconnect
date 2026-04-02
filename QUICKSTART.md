# ClientConnect - Quick Start Guide

## ⚡ 30-Second Setup

### Prerequisites
- Java 17+ installed
- Gradle installed (or use included wrapper)
- Minecraft 1.20.1+

### Build Everything
```bash
# Windows
build.bat

# Linux/macOS
chmod +x build.sh && ./build.sh
```

JAR files appear in:
- `mod/build/libs/clientconnect-mod-1.0.0.jar` (Fabric)
- `plugin/build/libs/clientconnect-plugin-1.0.0.jar` (Paper/Spigot)

## 📦 Installation

### Client Mod (Fabric)
1. Install [Fabric Loader](https://fabricmc.net/) for 1.20.1
2. Copy `mod/build/libs/*.jar` to `.minecraft/mods/`
3. Launch Minecraft with Fabric profile

### Server Plugin (Paper)
1. Download [Paper 1.20.1](https://papermc.io/)
2. Copy `plugin/build/libs/*.jar` to `plugins/`
3. Restart server

## 🎮 First Steps

### Step 1: Generate Connection Code (Client)
```
/client connectserver
```
Returns: `ABC12345` or similar

### Step 2: Connect Server (Server)
```
/server connect ABC12345
```

### Step 3: Verify Connection (Both)
**Client:**
```
/client status
```

**Server:**
```
/server list
```

## 🎵 Music Example Workflow

### On Client
```
# Upload music from .minecraft/mods/clientconnect/music/
/client music upload mysong.mp3

# Play it
/client music play mysong.mp3

# Control playback
/client music pause
/client music next
/client music prev

# Delete when done
/client music delete mysong.mp3
```

### On Server (to manage)
```
/server status <player>           # Check their music
/server lockservice <player>       # Disable their music
/server unlockservice <player>     # Re-enable it
```

## 🛡️ Anticheat Configuration

### Automatic Ban List
The client mod automatically fetches banned mods from:
```
https://raw.githubusercontent.com/codednex/clientconnect/refs/heads/main/mod-ids.txt
```

### Add Server Exception
```
/server exception add wurst
/server exception remove wurst
/server exception list
```

## 📋 Command Reference

### Client Commands

| Command | Purpose |
|---------|---------|
| `/client connectserver` | Generate connection code |
| `/client status` | Show connection & anticheat status |
| `/client disconnect` | Disconnect from server |
| `/client music upload <file>` | Upload music file |
| `/client music play <track>` | Play a track |
| `/client music pause` | Pause music |
| `/client music next` | Skip to next |
| `/client music prev` | Go to previous |
| `/client music delete <track>` | Delete track |

### Server Commands

| Command | Purpose |
|---------|---------|
| `/server connect <code>` | Accept client connection |
| `/server status [player]` | Show server/player status |
| `/server disconnect <player>` | Disconnect a player |
| `/server list` | List all connected players |
| `/server exception add <id>` | Whitelist mod on server |
| `/server exception remove <id>` | Remove exception |
| `/server lockservice <player>` | Disable player's features |
| `/server unlockservice <player>` | Re-enable features |

## 📁 Directory Structure

```
.minecraft/
└── mods/
    └── clientconnect/
        └── music/              ← Upload music here

server/
└── plugins/
    └── clientconnect/
        ├── music/              ← Stored player music
        └── mod-exceptions.txt  ← Server exceptions
```

## 🔍 Troubleshooting

### Connection Won't Work
1. Check server is running: `ping localhost`
2. Verify port 8080 is open (or configure differently)
3. Check firewalls
4. Look at console logs for errors

### Anticheat Crashing Game
1. Check which mod triggered it (console logs)
2. Add exception on server if needed: `/server exception add modname`
3. Verify mod isn't actually malicious

### Music Upload Fails
1. Move music to `.minecraft/mods/clientconnect/music/`
2. Use correct filename with extension
3. Check disk space
4. Verify connection is active

## 📖 Documentation Files

- **README.md** - Full project overview
- **API.md** - Complete API reference
- **DEVELOPMENT.md** - Development setup and guidelines
- **IDE_SETUP.md** - IDE configuration instructions
- **This file** - Quick start guide

## 🚀 What's Included

✅ **Client Mod (Fabric)**
- Connection to server with codes
- Anticheat system (checks GitHub ban list)
- Process injection detection
- Music upload/playback system

✅ **Server Plugin (Paper/Spigot)**
- Connection management
- Exception handling for whitelisting mods
- Player service lock/unlock
- Music storage management

✅ **Shared Features**
- Secure connection protocol
- JSON packet format
- Cross-platform Kotlin code
- Modular architecture

## 💡 Tips & Tricks

### Speed Up Builds
```bash
# Skip tests
gradle build -x test

# Daemon keeps running between builds (faster)
gradle --daemon build
```

### Debug Connection Issues
1. Enable verbose logging in plugin.yml
2. Check server logs: `tail -f logs/latest.log`
3. Verify network connectivity: `ipconfig` (Windows) or `ifconfig` (Linux)

### Sync Mod Ban List
The client automatically fetches the latest list on startup. To refresh:
```
# Just rejoin the server or restart Minecraft
```

### Custom Server Address
The default is `localhost:8080`. To change, edit:
- `ClientConnectionManager.kt` (line: `private var serverAddress`)
- Or create a config file (enhancement idea!)

## 🔗 Links & Resources

- **GitHub**: https://github.com/codednex/clientconnect
- **Fabric**: https://fabricmc.net/
- **Paper**: https://papermc.io/
- **Minecraft**: https://minecraft.net/

## ❓ FAQ

**Q: Do both client and server need to be installed?**
A: Yes, you need both the mod (client) and plugin (server) for it to work.

**Q: Can I use this with vanilla clients?**
A: No, clients must have the Fabric mod installed.

**Q: What if someone uses a banned mod?**
A: The game automatically crashes on their client.

**Q: Can I add my own mods to the ban list?**
A: Yes! Modify the GitHub file or use `/server exception add` for per-server bans.

**Q: How does the anticheat work?**
A: It checks loaded mods against a GitHub-hosted ban list and monitors Java process.

## 📞 Support

Found an issue? Have a suggestion?
- Open an issue on GitHub
- Check DEVELOPMENT.md for troubleshooting
- Review console logs for error details

---

**Happy coding!** 🎮✨

For more details, see [README.md](README.md)
