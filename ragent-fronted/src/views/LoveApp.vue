<template>
  <ChatRoom
    title="AI 恋爱大师"
    subtitle="你的专属恋爱心理顾问"
    :api-path="'/ai/love_app/chat/sse'"
    :api-params="(msg) => ({ message: msg, chatId })"
  />
</template>

<script setup>
import { ref } from 'vue'
import ChatRoom from '../components/ChatRoom.vue'

const chatId = ref(crypto.randomUUID())
</script>
