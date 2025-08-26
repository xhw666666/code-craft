<script setup lang="ts">
import BasicLayout from '@/layouts/BasicLayout.vue'
</script>

<template>
  <BasicLayout />
</template>

<style>
/* 炫酷科技风格设计系统 - CSS变量 */
:root {
  /* 主色调 - 霓虹科技色彩 */
  --primary-color: #00d4ff;
  --primary-hover: #0099cc;
  --primary-light: #66e6ff;
  --primary-dark: #0066cc;
  
  /* 辅助色 - 炫酷配色 */
  --secondary-color: #ff00ff;
  --accent-color: #00ff88;
  --success-color: #00ffaa;
  --warning-color: #ffaa00;
  --error-color: #ff0066;
  
  /* 霓虹色彩 */
  --neon-blue: #00d4ff;
  --neon-pink: #ff00ff;
  --neon-green: #00ff88;
  --neon-purple: #8a2be2;
  --neon-cyan: #00ffff;
  --neon-yellow: #ffff00;
  
  /* 中性色 - 深色科技风格 */
  --text-primary: #ffffff;
  --text-secondary: #b0b0b0;
  --text-tertiary: #808080;
  --text-disabled: #404040;
  
  /* 背景色 - 深色科技渐变 */
  --bg-primary: #0a0a0a;
  --bg-secondary: #111111;
  --bg-tertiary: #1a1a1a;
  --bg-elevated: rgba(26, 26, 26, 0.95);
  --bg-glass: rgba(10, 10, 10, 0.8);
  --bg-dark: #000000;
  
  /* 边框和阴影 - 霓虹发光效果 */
  --border-color: #333333;
  --border-light: #222222;
  --border-neon: #00d4ff;
  --shadow-sm: 0 0 10px rgba(0, 212, 255, 0.3);
  --shadow-md: 0 0 20px rgba(0, 212, 255, 0.4);
  --shadow-lg: 0 0 30px rgba(0, 212, 255, 0.5);
  --shadow-xl: 0 0 40px rgba(0, 212, 255, 0.6);
  --shadow-2xl: 0 0 50px rgba(0, 212, 255, 0.7);
  --shadow-glow: 0 0 30px rgba(0, 212, 255, 0.8);
  --shadow-neon: 0 0 20px rgba(255, 0, 255, 0.6);
  
  /* 圆角 - 现代科技 */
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
  
  /* 动画 - 流畅科技过渡 */
  --transition-fast: 0.15s cubic-bezier(0.4, 0, 0.2, 1);
  --transition-normal: 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  --transition-slow: 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  --ease-out: cubic-bezier(0, 0, 0.2, 1);
  --ease-in: cubic-bezier(0.4, 0, 1, 1);
  
  /* 字体 - 科技字体栈 */
  --font-family: 'Orbitron', 'Rajdhani', 'Exo 2', 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 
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

/* 全局文字样式优化 - 提高对比度和可读性 */
body {
  margin: 0;
  padding: 0;
  font-family: var(--font-family);
  font-weight: 400;
  color: var(--text-primary);
  background: linear-gradient(135deg, var(--bg-dark) 0%, var(--bg-primary) 25%, var(--bg-secondary) 50%, var(--bg-tertiary) 75%, var(--bg-primary) 100%);
  background-size: 400% 400%;
  animation: gradientShift 15s ease infinite;
  overflow-x: hidden;
  position: relative;
  text-rendering: optimizeLegibility;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* 文字对比度优化 */
h1, h2, h3, h4, h5, h6 {
  color: #ffffff !important;
  text-shadow: 0 0 10px rgba(0, 0, 0, 0.8), 0 0 20px rgba(0, 0, 0, 0.6) !important;
  font-weight: 600 !important;
}

p, span, div {
  color: #f0f0f0 !important;
  text-shadow: 0 0 8px rgba(0, 0, 0, 0.7) !important;
}

/* 确保重要文字更加清晰 */
.important-text {
  color: #ffffff !important;
  text-shadow: 0 0 12px rgba(0, 0, 0, 0.9), 0 0 24px rgba(0, 0, 0, 0.7) !important;
  font-weight: 500 !important;
}

/* 动态背景渐变动画 */
@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

/* 科技网格背景 */
body::before {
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

@keyframes gridMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}

/* 滚动条样式 - 科技发光设计 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: var(--bg-tertiary);
  border-radius: var(--radius-sm);
}

::-webkit-scrollbar-thumb {
  background: var(--neon-blue);
  border-radius: var(--radius-sm);
  box-shadow: 0 0 10px var(--neon-blue);
  transition: all var(--transition-fast);
}

::-webkit-scrollbar-thumb:hover {
  background: var(--neon-cyan);
  box-shadow: 0 0 15px var(--neon-cyan);
}

/* 选择文本样式 */
::selection {
  background: var(--neon-blue);
  color: var(--bg-dark);
}

/* 焦点样式 - 科技可访问性 */
:focus-visible {
  outline: 2px solid var(--neon-blue);
  outline-offset: 2px;
  border-radius: var(--radius-sm);
  box-shadow: 0 0 10px var(--neon-blue);
}

/* 链接样式 - 科技交互 */
a {
  color: var(--neon-blue);
  text-decoration: none;
  transition: all var(--transition-fast);
  border-radius: var(--radius-sm);
  position: relative;
}

a::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 2px;
  background: var(--neon-blue);
  transition: width var(--transition-normal);
  box-shadow: 0 0 10px var(--neon-blue);
}

a:hover::after {
  width: 100%;
}

a:hover {
  color: var(--neon-cyan);
  text-shadow: 0 0 10px var(--neon-cyan);
}

/* 按钮基础样式 - 科技发光设计 */
.ant-btn {
  border-radius: var(--radius-md);
  font-weight: 500;
  font-family: var(--font-family);
  transition: all var(--transition-normal);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-neon);
  position: relative;
  overflow: hidden;
  background: var(--bg-elevated);
  color: var(--text-primary);
}

.ant-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.3), transparent);
  transition: left var(--transition-slow);
}

.ant-btn:hover::before {
  left: 100%;
}

.ant-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
  border-color: var(--neon-cyan);
  color: var(--neon-cyan);
  text-shadow: 0 0 10px var(--neon-cyan);
}

.ant-btn:active {
  transform: translateY(0);
}

/* 主要按钮特殊样式 */
.ant-btn-primary {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-purple) 100%);
  border-color: var(--neon-blue);
  color: var(--bg-dark);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.5);
}

.ant-btn-primary:hover {
  background: linear-gradient(135deg, var(--neon-cyan) 0%, var(--neon-pink) 100%);
  border-color: var(--neon-cyan);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.8);
  color: var(--bg-dark);
}

/* 输入框样式 - 科技发光设计 */
.ant-input, .ant-input-affix-wrapper {
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color);
  transition: all var(--transition-normal);
  font-family: var(--font-family);
  background: var(--bg-elevated);
  color: var(--text-primary);
}

.ant-input:focus, .ant-input-affix-wrapper:focus,
.ant-input-affix-wrapper-focused {
  border-color: var(--neon-blue);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.5);
  transform: translateY(-1px);
  background: var(--bg-primary);
}

/* 卡片样式 - 科技发光设计 */
.ant-card {
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-normal);
  background: var(--bg-elevated);
  overflow: hidden;
  backdrop-filter: blur(20px);
}

.ant-card:hover {
  box-shadow: var(--shadow-xl);
  transform: translateY(-4px);
  border-color: var(--neon-blue);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.4);
}

/* 菜单样式 - 科技发光设计 */
.ant-menu {
  border-radius: var(--radius-md);
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
  border: 1px solid var(--border-color);
}

.ant-menu-item {
  border-radius: var(--radius-sm);
  margin: 2px 8px;
  transition: all var(--transition-fast);
  color: var(--text-primary);
}

.ant-menu-item:hover {
  background: rgba(0, 212, 255, 0.1);
  transform: translateX(4px);
  color: var(--neon-blue);
  text-shadow: 0 0 10px var(--neon-blue);
}

.ant-menu-item-selected {
  background: rgba(0, 212, 255, 0.2);
  color: var(--neon-blue);
  text-shadow: 0 0 10px var(--neon-blue);
}

/* 分页样式 - 科技发光设计 */
.ant-pagination-item {
  border-radius: var(--radius-sm);
  border: 1px solid var(--border-color);
  transition: all var(--transition-fast);
  background: var(--bg-elevated);
  color: var(--text-primary);
}

.ant-pagination-item:hover {
  border-color: var(--neon-blue);
  transform: translateY(-1px);
  box-shadow: 0 0 15px rgba(0, 212, 255, 0.4);
}

.ant-pagination-item-active {
  border-color: var(--neon-blue);
  background: var(--neon-blue);
  color: var(--bg-dark);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.6);
}

.ant-pagination-prev, .ant-pagination-next {
  border-radius: var(--radius-sm);
  color: var(--text-primary);
}

.ant-pagination-prev:hover, .ant-pagination-next:hover {
  color: var(--neon-blue);
}

/* 模态框样式 - 科技发光设计 */
.ant-modal-content {
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-2xl);
  border: 1px solid var(--border-color);
  overflow: hidden;
  background: var(--bg-elevated);
  backdrop-filter: blur(20px);
}

.ant-modal-header {
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-color);
}

.ant-modal-title {
  color: var(--text-primary);
}

/* 下拉菜单样式 - 科技发光设计 */
.ant-dropdown-menu {
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-xl);
  border: 1px solid var(--border-color);
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
  padding: var(--spacing-sm);
}

.ant-dropdown-menu-item {
  color: var(--text-primary);
  transition: all var(--transition-fast);
}

.ant-dropdown-menu-item:hover {
  background: rgba(0, 212, 255, 0.1);
  color: var(--neon-blue);
}

/* 消息提示样式 - 科技发光设计 */
.ant-message-notice-content {
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-lg);
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
  border: 1px solid var(--border-color);
}

/* 工具提示样式 - 科技发光设计 */
.ant-tooltip-inner {
  border-radius: var(--radius-sm);
  background: var(--bg-dark);
  color: var(--text-primary);
  font-weight: 500;
  border: 1px solid var(--neon-blue);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.5);
}

/* 加载动画 - 科技发光设计 */
.ant-spin-dot-item {
  background-color: var(--neon-blue);
  box-shadow: 0 0 10px var(--neon-blue);
}

/* 标签样式 - 科技发光设计 */
.ant-tag {
  border-radius: var(--radius-sm);
  border: 1px solid var(--border-color);
  background: var(--bg-elevated);
  color: var(--text-primary);
  transition: all var(--transition-fast);
}

.ant-tag:hover {
  border-color: var(--neon-blue);
  box-shadow: 0 0 15px rgba(0, 212, 255, 0.4);
  transform: translateY(-1px);
}

/* 警告框样式 - 科技发光设计 */
.ant-alert {
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color);
  background: var(--bg-elevated);
  backdrop-filter: blur(20px);
}

.ant-alert-info {
  border-color: var(--neon-blue);
  background: rgba(0, 212, 255, 0.1);
}

.ant-alert-success {
  border-color: var(--neon-green);
  background: rgba(0, 255, 136, 0.1);
}

.ant-alert-warning {
  border-color: var(--neon-yellow);
  background: rgba(255, 170, 0, 0.1);
}

.ant-alert-error {
  border-color: var(--neon-pink);
  background: rgba(255, 0, 102, 0.1);
}

/* 警告框文字优化 */
.ant-alert-message {
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.8) !important;
}

.ant-alert-description {
  color: #f0f0f0 !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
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

/* 炫酷动画关键帧 */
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

/* 新增炫酷动画 */
@keyframes neonPulse {
  0%, 100% {
    text-shadow: 0 0 10px var(--neon-blue), 0 0 20px var(--neon-blue), 0 0 30px var(--neon-blue);
  }
  50% {
    text-shadow: 0 0 20px var(--neon-blue), 0 0 30px var(--neon-blue), 0 0 40px var(--neon-blue);
  }
}

@keyframes neonGlow {
  0%, 100% {
    box-shadow: 0 0 10px var(--neon-blue), 0 0 20px var(--neon-blue);
  }
  50% {
    box-shadow: 0 0 20px var(--neon-blue), 0 0 30px var(--neon-blue), 0 0 40px var(--neon-blue);
  }
}

@keyframes matrixRain {
  0% {
    transform: translateY(-100vh);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(100vh);
    opacity: 0;
  }
}

@keyframes hologram {
  0%, 100% {
    opacity: 0.8;
    transform: scale(1) rotateY(0deg);
  }
  50% {
    opacity: 1;
    transform: scale(1.02) rotateY(5deg);
  }
}

@keyframes energyWave {
  0% {
    transform: scale(0);
    opacity: 1;
  }
  100% {
    transform: scale(4);
    opacity: 0;
  }
}

/* 炫酷工具类 */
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

.animate-neon-pulse {
  animation: neonPulse 2s ease-in-out infinite;
}

.animate-neon-glow {
  animation: neonGlow 2s ease-in-out infinite;
}

.animate-hologram {
  animation: hologram 3s ease-in-out infinite;
}

.animate-energy-wave {
  animation: energyWave 2s ease-out infinite;
}

/* 炫酷布局工具 */
.glass-effect {
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(0, 212, 255, 0.2);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.1);
}

.gradient-bg {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-purple) 50%, var(--neon-pink) 100%);
}

.gradient-text {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-cyan) 50%, var(--neon-green) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.neon-text {
  color: var(--neon-blue);
  text-shadow: 0 0 10px var(--neon-blue), 0 0 20px var(--neon-blue), 0 0 30px var(--neon-blue);
}

.neon-border {
  border: 1px solid var(--neon-blue);
  box-shadow: 0 0 10px var(--neon-blue), inset 0 0 10px rgba(0, 212, 255, 0.1);
}

.cyber-grid {
  background-image: 
    linear-gradient(rgba(0, 212, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 255, 0.1) 1px, transparent 1px);
  background-size: 20px 20px;
  animation: gridMove 10s linear infinite;
}

.energy-field {
  position: relative;
  overflow: hidden;
}

.energy-field::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(0, 212, 255, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(255, 0, 255, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 40% 40%, rgba(0, 255, 136, 0.05) 0%, transparent 50%);
  animation: energyWave 4s ease-out infinite;
  pointer-events: none;
}

/* 确保导航栏正确显示 */
.ant-layout-header {
  height: 72px !important;
  line-height: 72px !important;
  padding: 0 !important;
  background: transparent !important;
  border: none !important;
  position: relative !important;
  z-index: 1000 !important;
}

/* 确保布局容器正确 */
.ant-layout {
  background: transparent !important;
}

.ant-layout-content {
  background: transparent !important;
}

/* 导航按钮特殊样式 - 确保不被全局样式覆盖 */
.nav-btn {
  border-radius: 18px !important;
  font-weight: 500 !important;
  font-family: var(--font-family) !important;
  transition: all var(--transition-normal) !important;
  box-shadow: var(--shadow-sm) !important;
  border: 1px solid var(--border-neon) !important;
  position: relative !important;
  overflow: hidden !important;
  background: rgba(10, 10, 10, 0.8) !important;
  color: var(--text-primary) !important;
  backdrop-filter: blur(10px) !important;
}

.nav-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.2), transparent) !important;
  transition: left var(--transition-slow) !important;
}

.nav-btn:hover::before {
  left: 100%;
}

.nav-btn:hover {
  transform: translateY(-2px) !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.4) !important;
  border-color: var(--neon-cyan) !important;
  color: var(--neon-cyan) !important;
  text-shadow: 0 0 10px var(--neon-cyan) !important;
}

.nav-btn.ant-btn-primary {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-purple) 100%) !important;
  border-color: var(--neon-blue) !important;
  color: var(--bg-dark) !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.5) !important;
}

.nav-btn.ant-btn-primary:hover {
  background: linear-gradient(135deg, var(--neon-cyan) 0%, var(--neon-pink) 100%) !important;
  border-color: var(--neon-cyan) !important;
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.8) !important;
  color: var(--bg-dark) !important;
}

.nav-btn.ant-btn-default {
  background: rgba(10, 10, 10, 0.8) !important;
  border-color: var(--border-neon) !important;
  color: var(--text-secondary) !important;
}

.nav-btn.ant-btn-default:hover {
  background: rgba(0, 212, 255, 0.1) !important;
  border-color: var(--neon-cyan) !important;
  color: var(--neon-cyan) !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.4) !important;
}

/* 现代工具类 */
/* 输入框文字优化 */
.ant-input, .ant-input-password {
  color: #ffffff !important;
  text-shadow: 0 0 4px rgba(0, 0, 0, 0.6) !important;
}

.ant-input::placeholder, .ant-input-password::placeholder {
  color: #cccccc !important;
  text-shadow: 0 0 4px rgba(0, 0, 0, 0.6) !important;
}

/* 分页文字优化 */
.ant-pagination-item {
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.8) !important;
}

.ant-pagination-item-active {
  color: #000000 !important;
  text-shadow: none !important;
}

.ant-pagination-prev, .ant-pagination-next {
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.8) !important;
}

/* 菜单文字优化 */
.ant-menu-item {
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.8) !important;
}

.ant-menu-item-selected {
  color: var(--neon-blue) !important;
  text-shadow: 0 0 10px var(--neon-blue), 0 0 20px var(--neon-blue) !important;
}

/* 下拉菜单文字优化 */
.ant-dropdown-menu-item {
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.8) !important;
}

/* 模态框文字优化 */
.ant-modal-title {
  color: #ffffff !important;
  text-shadow: 0 0 8px rgba(0, 0, 0, 0.8) !important;
}

.ant-modal-content {
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
}

/* 警告框文字优化 */
.ant-alert-message {
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.8) !important;
}

.ant-alert-description {
  color: #f0f0f0 !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
}

/* 管理页面专用样式 - 确保数据清晰可见 */
#userManagePage,
#appManagePage {
  background: rgba(10, 10, 10, 0.95) !important;
  backdrop-filter: blur(20px) !important;
  border-radius: var(--radius-xl) !important;
  box-shadow: var(--shadow-2xl) !important;
  border: 1px solid rgba(0, 212, 255, 0.15) !important;
  margin: 20px !important;
  padding: 24px !important;
  position: relative !important;
  z-index: 10 !important;
}

#userManagePage::before,
#appManagePage::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(0, 212, 255, 0.05) 0%, rgba(255, 0, 255, 0.03) 50%, rgba(0, 255, 136, 0.02) 100%);
  border-radius: var(--radius-xl);
  pointer-events: none;
  z-index: -1;
}

/* 管理页面搜索区域 */
.search-section {
  background: rgba(10, 10, 10, 0.8) !important;
  border-radius: var(--radius-lg) !important;
  padding: 20px !important;
  margin-bottom: 20px !important;
  border: 1px solid rgba(0, 212, 255, 0.1) !important;
  backdrop-filter: blur(15px) !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.05) !important;
}

/* 管理页面表格区域 */
.table-section {
  background: rgba(10, 10, 10, 0.8) !important;
  border-radius: var(--radius-lg) !important;
  padding: 20px !important;
  border: 1px solid rgba(0, 212, 255, 0.1) !important;
  backdrop-filter: blur(15px) !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.05) !important;
}

/* 管理页面表格样式 */
.data-table .ant-table {
  background: transparent !important;
  border: none !important;
}

.data-table .ant-table-thead > tr > th {
  background: rgba(0, 212, 255, 0.05) !important;
  color: #ffffff !important;
  font-weight: 600 !important;
  border-bottom: 1px solid rgba(0, 212, 255, 0.1) !important;
  text-shadow: 0 0 8px rgba(0, 0, 0, 0.8) !important;
  border-right: none !important;
  border-left: none !important;
  border-top: none !important;
  padding: 12px 8px !important;
}

.data-table .ant-table-tbody > tr > td {
  background: rgba(255, 255, 255, 0.02) !important;
  color: #ffffff !important;
  border-bottom: 1px solid rgba(0, 212, 255, 0.05) !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
  border-right: none !important;
  border-left: none !important;
  border-top: none !important;
  padding: 12px 8px !important;
}

.data-table .ant-table-tbody > tr:hover > td {
  background: rgba(0, 212, 255, 0.05) !important;
  box-shadow: 0 0 10px rgba(0, 212, 255, 0.1) !important;
}

/* 移除表格外边框 */
.data-table .ant-table-container {
  border: none !important;
}

.data-table .ant-table-content {
  border: none !important;
}

.data-table .ant-table-thead > tr {
  border: none !important;
}

.data-table .ant-table-tbody > tr {
  border: none !important;
}

/* 移除表格单元格的默认边框 */
.data-table .ant-table-cell {
  border: none !important;
}

/* 移除表格行的边框 */
.data-table .ant-table-row {
  border: none !important;
}

/* 优化表格头部和主体的分割 */
.data-table .ant-table-thead {
  border-bottom: 1px solid rgba(0, 212, 255, 0.08) !important;
}

/* 移除表格的默认边框样式 */
.data-table .ant-table-wrapper {
  border: none !important;
}

/* 优化表格行间距 */
.data-table .ant-table-tbody > tr {
  margin-bottom: 2px !important;
}

/* 移除表格的默认分割线 */
.data-table .ant-table-tbody > tr:not(:last-child) > td {
  border-bottom: 1px solid rgba(0, 212, 255, 0.03) !important;
}

/* 管理页面表单元素 */
.search-form .ant-form-item-label > label {
  color: #ffffff !important;
  font-weight: 500 !important;
  text-shadow: 0 0 8px rgba(0, 0, 0, 0.8) !important;
}

.search-input .ant-input,
.search-select .ant-select-selector {
  background: rgba(255, 255, 255, 0.08) !important;
  border: 1px solid rgba(0, 212, 255, 0.2) !important;
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
  backdrop-filter: blur(10px) !important;
}

.search-input .ant-input::placeholder,
.search-select .ant-select-selection-placeholder {
  color: rgba(255, 255, 255, 0.6) !important;
}

.search-input .ant-input:focus,
.search-select .ant-select-focused .ant-select-selector {
  border-color: var(--neon-blue) !important;
  box-shadow: 0 0 15px rgba(0, 212, 255, 0.3) !important;
  background: rgba(0, 212, 255, 0.08) !important;
}

/* 管理页面按钮样式 */
.search-btn,
.action-btn {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-cyan) 100%) !important;
  border: 1px solid var(--neon-blue) !important;
  color: white !important;
  text-shadow: none !important;
  box-shadow: 0 0 15px rgba(0, 212, 255, 0.3) !important;
  backdrop-filter: blur(10px) !important;
}

.search-btn:hover,
.action-btn:hover {
  background: linear-gradient(135deg, var(--neon-cyan) 0%, var(--neon-green) 100%) !important;
  border-color: var(--neon-cyan) !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.5) !important;
  transform: translateY(-2px) !important;
}

/* 管理页面标签样式 */
.role-tag,
.priority-tag {
  color: white !important;
  text-shadow: none !important;
  font-weight: 500 !important;
  backdrop-filter: blur(10px) !important;
}

/* 管理页面分页样式 */
.ant-pagination {
  background: rgba(10, 10, 10, 0.8) !important;
  padding: 16px !important;
  border-radius: var(--radius-lg) !important;
  border: 1px solid rgba(0, 212, 255, 0.1) !important;
  backdrop-filter: blur(15px) !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.05) !important;
}

.ant-pagination-item,
.ant-pagination-prev,
.ant-pagination-next {
  background: rgba(255, 255, 255, 0.08) !important;
  border: 1px solid rgba(0, 212, 255, 0.2) !important;
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
  border-radius: 8px !important;
  margin: 0 4px !important;
  min-width: 36px !important;
  height: 36px !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  transition: all 0.3s ease !important;
  backdrop-filter: blur(10px) !important;
  position: relative !important;
  overflow: hidden !important;
}

.ant-pagination-item::before,
.ant-pagination-prev::before,
.ant-pagination-next::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.ant-pagination-item:hover::before,
.ant-pagination-prev:hover::before,
.ant-pagination-next:hover::before {
  left: 100%;
}

.ant-pagination-item:hover,
.ant-pagination-prev:hover,
.ant-pagination-next:hover {
  border-color: var(--neon-blue) !important;
  background: rgba(0, 212, 255, 0.12) !important;
  color: var(--neon-blue) !important;
  transform: translateY(-2px) !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.3) !important;
}

.ant-pagination-item-active {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-cyan) 100%) !important;
  border-color: var(--neon-blue) !important;
  color: white !important;
  box-shadow: 0 0 25px rgba(0, 212, 255, 0.6) !important;
  transform: scale(1.05) !important;
  font-weight: 600 !important;
}

.ant-pagination-total-text {
  color: #ffffff !important;
  text-shadow: 0 0 8px rgba(0, 0, 0, 0.8) !important;
  background: rgba(0, 212, 255, 0.08) !important;
  padding: 8px 16px !important;
  border-radius: 20px !important;
  border: 1px solid rgba(0, 212, 255, 0.2) !important;
  margin-right: 16px !important;
  backdrop-filter: blur(10px) !important;
  font-weight: 500 !important;
}

/* 下拉菜单样式优化 */
.ant-select-dropdown {
  background: rgba(10, 10, 10, 0.95) !important;
  backdrop-filter: blur(20px) !important;
  border: 1px solid rgba(0, 212, 255, 0.2) !important;
  border-radius: 12px !important;
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.2) !important;
  padding: 8px 0 !important;
}

.ant-select-item {
  color: #ffffff !important;
  background: transparent !important;
  border: none !important;
  padding: 8px 16px !important;
  margin: 2px 8px !important;
  border-radius: 8px !important;
  transition: all 0.3s ease !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
}

.ant-select-item:hover {
  background: rgba(0, 212, 255, 0.1) !important;
  color: var(--neon-blue) !important;
  box-shadow: 0 0 15px rgba(0, 212, 255, 0.3) !important;
}

.ant-select-item-option-selected {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-cyan) 100%) !important;
  color: #000000 !important;
  font-weight: 600 !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.5) !important;
}

.ant-select-item-option-active {
  background: rgba(0, 212, 255, 0.15) !important;
  color: var(--neon-blue) !important;
}

/* 下拉菜单箭头样式 */
.ant-select-arrow {
  color: rgba(255, 255, 255, 0.8) !important;
  transition: all 0.3s ease !important;
}

.ant-select-focused .ant-select-arrow {
  color: var(--neon-blue) !important;
  transform: rotate(180deg) !important;
}

/* 下拉菜单选择器样式 */
.search-select .ant-select-selector {
  background: rgba(255, 255, 255, 0.08) !important;
  border: 1px solid rgba(0, 212, 255, 0.2) !important;
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
  backdrop-filter: blur(10px) !important;
  border-radius: 8px !important;
  transition: all 0.3s ease !important;
}

.search-select .ant-select-selection-placeholder {
  color: rgba(255, 255, 255, 0.6) !important;
}

.search-select .ant-select-selection-item {
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
}

.search-select.ant-select-focused .ant-select-selector {
  border-color: var(--neon-blue) !important;
  box-shadow: 0 0 15px rgba(0, 212, 255, 0.3) !important;
  background: rgba(0, 212, 255, 0.08) !important;
}

/* 下拉菜单滚动条样式 */
.ant-select-dropdown .ant-select-dropdown-menu {
  background: transparent !important;
  border: none !important;
}

.ant-select-dropdown .ant-select-dropdown-menu::-webkit-scrollbar {
  width: 6px !important;
}

.ant-select-dropdown .ant-select-dropdown-menu::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05) !important;
  border-radius: 3px !important;
}

.ant-select-dropdown .ant-select-dropdown-menu::-webkit-scrollbar-thumb {
  background: rgba(0, 212, 255, 0.3) !important;
  border-radius: 3px !important;
}

.ant-select-dropdown .ant-select-dropdown-menu::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 212, 255, 0.5) !important;
}

/* Ant Design Modal 全局样式覆盖 - 移除白色背景 */
.ant-modal {
  backdrop-filter: blur(6px);
}

.ant-modal .ant-modal-content {
  background: rgba(10, 10, 10, 0.92) !important;
  border: 1px solid rgba(0, 212, 255, 0.15) !important;
  border-radius: 20px !important;
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.15) !important;
}

.ant-modal .ant-modal-header,
.ant-modal .ant-modal-footer {
  background: transparent !important;
  border: none !important;
}

.ant-modal-root .ant-modal-mask {
  background: rgba(0, 0, 0, 0.6) !important;
}

/* 确认弹窗样式覆盖 */
.ant-modal-confirm .ant-modal-confirm-body {
  background: transparent !important;
}

.ant-modal-confirm .ant-modal-confirm-content {
  color: #ffffff !important;
}

.ant-modal-confirm .ant-modal-confirm-title {
  color: #ffffff !important;
}

.ant-modal-confirm .ant-modal-confirm-btns .ant-btn {
  border-radius: 20px !important;
}

.ant-modal-confirm .ant-modal-confirm-btns .ant-btn-primary {
  background: linear-gradient(135deg, #00d4ff 0%, #8a2be2 100%) !important;
  border: none !important;
  color: #000000 !important;
}

.ant-modal-confirm .ant-modal-confirm-btns .ant-btn-default {
  background: transparent !important;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
  color: #ffffff !important;
}
</style>
