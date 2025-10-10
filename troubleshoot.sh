#!/bin/bash

# Troubleshooting Script for UI-Backend Integration

echo "===================================="
echo "Backend Integration Troubleshooter"
echo "===================================="
echo ""

# Check if backend is running
echo "1. Checking if backend is running on port 8080..."
if curl -s -o /dev/null -w "%{http_code}" http://localhost:8080 | grep -q "200\|404"; then
    echo "   ✅ Backend server is running on port 8080"
else
    echo "   ❌ Backend server is NOT running on port 8080"
    echo "   💡 Start backend with: mvn spring-boot:run"
    exit 1
fi
echo ""

# Check health endpoint
echo "2. Checking health endpoint..."
HEALTH_RESPONSE=$(curl -s -w "\n%{http_code}" http://localhost:8080/api/v1/health)
HTTP_CODE=$(echo "$HEALTH_RESPONSE" | tail -1)
BODY=$(echo "$HEALTH_RESPONSE" | head -n -1)

if [ "$HTTP_CODE" = "200" ]; then
    echo "   ✅ Health endpoint is working: $BODY"
else
    echo "   ❌ Health endpoint returned HTTP $HTTP_CODE"
    echo "   Response: $BODY"
    echo "   💡 The controller may not be loaded. Try restarting the backend."
fi
echo ""

# Check upload endpoint with a test file
echo "3. Checking upload endpoint..."
# Create a temporary test file
TEST_FILE=$(mktemp)
echo "CREATE TABLE test (id INT PRIMARY KEY);" > "$TEST_FILE"

UPLOAD_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST -F "file=@$TEST_FILE" http://localhost:8080/api/v1/upload)
HTTP_CODE=$(echo "$UPLOAD_RESPONSE" | tail -1)
BODY=$(echo "$UPLOAD_RESPONSE" | head -n -1)

rm -f "$TEST_FILE"

if [ "$HTTP_CODE" = "200" ]; then
    echo "   ✅ Upload endpoint is working!"
    echo "   Response: $BODY"
elif [ "$HTTP_CODE" = "404" ]; then
    echo "   ❌ Upload endpoint not found (404)"
    echo "   💡 Controller not loaded. Please restart the backend with:"
    echo "      mvn spring-boot:run"
else
    echo "   ❌ Upload endpoint returned HTTP $HTTP_CODE"
    echo "   Response: $BODY"
fi
echo ""

# Check if UI is running
echo "4. Checking if UI is running on port 3000..."
if curl -s -o /dev/null -w "%{http_code}" http://localhost:3000 | grep -q "200"; then
    echo "   ✅ UI is running on port 3000"
else
    echo "   ⚠️  UI is NOT running on port 3000"
    echo "   💡 Start UI with: cd ui && npm run dev"
fi
echo ""

echo "===================================="
echo "Summary & Fix Instructions"
echo "===================================="
echo ""
echo "If you see errors above, follow these steps:"
echo ""
echo "BACKEND ISSUES (404 from backend):"
echo "  1. Stop the backend (Ctrl+C if running)"
echo "  2. Rebuild and restart:"
echo "     cd /Users/oshevchuk/git/GD/Prompt-Engineering-AI-Applications-J"
echo "     export GOOGLE_API_KEY=your_key_here"
echo "     mvn clean package && mvn spring-boot:run"
echo ""
echo "UI PROXY ISSUES (404 from UI on port 3000):"
echo "  1. Stop the UI (Ctrl+C if running)"
echo "  2. Restart to load proxy config:"
echo "     cd /Users/oshevchuk/git/GD/Prompt-Engineering-AI-Applications-J/ui"
echo "     npm run dev"
echo ""
echo "BOTH SERVERS MUST BE RUNNING:"
echo "  Terminal 1: Backend on port 8080"
echo "  Terminal 2: UI on port 3000 (with proxy)"
echo ""
echo "After starting both, open: http://localhost:3000"
echo ""

