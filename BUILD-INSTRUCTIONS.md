# Build instructions
- Install Android Studio.
- Open PocketLab-Source folder.
- Install SDK Platform 35 when prompted.
- Gradle sync; resolve any prompted SDK setup.
- Run on a device/emulator.
- For APK: Build > Build APK(s). Debug APK is produced under app/build/outputs/apk/debug/.
- For release APK: Build > Generate Signed Bundle/APK and create/keep a signing key securely.

This source archive has not been compiled or validated yet. Test hardware-specific features on actual devices.

## Cloud build from a tablet (GitHub Actions)
1. Create a GitHub repository and upload the contents of this project (including `.github/workflows/android-build.yml`).
2. Open the repository's **Actions** tab. Select **PocketLab Android APK** and tap **Run workflow** if the workflow is not already running.
3. Wait for the run to finish successfully. Open that run, scroll to **Artifacts**, and download `PocketLab-debug-apk`.
4. Extract the artifact and install the APK on your Android device. You may need to allow installing apps from your browser or file manager when Android prompts you.

This produces a debug APK for testing, not a Play Store release. This workflow has not yet been executed; build success is not guaranteed until a run completes.
