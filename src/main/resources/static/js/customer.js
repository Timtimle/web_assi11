'use strict';

const nameInput = document.getElementById('customer-name');
const introPanel = document.getElementById('intro-panel');
const chatPanel = document.getElementById('chat-panel');
const label = document.getElementById('connection-label');
const badge = document.getElementById('conversation-badge');
const messages = document.getElementById('customer-messages');
const input = document.getElementById('customer-input');
const sendButton = document.getElementById('customer-send');
const composer = document.getElementById('customer-form');
let conversation = null;
let connected = false;
let sessionReady = false;

const savedName = localStorage.getItem('support-chat-name') || '';
nameInput.value = savedName;
let customerKey = localStorage.getItem('support-chat-key');
if (!customerKey) {
    customerKey = crypto.randomUUID();
    localStorage.setItem('support-chat-key', customerKey);
}

const client = new ChatConnection(event => {
    switch (event.type) {
        case 'ready':
            conversation = event.conversation;
            updateStatus();
            break;
        case 'history':
            if (conversation && event.conversationId === conversation.id) {
                renderHistory(messages, event.messages, 'CUSTOMER');
            }
            break;
        case 'message':
            if (conversation && event.message.conversationId === conversation.id) {
                renderMessage(messages, event.message, 'CUSTOMER');
            }
            break;
        case 'conversation-updated':
            if (conversation && event.conversation.id === conversation.id) {
                conversation = event.conversation;
                updateStatus();
            }
            break;
        case 'error':
            alert(event.message);
            break;
    }
}, state => {
    connected = state === 'connected';
    updateStatus();
});

function updateStatus() {
    if (!connected) {
        label.textContent = 'Đang kết nối lại...';
    } else if (conversation?.status === 'CLOSED') {
        label.textContent = 'Cuộc trò chuyện đã kết thúc';
    } else {
        label.textContent = 'Đã kết nối · Sẵn sàng trò chuyện';
    }
    badge.hidden = !conversation;
    badge.textContent = conversation?.status === 'CLOSED' ? 'Đã đóng' : 'Đang mở';
    badge.classList.toggle('closed', conversation?.status === 'CLOSED');
    input.disabled = !connected || !conversation || conversation.status !== 'OPEN';
    sendButton.disabled = input.disabled;
}

function join(name) {
    localStorage.setItem('support-chat-name', name);
    introPanel.hidden = true;
    chatPanel.hidden = false;
    client.connect({type: 'hello', role: 'CUSTOMER', name, customerKey});
}

document.getElementById('start-form').addEventListener('submit', event => {
    event.preventDefault();
    const name = nameInput.value.trim();
    if (!name || name.length > 60) return;
    join(name);
});

composer.addEventListener('submit', event => {
    event.preventDefault();
    const text = input.value.trim();
    if (!text || text.length > 1000 || !conversation || !connected) return;
    if (client.send({type: 'send', text})) {
        input.value = '';
        input.focus();
    }
});
enableEnterSend(input, composer);

if (savedName) join(savedName);
