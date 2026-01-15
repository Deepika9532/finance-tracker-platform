#!/bin/bash

# build_release.sh
# Script to build release versions of the Finance Tracker Mobile App

# Default platform
PLATFORM="both"
BUILD_NUMBER=1

# Parse command-line arguments
while [[ $# -gt 0 ]]; do
  case $1 in
    -p|--platform)
      PLATFORM="$2"
      shift 2
      ;;
    -b|--build-number)
      BUILD_NUMBER="$2"
      shift 2
      ;;
    -h|--help)
      echo "Usage: $0 [-p|--platform android|ios|both] [-b|--build-number BUILD_NUMBER]"
      echo "Default platform: both"
      echo "Default build number: 1"
      exit 0
      ;;
    *)
      echo "Unknown option: $1"
      echo "Use -h or --help for usage information"
      exit 1
      ;;
  esac
done

echo "Building release version for platform: $PLATFORM with build number: $BUILD_NUMBER"

# Navigate to the project root
cd "$(dirname "$0")/.." || exit

# Check if flutter command is available
if ! command -v flutter &> /dev/null; then
    echo "Flutter is not installed or not in PATH"
    exit 1
fi

# Function to update build number in pubspec.yaml
update_build_number() {
    local new_build_number=$1
    echo "Updating build number to $new_build_number in pubspec.yaml"
    
    # Create a temporary file
    temp_file=$(mktemp)
    
    # Update the build number in pubspec.yaml
    sed "s/\(version: [0-9]*\.[0-9]*\.[0-9]*+\)[0-9]*$/\1$new_build_number/" pubspec.yaml > "$temp_file"
    mv "$temp_file" pubspec.yaml
}

# Update build number
update_build_number $BUILD_NUMBER

# Build for specified platform(s)
case $PLATFORM in
  "android")
    echo "Building Android release..."
    flutter build apk --release
    
    if [ $? -eq 0 ]; then
        echo "Android APK built successfully at build/app/outputs/flutter-apk/"
    else
        echo "Android build failed!"
        exit 1
    fi
    
    # Also build app bundle
    flutter build appbundle --release
    
    if [ $? -eq 0 ]; then
        echo "Android App Bundle built successfully at build/app/outputs/bundle/"
    else
        echo "Android App Bundle build failed!"
        exit 1
    fi
    ;;
  "ios")
    echo "Building iOS release..."
    flutter build ios --release --no-codesign
    
    if [ $? -eq 0 ]; then
        echo "iOS build completed successfully at build/ios/"
    else
        echo "iOS build failed!"
        exit 1
    fi
    ;;
  "both")
    echo "Building Android release..."
    flutter build apk --release
    
    if [ $? -eq 0 ]; then
        echo "Android APK built successfully at build/app/outputs/flutter-apk/"
    else
        echo "Android build failed!"
        exit 1
    fi
    
    # Also build Android app bundle
    flutter build appbundle --release
    
    if [ $? -eq 0 ]; then
        echo "Android App Bundle built successfully at build/app/outputs/bundle/"
    else
        echo "Android App Bundle build failed!"
        exit 1
    fi
    
    echo "Building iOS release..."
    flutter build ios --release --no-codesign
    
    if [ $? -eq 0 ]; then
        echo "iOS build completed successfully at build/ios/"
    else
        echo "iOS build failed!"
        exit 1
    fi
    ;;
  *)
    echo "Invalid platform: $PLATFORM. Use android, ios, or both."
    exit 1
    ;;
esac

echo "Build process completed successfully at $(date)"
echo "Remember to sign the iOS app before submitting to App Store"