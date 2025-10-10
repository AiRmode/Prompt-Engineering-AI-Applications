# Quick Start Guide - UI & Backend Integration

## 🚀 Quick Start (2 Terminal Windows)

### Terminal 1 - Backend
```bash
cd /Users/oshevchuk/git/GD/Prompt-Engineering-AI-Applications-J
export GOOGLE_API_KEY=your_api_key_here
mvn spring-boot:run
```
✅ Backend ready at: `http://localhost:8080`

### Terminal 2 - UI
```bash
cd /Users/oshevchuk/git/GD/Prompt-Engineering-AI-Applications-J/ui
npm install  # (first time only)
npm run dev
```
✅ UI ready at: `http://localhost:3000`

## 🧪 Test the Integration

1. Open browser to `http://localhost:3000`
2. Click **"Upload DDL Schema"** button
3. Select file: `ddl-schemas/company_employee_schema.ddl`
4. Watch for success message! ✨

## ✨ What to Expect

### On Success:
- ✅ Green success message with filename and size
- ✅ File icon changes during upload (⏳)
- ✅ Console log shows full response
- ✅ Backend logs show upload details

### On Error:
- ❌ Red error message with details
- 📝 Console shows error information

## 🔍 Verify Backend

Check terminal running backend for logs like:
```
INFO  c.g.c.GeminiController : Received file upload request: company_employee_schema.ddl
DEBUG o.s.w.s.m.m.a.RequestResponseBodyMethodProcessor : Writing ...
```

## 📁 Test Files Available
- `ddl-schemas/company_employee_schema.ddl`
- `ddl-schemas/library_mgm_schema.ddl`
- `ddl-schemas/restrurants_schema.ddl`

## 🔧 Troubleshooting

### Backend not starting?
- Check if port 8080 is free: `lsof -i :8080`
- Verify GOOGLE_API_KEY is set: `echo $GOOGLE_API_KEY`

### UI not connecting?
- Verify backend is running on port 8080
- Check browser console for errors
- Clear cache and reload

### CORS errors?
- Restart Vite dev server (proxy needs restart)
- Verify `vite.config.js` has proxy configuration

## 🎯 Integration Points

| UI Component | Backend Endpoint | Method | Status |
|--------------|------------------|--------|--------|
| Upload DDL Schema Button | `/api/v1/upload` | POST | ✅ Integrated |
| Generate Button | `/api/v1/message` | POST | ⏳ Not yet integrated |

## 📚 Documentation

- Full integration details: `ui/INTEGRATION.md`
- Complete summary: `UI_INTEGRATION_SUMMARY.md`
- Main project docs: `README.md`

