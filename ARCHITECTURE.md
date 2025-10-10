# Architecture Overview - UI & Backend Integration

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         User Browser                             │
│                      http://localhost:3000                       │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             │ React UI
                             │
┌────────────────────────────▼────────────────────────────────────┐
│                      Vite Dev Server                             │
│                       Port: 3000                                 │
│  ┌────────────────────────────────────────────────────────┐    │
│  │  Proxy Configuration                                    │    │
│  │  /api/* → http://localhost:8080                        │    │
│  └────────────────────────────────────────────────────────┘    │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             │ HTTP Proxy
                             │
┌────────────────────────────▼────────────────────────────────────┐
│                  Spring Boot Application                         │
│                       Port: 8080                                 │
│  ┌────────────────────────────────────────────────────────┐    │
│  │           GeminiController                              │    │
│  │  ┌──────────────────────────────────────────────┐     │    │
│  │  │  POST /api/v1/upload        ✅ INTEGRATED    │     │    │
│  │  │  - Accepts: multipart/form-data              │     │    │
│  │  │  - Returns: FileUploadResponse               │     │    │
│  │  └──────────────────────────────────────────────┘     │    │
│  │  ┌──────────────────────────────────────────────┐     │    │
│  │  │  POST /api/v1/message       ⏳ NOT YET       │     │    │
│  │  │  - Accepts: application/json                 │     │    │
│  │  │  - Returns: MessageResponse                  │     │    │
│  │  └──────────────────────────────────────────────┘     │    │
│  │  ┌──────────────────────────────────────────────┐     │    │
│  │  │  GET /api/v1/health                          │     │    │
│  │  └──────────────────────────────────────────────┘     │    │
│  └────────────────────────────────────────────────────────┘    │
│                             │                                    │
│  ┌────────────────────────────────────────────────────────┐    │
│  │           GeminiService                                 │    │
│  │  - Stores uploaded files                               │    │
│  │  - Communicates with Gemini API                        │    │
│  └────────────────────────────────────────────────────────┘    │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             │ Google GenAI SDK
                             │
┌────────────────────────────▼────────────────────────────────────┐
│                    Google Gemini API                             │
│                   (gemini-2.5-flash)                             │
└──────────────────────────────────────────────────────────────────┘
```

## Data Flow - File Upload

```
┌─────────────┐
│    User     │
└──────┬──────┘
       │
       │ 1. Click "Upload DDL Schema"
       │
┌──────▼──────────────────────────────────────────┐
│  App.jsx - handleUploadDdl()                    │
│  - Creates FormData with file                   │
│  - Sets loading state (isUploading = true)      │
│  - Calls fetch('/api/v1/upload', ...)          │
└──────┬──────────────────────────────────────────┘
       │
       │ 2. POST /api/v1/upload
       │    Content-Type: multipart/form-data
       │
┌──────▼──────────────────────────────────────────┐
│  Vite Proxy                                     │
│  - Forwards to http://localhost:8080/api/v1/... │
└──────┬──────────────────────────────────────────┘
       │
       │ 3. HTTP Request
       │
┌──────▼──────────────────────────────────────────┐
│  GeminiController.uploadFile()                  │
│  - Validates file is not empty                  │
│  - Reads file bytes                             │
│  - Calls GeminiService.storeFile()             │
└──────┬──────────────────────────────────────────┘
       │
       │ 4. Store file
       │
┌──────▼──────────────────────────────────────────┐
│  GeminiService.storeFile()                      │
│  - Stores file content in memory               │
│  - Generates file ID                            │
│  - Returns FileUploadResponse                   │
└──────┬──────────────────────────────────────────┘
       │
       │ 5. JSON Response
       │    { fileName, fileSize, fileId, success }
       │
┌──────▼──────────────────────────────────────────┐
│  App.jsx - Response Handler                     │
│  - Checks response.ok && data.success          │
│  - Sets uploadStatus (success message)          │
│  - OR sets uploadError (error message)          │
│  - Sets isUploading = false                     │
└──────┬──────────────────────────────────────────┘
       │
       │ 6. UI Update
       │
┌──────▼──────────────────────────────────────────┐
│  React Re-render                                │
│  - Shows success/error message                  │
│  - Re-enables upload button                     │
└─────────────────────────────────────────────────┘
```

## Component Structure

```
ui/src/App.jsx
├── State Management
│   ├── ddlFileName (stores uploaded filename)
│   ├── uploadStatus (success message)
│   ├── uploadError (error message)
│   └── isUploading (loading state)
│
├── Event Handlers
│   └── handleUploadDdl(event)
│       ├── Creates FormData
│       ├── Calls /api/v1/upload
│       └── Handles response
│
└── UI Components
    ├── Upload Button (with loading state)
    ├── File Input (hidden)
    ├── Success Message (conditional)
    └── Error Message (conditional)
```

## Key Integration Files

```
Project Root
├── ui/
│   ├── vite.config.js          ✅ Proxy configuration
│   ├── src/
│   │   ├── App.jsx             ✅ Upload integration
│   │   └── App.css             ✅ Status message styles
│   ├── INTEGRATION.md          📚 Integration docs
│   └── package.json
│
├── src/main/java/com/griddynamics/
│   ├── controller/
│   │   └── GeminiController.java    🔌 Upload endpoint
│   ├── service/
│   │   └── GeminiService.java       💾 File storage
│   └── dto/
│       └── FileUploadResponse.java  📦 Response DTO
│
├── README.md                   📚 Main docs
├── QUICK_START.md             🚀 Quick start guide
└── UI_INTEGRATION_SUMMARY.md  📊 Integration summary
```

## Request/Response Format

### Request
```
POST /api/v1/upload HTTP/1.1
Host: localhost:8080
Content-Type: multipart/form-data; boundary=----WebKitFormBoundary

------WebKitFormBoundary
Content-Disposition: form-data; name="file"; filename="schema.ddl"
Content-Type: text/plain

[File content here]
------WebKitFormBoundary--
```

### Response (Success)
```json
{
  "fileName": "company_employee_schema.ddl",
  "fileSize": 2345,
  "contentType": "text/plain",
  "fileId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "success": true
}
```

### Response (Error)
```json
{
  "error": "File is empty",
  "success": false
}
```

## Technology Stack

### Frontend
- **Framework**: React 18
- **Build Tool**: Vite 7
- **HTTP Client**: Native Fetch API
- **Styling**: CSS3

### Backend
- **Framework**: Spring Boot 3.2.0
- **Language**: Java 21
- **File Handling**: Spring MultipartFile
- **API**: Google GenAI Java SDK 1.20.0

## Security Considerations

1. **CORS**: Handled by Vite proxy in development
2. **File Size**: Limited to 10MB in application.properties
3. **File Types**: UI accepts only .sql and .json
4. **Validation**: Backend validates file is not empty
5. **Error Handling**: Errors don't expose sensitive information

## Performance Notes

- File reading is synchronous on backend
- UI shows loading state during upload
- No progress tracking for large files (future enhancement)
- Files stored in memory (not persisted to disk)

