/**
 * timer.js — Section-based elapsed timer.
 * Shows how long the current ritual section has been running.
 */

const SECTION_WINDOWS = [
    { section: 'MORNING',   label: 'MORNING TIMER',   start: [3, 40],  end: [11, 0]  },
    { section: 'AFTERNOON', label: 'AFTERNOON TIMER', start: [11, 0],  end: [17, 0]  },
    { section: 'EVENING',   label: 'EVENING TIMER',   start: [17, 0],  end: [21, 0]  },
    { section: 'NIGHT',     label: 'NIGHT TIMER',     start: [21, 0],  end: [27, 40] } // 27:40 = 3:40 next day
];

/** Returns the active section window object or null. */
function getActiveSection() {
    const now = new Date();
    const totalMins = now.getHours() * 60 + now.getMinutes();

    for (const w of SECTION_WINDOWS) {
        const startMins = w.start[0] * 60 + w.start[1];
        const endMins   = w.end[0]   * 60 + w.end[1];

        // Night wraps past midnight
        if (w.section === 'NIGHT') {
            if (totalMins >= startMins || totalMins < (w.end[0] - 24) * 60 + w.end[1]) {
                return w;
            }
        } else {
            if (totalMins >= startMins && totalMins < endMins) {
                return w;
            }
        }
    }
    return null;
}

/** Format seconds as HH:MM:SS. */
function formatTime(seconds) {
    const h = Math.floor(seconds / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    const s = seconds % 60;
    return [h, m, s].map(v => String(v).padStart(2, '0')).join(':');
}

/** Start the section timer — updates every second. */
function startTimer() {
    const labelEl   = document.getElementById('timer-label');
    const displayEl = document.getElementById('timer-display');
    if (!labelEl || !displayEl) return;

    function tick() {
        const active = getActiveSection();
        if (!active) {
            labelEl.textContent   = 'NEXT SECTION SOON';
            displayEl.textContent = '--:--:--';
            return;
        }

        labelEl.textContent = active.label;

        // Calculate elapsed seconds since section start
        const now = new Date();
        const startDate = new Date(now);
        startDate.setHours(active.start[0], active.start[1], 0, 0);

        // Handle night section crossing midnight
        if (active.section === 'NIGHT' && now.getHours() < 12) {
            startDate.setDate(startDate.getDate() - 1);
        }

        const elapsed = Math.max(0, Math.floor((now - startDate) / 1000));
        displayEl.textContent = formatTime(elapsed);
    }

    tick();
    setInterval(tick, 1000);
}
