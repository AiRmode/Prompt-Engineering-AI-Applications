# Gemini LLM Service

A Spring Boot web application that provides REST APIs for communicating with Google's Gemini LLM (gemini-2.5-flash) and handling file uploads for context.

## Features

- **Message API**: Send prompts to Gemini LLM with optional context
- **File Upload API**: Upload files to be used as context for LLM requests
- **Web UI**: Modern React-based UI for interacting with the service
- **Integration Tests**: Comprehensive test coverage for all APIs
- **JSON Request/Response**: All APIs use JSON format
- **Validation**: Input validation for requests
- **Error Handling**: Proper error responses

## Prerequisites

- Java 21
- Maven 3.6+
- Node.js 14+ (for UI)
- Google API Key (for Gemini Developer API) or Google Cloud credentials (for Vertex AI)

## Setup

### 1. Environment Configuration

For **Gemini Developer API** (recommended for development):
```bash
export GOOGLE_API_KEY=your_api_key_here
```

For **Vertex AI** (for production):
```bash
export GOOGLE_CLOUD_PROJECT=your_project_id
export GOOGLE_CLOUD_LOCATION=your_location
export GOOGLE_GENAI_USE_VERTEXAI=true
```

### 2. Build and Run

#### Backend

```bash
# Build the application
mvn clean compile

# Run the application
mvn spring-boot:run

# Or build and run the JAR
mvn clean package
java -jar target/gemini-llm-service-1.0-SNAPSHOT.jar
```

The application will start on port 8080.

#### UI

```bash
# Navigate to the UI directory
cd ui

# Install dependencies (first time only)
npm install

# Start the development server
npm run dev
```

The UI will start on port 3000 and automatically proxy API requests to the backend on port 8080.

For more details on the UI integration, see [ui/INTEGRATION.md](ui/INTEGRATION.md).

## API Endpoints

### 1. Send Message to LLM

**POST** `/api/v1/message`

Send a prompt to the Gemini LLM with optional context.

**Request Body:**
```json
{
  "prompt": "What is the capital of France?",
  "context": "Geography context: This is about European capitals."
}
```

**Response:**
```json
{
  "response": "The capital of France is Paris.",
  "model": "gemini-2.5-flash",
  "success": true
}
```

**Error Response:**
```json
{
  "error": "Error generating content: ...",
  "success": false
}
```

### 2. Upload File

**POST** `/api/v1/upload`

Upload a file to be used as context for LLM requests.

**Request:** Multipart form data with `file` parameter

**Response:**
```json
{
  "fileName": "document.txt",
  "fileSize": 1024,
  "contentType": "text/plain",
  "fileId": "uuid-file-id",
  "success": true
}
```

### 3. Health Check

**GET** `/api/v1/health`

Check if the service is running.

**Response:** `"Service is running"`

## Testing

### Run All Tests
```bash
mvn test
```

### Run Integration Tests Only
```bash
mvn test -Dtest="*IntegrationTest"
```

### Test Coverage
The application includes comprehensive integration tests covering:
- Message API with various scenarios
- File upload API with different file types
- Error handling and validation
- Full workflow testing

## Example Usage

### 1. Upload a file
```bash
curl -X POST -F "file=@document.txt" http://localhost:8080/api/v1/upload
```

### 2. Send a message with context
```bash
curl -X POST http://localhost:8080/api/v1/message \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Summarize the main points",
    "context": "Document content here..."
  }'
```

### 3. Send a simple message
```bash
curl -X POST http://localhost:8080/api/v1/message \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "What is artificial intelligence?"
  }'
```

## Configuration

The application can be configured via `application.properties`:

- `server.port=8080` - Server port
- `spring.servlet.multipart.max-file-size=10MB` - Maximum file upload size
- `spring.servlet.multipart.max-request-size=10MB` - Maximum request size

## Architecture

- **Controller Layer**: `GeminiController` - Handles HTTP requests
- **Service Layer**: `GeminiService` - Business logic and LLM communication
- **DTO Layer**: Request/Response objects for API contracts
- **Integration Tests**: Comprehensive test coverage

## Dependencies

- Spring Boot 3.2.0
- Google GenAI Java SDK 1.20.0
- Java 21
- Maven for build management

## License

This project is licensed under the Apache License 2.0.