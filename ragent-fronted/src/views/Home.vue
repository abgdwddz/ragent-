<template>
  <div class="home">
    <div class="home-card">
      <h1 class="title">Ragent AI 应用平台</h1>
      <p class="subtitle">选择一个 AI 应用开始体验</p>
      <div class="app-grid">
        <div class="app-item" @click="$router.push('/love-app')">
          <div class="app-icon">💕</div>
          <div class="app-name">AI 恋爱大师</div>
          <div class="app-desc">专业的恋爱心理顾问，为你解答恋爱难题</div>
        </div>
        <div class="app-item" @click="$router.push('/manus-app')">
          <div class="app-icon">🤖</div>
          <div class="app-name">AI 超级智能体</div>
          <div class="app-desc">全能的 AI 助手，可以调用各种工具完成任务</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.home {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.home-card {
  text-align: center;
  padding: 60px 40px;
}

.title {
  color: #fff;
  font-size: 36px;
  margin-bottom: 8px;
}

.subtitle {
  color: rgba(255, 255, 255, 0.8);
  font-size: 16px;
  margin-bottom: 48px;
}

.app-grid {
  display: flex;
  gap: 32px;
  justify-content: center;
  flex-wrap: wrap;
}

.app-item {
  width: 240px;
  padding: 32px 24px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  cursor: pointer;
  transition: transform 0.2s, background 0.2s;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.app-item:hover {
  transform: translateY(-4px);
  background: rgba(255, 255, 255, 0.25);
}

.app-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.app-name {
  color: #fff;
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 8px;
}

.app-desc {
  color: rgba(255, 255, 255, 0.75);
  font-size: 14px;
  line-height: 1.6;
}
</style>
