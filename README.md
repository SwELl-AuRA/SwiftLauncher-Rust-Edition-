# Swift Launcher — Rust Edition (Android starter)

This is a clean starter project for an Android voxel sandbox prototype with a Rust native core.
It is **not** an official Mojang/Minecraft port and does not contain Minecraft 1.21.6 assets or code.

## Included
- Android app shell (Kotlin)
- Rust native library (JNI) with a small editable voxel-world data model
- Simple block-world renderer and on-screen controls
- Custom mouse cursor overlay; touch input remains supported
- GitHub Actions workflow to build a debug APK for ARMv7 and ARM64
- Gradle and Rust build configuration

## Build APK
The workflow is `.github/workflows/android-apk.yml`.
1. Create a GitHub repository and upload the contents of this folder (not the enclosing ZIP).
2. Push to the `main` branch, or open **Actions** and run **Build Android APK**.
3. Download the `SwiftLauncher-Rust-debug-apk` artifact. It contains `app-debug.apk`.

The APK is a debug build for testing. A release APK requires signing configuration.

## Local build prerequisites
- JDK 17
- Android SDK / Android NDK
- Rust stable
- `cargo-ndk`

Then:
```bash
cargo install cargo-ndk
cargo ndk -t armeabi-v7a -t arm64-v8a -o app/src/main/jniLibs build --release
gradle --no-daemon assembleDebug
```

## Important scope
The current Rust core is a prototype foundation, not a complete Minecraft-compatible engine.
It demonstrates a native Rust world model and connects it to an Android interface. World rendering,
chunk meshing, persistence, multiplayer, sound, inventory, and full game mechanics remain future work.
