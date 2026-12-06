# DocMind flow charts

These diagrams describe the main user journey and the internal data flow.

## Main user journey

```mermaid
flowchart TD
    Start([Launch app]) --> Home[Home screen]
    Home --> Import[Select PDF files]
    Import --> Validate[Read metadata and calculate hash]
    Validate --> Duplicate{Already imported?}
    Duplicate -- Yes --> Report[Return duplicate report]
    Duplicate -- No --> Store[Copy file to private app storage]
    Store --> Queue[Queue text extraction work]
    Queue --> Extract[Extract text page by page]
    Extract --> Persist[Persist document and pages]
    Persist --> Details[Document details]
    Details --> Viewer[PDF viewer]
    Details --> Summary[Summary screen]
    Details --> Chat[Document chat]
    Summary --> Backend[Configured AI backend]
    Chat --> Backend
    Backend --> Save[Save result locally]
    Save --> Details
    Home --> Search[Search documents]
    Search --> Details
    Home --> Settings[Settings]
    Settings --> Preferences[Save theme and backend URL]
```

## Internal architecture

```mermaid
flowchart LR
    UI[Compose screens] --> VM[ViewModels]
    VM --> Repo[DocumentRepository]
    VM --> AI[AiService]
    VM --> Settings[SettingsRepository]
    Repo --> Room[(Room database)]
    Repo --> Files[Private PDF storage]
    Repo --> Work[WorkManager]
    Work --> Extractor[PdfTextExtractor]
    Extractor --> Room
    AI --> Retrofit[Retrofit / OkHttp]
    Retrofit --> Backend[(AI backend)]
    Settings --> DataStore[(DataStore Preferences)]
```

## Import and extraction sequence

```mermaid
sequenceDiagram
    participant User
    participant Home as HomeScreen
    participant Repo as DocumentRepository
    participant Storage as Private storage
    participant Work as WorkManager
    participant DB as Room

    User->>Home: Choose PDF files
    Home->>Repo: importDocuments(uris)
    Repo->>Repo: Calculate SHA-256 hash
    alt Duplicate file
        Repo-->>Home: ImportReport with duplicate
    else New file
        Repo->>Storage: Copy PDF
        Repo->>DB: Insert document record
        Repo->>Work: Enqueue extraction job
        Work->>Storage: Read PDF
        Work->>DB: Save extracted pages
        Work-->>Home: Update progress/status
    end
```
