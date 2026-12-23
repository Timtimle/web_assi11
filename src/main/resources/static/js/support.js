'use strict';

const statusLabel = document.getElementById('agent-connection');
const countLabel = document.getElementById('conversation-count');
const listElement = document.getElementById('conversation-list');
const searchInput = document.getElementById('search-conversations');
const headingName = document.getElementById('active-name');
const headingSubtitle = document.getElementById('active-subtitle');
const activeAvatar = document.getElementById('active-avatar');
const messageList = document.getElementById('agent-messages');
const agentInput = document.getElementById('agent-input');
const sendButton = document.getElementById('agent-send');
const statusButton = document.getElementById('toggle-status');
const form = document.getElementById('agent-form');

let conversations = [];
let selectedId = null;
let connected = false;
let sessionReady = false;

const client = new ChatConnection(event => {
    switch (event.type) {
        case 'conversation-list': {
            const justReady = !sessionReady;
            sessionReady = true;
            conversations = event.conversations || [];
            updateList();
            if (!selectedId && conversations.length) {
                choose(conversations[0].id);
            } else {
                updateActive();
                if (justReady && selectedId) {
                    client.send({type: 'open', conversationId: selectedId});
                }
            }
            break;
        }
        case 'history':
            if (event.conversationId === selectedId) {
                renderHistory(messageList, event.messages, 'AGENT');
                updateActive();
            }
            break;
        case 'message':
            if (event.message.conversationId === selectedId) {
                renderMessage(messageList, event.message, 'AGENT');
            }
            break;
        case 'conversation-updated':
            conversations = conversations.map(conversation =>
                conversation.id === event.conversation.id ? event.conversation : conversation);
            updateList();
            updateActive();
            break;
        case 'error':
            alert(event.message);
            break;
    }
}, state => {
    connected = state === 'connected';
    statusLabel.textContent = connected ? 'Đang trực tuyến' : 'Mất kết nối · đang thử lại';
    if (!connected) sessionReady = false;
    updateActive();
});

function selected() {
    return conversations.find(conversation => conversation.id === selectedId) || null;
}

function choose(id) {
    selectedId = id;
    renderHistory(messageList, [], 'AGENT');
    updateList();
    updateActive();
    if (connected && sessionReady) client.send({type: 'open', conversationId: id});
}

function updateList() {
    countLabel.textContent = String(conversations.length);
    listElement.replaceChildren();
    const search = searchInput.value.trim().toLowerCase();
    const filtered = conversations.filter(conversation =>
        conversation.customerName.toLowerCase().includes(search));
    if (!filtered.length) {
        const empty = document.createElement('div');
        empty.className = 'inbox-empty';
        empty.textContent = search ? 'Không tìm thấy khách hàng.' : 'Chưa có cuộc trò chuyện.';
        listElement.append(empty);
        return;
    }
    filtered.forEach(conversation => {
        const button = document.createElement('button');
        button.type = 'button';
        button.className = `conversation-item${selectedId === conversation.id ? ' selected' : ''}`;
        button.addEventListener('click', () => choose(conversation.id));

        const avatar = document.createElement('span');
        avatar.className = 'customer-avatar';
        avatar.textContent = initials(conversation.customerName);

        const copy = document.createElement('div');
        copy.className = 'conversation-copy';
        const top = document.createElement('div');
        top.className = 'conversation-top';
        const name = document.createElement('span');
        name.className = 'conversation-name';
        name.textContent = conversation.customerName;
        const time = document.createElement('span');
        time.className = 'conversation-time';
        time.textContent = fmtTime(conversation.updatedAt);
        const preview = document.createElement('div');
        preview.className = `conversation-preview${conversation.status === 'CLOSED' ? ' closed-preview' : ''}`;
        preview.textContent = conversation.status === 'CLOSED' ? 'Đã đóng · ' + (conversation.lastMessage || '')
            : (conversation.lastMessage || 'Chưa có tin nhắn');
        top.append(name, time);
        copy.append(top, preview);
        button.append(avatar, copy);
        listElement.append(button);
    });
}

function updateActive() {
    const conversation = selected();
    headingName.textContent = conversation?.customerName || 'Chọn một cuộc trò chuyện';
    headingSubtitle.textContent = !conversation ? 'Tin nhắn sẽ hiển thị ở đây'
        : conversation.status === 'CLOSED' ? 'Cuộc trò chuyện đã đóng' : 'Đang trò chuyện';
    activeAvatar.textContent = initials(conversation?.customerName || 'KH');
    agentInput.disabled = !connected || !sessionReady || !conversation || conversation.status !== 'OPEN';
    agentInput.placeholder = conversation?.status === 'CLOSED'
        ? 'Mở lại cuộc trò chuyện để trả lời...'
        : 'Nhập câu trả lời...';
    sendButton.disabled = agentInput.disabled;
    statusButton.hidden = !conversation;
    statusButton.disabled = !connected || !sessionReady;
    statusButton.textContent = conversation?.status === 'CLOSED'
        ? 'Mở lại cuộc trò chuyện' : 'Đóng cuộc trò chuyện';
}

form.addEventListener('submit', event => {
    event.preventDefault();
    const text = agentInput.value.trim();
    if (!text || !connected || !selectedId || text.length > 1000) return;
    if (client.send({type: 'send', conversationId: selectedId, text})) {
        agentInput.value = '';
        agentInput.focus();
    }
});
statusButton.addEventListener('click', () => {
    const conversation = selected();
    if (!conversation || !connected) return;
    client.send({type: 'set-status', conversationId: conversation.id,
        status: conversation.status === 'CLOSED' ? 'OPEN' : 'CLOSED'});
});
searchInput.addEventListener('input', updateList);
enableEnterSend(agentInput, form);
client.connect({type: 'hello', role: 'AGENT'});
