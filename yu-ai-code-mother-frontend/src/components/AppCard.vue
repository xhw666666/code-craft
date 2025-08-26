<template>
  <div class="app-card" :class="{ 'app-card--featured': featured }">
    <div class="app-preview">
      <img v-if="app.cover" :src="app.cover" :alt="app.appName" class="app-cover" />
      <div v-else class="app-placeholder">
        <div class="placeholder-icon">
          <span>🤖</span>
        </div>
        <p class="placeholder-text">AI应用</p>
      </div>
      
      <!-- 特色标签 -->
      <div v-if="featured" class="featured-badge">
        <StarFilled />
        <span>精选</span>
      </div>
      
      <!-- 应用状态指示器 -->
      <div class="app-status">
        <div class="status-dot" :class="{ 'status-active': app.deployKey }"></div>
        <span class="status-text">{{ app.deployKey ? '已部署' : '开发中' }}</span>
      </div>
      
      <!-- 操作按钮遮罩 -->
      <div class="app-overlay">
        <div class="overlay-content">
          <a-space direction="vertical" size="middle">
            <a-button 
              type="primary" 
              @click="handleViewChat"
              class="action-btn view-chat-btn"
              size="large"
            >
              <MessageOutlined />
              查看对话
            </a-button>
            <a-button 
              v-if="app.deployKey" 
              type="default" 
              @click="handleViewWork"
              class="action-btn view-work-btn"
              size="large"
            >
              <EyeOutlined />
              查看作品
            </a-button>
          </a-space>
        </div>
      </div>
    </div>
    
    <div class="app-info">
      <div class="app-header">
        <div class="app-avatar">
          <a-avatar 
            :src="app.user?.userAvatar" 
            :size="48"
            class="user-avatar"
          >
            {{ app.user?.userName?.charAt(0) || 'U' }}
          </a-avatar>
          <div class="avatar-status" :class="{ 'online': app.user?.id }"></div>
        </div>
        
        <div class="app-meta">
          <h3 class="app-title" :title="app.appName || '未命名应用'">
            {{ app.appName || '未命名应用' }}
          </h3>
          <p class="app-author">
            <UserOutlined />
            {{ app.user?.userName || (featured ? '官方' : '未知用户') }}
          </p>
          <div class="app-tags">
            <a-tag v-if="featured" color="gold" class="featured-tag">精选</a-tag>
            <a-tag v-if="app.deployKey" color="green" class="deployed-tag">已部署</a-tag>
            <a-tag v-else color="blue" class="developing-tag">开发中</a-tag>
          </div>
        </div>
      </div>
      
      <div class="app-footer">
        <div class="app-stats">
          <div class="stat-item">
            <ClockCircleOutlined />
            <span>{{ formatTime(app.createTime) }}</span>
          </div>
          <div class="stat-item" v-if="app.updateTime">
            <SyncOutlined />
            <span>{{ formatTime(app.updateTime) }}</span>
          </div>
        </div>
        
        <div class="app-actions">
          <a-button 
            type="text" 
            size="small"
            @click="handleViewChat"
            class="quick-action-btn"
          >
            <MessageOutlined />
          </a-button>
          <a-button 
            v-if="app.deployKey"
            type="text" 
            size="small"
            @click="handleViewWork"
            class="quick-action-btn"
          >
            <EyeOutlined />
          </a-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { 
  StarFilled, 
  MessageOutlined, 
  EyeOutlined, 
  UserOutlined,
  ClockCircleOutlined,
  SyncOutlined
} from '@ant-design/icons-vue'

interface Props {
  app: API.AppVO
  featured?: boolean
}

interface Emits {
  (e: 'view-chat', appId: string | number | undefined): void
  (e: 'view-work', app: API.AppVO): void
}

const props = withDefaults(defineProps<Props>(), {
  featured: false,
})

const emit = defineEmits<Emits>()

const handleViewChat = () => {
  emit('view-chat', props.app.id)
}

const handleViewWork = () => {
  emit('view-work', props.app)
}

// 格式化时间
const formatTime = (time: string | number | undefined) => {
  if (!time) return '未知'
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  if (days < 30) return `${Math.floor(days / 7)}周前`
  if (days < 365) return `${Math.floor(days / 30)}个月前`
  return `${Math.floor(days / 365)}年前`
}
</script>

<style scoped>
.app-card {
  background: var(--bg-elevated);
  backdrop-filter: blur(20px);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
  overflow: hidden;
  transition: all var(--transition-normal);
  position: relative;
  cursor: pointer;
  box-shadow: var(--shadow-sm);
}

.app-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, transparent, rgba(0, 212, 255, 0.05), transparent);
  opacity: 0;
  transition: opacity var(--transition-normal);
  pointer-events: none;
}

.app-card:hover::before {
  opacity: 1;
}

.app-card:hover {
  transform: translateY(-8px);
  border-color: var(--neon-blue);
  box-shadow: 0 0 40px rgba(0, 212, 255, 0.4);
}

.app-card--featured {
  border-color: var(--neon-pink);
  box-shadow: 0 0 30px rgba(255, 0, 255, 0.3);
}

.app-card--featured:hover {
  border-color: var(--neon-cyan);
  box-shadow: 0 0 50px rgba(0, 212, 255, 0.6);
}

/* 应用预览区域 */
.app-preview {
  position: relative;
  height: 200px;
  overflow: hidden;
  background: var(--bg-tertiary);
}

.app-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-normal);
}

.app-card:hover .app-cover {
  transform: scale(1.05);
}

.app-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-tertiary) 100%);
  color: var(--text-secondary);
}

.placeholder-icon {
  font-size: 48px;
  margin-bottom: 8px;
  animation: bounce 2s infinite;
}

.placeholder-text {
  font-size: 14px;
  margin: 0;
  font-weight: 500;
}

/* 特色标签 */
.featured-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: linear-gradient(135deg, var(--neon-pink) 0%, var(--neon-purple) 100%);
  color: var(--bg-dark);
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
  box-shadow: 0 0 15px rgba(255, 0, 255, 0.5);
  animation: neonPulse 2s ease-in-out infinite;
}

/* 应用状态指示器 */
.app-status {
  position: absolute;
  top: 12px;
  left: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
  background: rgba(10, 10, 10, 0.8);
  backdrop-filter: blur(10px);
  padding: 4px 8px;
  border-radius: 12px;
  border: 1px solid var(--border-color);
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--text-tertiary);
  transition: all var(--transition-fast);
}

.status-dot.status-active {
  background: var(--neon-green);
  box-shadow: 0 0 10px var(--neon-green);
  animation: neonPulse 2s ease-in-out infinite;
}

.status-text {
  font-size: 12px;
  color: var(--text-secondary);
  font-weight: 500;
}

/* 操作按钮遮罩 */
.app-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(10, 10, 10, 0.9);
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity var(--transition-normal);
}

.app-card:hover .app-overlay {
  opacity: 1;
}

.overlay-content {
  text-align: center;
}

.action-btn {
  border-radius: 20px;
  height: 40px;
  padding: 0 20px;
  font-weight: 500;
  transition: all var(--transition-normal);
  border: none;
}

.view-chat-btn {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-purple) 100%);
  color: var(--bg-dark);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.4);
}

.view-chat-btn:hover {
  background: linear-gradient(135deg, var(--neon-cyan) 0%, var(--neon-pink) 100%);
  transform: translateY(-2px);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.6);
}

.view-work-btn {
  background: transparent;
  border: 1px solid var(--neon-green);
  color: var(--neon-green);
}

.view-work-btn:hover {
  background: var(--neon-green);
  color: var(--bg-dark);
  transform: translateY(-2px);
  box-shadow: 0 0 20px rgba(0, 255, 136, 0.5);
}

/* 应用信息区域 */
.app-info {
  padding: 20px;
  background: var(--bg-elevated);
}

.app-header {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.app-avatar {
  position: relative;
  flex-shrink: 0;
}

.user-avatar {
  border: 2px solid var(--neon-blue);
  box-shadow: 0 0 15px rgba(0, 212, 255, 0.4);
}

.avatar-status {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: var(--text-tertiary);
  border: 2px solid var(--bg-elevated);
}

.avatar-status.online {
  background: var(--neon-green);
  box-shadow: 0 0 10px var(--neon-green);
  animation: neonPulse 2s ease-in-out infinite;
}

.app-meta {
  flex: 1;
  min-width: 0;
}

.app-title {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 8px;
  color: #ffffff !important;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  text-shadow: 0 0 8px rgba(0, 0, 0, 0.8) !important;
}

.app-author {
  font-size: 14px;
  color: #f0f0f0 !important;
  margin: 0 0 12px;
  display: flex;
  align-items: center;
  gap: 6px;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
  font-weight: 500 !important;
}

.app-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.featured-tag {
  background: linear-gradient(135deg, var(--neon-pink) 0%, var(--neon-purple) 100%);
  border: none;
  color: #000000 !important;
  font-weight: 600 !important;
  box-shadow: 0 0 10px rgba(255, 0, 255, 0.3);
  text-shadow: none !important;
}

.deployed-tag {
  background: linear-gradient(135deg, var(--neon-green) 0%, var(--accent-color) 100%);
  border: none;
  color: #000000 !important;
  font-weight: 600 !important;
  box-shadow: 0 0 10px rgba(0, 255, 136, 0.3);
  text-shadow: none !important;
}

.developing-tag {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-cyan) 100%);
  border: none;
  color: #000000 !important;
  font-weight: 600 !important;
  box-shadow: 0 0 10px rgba(0, 212, 255, 0.3);
  text-shadow: none !important;
}

/* 应用底部 */
.app-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.app-stats {
  display: flex;
  gap: 16px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #f0f0f0 !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
  font-weight: 500 !important;
}

.stat-item .anticon {
  color: var(--neon-blue);
  filter: drop-shadow(0 0 4px var(--neon-blue));
}

.quick-action-btn {
  color: var(--neon-blue) !important;
  border: none;
  background: transparent;
  padding: 4px 8px;
  border-radius: 8px;
  transition: all var(--transition-fast);
  text-shadow: 0 0 6px rgba(0, 212, 255, 0.5) !important;
  font-weight: 500 !important;
}

.quick-action-btn:hover {
  color: var(--neon-cyan) !important;
  background: rgba(0, 212, 255, 0.1);
  transform: translateY(-1px);
  text-shadow: 0 0 10px var(--neon-cyan) !important;
}

/* 霓虹脉冲动画 */
@keyframes neonPulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}

/* 弹跳动画 */
@keyframes bounce {
  0%, 20%, 53%, 80%, 100% {
    transform: translateY(0);
  }
  40%, 43% {
    transform: translateY(-10px);
  }
  70% {
    transform: translateY(-5px);
  }
  90% {
    transform: translateY(-2px);
  }
}
</style>
