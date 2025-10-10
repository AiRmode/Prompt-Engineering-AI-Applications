# Direct API Calls Configuration

## What Changed?

The frontend has been reworked to make **direct API calls** to the backend at `http://localhost:8080` instead of using Vite's proxy.

## Changes Made

### 1. **Removed Vite Proxy** (`vite.config.js`)
- ❌ **Before**: Vite proxy redirected `/api/*` requests to backend
- ✅ **Now**: No proxy - clean Vite configuration

### 2. **Updated API Configuration** (`src/config.js`)
- ❌ **Before**: `getApiUrl()` returned relative paths (e.g., `/api/v1/upload`)
- ✅ **Now**: `getApiUrl()` returns full URLs (e.g., `http://localhost:8080/api/v1/upload`)

### 3. **App.jsx Already Updated**
- Uses `getApiUrl(API_CONFIG.UPLOAD_ENDPOINT)` which now returns full URL
- No changes needed in components - they automatically use full URLs

## How API Calls Work Now

### Example: File Upload

```javascript
import { API_CONFIG, getApiUrl } from './config'

// This now calls: http://localhost:8080/api/v1/upload
const response = await fetch(getApiUrl(API_CONFIG.UPLOAD_ENDPOINT), {
  method: 'POST',
  body: formData
})
```

### In the Browser Network Tab
You'll see requests like:
- `POST http://localhost:8080/api/v1/upload`
- `POST http://localhost:8080/api/v1/message`

## CORS Requirements ⚠️

Since the frontend (`http://localhost:3000`) now makes direct calls to the backend (`http://localhost:8080`), **CORS must be enabled** on the backend.

### Required CORS Configuration (Backend)

The backend should have CORS configured to allow:

```java
// Example Spring Boot CORS configuration
@CrossOrigin(origins = "http://localhost:3000")
```

Or globally:

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
```

## Testing

1. **Start the backend** on `http://localhost:8080`
   ```bash
   cd /path/to/backend
   mvn spring-boot:run
   ```

2. **Start the frontend** on `http://localhost:3000`
   ```bash
   cd ui
   npm run dev
   ```

3. **Open browser DevTools** → Network tab
4. **Try uploading a file** 
5. **Verify** you see direct calls to `http://localhost:8080/api/v1/upload`

## Troubleshooting

### ❌ CORS Error in Browser Console
```
Access to fetch at 'http://localhost:8080/api/v1/upload' from origin 'http://localhost:3000' 
has been blocked by CORS policy
```

**Solution**: Enable CORS on the backend (see above)

### ❌ Network Error
```
TypeError: Failed to fetch
```

**Solution**: Make sure backend is running on `http://localhost:8080`

### ✅ Success
You should see:
- Status `200 OK` in Network tab
- Full URL in request: `http://localhost:8080/api/v1/upload`
- Proper JSON response

## Customizing Backend URL

Create `.env.local` file in `ui/` directory:

```env
VITE_API_BASE_URL=http://your-backend-url:port
```

Then restart the Vite dev server.

---

**Summary**: The frontend now makes direct, transparent API calls to the backend at `http://localhost:8080/`. No proxy magic - just straightforward HTTP requests that you can see in the browser's Network tab. 🎯

