<template>
  <ChatRoom
    title="AI 超级智能体"
    subtitle="全能 AI 助手，随时为你效劳"
    :api-path="'/ai/manus/chat'"
    :api-params="(msg) => ({ message: msg })"
  />
</template>

<script setup>
import ChatRoom from '../components/ChatRoom.vue'
</script>
