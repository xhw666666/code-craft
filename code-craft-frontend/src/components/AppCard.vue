<template>
  <div class="app-card" :class="{ 'app-card--featured': featured }">
    <div class="app-preview">
      <img v-if="app.cover" :src="app.cover" :alt="app.appName" />
      <div v-else class="app-placeholder">
        <div class="placeholder-icon">🤖</div>
        <div class="placeholder-text">AI应用</div>
      </div>
      <div class="app-overlay">
        <div class="overlay-content">
          <a-space size="middle">
            <a-button type="primary" size="large" @click="handleViewChat" class="action-btn">
              <template #icon>
                <span class="btn-icon">💬</span>
              </template>
              查看对话
            </a-button>
            <a-button v-if="app.deployKey" type="default" size="large" @click="handleViewWork" class="action-btn">
              <template #icon>
                <span class="btn-icon">🌐</span>
              </template>
              查看作品
            </a-button>
          </a-space>
        </div>
      </div>
      <!-- 应用标签 -->
      <div class="app-tags" v-if="app.codeGenType">
        <span class="app-tag">{{ app.codeGenType }}</span>
      </div>
    </div>
    
    <div class="app-info">
      <div class="app-info-left">
        <a-avatar :src="app.user?.userAvatar" :size="48" class="user-avatar">
          {{ app.user?.userName?.charAt(0) || 'U' }}
        </a-avatar>
      </div>
      <div class="app-info-right">
        <h3 class="app-title">{{ app.appName || '未命名应用' }}</h3>
        <p class="app-author">
          {{ app.user?.userName || (featured ? '官方' : '未知用户') }}
        </p>
        <div class="app-meta">
          <span class="meta-item">
            <span class="meta-icon">📅</span>
            {{ formatTime(app.createTime) }}
          </span>
        </div>
      </div>
    </div>
    
    <!-- 特色标识 -->
    <div v-if="featured" class="featured-badge">
      <span class="badge-text">精选</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { formatDistanceToNow } from 'date-fns'
import { zhCN } from 'date-fns/locale'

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

const formatTime = (time: string | number | Date | undefined) => {
  if (!time) return '刚刚'
  try {
    const date = new Date(time)
    return formatDistanceToNow(date, { addSuffix: true, locale: zhCN })
  } catch {
    return '刚刚'
  }
}
</script>

<style scoped>
.app-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 
    0 4px 20px rgba(0, 0, 0, 0.08),
    0 1px 3px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  position: relative;
  transform-style: preserve-3d;
}

.app-card:hover {
  transform: translateY(-12px) rotateX(5deg);
  box-shadow: 
    0 20px 60px rgba(0, 0, 0, 0.15),
    0 8px 25px rgba(0, 0, 0, 0.1);
}

.app-card--featured {
  border: 2px solid rgba(79, 70, 229, 0.3);
  box-shadow: 
    0 4px 20px rgba(79, 70, 229, 0.15),
    0 1px 3px rgba(79, 70, 229, 0.1);
}

.app-card--featured:hover {
  border-color: rgba(79, 70, 229, 0.5);
  box-shadow: 
    0 20px 60px rgba(79, 70, 229, 0.2),
    0 8px 25px rgba(79, 70, 229, 0.15);
}

.app-preview {
  height: 200px;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
}

.app-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.app-card:hover .app-preview img {
  transform: scale(1.05);
}

.app-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  color: #94a3b8;
}

.placeholder-icon {
  font-size: 48px;
  opacity: 0.7;
}

.placeholder-text {
  font-size: 14px;
  font-weight: 500;
  opacity: 0.8;
}

.app-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(
    135deg,
    rgba(79, 70, 229, 0.9) 0%,
    rgba(124, 58, 237, 0.9) 100%
  );
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10px);
}

.app-card:hover .app-overlay {
  opacity: 1;
}

.overlay-content {
  text-align: center;
  transform: translateY(20px);
  transition: transform 0.4s ease;
}

.app-card:hover .overlay-content {
  transform: translateY(0);
}

.action-btn {
  border-radius: 12px;
  font-weight: 600;
  border: none;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
}

.btn-icon {
  font-size: 16px;
  margin-right: 4px;
}

.app-tags {
  position: absolute;
  top: 12px;
  left: 12px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.app-tag {
  background: rgba(255, 255, 255, 0.9);
  color: #475569;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.app-info {
  padding: 20px;
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.app-info-left {
  flex-shrink: 0;
}

.user-avatar {
  border: 3px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.app-info-right {
  flex: 1;
  min-width: 0;
}

.app-title {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 6px;
  color: #1e293b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.3;
}

.app-author {
  font-size: 14px;
  color: #64748b;
  margin: 0 0 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-weight: 500;
}

.app-meta {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #94a3b8;
  font-weight: 500;
}

.meta-icon {
  font-size: 12px;
}

.featured-badge {
  position: absolute;
  top: 16px;
  right: 16px;
  background: linear-gradient(135deg, #ef4444 0%, #f97316 100%);
  color: white;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(239, 68, 68, 0.3);
  animation: badgePulse 2s ease-in-out infinite;
}

@keyframes badgePulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .app-card {
    border-radius: 16px;
  }
  
  .app-preview {
    height: 160px;
  }
  
  .app-info {
    padding: 16px;
  }
  
  .app-title {
    font-size: 16px;
  }
  
  .app-meta {
    gap: 8px;
  }
}
</style>
