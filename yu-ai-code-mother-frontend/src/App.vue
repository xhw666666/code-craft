<script setup lang="ts">
import BasicLayout from '@/layouts/BasicLayout.vue'
</script>

<template>
  <BasicLayout />
</template>

<style>
/* 高级现代设计系统 - CSS变量 */
:root {
  /* 主色调 - 深蓝紫色系 */
  --primary-color: #1e40af;
  --primary-hover: #1e3a8a;
  --primary-light: #3b82f6;
  --primary-dark: #0f172a;
  
  /* 辅助色 - 现代配色 */
  --secondary-color: #7c3aed;
  --accent-color: #06b6d4;
  --success-color: #059669;
  --warning-color: #d97706;
  --error-color: #dc2626;
  
  /* 中性色 - 高级灰阶 */
  --text-primary: #0f172a;
  --text-secondary: #334155;
  --text-tertiary: #64748b;
  --text-disabled: #94a3b8;
  
  /* 背景色 - 现代渐变 */
  --bg-primary: #ffffff;
  --bg-secondary: #f8fafc;
  --bg-tertiary: #f1f5f9;
  --bg-elevated: rgba(255, 255, 255, 0.95);
  --bg-glass: rgba(255, 255, 255, 0.8);
  
  /* 边框和阴影 - 精致设计 */
  --border-color: #e2e8f0;
  --border-light: #f1f5f9;
  --shadow-sm: 0 1px 3px 0 rgba(0, 0, 0, 0.1), 0 1px 2px 0 rgba(0, 0, 0, 0.06);
  --shadow-md: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  --shadow-lg: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
  --shadow-xl: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  --shadow-2xl: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  --shadow-glow: 0 0 20px rgba(30, 64, 175, 0.15);
  
  /* 圆角 - 现代设计 */
  --radius-sm: 8px;
  --radius-md: 12px;
  --radius-lg: 16px;
  --radius-xl: 20px;
  --radius-2xl: 24px;
  --radius-full: 9999px;
  
  /* 间距 - 8px网格系统 */
  --spacing-xs: 4px;
  --spacing-sm: 8px;
  --spacing-md: 16px;
  --spacing-lg: 24px;
  --spacing-xl: 32px;
  --spacing-2xl: 48px;
  --spacing-3xl: 64px;
  
  /* 动画 - 流畅过渡 */
  --transition-fast: 0.15s cubic-bezier(0.4, 0, 0.2, 1);
  --transition-normal: 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  --transition-slow: 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  --ease-out: cubic-bezier(0, 0, 0.2, 1);
  --ease-in: cubic-bezier(0.4, 0, 1, 1);
  
  /* 字体 - 现代字体栈 */
  --font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 
    'Oxygen', 'Ubuntu', 'Cantarell', 'Fira Sans', 'Droid Sans', 'Helvetica Neue', sans-serif;
  --font-mono: 'JetBrains Mono', 'Fira Code', 'Monaco', 'Consolas', 'Liberation Mono', monospace;
  
  /* 字体大小 - 现代比例 */
  --text-xs: 0.75rem;
  --text-sm: 0.875rem;
  --text-base: 1rem;
  --text-lg: 1.125rem;
  --text-xl: 1.25rem;
  --text-2xl: 1.5rem;
  --text-3xl: 1.875rem;
  --text-4xl: 2.25rem;
  --text-5xl: 3rem;
  
  /* 行高 - 现代排版 */
  --leading-none: 1;
  --leading-tight: 1.25;
  --leading-snug: 1.375;
  --leading-normal: 1.5;
  --leading-relaxed: 1.625;
  --leading-loose: 2;
}

/* 全局样式优化 */
* {
  box-sizing: border-box;
}

html {
  font-size: 16px;
  line-height: var(--leading-normal);
  overflow-x: hidden;
  scroll-behavior: smooth;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

body {
  margin: 0;
  padding: 0;
  font-family: var(--font-family);
  font-weight: 400;
  color: var(--text-primary);
  background-color: var(--bg-secondary);
  overflow-x: hidden;
}

/* 滚动条样式 - 现代设计 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: var(--bg-tertiary);
  border-radius: var(--radius-sm);
}

::-webkit-scrollbar-thumb {
  background: var(--text-tertiary);
  border-radius: var(--radius-sm);
  transition: background var(--transition-fast);
}

::-webkit-scrollbar-thumb:hover {
  background: var(--text-secondary);
}

/* 选择文本样式 */
::selection {
  background: var(--primary-light);
  color: var(--primary-dark);
}

/* 焦点样式 - 现代可访问性 */
:focus-visible {
  outline: 2px solid var(--primary-color);
  outline-offset: 2px;
  border-radius: var(--radius-sm);
}

/* 链接样式 - 现代交互 */
a {
  color: var(--primary-color);
  text-decoration: none;
  transition: all var(--transition-fast);
  border-radius: var(--radius-sm);
}

a:hover {
  color: var(--primary-hover);
  text-decoration: underline;
}

/* 按钮基础样式 - 现代设计 */
.ant-btn {
  border-radius: var(--radius-md);
  font-weight: 500;
  font-family: var(--font-family);
  transition: all var(--transition-normal);
  box-shadow: var(--shadow-sm);
  border: none;
  position: relative;
  overflow: hidden;
}

.ant-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left var(--transition-slow);
}

.ant-btn:hover::before {
  left: 100%;
}

.ant-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.ant-btn:active {
  transform: translateY(0);
}

/* 输入框样式 - 现代设计 */
.ant-input, .ant-input-affix-wrapper {
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color);
  transition: all var(--transition-normal);
  font-family: var(--font-family);
  background: var(--bg-primary);
}

.ant-input:focus, .ant-input-affix-wrapper:focus,
.ant-input-affix-wrapper-focused {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(30, 64, 175, 0.1);
  transform: translateY(-1px);
}

/* 卡片样式 - 现代设计 */
.ant-card {
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-normal);
  background: var(--bg-primary);
  overflow: hidden;
}

.ant-card:hover {
  box-shadow: var(--shadow-xl);
  transform: translateY(-4px);
}

/* 菜单样式 - 现代设计 */
.ant-menu {
  border-radius: var(--radius-md);
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
}

.ant-menu-item {
  border-radius: var(--radius-sm);
  margin: 2px 8px;
  transition: all var(--transition-fast);
}

.ant-menu-item:hover {
  background: rgba(30, 64, 175, 0.1);
  transform: translateX(4px);
}

/* 分页样式 - 现代设计 */
.ant-pagination-item {
  border-radius: var(--radius-sm);
  border: 1px solid var(--border-color);
  transition: all var(--transition-fast);
}

.ant-pagination-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-1px);
}

.ant-pagination-prev, .ant-pagination-next {
  border-radius: var(--radius-sm);
}

/* 模态框样式 - 现代设计 */
.ant-modal-content {
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-2xl);
  border: none;
  overflow: hidden;
}

.ant-modal-header {
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-light);
}

/* 下拉菜单样式 - 现代设计 */
.ant-dropdown-menu {
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-xl);
  border: 1px solid var(--border-light);
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
  padding: var(--spacing-sm);
}

/* 消息提示样式 - 现代设计 */
.ant-message-notice-content {
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-lg);
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
}

/* 工具提示样式 - 现代设计 */
.ant-tooltip-inner {
  border-radius: var(--radius-sm);
  background: var(--primary-dark);
  color: white;
  font-weight: 500;
}

/* 加载动画 - 现代设计 */
.ant-spin-dot-item {
  background-color: var(--primary-color);
}

/* 响应式字体 */
@media (max-width: 768px) {
  html {
    font-size: 14px;
  }
}

/* 深色模式支持 - 现代配色 */
@media (prefers-color-scheme: dark) {
  :root {
    --bg-primary: #0f172a;
    --bg-secondary: #020617;
    --bg-tertiary: #1e293b;
    --text-primary: #f8fafc;
    --text-secondary: #cbd5e1;
    --text-tertiary: #94a3b8;
    --border-color: #334155;
    --border-light: #1e293b;
    --bg-glass: rgba(15, 23, 42, 0.8);
  }
}

/* 现代动画关键帧 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

@keyframes bounce {
  0%, 20%, 53%, 80%, 100% {
    transform: translateY(0);
  }
  40%, 43% {
    transform: translateY(-30px);
  }
  70% {
    transform: translateY(-15px);
  }
  90% {
    transform: translateY(-4px);
  }
}

/* 现代工具类 */
.animate-fade-in {
  animation: fadeInUp 0.6s var(--ease-out);
}

.animate-slide-in {
  animation: slideInRight 0.6s var(--ease-out);
}

.animate-pulse {
  animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

.animate-bounce {
  animation: bounce 1s infinite;
}

/* 现代布局工具 */
.glass-effect {
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.gradient-bg {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
}

.gradient-text {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
</style>
