# Finance Tracker Mobile App Setup Guide

## Prerequisites

Before setting up the Finance Tracker Mobile App, ensure you have the following installed:

- Flutter SDK (latest stable version)
- Dart SDK (comes with Flutter)
- Android Studio or Xcode (depending on platform)
- Android SDK (for Android) or iOS SDK (for iOS)
- Git
- A code editor (VS Code recommended)

## Installation

### 1. Clone the Repository
```bash
git clone https://github.com/finance-tracker/finance-tracker-mobile.git
cd finance-tracker-mobile
```

### 2. Install Dependencies
```bash
flutter pub get
```

### 3. Set Up Environment Variables
Create a `.env` file in the root directory with the following variables:

```env
API_BASE_URL=https://api.finance-tracker.com
ML_SERVICE_URL=https://ml.finance-tracker.com
ENVIRONMENT=development
```

### 4. Platform-Specific Setup

#### Android
- Open the project in Android Studio
- Make sure your Android SDK is up to date
- Configure your device or emulator

#### iOS
- Navigate to the `ios` folder and run:
```bash
cd ios
pod install
```
- Open the `.xcworkspace` file in Xcode

## Running the Application

### Development Mode
```bash
flutter run
```

### Release Mode
```bash
flutter run --release
```

## Building the Application

### APK (Android)
```bash
flutter build apk
```

### IPA (iOS)
```bash
flutter build ios
```

## Testing

Run all tests:
```bash
flutter test
```

Run widget tests:
```bash
flutter test --coverage
```

## Code Generation

Generate code for models, services, etc.:
```bash
flutter packages pub run build_runner build
```

To watch for changes and regenerate automatically:
```bash
flutter packages pub run build_runner watch
```

## Troubleshooting

### Common Issues

1. **Dependencies not resolving**: Run `flutter clean` followed by `flutter pub get`
2. **Platform-specific build errors**: Check that your platform SDKs are up to date
3. **Plugin errors**: Ensure all plugins are compatible with your Flutter version

### Getting Help

Join our community Discord or submit an issue on GitHub if you encounter problems not covered in this guide.