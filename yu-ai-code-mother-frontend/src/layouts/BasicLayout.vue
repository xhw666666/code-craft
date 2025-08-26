<template>
  <a-layout class="basic-layout">
    <!-- 顶部导航栏 -->
    <GlobalHeader />
    <!-- 主要内容区域 -->
    <a-layout-content class="main-content" :class="{ 'auth-page': isAuthPage }">
      <router-view />
    </a-layout-content>
    <!-- 底部版权信息 - 只在非登录/注册页面显示 -->
    <GlobalFooter v-if="!isAuthPage" />
  </a-layout>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import GlobalHeader from '@/components/GlobalHeader.vue'
import GlobalFooter from '@/components/GlobalFooter.vue'

const route = useRoute()

// 判断是否为登录/注册页面
const isAuthPage = computed(() => {
  return route.path === '/user/login' || route.path === '/user/register'
})
</script>

<style scoped>
.basic-layout {
  background: linear-gradient(135deg, var(--bg-dark) 0%, var(--bg-primary) 25%, var(--bg-secondary) 50%, var(--bg-tertiary) 75%, var(--bg-primary) 100%);
  background-size: 400% 400%;
  animation: gradientShift 20s ease infinite;
  min-height: 100vh;
  position: relative;
}

.basic-layout::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    linear-gradient(rgba(0, 212, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 255, 0.1) 1px, transparent 1px),
    linear-gradient(rgba(255, 0, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 0, 255, 0.05) 1px, transparent 1px);
  background-size: 50px 50px, 50px 50px, 10px 10px, 10px 10px;
  animation: gridMove 20s linear infinite;
  pointer-events: none;
  z-index: -1;
}

.main-content {
  width: 100%;
  padding: 0;
  background: transparent;
  margin: 0;
  min-height: calc(100vh - 72px);
  position: relative;
  box-sizing: border-box;
}

/* 登录和注册页面的特殊背景和居中 */
.main-content.auth-page {
  background: transparent !important;
  min-height: calc(100vh - 72px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-lg);
  box-sizing: border-box;
}

/* 确保导航栏正确显示 */
:deep(.ant-layout-header) {
  height: 72px !important;
  line-height: 72px !important;
  padding: 0 !important;
  background: transparent !important;
  border: none !important;
}

/* 动态背景渐变动画 */
@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

/* 科技网格背景 */
@keyframes gridMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}
</style>
