document.addEventListener('DOMContentLoaded', () => {
    const chatForm = document.getElementById('chatForm');
    const userInput = document.getElementById('userInput');
    const messagesArea = document.getElementById('messagesArea');
    const personalityOptions = document.querySelectorAll('.personality-option');
    const headerPersonality = document.getElementById('headerPersonality');
    const sessionIdInput = document.getElementById('sessionIdInput');
    const updateSessionBtn = document.getElementById('updateSessionBtn');
    const clearChatBtn = document.getElementById('clearChatBtn');

    let currentPersonality = 'helper';
    let sessionId = localStorage.getItem('chatSessionId') || `session-${Math.random().toString(36).substr(2, 9)}`;
    
    // Initialize UI
    sessionIdInput.value = sessionId;
    localStorage.setItem('chatSessionId', sessionId);
    loadHistory();

    // Personality Selection
    personalityOptions.forEach(option => {
        option.addEventListener('click', () => {
            personalityOptions.forEach(opt => opt.classList.remove('active'));
            option.classList.add('active');
            currentPersonality = option.dataset.personality;
            headerPersonality.textContent = option.querySelector('span').textContent;
        });
    });

    // Update Session
    updateSessionBtn.addEventListener('click', () => {
        const newSessionId = sessionIdInput.value.trim();
        if (newSessionId) {
            sessionId = newSessionId;
            localStorage.setItem('chatSessionId', sessionId);
            messagesArea.innerHTML = '';
            addMessage('System', 'Session updated. Loading history...', 'ai-message');
            loadHistory();
        }
    });

    // Clear Chat UI
    clearChatBtn.addEventListener('click', () => {
        messagesArea.innerHTML = '';
        addMessage('AI', 'Chat cleared. How can I help you now?', 'ai-message');
    });

    // Handle Form Submit
    chatForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const text = userInput.value.trim();
        if (!text) return;

        // Add user message to UI
        addMessage('User', text, 'user-message');
        userInput.value = '';
        
        // Show loading state
        const loadingMsg = addMessage('AI', '...', 'ai-message loading');
        
        try {
            const response = await fetch('/api/v1/chat', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    question: text,
                    personality: currentPersonality,
                    sessionId: sessionId
                })
            });

            const data = await response.json();
            
            // Remove loading and add real response
            loadingMsg.remove();
            
            if (response.ok) {
                addMessage('AI', data.answer, 'ai-message');
            } else {
                addMessage('Error', data.message || 'Something went wrong', 'ai-message error');
            }
        } catch (error) {
            loadingMsg.remove();
            addMessage('Error', 'Could not connect to the service.', 'ai-message error');
        }
    });

    function addMessage(sender, text, className) {
        const messageDiv = document.createElement('div');
        messageDiv.className = `message ${className}`;
        
        const bubble = document.createElement('div');
        bubble.className = 'bubble';
        bubble.textContent = text;
        
        messageDiv.appendChild(bubble);
        messagesArea.appendChild(messageDiv);
        
        // Scroll to bottom
        messagesArea.scrollTop = messagesArea.scrollHeight;
        
        return messageDiv;
    }

    async function loadHistory() {
        try {
            const response = await fetch(`/api/v1/history/${sessionId}`);
            if (response.ok) {
                const history = await response.json();
                if (history.length > 0) {
                    messagesArea.innerHTML = '';
                    history.forEach(entry => {
                        addMessage('User', entry.request.question, 'user-message');
                        addMessage('AI', entry.response.answer, 'ai-message');
                    });
                }
            }
        } catch (error) {
            console.error('Failed to load history', error);
        }
    }
});
