/**
 * auth.js — Login, signup, and logout logic.
 */

async function login(email, password) {
    const data = await apiFetch('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password })
    });

    if (!data) return { error: 'Login failed' };
    if (data.error) return data;

    // Store JWT and user info
    localStorage.setItem('jwt_token', data.token);
    localStorage.setItem('user', JSON.stringify(data.user));
    window.location.href = 'dashboard.html';
    return {};
}

async function signup(name, email, password, category) {
    const data = await apiFetch('/auth/signup', {
        method: 'POST',
        body: JSON.stringify({ name, email, password, category })
    });

    if (!data) return { error: 'Signup failed' };
    if (data.error) return data;

    // Store JWT and user info
    localStorage.setItem('jwt_token', data.token);
    localStorage.setItem('user', JSON.stringify(data.user));
    window.location.href = 'dashboard.html';
    return {};
}

function logout() {
    localStorage.clear();
    window.location.href = 'login.html';
}

/** Get the currently logged-in user from localStorage. */
function getCurrentUser() {
    const raw = localStorage.getItem('user');
    return raw ? JSON.parse(raw) : null;
}
