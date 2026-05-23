<template>
  <div class="chat-container">
    <!-- 顶部标题栏 -->
    <header class="chat-header">
      <button class="back-btn" @click="$router.push('/')" title="返回首页">
        ← 返回
      </button>
      <div class="header-info">
        <h2>{{ title }}</h2>
        <span class="subtitle">{{ subtitle }}</span>
      </div>
      <button class="clear-btn" @click="clearMessages" title="清空对话">
        清空
      </button>
    </header>

    <!-- 消息列表 -->
    <div class="message-list" ref="messageListRef">
      <div v-if="messages.length === 0" class="empty-hint">
        开始和 AI 对话吧
      </div>
      <div
        v-for="msg in messages"
        :key="msg.id"
        class="message-row"
        :class="msg.role"
      >
        <div class="message-avatar">
          {{ msg.role === 'user' ? '👤' : '🤖' }}
        </div>
        <div class="message-bubble" :class="msg.role">
          <div class="message-text">{{ msg.content }}</div>
          <div class="message-time">{{ msg.time }}</div>
        </div>
      </div>
      <!-- 流式输出中的 AI 消息 -->
      <div v-if="streaming" class="message-row assistant">
        <div class="message-avatar">🤖</div>
        <div class="message-bubble assistant">
          <div class="message-text">
            {{ streamingContent }}<span class="cursor-blink">|</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 输入区域 -->
    <div class="input-area">
      <textarea
        v-model="inputText"
        class="input-textarea"
        placeholder="输入你的问题... (Shift+Enter 换行，Enter 发送)"
        rows="2"
        :disabled="streaming"
        @keydown="handleKeydown"
      ></textarea>
      <button
        class="send-btn"
        :disabled="!inputText.trim() || streaming"
        @click="sendMessage"
      >
        {{ streaming ? '回复中...' : '发送' }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onBeforeUnmount } from 'vue'
import { buildSseUrl } from '../api'

const props = defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  apiPath: { type: String, required: true },
  apiParams: { type: Function, required: true }
})

const messages = ref([])
const inputText = ref('')
const streaming = ref(false)
const streamingContent = ref('')
const messageListRef = ref(null)
let eventSource = null

function formatTime() {
  const now = new Date()
  return `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
}

function scrollToBottom() {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

function sendMessage() {
  const text = inputText.value.trim()
  if (!text || streaming.value) return

  messages.value.push({
    id: Date.now(),
    role: 'user',
    content: text,
    time: formatTime()
  })
  inputText.value = ''
  scrollToBottom()

  streaming.value = true
  streamingContent.value = ''

  const url = buildSseUrl(props.apiPath, props.apiParams(text))

  eventSource = new EventSource(url)

  eventSource.onmessage = (event) => {
    if (event.data) {
      streamingContent.value += event.data
      scrollToBottom()
    }
  }

  eventSource.addEventListener('error', (err) => {
    if (eventSource.readyState === EventSource.CLOSED) {
      finishStreaming()
    } else {
      // 重连或临时错误时不中断
      console.warn('SSE 连接异常，尝试重连...', err)
    }
  })

  // 服务端主动发送 complete 事件表示结束
  eventSource.addEventListener('complete', () => {
    finishStreaming()
  })

  // 兜底：监听 close 事件（Spring SseEmitter 完成时会自动关闭）
  eventSource.addEventListener('close', () => {
    finishStreaming()
  })
}

function finishStreaming() {
  if (streamingContent.value) {
    messages.value.push({
      id: Date.now(),
      role: 'assistant',
      content: streamingContent.value,
      time: formatTime()
    })
  }
  streamingContent.value = ''
  streaming.value = false
  closeEventSource()
  scrollToBottom()
}

function closeEventSource() {
  if (eventSource) {
    eventSource.close()
    eventSource = null
  }
}

function clearMessages() {
  messages.value = []
  streamingContent.value = ''
}

function handleKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

onBeforeUnmount(() => {
  closeEventSource()
})
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f5f5f5;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  flex-shrink: 0;
}

.back-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: #fff;
  padding: 6px 14px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.2s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.35);
}

.header-info {
  text-align: center;
}

.header-info h2 {
  margin: 0;
  font-size: 18px;
}

.subtitle {
  font-size: 12px;
  opacity: 0.8;
}

.clear-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: #fff;
  padding: 6px 14px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.2s;
}

.clear-btn:hover {
  background: rgba(255, 255, 255, 0.35);
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  scroll-behavior: smooth;
}

.empty-hint {
  text-align: center;
  color: #bbb;
  margin-top: 120px;
  font-size: 16px;
}

.message-row {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  max-width: 80%;
}

.message-row.user {
  margin-left: auto;
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
  background: #fff;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 12px;
  line-height: 1.6;
}

.message-bubble.user {
  background: #667eea;
  color: #fff;
  border-bottom-right-radius: 4px;
}

.message-bubble.assistant {
  background: #fff;
  color: #333;
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.message-text {
  word-break: break-word;
  white-space: pre-wrap;
}

.message-time {
  font-size: 11px;
  margin-top: 4px;
  opacity: 0.6;
}

.message-row.user .message-time {
  text-align: right;
}

.cursor-blink {
  animation: blink 0.8s infinite;
  color: #667eea;
  font-weight: bold;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}

.input-area {
  display: flex;
  gap: 10px;
  padding: 14px 20px;
  background: #fff;
  border-top: 1px solid #eee;
  flex-shrink: 0;
}

.input-textarea {
  flex: 1;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 10px 14px;
  font-size: 14px;
  outline: none;
  resize: none;
  font-family: inherit;
  line-height: 1.5;
}

.input-textarea:focus {
  border-color: #667eea;
}

.send-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  padding: 10px 24px;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  white-space: nowrap;
  transition: opacity 0.2s;
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
