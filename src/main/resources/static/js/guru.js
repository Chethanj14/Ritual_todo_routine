/**
 * guru.js — Guru AI chatbot logic.
 * Opens a chat popup where users can ask for task planning help and motivation.
 */

let chatOpen = false;

function showGuruPopup() {
    const popup = document.getElementById('guru-popup');
    if (!popup) return;
    chatOpen = true;
    popup.classList.remove('hidden');
    // Focus input
    setTimeout(() => {
        const input = document.getElementById('guru-chat-input');
        if (input) input.focus();
    }, 100);
}

function closeGuruPopup() {
    const popup = document.getElementById('guru-popup');
    if (popup) popup.classList.add('hidden');
    chatOpen = false;
}

function renderGuruInsight(message) {
    const el = document.getElementById('guru-message');
    if (el) el.textContent = message;
}

async function sendGuruMessage() {
    const input = document.getElementById('guru-chat-input');
    const msg = input ? input.value.trim() : '';
    if (!msg) return;

    input.value = '';
    appendChatMessage('user', msg);
    showTypingIndicator();

    try {
        const data = await apiFetch('/dashboard/guru-chat', {
            method: 'POST',
            body: JSON.stringify({ message: msg })
        });
        hideTypingIndicator();
        if (data && data.reply) {
            appendChatMessage('guru', data.reply);
        } else {
            appendChatMessage('guru', '🧘 I\'m here to help! Try asking about motivation, study tips, or task planning.');
        }
    } catch (e) {
        hideTypingIndicator();
        appendChatMessage('guru', '🧘 I\'m here to help! Try asking about motivation, study tips, or task planning.');
    }
}

function appendChatMessage(sender, text) {
    const messages = document.getElementById('guru-messages');
    if (!messages) return;

    const div = document.createElement('div');
    div.className = sender === 'user' ? 'chat-msg chat-msg-user' : 'chat-msg chat-msg-guru';

    // Handle newlines in text
    const formatted = text.replace(/\n/g, '<br>');
    div.innerHTML = sender === 'guru'
        ? `<span class="chat-avatar">🧘</span><span class="chat-bubble">${formatted}</span>`
        : `<span class="chat-bubble">${formatted}</span>`;

    messages.appendChild(div);
    messages.scrollTop = messages.scrollHeight;
}

function showTypingIndicator() {
    const messages = document.getElementById('guru-messages');
    if (!messages) return;
    const div = document.createElement('div');
    div.className = 'chat-msg chat-msg-guru';
    div.id = 'typing-indicator';
    div.innerHTML = '<span class="chat-avatar">🧘</span><span class="chat-bubble typing-dots"><span>.</span><span>.</span><span>.</span></span>';
    messages.appendChild(div);
    messages.scrollTop = messages.scrollHeight;
}

function hideTypingIndicator() {
    const el = document.getElementById('typing-indicator');
    if (el) el.remove();
}

function handleGuruKeyPress(event) {
    if (event.key === 'Enter') sendGuruMessage();
}
