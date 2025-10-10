# UI Integration with Backend API

## Overview
The UI project is now integrated with the backend Gemini LLM service. The "Upload DDL Schema" button calls the `/api/v1/upload` endpoint from the backend.

## Setup and Running

### Prerequisites
1. Java 17+ (for backend)
2. Node.js 14+ (for UI)
3. Maven (for backend)

### Running the Backend
```bash
# From the project root
mvn spring-boot:run
```
The backend will start on `http://localhost:8080`

### Running the UI
```bash
# Navigate to the UI directory
cd ui

# Install dependencies (first time only)
npm install

# Start the development server
npm run dev
```
The UI will start on `http://localhost:3000`

## Integration Details

### API Proxy Configuration
The Vite configuration (`vite.config.js`) includes a proxy setup that forwards all `/api/*` requests to the backend at `http://localhost:8080`. This eliminates CORS issues during development.

### Upload Functionality
The "Upload DDL Schema" button in the UI now:
1. Accepts `.sql` and `.json` files
2. Creates a FormData object with the selected file
3. Sends a POST request to `/api/v1/upload`
4. Displays success or error messages based on the response
5. Shows a loading state while uploading

### Response Handling
The UI expects the backend to return a JSON response with the following structure:
```json
{
  "message": "File uploaded successfully",
  "success": true
}
```

### Error Handling
- Network errors are caught and displayed to the user
- Backend validation errors are displayed in the UI
- The upload button is disabled during the upload process

## Testing the Integration

1. Start both the backend and UI servers
2. Open the UI at `http://localhost:3000`
3. Click the "Upload DDL Schema" button
4. Select a DDL file (e.g., from `ddl-schemas/` directory)
5. Verify the success message appears after upload
6. Check the backend console for upload logs

## Next Steps

To integrate additional API endpoints:
1. The `/api/v1/message` endpoint for sending prompts to the LLM
2. Update the "Generate" button to call the message endpoint with the uploaded DDL as context
3. Display the LLM response in the data preview table

