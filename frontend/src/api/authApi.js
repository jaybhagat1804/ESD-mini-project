import { apiRequest } from './client.js';

const BACKEND_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';

/** Full-page redirect: Google login is handled by Spring Security on the backend. */
export const GOOGLE_LOGIN_URL = `${BACKEND_URL}/oauth2/authorization/google`;

export const getCurrentUser = () => apiRequest('/auth/me');

export const logout = () => apiRequest('/auth/logout', { method: 'POST' });
