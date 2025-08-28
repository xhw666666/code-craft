<template>
  <a-layout-header class="header">
    <div class="header-container">
      <!-- 左侧：Logo和网站标题 -->
      <RouterLink to="/" class="header-left">
        <div class="logo-container">
                  <img src="/logo.png" alt="CodeCraft AI Logo" class="logo" />
        <div class="logo-glow"></div>
      </div>
      <h1 class="site-title">CodeCraft AI</h1>
      </RouterLink>

      <!-- 中间：导航菜单 -->
      <nav class="nav-menu">
        <div class="nav-links">
          <RouterLink to="/" class="nav-link" :class="{ active: selectedKeys.includes('/') }">
            <HomeOutlined class="nav-icon" />
            <span>主页</span>
          </RouterLink>
          <RouterLink to="/chat" class="nav-link" :class="{ active: selectedKeys.includes('/chat') }">
            <MessageOutlined class="nav-icon" />
            <span>智能对话</span>
          </RouterLink>
          <RouterLink
            v-if="loginUserStore.loginUser.userRole === 'admin'"
            to="/admin/userManage"
            class="nav-link"
            :class="{ active: selectedKeys.includes('/admin/userManage') }"
          >
            <span>用户管理</span>
          </RouterLink>
          <RouterLink
            v-if="loginUserStore.loginUser.userRole === 'admin'"
            to="/admin/appManage"
            class="nav-link"
            :class="{ active: selectedKeys.includes('/admin/appManage') }"
          >
            <span>应用管理</span>
          </RouterLink>
        </div>
      </nav>

      <!-- 右侧：用户操作区域 -->
      <div class="user-section">
        <div v-if="loginUserStore.loginUser.id" class="user-avatar-container">
          <a-dropdown>
            <div class="user-avatar-wrapper">
              <a-avatar :src="loginUserStore.loginUser.userAvatar" :size="24" class="user-avatar" />
              <span class="user-name">{{ loginUserStore.loginUser.userName ?? '无名' }}</span>
              <span class="dropdown-arrow">▼</span>
            </div>
            <template #overlay>
              <a-menu class="user-dropdown-menu">
                <a-menu-item @click="doLogout" class="dropdown-item">
                  <LogoutOutlined class="menu-icon" />
                  <span>退出登录</span>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
        <div v-else class="login-section">
          <a-button type="primary" href="/user/login" class="login-btn">
            <span class="btn-text">登录</span>
          </a-button>
        </div>
      </div>
    </div>
  </a-layout-header>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { userLogout } from '@/api/userController.ts'
import { LogoutOutlined, HomeOutlined, MessageOutlined } from '@ant-design/icons-vue'

const loginUserStore = useLoginUserStore()
const router = useRouter()
// 当前选中菜单
const selectedKeys = ref<string[]>(['/'])

// 组件挂载时获取用户登录状态
onMounted(() => {
  loginUserStore.fetchLoginUser()
})

// 监听路由变化，更新当前选中菜单
router.afterEach((to) => {
  selectedKeys.value = [to.path]
})

// 退出登录
const doLogout = async () => {
  const res = await userLogout()
  if (res.data.code === 0) {
    loginUserStore.setLoginUser({
      userName: '未登录',
    })
    message.success('退出登录成功')
    await router.push('/user/login')
  } else {
    message.error('退出登录失败，' + res.data.message)
  }
}
</script>

<style scoped>
/* 全局重置Ant Design的默认样式 */
:deep(.ant-menu) {
  background: transparent !important;
  border: none !important;
}

:deep(.ant-menu-horizontal) {
  border-bottom: none !important;
  line-height: 1 !important;
}

:deep(.ant-menu-item) {
  border-bottom: none !important;
  margin: 0 !important;
  padding: 0 !important;
}

:deep(.ant-menu-item::after) {
  display: none !important;
}

:deep(.ant-menu-item-selected::after) {
  display: none !important;
}

.header {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: all 0.2s ease;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.header-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  gap: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
  text-decoration: none;
  transition: transform 0.3s ease;
  flex-shrink: 0;
  min-width: 200px;
}

.header-left:hover {
  transform: translateY(-2px);
}

.logo-container {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo {
  height: 48px;
  width: 48px;
  position: relative;
  z-index: 2;
  transition: transform 0.2s ease;
}

.header-left:hover .logo {
  transform: scale(1.05);
}

.logo-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  background: radial-gradient(circle, rgba(79, 70, 229, 0.2) 0%, transparent 70%);
  border-radius: 50%;
}

.site-title {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.5px;
  white-space: nowrap;
  transition: all 0.2s ease;
}

.header-left:hover .site-title {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav-menu {
  flex: 1;
  display: flex;
  justify-content: center;
  min-width: 0;
  margin: 0 16px;
  overflow: hidden;
}

.nav-links {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 6px 12px;
  border-radius: 6px;
  color: #64748b;
  text-decoration: none;
  font-weight: 500;
  font-size: 14px;
  transition: all 0.2s ease;
  background: transparent;
  border: 1px solid transparent;
  white-space: nowrap;
  flex-shrink: 0;
  line-height: 1.2;
}



.nav-link:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.08);
  border-color: rgba(102, 126, 234, 0.2);
}



.nav-link.active {
  color: #667eea;
  background: rgba(102, 126, 234, 0.12);
  border-color: rgba(102, 126, 234, 0.3);
  font-weight: 600;
}



.nav-link.active:hover {
  background: rgba(102, 126, 234, 0.16);
}

.nav-link:focus {
  outline: none;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.2);
}

.nav-icon {
  font-size: 14px;
  color: inherit;
}

.user-section {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  min-width: auto;
  max-width: 200px;
  overflow: hidden;
}

.user-avatar-container {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(0, 0, 0, 0.1);
  cursor: pointer;
  max-width: 100%;
  overflow: hidden;
  transition: all 0.2s ease;
}

.user-avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 4px;
}

.user-avatar {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

.user-name {
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 60px;
  line-height: 1;
}

.dropdown-arrow {
  font-size: 10px;
  color: #64748b;
  flex-shrink: 0;
  line-height: 1;
  opacity: 0.7;
}

.user-avatar-container:hover {
  background: rgba(255, 255, 255, 1);
  border-color: rgba(0, 0, 0, 0.2);
}

.user-dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  border: 1px solid rgba(0, 0, 0, 0.1);
  min-width: 120px;
  z-index: 1000;
  overflow: hidden;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  color: #64748b;
  text-decoration: none;
  transition: all 0.2s ease;
  cursor: pointer;
  border: none;
  background: transparent;
  width: 100%;
  text-align: left;
  font-size: 14px;
}

.dropdown-item:hover {
  background: rgba(0, 0, 0, 0.05);
  color: #667eea;
}

.menu-icon {
  font-size: 14px;
  color: inherit;
}

.login-section {
  display: flex;
  align-items: center;
}

.login-btn {
  border-radius: 8px;
  height: 36px;
  padding: 0 20px;
  font-weight: 600;
  background: #667eea;
  border: none;
  color: white;
  transition: all 0.2s ease;
}

.login-btn:hover {
  background: #5a67d8;
  transform: translateY(-1px);
}

.btn-text {
  font-size: 14px;
  font-weight: 600;
}



/* 响应式设计 */
@media (max-width: 1024px) {
  .header-container {
    gap: 16px;
    height: 60px;
  }

  .header-left {
    min-width: 160px;
  }

  .site-title {
    font-size: 18px;
  }

  .nav-menu {
    margin: 0 15px;
  }

  .nav-links {
    gap: 6px;
  }

  .nav-link {
    padding: 5px 10px;
    font-size: 13px;
  }
}

@media (max-width: 768px) {
  .header-container {
    padding: 0 16px;
    gap: 12px;
  }

  .site-title {
    font-size: 16px;
  }

  .nav-menu {
    display: none;
  }

  .user-name {
    display: none;
  }

  .logo {
    height: 40px;
    width: 40px;
  }

  .header-left {
    min-width: auto;
  }

  .user-section {
    min-width: auto;
    max-width: 120px;
  }

  .user-avatar {
    width: 14px;
    height: 14px;
  }
}

@media (max-width: 480px) {
  .header-container {
    padding: 0 12px;
  }

  .site-title {
    display: none;
  }

  .header-left {
    gap: 6px;
  }

  .login-btn {
    padding: 0 12px;
    height: 30px;
  }

  .user-section {
    max-width: 100px;
  }

  .user-avatar {
    width: 14px;
    height: 14px;
  }
}
</style>
