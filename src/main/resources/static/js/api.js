/**
 * api.js — Centralized fetch wrapper with JWT auth header.
 * Intercepts 401 responses and redirects to login.
 */

const API_BASE = '/api';

async function apiFetch(endpoint, options = {}) {
    const token = localStorage.getItem('jwt_token');

    const headers = {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {})
    };

    try {
        const res = await fetch(`${API_BASE}${endpoint}`, {
            ...options,
            headers: { ...headers, ...(options.headers || {}) }
        });

        // Unauthorized — clear session and redirect
        if (res.status === 401) {
            localStorage.clear();
            window.location.href = 'login.html';
            return null;
        }

        // No content (e.g. DELETE 204)
        if (res.status === 204) return null;

        return await res.json();
    } catch (err) {
        console.error('API error:', err);
        return { error: 'Network error. Please try again.' };
    }
}
