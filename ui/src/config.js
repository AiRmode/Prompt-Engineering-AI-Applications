// API Configuration
// Frontend makes direct calls to the backend - no proxy
const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export const API_CONFIG = {
  BASE_URL,
  // API endpoints (relative paths)
  UPLOAD_ENDPOINT: '/api/v1/upload',
  MESSAGE_ENDPOINT: '/api/v1/message',
};

// Helper function to get full URL for direct API calls
export const getApiUrl = (endpoint) => {
  // Always return the full URL with BASE_URL prepended
  return `${BASE_URL}${endpoint}`;
};

export default API_CONFIG;

