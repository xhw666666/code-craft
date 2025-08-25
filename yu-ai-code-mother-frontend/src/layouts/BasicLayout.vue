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
  background: none;
  min-height: 100vh;
}

.main-content {
  width: 100%;
  padding: 0;
  background: none;
  margin: 0;
  min-height: calc(100vh - 72px);
}

/* 登录和注册页面的特殊背景和居中 */
.main-content.auth-page {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%) !important;
  min-height: calc(100vh - 72px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-lg);
  box-sizing: border-box;
}
</style>
