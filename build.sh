#!/bin/bash

# ClientConnect Build Wrapper - Unix/Linux/macOS
# Usage: ./build.sh [module] [task]
# Examples:
#   ./build.sh             - Build all
#   ./build.sh mod         - Build mod only
#   ./build.sh plugin      - Build plugin only
#   ./build.sh all clean   - Clean all builds

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

show_help() {
    echo -e "${BLUE}"
    echo "ClientConnect Build Script (Unix/Linux/macOS)"
    echo -e "${NC}"
    echo ""
    echo "Usage: ./build.sh [command] [options]"
    echo ""
    echo "Commands:"
    echo "  (none)            Build all modules"
    echo "  mod               Build client mod only"
    echo "  plugin            Build server plugin only"
    echo "  all               Build all modules (same as none)"
    echo "  clean             Clean all builds"
    echo "  test              Run all tests"
    echo "  help              Show this help message"
    echo ""
    echo "Examples:"
    echo "  ./build.sh               - Build everything"
    echo "  ./build.sh mod           - Build mod and dependencies"
    echo "  ./build.sh plugin clean  - Clean plugin and rebuild"
    echo ""
}

build_all() {
    echo -e "${BLUE}"
    echo "==================================="
    echo "Building ALL ClientConnect modules"
    echo "===================================${NC}"
    echo ""
    
    chmod +x gradlew
    ./gradlew build
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}"
        echo "Build complete! JAR files in:"
        echo "  - mod/build/libs/"
        echo "  - plugin/build/libs/"
        echo -e "${NC}"
    else
        echo -e "${RED}Build failed!${NC}"
        exit 1
    fi
}

build_mod() {
    echo -e "${BLUE}"
    echo "==================================="
    echo "Building ClientConnect MOD"
    echo "===================================${NC}"
    echo ""
    
    chmod +x gradlew
    ./gradlew :mod:build
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}"
        echo "Mod built! JAR file in: mod/build/libs/"
        echo -e "${NC}"
    else
        echo -e "${RED}Build failed!${NC}"
        exit 1
    fi
}

build_plugin() {
    echo -e "${BLUE}"
    echo "==================================="
    echo "Building ClientConnect PLUGIN"
    echo "===================================${NC}"
    echo ""
    
    chmod +x gradlew
    ./gradlew :plugin:build
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}"
        echo "Plugin built! JAR file in: plugin/build/libs/"
        echo -e "${NC}"
    else
        echo -e "${RED}Build failed!${NC}"
        exit 1
    fi
}

clean_all() {
    echo -e "${BLUE}"
    echo "==================================="
    echo "Cleaning all builds"
    echo "===================================${NC}"
    echo ""
    
    chmod +x gradlew
    ./gradlew clean
    
    echo -e "${GREEN}Clean complete!${NC}"
}

run_tests() {
    echo -e "${BLUE}"
    echo "==================================="
    echo "Running tests"
    echo "===================================${NC}"
    echo ""
    
    chmod +x gradlew
    ./gradlew test
}

# Default command if no arguments
if [ $# -eq 0 ]; then
    build_all
    exit 0
fi

case "$1" in
    mod)
        build_mod
        ;;
    plugin)
        build_plugin
        ;;
    all)
        build_all
        ;;
    clean)
        clean_all
        ;;
    test)
        run_tests
        ;;
    help)
        show_help
        ;;
    *)
        echo -e "${RED}Unknown command: $1${NC}"
        show_help
        exit 1
        ;;
esac
