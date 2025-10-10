# Backend API Configuration

## Overview
The UI application makes **direct API calls** to the backend at `http://localhost:8080/` without using a proxy.

## How It Works

### 1. Configuration File
The `src/config.js` file centralizes all API configuration:
- `BASE_URL`: Set to `http://localhost:8080` (from environment or default)
- `API_CONFIG`: Contains all API endpoints
- `getApiUrl()`: Helper function that prepends the BASE_URL to create full URLs

### 2. Environment Variables
You can customize the backend URL by creating a `.env.local` file in the `ui/` directory:

```
VITE_API_BASE_URL=http://localhost:8080
```

To use a different backend URL, simply change this value.

### 3. Direct API Calls (No Proxy)
The frontend makes direct HTTP calls to the backend:
- Frontend runs on: `http://localhost:3000`
- Backend runs on: `http://localhost:8080`
- API calls to `/api/v1/upload` become `http://localhost:8080/api/v1/upload`

**Important**: The backend must have CORS (Cross-Origin Resource Sharing) enabled to accept requests from `http://localhost:3000`.

## Usage

### In Development
Direct API calls are made to the backend:
- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8080`
- Example: `fetch('http://localhost:8080/api/v1/upload')`

### Changing the Backend URL
1. Create a `.env.local` file in the `ui/` directory:
   ```
   VITE_API_BASE_URL=http://your-backend-url:port
   ```
2. Restart the Vite dev server

### Available Endpoints
- `API_CONFIG.UPLOAD_ENDPOINT` - `/api/v1/upload` (file upload)
- `API_CONFIG.MESSAGE_ENDPOINT` - `/api/v1/message` (messaging)

## Example

In your components, use the configuration like this:

```javascript
import { API_CONFIG, getApiUrl } from './config'

// Make direct API calls with full URL
const response = await fetch(getApiUrl(API_CONFIG.UPLOAD_ENDPOINT), {
  method: 'POST',
  body: formData
})
// This calls: http://localhost:8080/api/v1/upload
```

## CORS Configuration

Since the frontend makes direct calls to the backend, **CORS must be enabled** on the backend server.

The backend should allow requests from:
- `http://localhost:3000` (development)
- Any production frontend URLs

Example CORS headers needed:
```
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS
Access-Control-Allow-Headers: Content-Type
```

This ensures all API calls use the correct backend URL consistently throughout the application.

