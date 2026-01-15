# Finance Tracker Mobile App Deployment Guide

## Overview

This document provides comprehensive instructions for deploying the Finance Tracker Mobile App to various platforms and environments. The deployment process involves building the app for release, signing the binaries, and publishing to respective app stores.

## Prerequisites

Before deploying the application, ensure you have:

- Valid developer accounts for target platforms (Google Play Console, Apple App Store Connect)
- Properly configured signing keys/certificates
- Updated app version and build numbers
- Completed testing and QA processes
- Legal compliance (privacy policy, terms of service)
- Proper app store descriptions and screenshots

## Build Process

### 1. Prepare for Release

Update version information in `pubspec.yaml`:

```yaml
version: 1.2.3+4  # Major.Minor.Patch+BuildNumber
```

### 2. Code Preparation

- Remove debug logs and print statements
- Verify analytics and crash reporting are active
- Update privacy policy and terms of service links
- Finalize app store descriptions and metadata
- Prepare promotional screenshots and videos

## Platform-Specific Deployment

### Android Deployment

#### 1. Generate Signed APK/AAB

**For APK (Direct Installation)**:
```bash
flutter build apk --release
```

**For App Bundle (Google Play Store)**:
```bash
flutter build appbundle --release
```

#### 2. Keystore Configuration

Create or configure your keystore file:

```bash
keytool -genkey -v -keystore ~/upload-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```

Add to `android/key.properties`:
```
storePassword=your-store-password
keyPassword=your-key-password
keyAlias=upload
storeFile=../app/upload-keystore.jks
```

Update `android/app/build.gradle`:
```gradle
android {
    signingConfigs {
        release {
            keyAlias keystoreProperties['keyAlias']
            keyPassword keystoreProperties['keyPassword']
            storeFile keystoreProperties['storeFile'] ? file(keystoreProperties['storeFile']) : null
            storePassword keystoreProperties['storePassword']
        }
    }
    buildTypes {
        release {
            signingConfig signingConfigs.release
        }
    }
}
```

#### 3. Upload to Google Play Console

1. Access [Google Play Console](https://play.google.com/console/)
2. Create a new release or update existing
3. Upload the app bundle (`.aab` file)
4. Complete app store listing:
   - Title and description
   - Screenshots and feature graphics
   - Categories and content rating
   - Pricing and distribution
5. Roll out to production or internal testing

### iOS Deployment

#### 1. Generate IPA

```bash
flutter build ios --release
```

#### 2. Certificate and Provisioning Profile Setup

1. Access [Apple Developer Portal](https://developer.apple.com/account/)
2. Create or update certificates:
   - iOS Distribution certificate
   - Push Notification certificate (if applicable)
3. Create or update provisioning profiles:
   - App Store distribution profile
   - Ad Hoc distribution profile (for testing)

#### 3. Archive and Upload

1. Open iOS project in Xcode:
```bash
open ios/Runner.xcworkspace
```

2. Select Generic iOS Device or connected device
3. Product → Archive
4. Validate archive in Organizer
5. Upload to App Store Connect

#### 4. Submit to App Store

1. Access [App Store Connect](https://appstoreconnect.apple.com/)
2. Create new version or update existing
3. Upload build from Xcode Organizer
4. Complete app store listing:
   - App information
   - Screenshots for all device sizes
   - Privacy policy URL
   - Support information
5. Submit for review

## Automated Deployment

### CI/CD Pipeline Setup

Example GitHub Actions workflow for automated deployment:

```yaml
name: Deploy to App Stores

on:
  push:
    tags:
      - 'v*.*.*'

jobs:
  build-and-deploy-android:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - uses: actions/setup-java@v3
        with:
          java-version: '11'
          distribution: 'temurin'
          
      - uses: subosito/flutter-action@v2
        with:
          flutter-version: '3.7.0'
          
      - name: Decrypt Keystore
        run: |
          echo "${{ secrets.KEYSTORE_BASE64 }}" | base64 -di > android/app/upload-keystore.jks
          
      - name: Create key.properties
        run: |
          echo "${{ secrets.KEY_PROPERTIES }}" > android/key.properties
          
      - name: Get dependencies
        run: flutter pub get
        
      - name: Run tests
        run: flutter test
        
      - name: Build app bundle
        run: flutter build appbundle --release
        
      - name: Deploy to Google Play
        uses: r0adkll/upload-google-play@v1
        with:
          serviceAccountJsonPlainText: ${{ secrets.SERVICE_ACCOUNT_JSON }}
          packageName: com.finance_tracker.mobile
          releaseFiles: app/build/outputs/bundle/release/app-release.aab
          track: internal
          status: completed

  build-and-deploy-ios:
    runs-on: macos-latest
    steps:
      - uses: actions/checkout@v3
      
      - uses: subosito/flutter-action@v2
        with:
          flutter-version: '3.7.0'
          
      - name: Setup iOS code signing
        uses: apple-actions/import-codesign-certs@v1
        with:
          p12-file-base64: ${{ secrets.CERTIFICATES_P12 }}
          p12-password: ${{ secrets.CERTIFICATES_P12_PASSWORD }}
          
      - name: Install dependencies
        run: flutter pub get
        
      - name: Build iOS
        run: flutter build ios --release --no-codesign
        
      - name: Create IPA using xcodebuild
        run: |
          xcodebuild -exportArchive \
            -archivePath "ios/Runner.xcarchive" \
            -exportOptionsPlist "ios/ExportOptions.plist" \
            -exportPath "export"
            
      - name: Upload to TestFlight
        uses: apple-actions/upload-testflight-build@v1
        with:
          app-path: export/Runner.ipa
          issuer-id: ${{ secrets.APPSTORE_ISSUER_ID }}
          api-key-id: ${{ secrets.APPSTORE_API_KEY_ID }}
          api-private-key: ${{ secrets.APPSTORE_API_PRIVATE_KEY }}
```

### Environment Variables

Required secrets for CI/CD deployment:

**Android**:
- `KEYSTORE_BASE64`: Base64 encoded keystore file
- `KEY_PROPERTIES`: Content of key.properties file
- `SERVICE_ACCOUNT_JSON`: Google Play service account JSON

**iOS**:
- `CERTIFICATES_P12`: Base64 encoded certificates P12 file
- `CERTIFICATES_P12_PASSWORD`: Password for certificates
- `APPSTORE_ISSUER_ID`: App Store Connect API issuer ID
- `APPSTORE_API_KEY_ID`: App Store Connect API key ID
- `APPSTORE_API_PRIVATE_KEY`: App Store Connect API private key

## Version Management

### Semantic Versioning

Follow semantic versioning principles:
- Major: Breaking changes
- Minor: New features (backward compatible)
- Patch: Bug fixes (backward compatible)
- Build: Internal build numbers

### Version Updates

Automated version bumping script example:

```bash
#!/bin/bash
# scripts/bump_version.sh

VERSION_TYPE=$1
CURRENT_VERSION=$(grep 'version:' pubspec.yaml | cut -d ' ' -f 2 | cut -d '+' -f 1)
BUILD_NUMBER=$(grep 'version:' pubspec.yaml | cut -d '+' -f 2)

IFS='.' read -ra VERSION_PARTS <<< "$CURRENT_VERSION"

case $VERSION_TYPE in
  "major")
    NEW_VERSION="$((VERSION_PARTS[0] + 1)).0.0"
    ;;
  "minor")
    NEW_VERSION="${VERSION_PARTS[0]}.$((VERSION_PARTS[1] + 1)).0"
    ;;
  "patch")
    NEW_VERSION="${VERSION_PARTS[0]}.${VERSION_PARTS[1]}.$((VERSION_PARTS[2] + 1))"
    ;;
  *)
    echo "Usage: $0 {major|minor|patch}"
    exit 1
    ;;
esac

NEW_BUILD=$((BUILD_NUMBER + 1))

sed -i.bak "s/version: $CURRENT_VERSION+$BUILD_NUMBER/version: $NEW_VERSION+$NEW_BUILD/" pubspec.yaml
rm pubspec.yaml.bak

echo "Version bumped from $CURRENT_VERSION+$BUILD_NUMBER to $NEW_VERSION+$NEW_BUILD"
```

## Pre-Launch Checklist

### Functionality
- [ ] All features working as expected
- [ ] Offline functionality verified
- [ ] Sync functionality tested
- [ ] Authentication flows verified
- [ ] Payment processing (if applicable) tested

### Performance
- [ ] App starts within 3 seconds
- [ ] Scrolling is smooth (60fps)
- [ ] No memory leaks identified
- [ ] Battery usage optimized
- [ ] Network usage optimized

### Compatibility
- [ ] Tested on minimum supported OS versions
- [ ] Works on various screen sizes
- [ ] Orientation changes handled properly
- [ ] Different device capabilities supported

### Security
- [ ] Sensitive data stored securely
- [ ] Network communication encrypted
- [ ] Authentication properly implemented
- [ ] Permissions used appropriately
- [ ] No hardcoded secrets in code

### Legal & Compliance
- [ ] Privacy policy updated
- [ ] Terms of service updated
- [ ] GDPR/CCPA compliance verified
- [ ] Appropriate age ratings selected
- [ ] Content guidelines followed

## Post-Deployment Monitoring

### Crash Reporting
- Firebase Crashlytics
- Sentry
- App Store Connect crash reports

### Analytics
- User engagement metrics
- Feature usage statistics
- Performance monitoring
- Revenue tracking

### User Feedback
- Monitor app store reviews
- Respond to user feedback
- Track support tickets
- Collect feature requests

## Rollback Procedures

### Android Rollback
1. Access Google Play Console
2. Go to "Releases" section
3. Select "Rollback" option
4. Confirm rollback to previous version

### iOS Rollback
1. Contact Apple Developer Support
2. Submit request for emergency rejection
3. Prepare updated binary if needed
4. Re-submit with fix

## Troubleshooting Common Issues

### Build Failures
- Verify signing configurations
- Check dependency versions
- Clean build artifacts: `flutter clean`
- Update platform-specific SDKs

### Store Rejection
- Review app store guidelines
- Address specific rejection reasons
- Update app metadata if needed
- Resubmit with fixes

### Performance Issues
- Profile with Flutter DevTools
- Check for memory leaks
- Optimize image loading
- Reduce unnecessary rebuilds