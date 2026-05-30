/**
 * darkmode.js — Dark mode toggle with localStorage persistence.
 * Loaded first on every page so the class is applied before render.
 */

// Apply on load to prevent flash of wrong theme
(function () {
    if (localStorage.getItem('darkMode') === 'true') {
        document.body.classList.add('dark');
    }
})();

function toggleDarkMode() {
    const isDark = document.body.classList.toggle('dark');
    localStorage.setItem('darkMode', isDark ? 'true' : 'false');

    // Update toggle button icon if present
    const btns = document.querySelectorAll('.btn-dark-mode, .dark-toggle-float');
    btns.forEach(btn => {
        btn.textContent = isDark ? '☀️ Light mode' : '🌙 Dark mode';
    });
}
