'use strict';

class ChatConnection {
    constructor(onMessage, onState) {
        this.onMessage = onMessage;
        this.onState = onState;
        this.socket = null;
        this.hello = null;
        this.reconnectTimer = null;
    }

    connect(hello) {
        this.hello = hello;
        clearTimeout(this.reconnectTimer);
        const scheme = location.protocol === 'https:' ? 'wss:' : 'ws:';
        this.socket = new WebSocket(`${scheme}//${location.host}/ws/chat`);
        this.onState('connecting');

        this.socket.onopen = () => {
            this.onState('connected');
            this.send(this.hello);
        };
        this.socket.onmessage = event => {
            try {
                this.onMessage(JSON.parse(event.data));
            } catch (error) {
                console.error('Could not read WebSocket event', error);
            }
        };
        this.socket.onclose = () => {
            this.onState('disconnected');
            this.reconnectTimer = setTimeout(() => this.connect(this.hello), 1800);
        };
        this.socket.onerror = () => this.onState('disconnected');
    }

    send(data) {
        if (!this.socket || this.socket.readyState !== WebSocket.OPEN) return false;
        this.socket.send(JSON.stringify(data));
        return true;
    }
}

const fmtTime = iso => {
    if (!iso) return '';
    const date = new Date(iso);
    return Number.isNaN(date.getTime()) ? '' : date.toLocaleTimeString('vi-VN', {hour: '2-digit', minute: '2-digit'});
};

const initials = name => (name || 'KH').trim().split(/\s+/).slice(-2).map(word => word.charAt(0)).join('').toUpperCase();

function renderMessage(container, message, myRole) {
    container.querySelector('.empty-chat')?.remove();
    const row = document.createElement('div');
    row.className = `message-row${message.sender === myRole ? ' mine' : ''}`;
    const author = document.createElement('div');
    author.className = 'message-author';
    author.textContent = message.senderName || (message.sender === 'AGENT' ? 'Nhân viên hỗ trợ' : 'Khách hàng');
    const bubble = document.createElement('div');
    bubble.className = 'message-bubble';
    bubble.textContent = message.text;
    const time = document.createElement('div');
    time.className = 'message-time';
    time.textContent = fmtTime(message.createdAt);
    row.append(author, bubble, time);
    container.append(row);
    container.scrollTop = container.scrollHeight;
}

function renderHistory(container, messages, myRole) {
    container.replaceChildren();
    if (!messages || !messages.length) {
        const empty = document.createElement('div');
        empty.className = 'empty-chat';
        empty.textContent = 'Chưa có tin nhắn nào. Bắt đầu cuộc trò chuyện nhé.';
        container.append(empty);
        return;
    }
    messages.forEach(message => renderMessage(container, message, myRole));
}

function enableEnterSend(textarea, form) {
    textarea.addEventListener('keydown', event => {
        if (event.key === 'Enter' && !event.shiftKey && !event.isComposing) {
            event.preventDefault();
            form.requestSubmit();
        }
    });
}
