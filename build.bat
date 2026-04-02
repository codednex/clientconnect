@echo off
REM ClientConnect Build Wrapper - Windows
REM Usage: build.bat [module] [task]
REM Examples:
REM   build.bat             - Build all
REM   build.bat mod         - Build mod only
REM   build.bat plugin      - Build plugin only
REM   build.bat all clean   - Clean all builds

if "%1"=="" goto build_all
if "%1"=="mod" goto build_mod
if "%1"=="plugin" goto build_plugin
if "%1"=="all" goto build_all
if "%1"=="clean" goto clean_all
if "%1"=="help" goto show_help
if "%1"=="test" goto run_tests

:show_help
echo.
echo ClientConnect Build Script (Windows)
echo.
echo Usage: build.bat [command] [options]
echo.
echo Commands:
echo   (none)            Build all modules
echo   mod               Build client mod only
echo   plugin            Build server plugin only
echo   all               Build all modules (same as none)
echo   clean             Clean all builds
echo   test              Run all tests
echo   help              Show this help message
echo.
echo Examples:
echo   build.bat               - Build everything
echo   build.bat mod           - Build mod and dependencies
echo   build.bat plugin clean  - Clean plugin and rebuild
echo.
goto end

:build_all
echo.
echo ===================================
echo Building ALL ClientConnect modules
echo ===================================
echo.
call gradlew.bat build
if %ERRORLEVEL% NEQ 0 (
    echo Build failed!
    exit /b 1
)
echo.
echo Build complete! JAR files in:
echo   - mod/build/libs/
echo   - plugin/build/libs/
goto end

:build_mod
echo.
echo ===================================
echo Building ClientConnect MOD
echo ===================================
echo.
call gradlew.bat :mod:build
if %ERRORLEVEL% NEQ 0 (
    echo Build failed!
    exit /b 1
)
echo.
echo Mod built! JAR file in: mod/build/libs/
goto end

:build_plugin
echo.
echo ===================================
echo Building ClientConnect PLUGIN
echo ===================================
echo.
call gradlew.bat :plugin:build
if %ERRORLEVEL% NEQ 0 (
    echo Build failed!
    exit /b 1
)
echo.
echo Plugin built! JAR file in: plugin/build/libs/
goto end

:clean_all
echo.
echo ===================================
echo Cleaning all builds
echo ===================================
echo.
call gradlew.bat clean
echo Clean complete!
goto end

:run_tests
echo.
echo ===================================
echo Running tests
echo ===================================
echo.
call gradlew.bat test
goto end

:end
echo.
