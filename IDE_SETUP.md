# IDE Setup Instructions

## IntelliJ IDEA (Recommended)

### Prerequisites
- IntelliJ IDEA 2023.1 or later
- Java 17+ JDK installed
- Kotlin plugin (built-in)

### Setup Steps

1. **Open Project**
   - File → Open → Select ClientConnect folder
   - IntelliJ will auto-detect it's a Gradle project

2. **Configure JDK**
   - File → Project Structure → Project
   - Set Project SDK to Java 17+
   - Click "Apply"

3. **Wait for Gradle Sync**
   - IntelliJ will automatically download dependencies
   - This may take 2-5 minutes on first load

4. **Configure Run/Debug**
   - Open build.gradle.kts files
   - Click "Load Gradle Changes" when prompted

5. **Build & Test**
   - Build → Build Project
   - View → Tool Windows → Gradle
   - Double-click "build" task to build

### Useful Keyboard Shortcuts
- `Shift+Ctrl+A` - Find action
- `Ctrl+B` - Go to definition
- `Shift+Ctrl+R` - Run
- `Shift+Ctrl+D` - Debug
- `Ctrl+Space` - Code completion

### Running from IDE

**Build All:**
- View → Tool Windows → Gradle
- Tasks → build → double-click "build"

**Build Specific:**
- Right-click `:mod` or `:plugin` folder
- Select "Build Module"

**Run Tests:**
- Run → Run...
- Select "Gradle" → "All Tests"

## Visual Studio Code

### Prerequisites
- VS Code 1.70+
- Extension Pack for Java (Extension ID: vscjava.vscode-java-pack)
- Gradle for Java (Extension ID: vscjava.vscode-gradle)

### Setup Steps

1. **Install Extensions**
   - Open Extensions (Ctrl+Shift+X)
   - Search for "Extension Pack for Java"
   - Install all recommended extensions

2. **Open Workspace**
   - File → Open Folder
   - Select ClientConnect directory

3. **Configure Java**
   - Ctrl+Shift+P → "Java: Configure Java Runtime"
   - Select Java 17+

4. **Gradle Setup**
   - Ctrl+Shift+P → "Gradle: Refresh"
   - Wait for indexing to complete

### Building in VS Code

1. **Open Gradle Explorer**
   - Click Gradle icon in sidebar

2. **Run Tasks**
   - Expand "Tasks"
   - Double-click task to run

3. **View Build Output**
   - Terminal → Show Terminal
   - Select "Gradle" tab

## Eclipse IDE

### Prerequisites
- Eclipse 2023-03+
- Buildship Gradle Integration plugin

### Setup Steps

1. **Import Gradle Project**
   - File → Import
   - Gradle → Existing Gradle Project
   - Browse to ClientConnect folder
   - Finish

2. **Configure JDK**
   - Window → Preferences → Java → Compiler
   - Set "Compiler compliance level" to 17+

3. **Wait for Workspace Build**
   - May take 1-3 minutes

### Building in Eclipse

- Right-click project → Run As → Gradle Build
- Set task: "build"

## Command Line

### Prerequisites
- JDK 17+
- Gradle 7.0+ or use included wrapper

### Building

```bash
# Build all
./gradlew build

# Build specific module
./gradlew :mod:build
./gradlew :plugin:build

# Clean
./gradlew clean

# Run tests
./gradlew test

# View dependencies
./gradlew dependencies
```

### Create IDE Project Files (Optional)

```bash
# IntelliJ
./gradlew idea

# Eclipse
./gradlew eclipse

# VS Code (Java Extension Pack)
./gradlew vscode
```

## Troubleshooting

### "Java 17+ not found"
```bash
# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-17
gradlew build

# Linux/Mac
export JAVA_HOME=/usr/libexec/java_home -v 17
./gradlew build
```

### "Gradle sync failed"
1. Delete `.gradle` folder
2. Invalidate IDE caches
3. Reopen project

### "Kotlin not recognized"
- IntelliJ: Run → Run Gradle Task → build
- Complete sync, may take 5 minutes
- Restart IDE if persists

### "Cannot find Minecraft classes"
- The project doesn't include client Minecraft sources (expected)
- Compilation still works as dependencies are resolved
- This is normal for Fabric development

## Project Structure in IDE

```
ClientConnect/
├── mod/
│   ├── src/main/kotlin/          ← Mod source code
│   ├── src/main/resources/       ← fabric.mod.json
│   ├── src/test/                 ← Mod tests
│   └── build.gradle.kts          ← Mod config
│
├── plugin/
│   ├── src/main/kotlin/          ← Plugin source code
│   ├── src/main/resources/       ← plugin.yml
│   ├── src/test/                 ← Plugin tests
│   └── build.gradle.kts          ← Plugin config
│
├── build.gradle.kts              ← Root config
├── settings.gradle.kts           ← Project settings
└── gradle/                        ← Gradle wrapper
```

## Developer Extensions

### IntelliJ IDEA

**Recommended Extensions:**
- Kotlin plugin (built-in)
- Gradle plugin (built-in)
- Save Actions
- SonarLint
- Checkstyle-IDEA

**Install:** Preferences → Plugins → Marketplace

### VS Code

**Recommended Extensions:**
- Extension Pack for Java
- Gradle for Java
- GitLens
- Thunder Client (for API testing)
- Kotlin Language

**Install:** Extensions → Search → Install

## Docker Development (Optional)

Build and test in isolated environment:

```dockerfile
FROM gradle:7.6-jdk17
WORKDIR /project
COPY . .
RUN gradle build
```

Build Docker image:
```bash
docker build -t clientconnect-dev .
docker run -it clientconnect-dev bash
```

## Debugging

### Client Mod Debug

1. In IDE, set breakpoints
2. Right-click mod → Debug As → Gradle Build
3. Configure Minecraft launch profile
4. Run with `-agentlib:jdwp` JVM argument

### Server Plugin Debug

1. Set breakpoints in plugin code
2. Run Paper server with debugger enabled
3. Attach IDE debugger to localhost:5005

## Notes

- Project uses Gradle wrapper so no separate Gradle install needed
- IDE will auto-download all dependencies (~500MB)
- Build times: ~30s first build, ~5s incremental
- Tests automatically run during build
