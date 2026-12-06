# Important project documentation

## Project identity

- Application ID: `com.docmind`
- Minimum Android version: API 26
- Target and compile SDK: 36
- Version: `1.0.0` / version code `1`
- Main activity: `com.docmind.MainActivity`

## First-time setup

1. Install Android Studio with Android SDK 36 and a Java 17-compatible JDK.
2. Clone the repository from GitHub.
3. Open the repository root in Android Studio.
4. Allow Gradle to sync and download dependencies.
5. Create or select an emulator with API 26 or higher, or connect an Android phone with USB debugging enabled.
6. Run the `app` configuration.

Do not copy `local.properties` from another computer. Android Studio generates it for the local SDK installation.

## Data and storage behavior

- PDFs are copied into the app's private files area.
- Room stores document metadata, extracted page text, and chat messages.
- WorkManager performs text extraction away from the main UI thread.
- Duplicate detection uses a content hash.
- Removing the app removes its private files and local database unless Android backup restores them.

## AI integration

The app calls the backend URL saved in Settings:

```text
POST /v1/documents/summarize
POST /v1/documents/ask
```

The app sends document title and extracted context. Keep provider API keys, authentication, rate limits, and model selection on the backend. Use HTTPS for any non-local backend.

If the backend URL is empty, summary and chat actions show a configuration error instead of making a request.

## Build and test

Android Studio:

- **Build → Make Project** checks compilation.
- **Build → Build APK(s)** creates the debug APK.
- **Run → Run 'app'** installs and launches on the selected device.

Workspace command:

```text
..\PasswordManager\gradlew.bat -p . :app:assembleDebug
```

Output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Release checklist

- Configure a release signing key outside the repository.
- Keep keystore files and passwords out of GitHub.
- Confirm the backend uses HTTPS and authentication.
- Test PDF import, duplicate detection, extraction, search, viewer, summary, chat, and settings.
- Build a signed release APK or Android App Bundle.
- Verify the release on a physical Android phone.
- Upload the APK or AAB as a GitHub Release asset rather than committing generated build output.

## Troubleshooting

### Gradle sync fails

Confirm Android Studio is using Java 17 and that Android SDK 36 is installed. Delete only the local `.gradle` cache if Android Studio reports a corrupted dependency cache, then sync again.

### AI summary or chat fails

Check the backend URL in Settings, confirm the two endpoint paths, inspect backend logs, and verify the phone or emulator has network access.

### PDFs do not appear after import

Wait for the extraction worker to finish. Check that the selected file is a readable PDF and that the device has enough private storage.

### GitHub upload does not include APK

This is expected. Generated `build/` output is ignored. Upload the APK from `app/build/outputs/apk/debug/app-debug.apk` as a GitHub Release asset.
