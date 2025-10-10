import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vitejs.dev/config/
// No proxy - frontend makes direct calls to backend
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    open: false
  }
})