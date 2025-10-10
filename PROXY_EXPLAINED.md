# The Proxy Issue - Visual Explanation

## What You're Seeing (WRONG - Proxy Not Active)

```
┌─────────────────────────────────────────────────┐
│  Browser (http://localhost:3000)                │
│                                                  │
│  User clicks "Upload DDL Schema"                │
└────────────────────┬────────────────────────────┘
                     │
                     │ fetch('/api/v1/upload')
                     ↓
┌─────────────────────────────────────────────────┐
│  Vite Dev Server (Port 3000)                    │
│  ⚠️  PROXY NOT ACTIVE (needs restart!)         │
│                                                  │
│  Request goes to: http://localhost:3000/api/... │
│  No matching route → 404 Not Found              │
│  Returns: HTML error page                       │
└─────────────────────────────────────────────────┘
                     ↓
┌─────────────────────────────────────────────────┐
│  Browser receives HTML error page               │
│  ❌ "<!doctype html>...404 Not Found"          │
└─────────────────────────────────────────────────┘
```

**Backend (port 8080) is NEVER reached!**

---

## What Should Happen (CORRECT - After Restarting UI)

```
┌─────────────────────────────────────────────────┐
│  Browser (http://localhost:3000)                │
│                                                  │
│  User clicks "Upload DDL Schema"                │
└────────────────────┬────────────────────────────┘
                     │
                     │ fetch('/api/v1/upload')
                     ↓
┌─────────────────────────────────────────────────┐
│  Vite Dev Server (Port 3000)                    │
│  ✅ PROXY ACTIVE!                               │
│                                                  │
│  Detects /api/* pattern                         │
│  Forwards to backend...                         │
└────────────────────┬────────────────────────────┘
                     │
                     │ Proxied to http://localhost:8080
                     ↓
┌─────────────────────────────────────────────────┐
│  Spring Boot Backend (Port 8080)                │
│  ✅ GeminiController loaded                     │
│                                                  │
│  POST /api/v1/upload → uploadFile()             │
│  Returns: JSON { success: true, ... }           │
└────────────────────┬────────────────────────────┘
                     │
                     │ JSON response
                     ↓
┌─────────────────────────────────────────────────┐
│  Vite Proxy forwards response back              │
└────────────────────┬────────────────────────────┘
                     │
                     ↓
┌─────────────────────────────────────────────────┐
│  Browser receives JSON response                 │
│  ✅ { "success": true, "fileName": ... }       │
│  Shows green success message!                   │
└─────────────────────────────────────────────────┘
```

---

## The Solution

### Problem:
Vite proxy configuration in `vite.config.js` is not active because the UI server wasn't restarted after adding the proxy.

### Fix:
1. Stop the UI (Ctrl+C in the UI terminal)
2. Restart it: `npm run dev`
3. The proxy will now be loaded and active!

---

## How to Verify

### Check 1: Backend is Running
```bash
curl http://localhost:8080/api/v1/health
```
✅ Should return: `"Service is running"`

### Check 2: UI is Running with Proxy
After restarting UI, the server should start on port 3000 and the proxy config should be loaded automatically.

### Check 3: Upload from Browser
1. Open `http://localhost:3000`
2. Click "Upload DDL Schema"
3. Check browser Network tab:
   - URL: `http://localhost:3000/api/v1/upload`
   - Status: **200** (not 404!)
   - Response: **JSON** (not HTML!)

---

## Key Points

1. **Proxy is transparent:** The browser still sees `localhost:3000`, but requests are forwarded to `localhost:8080`

2. **Config changes need restart:** Any changes to `vite.config.js` require restarting the Vite dev server

3. **Two servers required:** 
   - Backend on 8080 (Spring Boot)
   - UI on 3000 (Vite with proxy)

4. **Order matters:** Start backend first, then UI

---

## Browser Network Tab - Before vs After

### BEFORE (Proxy Not Active):
```
Request URL: http://localhost:3000/api/v1/upload
Status Code: 404 Not Found
Response: <!doctype html>...<h1>404 Not Found</h1>...
```

### AFTER (Proxy Active):
```
Request URL: http://localhost:3000/api/v1/upload
Status Code: 200 OK
Response: {"fileName":"schema.ddl","fileSize":2345,"success":true,...}
```

Notice: URL is the same, but with proxy active, you get JSON instead of HTML!

---

## File Locations

```
ui/vite.config.js
├── server: {
│   ├── port: 3000
│   └── proxy: {
│       └── '/api': {                    ← This matches /api/v1/upload
│           ├── target: 'http://localhost:8080'  ← Forwards here
│           ├── changeOrigin: true
│           └── secure: false
│       }
│   }
└── }
```

---

## Quick Fix Commands

**Stop UI (in UI terminal):**
```
Ctrl+C
```

**Restart UI:**
```bash
cd /Users/oshevchuk/git/GD/Prompt-Engineering-AI-Applications-J/ui
npm run dev
```

**That's it!** The proxy will now work. 🎉


