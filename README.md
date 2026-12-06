# DocMind

DocMind is an AI-powered PDF manager for Android. Import PDFs, keep them organized, extract searchable text, read documents, generate summaries, and ask questions about a document from one native app.

Repository: [github.com/Riteshkatke/DocMind](https://github.com/Riteshkatke/DocMind)

## Features

- Import one or more PDF files with Android's system file picker.
- Copy imported documents into private app storage.
- Detect duplicate files using content hashes.
- Extract PDF text in a background WorkManager job.
- Search document titles and extracted page text.
- Read PDFs inside the app.
- Generate AI summaries with important points, takeaways, topics, and keywords.
- Ask questions about a selected PDF using relevant extracted context.
- Store documents, pages, summaries, and chat messages locally with Room.
- Save the AI backend URL and theme settings with DataStore.
- Use a Material 3 Jetpack Compose interface with light and dark themes.

## User flow

```mermaid
flowchart TD
    A[Open DocMind] --> B[Home]
    B --> C[Import PDF]
    C --> D{Duplicate found?}
    D -- Yes --> E[Show duplicate report]
    D -- No --> F[Copy PDF to private storage]
    F --> G[Extract text in background]
    G --> H[Save document and pages in Room]
    H --> I[Open document details]
    I --> J[Read PDF]
    I --> K[Generate summary]
    I --> L[Ask a question]
    K --> M[AI backend]
    L --> M
    M --> N[Save result locally]
    B --> O[Search]
    O --> I
    B --> P[Settings]
    P --> Q[Configure backend URL and theme]
```

More diagrams are available in [`docs/FLOWCHART.md`](docs/FLOWCHART.md).

## Architecture

- `presentation/` — Compose screens and lifecycle-aware ViewModels.
- `navigation/` — Navigation routes for home, search, settings, details, viewer, summary, and chat.
- `domain/` — Repository contracts used by the UI and background work.
- `data/local/` — Room database, entities, and DAOs.
- `data/repository/` — PDF import, private storage, duplicate detection, and persistence coordination.
- `data/utils/` — PDF storage and text extraction helpers.
- `data/worker/` — WorkManager text extraction jobs.
- `data/remote/` — Retrofit AI backend contract and service.
- `data/settings/` — DataStore-backed preferences.
- `di/` — Hilt dependency injection modules.

The detailed technical notes are in [`docs/IMPORTANT.md`](docs/IMPORTANT.md).

## Technology stack

- Kotlin 2.1.21
- Jetpack Compose and Material 3
- Android SDK 36; minimum Android SDK 26
- Room, WorkManager, and DataStore Preferences
- Hilt, Retrofit, OkHttp, and PDFBox Android

## Open and run

1. Open this folder in Android Studio: `C:\Personal\PSW-01\Ongoing\AndriodApp\DocMind`.
2. Allow Gradle sync to finish.
3. Select the `app` run configuration.
4. Select an Android phone or emulator.
5. Click **Run**.

The application ID is `com.docmind`.

## Build a debug APK

From Android Studio, choose **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.

The APK is created at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

In this workspace, the build was also verified with:

```text
..\PasswordManager\gradlew.bat -p . :app:assembleDebug
```

## AI backend contract

Configure a backend URL in **Settings**. The app calls:

```text
POST {backendUrl}/v1/documents/summarize
POST {backendUrl}/v1/documents/ask
```

Example summary request:

```json
{
  "documentTitle": "example.pdf",
  "content": "Extracted document text",
  "mode": "balanced"
}
```

The backend owns all model credentials. Never embed an API key in the Android app or commit secrets to GitHub.

## Security and repository notes

The repository intentionally excludes `local.properties`, `.idea/`, `.gradle/`, and generated `build/` directories. These contain machine-specific paths or generated files and should not be committed.

## Documentation

- [`docs/FLOWCHART.md`](docs/FLOWCHART.md) — application and data-flow diagrams.
- [`docs/IMPORTANT.md`](docs/IMPORTANT.md) — setup, storage, backend, security, release, and troubleshooting notes.
