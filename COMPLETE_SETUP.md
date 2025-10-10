# Complete Setup Instructions - Start Both Servers

## Overview
You need TWO servers running simultaneously:
1. **Backend** (Spring Boot) on port 8080
2. **UI** (Vite) on port 3000 with proxy to backend

## Step-by-Step Instructions

### Terminal 1: Start Backend

```bash
# Navigate to project root
cd /Users/oshevchuk/git/GD/Prompt-Engineering-AI-Applications-J

# Set your Google API key
export GOOGLE_API_KEY=your_actual_key_here

# Build and start backend
mvn clean package
mvn spring-boot:run
```

**Wait for this message:**
```
Started GeminiLlmServiceApplication in X.XXX seconds
```

**Verify backend is working:**
Open a NEW terminal and run:
```bash
curl http://localhost:8080/api/v1/health
```

Expected output: `"Service is running"`

If you see this, backend is ready! ✅

---

### Terminal 2: Start UI (with Proxy)

**IMPORTANT:** The UI must be (re)started AFTER the vite.config.js proxy was added!

```bash
# Navigate to UI folder
cd /Users/oshevchuk/git/GD/Prompt-Engineering-AI-Applications-J/ui

# Start Vite dev server
npm run dev
```

**You should see:**
```
  VITE v7.x.x  ready in XXX ms

  ➜  Local:   http://localhost:3000/
  ➜  Network: use --host to expose
```

**Important:** If the UI was already running when you modified `vite.config.js`, you MUST restart it (Ctrl+C, then `npm run dev` again) for the proxy to take effect!

---

## Verification Steps

### 1. Check Backend
```bash
curl http://localhost:8080/api/v1/health
```
✅ Expected: `"Service is running"`

### 2. Check Backend Upload
```bash
curl -X POST \
  -F "file=@ddl-schemas/company_employee_schema.ddl" \
  http://localhost:8080/api/v1/upload
```
✅ Expected: JSON with `"success": true`

### 3. Check UI is Running
Open browser to: `http://localhost:3000`
✅ Expected: You should see the Data Assistant UI

### 4. Test Upload from UI
1. Click "Upload DDL Schema" button
2. Select a file (e.g., `ddl-schemas/company_employee_schema.ddl`)
3. ✅ Expected: Green success message with filename and size

---

## How the Proxy Works

When the UI makes a request to `/api/v1/upload`:

```
Browser → http://localhost:3000/api/v1/upload
            ↓
Vite Proxy (vite.config.js) detects /api/* URL
            ↓
Forwards to → http://localhost:8080/api/v1/upload
            ↓
Spring Boot Backend (GeminiController)
            ↓
Response ← JSON
            ↓
Vite Proxy ← Passes response back
            ↓
Browser ← Receives JSON response
```

**Key Point:** The browser sees `localhost:3000` but the request is automatically forwarded to `localhost:8080` by Vite's proxy!

---

## Common Issues & Solutions

### Issue 1: "404 Not Found" - Request goes to localhost:3000
**Cause:** Vite proxy not active  
**Solution:** Restart the UI server (Ctrl+C, then `npm run dev`)

### Issue 2: "Connection Refused"
**Cause:** Backend not running  
**Solution:** Start backend in Terminal 1

### Issue 3: "GOOGLE_API_KEY not set"
**Cause:** Environment variable not exported  
**Solution:** `export GOOGLE_API_KEY=your_key` in the backend terminal

### Issue 4: "404 Not Found" - Backend returns HTML
**Cause:** Backend controller not loaded  
**Solution:** Rebuild backend with `mvn clean package && mvn spring-boot:run`

---

## Quick Restart Commands

### Restart Both Servers:

**Terminal 1 - Backend:**
```bash
cd /Users/oshevchuk/git/GD/Prompt-Engineering-AI-Applications-J
export GOOGLE_API_KEY=your_key
mvn spring-boot:run
```

**Terminal 2 - UI:**
```bash
cd /Users/oshevchuk/git/GD/Prompt-Engineering-AI-Applications-J/ui
npm run dev
```

---

## Automated Testing

Run the diagnostic script:
```bash
cd /Users/oshevchuk/git/GD/Prompt-Engineering-AI-Applications-J
./troubleshoot.sh
```

This will check:
- ✅ Backend is running
- ✅ Health endpoint works
- ✅ Upload endpoint works
- ✅ UI is running

---

## Expected Directory Structure

```
/Users/oshevchuk/git/GD/Prompt-Engineering-AI-Applications-J/
├── src/main/java/com/griddynamics/
│   ├── controller/GeminiController.java  ← Backend endpoints
│   ├── service/GeminiService.java        ← Business logic
│   └── ...
├── ui/
│   ├── vite.config.js                    ← Proxy configuration
│   ├── src/App.jsx                       ← Frontend upload logic
│   └── ...
├── ddl-schemas/                          ← Test files
│   ├── company_employee_schema.ddl
│   └── ...
└── troubleshoot.sh                       ← Diagnostic script
```

---

## Success Checklist

Before testing, ensure:
- [ ] Backend terminal shows: "Started GeminiLlmServiceApplication"
- [ ] `curl http://localhost:8080/api/v1/health` returns `"Service is running"`
- [ ] UI terminal shows: "Local: http://localhost:3000/"
- [ ] UI was restarted AFTER vite.config.js was modified
- [ ] Browser is open to `http://localhost:3000`

If all checked, upload should work! ✅

---

## Browser Network Tab Verification

After clicking upload, check Browser DevTools → Network tab:

**Before fix (wrong):**
- Request URL: `http://localhost:3000/api/v1/upload`
- Status: 404
- Response: HTML error page

**After fix (correct):**
- Request URL: `http://localhost:3000/api/v1/upload` (still shows 3000!)
- Status: 200
- Response: JSON with `success: true`

**Note:** The URL will STILL show `localhost:3000` in the browser, but the proxy forwards it to `localhost:8080` behind the scenes!

---

## Need Help?

1. **Quick fix:** See `RESTART_UI.txt`
2. **Detailed guide:** See `FIX_GUIDE.md`
3. **Diagnostics:** Run `./troubleshoot.sh`
4. **Architecture:** See `ARCHITECTURE.md`


