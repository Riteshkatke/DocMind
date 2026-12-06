# DocMind

DocMind is a native Kotlin + Jetpack Compose PDF manager built around the idea that every PDF has a story worth surfacing.

## Architecture

- `presentation/` contains Compose screens and lifecycle-aware ViewModels.
- `domain/` contains repository contracts and import models.
- `data/local/` contains Room entities and DAOs for documents, extracted pages, and chats.
- `data/repository/` coordinates SAF imports, private app storage, duplicate hashing, and Room.
- `data/worker/` runs PDF text extraction with WorkManager so large files do not block the UI.
- `data/remote/` contains a provider-neutral Retrofit AI contract. The app never embeds an API key.
- `data/settings/` stores theme and backend configuration with DataStore.
- `di/` provides Room, Retrofit, Hilt, and repository dependencies.

## Build

Open this folder in Android Studio and use the bundled Android SDK. The workspace build was verified with:

```text
..\PasswordManager\gradlew.bat :app:assembleDebug
```

The generated debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## AI backend contract

Configure a backend URL in Settings. DocMind expects:

- `POST /v1/documents/summarize`
- `POST /v1/documents/ask`

The client sends document title plus extracted context. Credentials belong on the backend, never in the APK.
