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
  border-radius: var(--radius-xl);
  overflow: hidden;
  box-shadow: var(--shadow-lg);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all var(--transition-normal);
  cursor: pointer;
  position: relative;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.app-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow-2xl);
  border-color: rgba(99, 102, 241, 0.3);
}

.app-card--featured {
  border: 2px solid rgba(250, 204, 21, 0.3);
  box-shadow: 0 0 0 1px rgba(250, 204, 21, 0.1), var(--shadow-lg);
}

.app-card--featured:hover {
  border-color: rgba(250, 204, 21, 0.6);
  box-shadow: 0 0 0 1px rgba(250, 204, 21, 0.2), var(--shadow-2xl);
}

/* 预览区域 */
.app-preview {
  height: 200px;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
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
  gap: var(--spacing-sm);
  color: var(--text-tertiary);
}

.placeholder-icon {
  font-size: 48px;
  opacity: 0.6;
}

.placeholder-text {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
}

/* 特色标签 */
.featured-badge {
  position: absolute;
  top: var(--spacing-sm);
  right: var(--spacing-sm);
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: white;
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--radius-lg);
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
  box-shadow: 0 4px 12px rgba(251, 191, 36, 0.4);
  z-index: 2;
}

.featured-badge .anticon {
  font-size: 10px;
}

/* 应用状态指示器 */
.app-status {
  position: absolute;
  top: var(--spacing-sm);
  left: var(--spacing-sm);
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 500;
  z-index: 2;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--text-tertiary);
  transition: background var(--transition-fast);
}

.status-dot.status-active {
  background: var(--success-color);
  box-shadow: 0 0 8px rgba(16, 185, 129, 0.4);
}

.status-text {
  color: var(--text-secondary);
}

/* 操作按钮遮罩 */
.app-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity var(--transition-normal);
  z-index: 3;
}

.app-card:hover .app-overlay {
  opacity: 1;
}

.overlay-content {
  text-align: center;
}

.action-btn {
  border-radius: var(--radius-lg);
  font-weight: 500;
  height: 44px;
  padding: 0 var(--spacing-lg);
  box-shadow: var(--shadow-lg);
  transition: all var(--transition-normal);
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-xl);
}

.view-chat-btn {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  border: none;
}

.view-work-btn {
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: var(--text-primary);
}

/* 应用信息区域 */
.app-info {
  padding: var(--spacing-lg);
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

.app-header {
  display: flex;
  gap: var(--spacing-md);
}

.app-avatar {
  position: relative;
  flex-shrink: 0;
}

.user-avatar {
  border: 3px solid var(--primary-color);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.2);
}

.avatar-status {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: var(--text-tertiary);
  border: 2px solid white;
  transition: background var(--transition-fast);
}

.avatar-status.online {
  background: var(--success-color);
  box-shadow: 0 0 8px rgba(16, 185, 129, 0.4);
}

.app-meta {
  flex: 1;
  min-width: 0;
}

.app-title {
  margin: 0 0 var(--spacing-sm);
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-author {
  margin: 0 0 var(--spacing-sm);
  font-size: 14px;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 6px;
}

.app-author .anticon {
  font-size: 12px;
}

.app-tags {
  display: flex;
  gap: var(--spacing-xs);
  flex-wrap: wrap;
}

.featured-tag {
  border-radius: var(--radius-sm);
  font-size: 11px;
  font-weight: 500;
}

.deployed-tag {
  border-radius: var(--radius-sm);
  font-size: 11px;
  font-weight: 500;
}

.developing-tag {
  border-radius: var(--radius-sm);
  font-size: 11px;
  font-weight: 500;
}

/* 应用底部 */
.app-footer {
  margin-top: auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: var(--spacing-md);
  border-top: 1px solid var(--border-light);
}

.app-stats {
  display: flex;
  gap: var(--spacing-md);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-tertiary);
}

.stat-item .anticon {
  font-size: 12px;
}

.app-actions {
  display: flex;
  gap: var(--spacing-xs);
}

.quick-action-btn {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
  transition: all var(--transition-fast);
}

.quick-action-btn:hover {
  color: var(--primary-color);
  background: rgba(99, 102, 241, 0.1);
  transform: scale(1.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .app-preview {
    height: 160px;
  }
  
  .app-info {
    padding: var(--spacing-md);
  }
  
  .app-title {
    font-size: 16px;
  }
  
  .app-stats {
    flex-direction: column;
    gap: var(--spacing-xs);
  }
  
  .app-actions {
    gap: var(--spacing-xs);
  }
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .app-card {
    background: rgba(30, 41, 59, 0.95);
    border-color: rgba(255, 255, 255, 0.1);
  }
  
  .app-preview {
    background: linear-gradient(135deg, #334155 0%, #1e293b 100%);
  }
  
  .app-placeholder {
    color: #64748b;
  }
  
  .app-status {
    background: rgba(30, 41, 59, 0.9);
  }
  
  .view-work-btn {
    background: rgba(30, 41, 59, 0.9);
    color: #f8fafc;
  }
}
</style>
