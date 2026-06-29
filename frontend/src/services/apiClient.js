import axios from 'axios';

const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8081/api';

const apiClient = axios.create({
  baseURL: API_BASE,
  timeout: 30000,
  headers: {
    'Accept': 'application/json',
  },
});

// Add fingerprint header to all requests
apiClient.interceptors.request.use((config) => {
  const fingerprint = getFingerprint();
  config.headers['X-Voter-Fingerprint'] = fingerprint;
  return config;
});

// Response error handling
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const message = error.response?.data?.message || error.message || 'An error occurred';
    console.error('API Error:', message);
    return Promise.reject(error);
  }
);

/**
 * Generate or retrieve a persistent browser fingerprint.
 * Used for upvote deduplication (no auth required).
 */
function getFingerprint() {
  let fp = localStorage.getItem('ch_fingerprint');
  if (!fp) {
    fp = 'fp_' + Date.now().toString(36) + '_' + Math.random().toString(36).substring(2, 10);
    localStorage.setItem('ch_fingerprint', fp);
  }
  return fp;
}

export { getFingerprint };
export default apiClient;
