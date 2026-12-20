name: Build Mahzoufati APK

on:
  workflow_dispatch:
  push:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'

      - name: Accept Android SDK Licenses
        run: |
          export ANDROID_HOME=/usr/local/lib/android/sdk
          mkdir -p "$ANDROID_HOME/licenses"
          yes | sdkmanager --sdk_root="$ANDROID_HOME" --licenses || true

      - name: Build Debug APK
        run: |
          export ANDROID_HOME=/usr/local/lib/android/sdk
          if [ ! -f ./gradlew ]; then
            gradle wrapper --gradle-version 8.9 --distribution-type bin
            chmod +x ./gradlew
          fi
          ./gradlew assembleDebug --stacktrace

      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: mahzoufati-debug-apk
          path: app/build/outputs/apk/debug/*.apk
