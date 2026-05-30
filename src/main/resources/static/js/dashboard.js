/**
 * dashboard.js — Load and render dashboard stats, progress bars, and Guru AI.
 */

async function loadDashboard() {
    const data = await apiFetch('/dashboard');
    if (!data || data.error) return;

    // Update motivational quote
    document.getElementById('quote-text').textContent = data.quote;

    // Update overall progress
    const pct = Math.round(data.completionRate * 100);
    document.getElementById('completed-count').textContent = data.completedTasks;
    document.getElementById('total-count').textContent = data.totalTasks;
    document.getElementById('overall-progress').style.width = `${pct}%`;
    document.getElementById('overall-pct').textContent = `${pct}% completed`;

    // Update Guru AI insight
    renderGuruInsight(data.guruInsight);

    // Update popup message too
    const popupMsg = document.getElementById('guru-popup-msg');
    if (popupMsg) popupMsg.textContent = data.guruInsight;
}

/** Load the Daily Success page stats. */
async function loadSuccessPage() {
    const data = await apiFetch('/dashboard');
    if (!data || data.error) return;

    // Guru insight
    renderGuruInsight(data.guruInsight);

    // Build section stats cards
    const grid = document.getElementById('stats-grid');
    const sectionMeta = {
        MORNING:   { emoji: '🌅', label: 'Morning' },
        AFTERNOON: { emoji: '☀️',  label: 'Afternoon' },
        EVENING:   { emoji: '🌆', label: 'Evening' },
        NIGHT:     { emoji: '🌙', label: 'Night' }
    };

    grid.innerHTML = Object.entries(data.sectionStats).map(([section, stats]) => {
        const meta = sectionMeta[section] || { emoji: '📋', label: section };
        const pct = Math.round(stats.rate * 100);
        return `
            <div class="stat-card">
                <div class="stat-header">${meta.emoji} <strong>${meta.label}</strong></div>
                <div class="stat-count">✅ ${stats.completed} / ${stats.total}</div>
                <div class="progress-bar-container">
                    <div class="progress-bar progress-green" style="width: ${pct}%"></div>
                </div>
                <span class="progress-label">${pct}% completed</span>
            </div>
        `;
    }).join('');
}

function showGuruPopup() {
    document.getElementById('guru-popup').classList.remove('hidden');
}

function closeGuruPopup() {
    document.getElementById('guru-popup').classList.add('hidden');
}
