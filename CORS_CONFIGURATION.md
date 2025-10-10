# CORS Configuration for Backend

## Overview
The backend has been configured to accept CORS requests from the frontend running on `http://localhost:3000`.

## Configuration Details

### 1. **Controller-Level CORS** (`GeminiController.java`)
```java
@CrossOrigin(origins = "http://localhost:3000", 
             allowedHeaders = "*", 
             methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
```

This annotation on the controller allows:
- **Origin**: `http://localhost:3000` (frontend)
- **Headers**: All headers
- **Methods**: GET, POST, PUT, DELETE, OPTIONS

### 2. **Global CORS Configuration** (`WebConfig.java`)
A dedicated configuration class for application-wide CORS settings:

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600); // 1 hour
    }
}
```

### Key Features:
- **Path Pattern**: `/api/**` - Applies to all API endpoints
- **Allowed Origin**: `http://localhost:3000` (specific to frontend)
- **Credentials**: Enabled (allows cookies/auth headers)
- **Max Age**: 3600 seconds (preflight cache duration)

## Security Notes

### ✅ Current Configuration (Secure)
- Only allows requests from `http://localhost:3000`
- Restricts to specific HTTP methods
- Suitable for local development

### ⚠️ Production Considerations
When deploying to production, update the allowed origins:

```java
.allowedOrigins(
    "http://localhost:3000",  // development
    "https://your-production-domain.com"  // production
)
```

Or use environment variables:

```java
@Value("${cors.allowed.origins}")
private String allowedOrigins;

// Then in addCorsMappings:
.allowedOrigins(allowedOrigins.split(","))
```

## Testing CORS

### 1. Start the Backend
```bash
mvn spring-boot:run
```

### 2. Check Browser Console
When making requests from `http://localhost:3000`, you should see:
- ✅ No CORS errors
- ✅ Successful API calls
- ✅ Response headers include `Access-Control-Allow-Origin: http://localhost:3000`

### 3. Network Tab (Browser DevTools)
Look for these response headers:
```
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS
Access-Control-Allow-Headers: *
Access-Control-Allow-Credentials: true
```

## Troubleshooting

### Issue: Still getting CORS errors
**Solution**: 
1. Restart the backend server
2. Clear browser cache
3. Verify frontend is running on exactly `http://localhost:3000` (not `127.0.0.1:3000`)

### Issue: OPTIONS preflight failing
**Solution**: 
- OPTIONS method is already included in allowed methods
- Check if any security filters are blocking OPTIONS requests

### Issue: Cookies not being sent
**Solution**: 
- `allowCredentials(true)` is already enabled
- Make sure frontend uses `credentials: 'include'` in fetch options

## Files Modified

1. **`src/main/java/com/griddynamics/controller/GeminiController.java`**
   - Updated `@CrossOrigin` annotation to specify `http://localhost:3000`

2. **`src/main/java/com/griddynamics/config/WebConfig.java`** (NEW)
   - Global CORS configuration for all `/api/**` endpoints
   - More maintainable and flexible than controller-level annotations

---

✅ **Your backend now accepts CORS requests from `http://localhost:3000`!**

