/**
 * tasks.js — Task CRUD and rendering for ritual sections.
 */

const SECTION_META = {
    MORNING:   { emoji: '🌅', label: 'Morning Ritual',   time: '3:40 AM → 11:00 AM' },
    AFTERNOON: { emoji: '☀️',  label: 'Afternoon Ritual', time: '11:00 AM → 3:00 PM' },
    EVENING:   { emoji: '🌆', label: 'Evening Ritual',   time: '3:00 PM → 9:00 PM' },
    NIGHT:     { emoji: '🌙', label: 'Night Ritual',     time: '9:00 PM → 3:40 AM' }
};

/** Load and render tasks for a section. */
async function loadSection(section) {
    currentSection = section;
    const today = new Date().toISOString().split('T')[0];

    // Update section heading
    const meta = SECTION_META[section];
    document.getElementById('section-heading').innerHTML =
        `${meta.emoji} <em>${meta.label}</em> ⏰ [ ${meta.time} ]`;

    const tasks = await apiFetch(`/tasks?section=${section}&date=${today}`);
    if (tasks && !tasks.error) {
        renderTaskList(tasks);
    }
}

/** Render the task list HTML. */
function renderTaskList(tasks) {
    const container = document.getElementById('task-list');
    if (!tasks || tasks.length === 0) {
        container.innerHTML = '<p class="empty-msg">No tasks yet. Add one above! 🚀</p>';
        return;
    }

    container.innerHTML = tasks.map(task => `
        <div class="task-item ${task.completed ? 'completed' : ''} priority-${task.priority.toLowerCase()}"
             data-id="${task.id}">
            <div class="task-left">
                <span class="priority-bar"></span>
                <input type="checkbox"
                       ${task.completed ? 'checked' : ''}
                       onchange="handleToggle(${task.id}, this.checked)"
                       class="task-checkbox">
                <span class="task-title ${task.completed ? 'strikethrough' : ''}">${escapeHtml(task.title)}</span>
            </div>
            <button class="btn-delete" onclick="handleDelete(${task.id})" title="Delete task">✕</button>
        </div>
    `).join('');
}

/** Add task from the form. */
async function handleAddTask() {
    const input = document.getElementById('task-input');
    const priority = document.getElementById('priority-select').value;
    const dateInput = document.getElementById('date-input').value;

    const title = input.value.trim();
    if (!title) {
        input.focus();
        input.classList.add('shake');
        setTimeout(() => input.classList.remove('shake'), 400);
        return;
    }

    const result = await apiFetch('/tasks', {
        method: 'POST',
        body: JSON.stringify({
            title,
            section: currentSection,
            priority,
            date: dateInput || new Date().toISOString().split('T')[0]
        })
    });

    if (result && !result.error) {
        input.value = '';
        await loadSection(currentSection);
        await loadDashboard();
    }
}

/** Toggle task completion. */
async function handleToggle(taskId, completed) {
    await apiFetch(`/tasks/${taskId}`, {
        method: 'PUT',
        body: JSON.stringify({ completed })
    });
    await loadSection(currentSection);
    await loadDashboard();
}

/** Delete a task. */
async function handleDelete(taskId) {
    await apiFetch(`/tasks/${taskId}`, { method: 'DELETE' });
    await loadSection(currentSection);
    await loadDashboard();
}

/** Switch between tabs. */
function switchTab(section, btn) {
    // Update active tab style
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');

    const sectionPanel = document.getElementById('section-panel');
    const successPanel = document.getElementById('success-panel');
    const dailyGoalCard = document.getElementById('daily-goal-card');

    if (section === 'SUCCESS') {
        sectionPanel.classList.add('hidden');
        successPanel.classList.remove('hidden');
        dailyGoalCard.classList.add('hidden');
        loadSuccessPage();
    } else {
        sectionPanel.classList.remove('hidden');
        successPanel.classList.add('hidden');
        dailyGoalCard.classList.remove('hidden');
        loadSection(section);
    }
}

/** Escape HTML to prevent XSS. */
function escapeHtml(str) {
    const div = document.createElement('div');
    div.appendChild(document.createTextNode(str));
    return div.innerHTML;
}
