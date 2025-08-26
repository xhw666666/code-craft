<template>
  <a-layout-header class="header">
    <div class="header-container">
      <!-- 左侧：Logo和标题 -->
      <div class="header-left">
        <RouterLink to="/" class="logo-link">
          <div class="logo-container">
            <div class="logo-icon">
              <div class="logo-inner">
                <span class="logo-text">AI</span>
              </div>
            </div>
            <div class="brand-info">
              <h1 class="site-title">NeonForge</h1>
              <p class="site-subtitle">Forge Your AI Dreams</p>
            </div>
          </div>
        </RouterLink>
      </div>

      <!-- 中间：导航菜单 -->
      <div class="header-center">
        <div class="nav-menu-container">
          <a-button
            class="nav-btn"
            :type="selectedKeys.includes('/') ? 'primary' : 'default'"
            @click="() => handleMenuClick({ key: '/' } as any)"
          >
            <HomeOutlined />
            主页
          </a-button>
          <a-button 
            v-if="isUserLoggedIn && loginUserStore.loginUser.userRole === 'admin'"
            class="nav-btn"
            :type="selectedKeys.includes('/admin/userManage') ? 'primary' : 'default'"
            @click="() => handleMenuClick({ key: '/admin/userManage' } as any)"
          >
            用户管理
          </a-button>
          <a-button 
            v-if="isUserLoggedIn && loginUserStore.loginUser.userRole === 'admin'"
            class="nav-btn"
            :type="selectedKeys.includes('/admin/appManage') ? 'primary' : 'default'"
            @click="() => handleMenuClick({ key: '/admin/appManage' } as any)"
          >
            应用管理
          </a-button>
        </div>
      </div>

      <!-- 右侧：用户操作区域 -->
      <div class="header-right">
        <div class="user-actions">
          <div v-if="isUserLoggedIn" class="user-logged-in">
            <a-dropdown placement="bottomRight">
              <div class="user-profile">
                <a-avatar 
                  :src="loginUserStore.loginUser.userAvatar" 
                  :size="24"
                  class="user-avatar"
                >
                  {{ getUserInitial() }}
                </a-avatar>
                <span class="user-name">{{ getDisplayUserName() }}</span>
                <DownOutlined class="dropdown-arrow" />
              </div>
              <template #overlay>
                <a-menu class="user-dropdown">
                  <a-menu-item key="profile" class="dropdown-item">
                    <UserOutlined />
                    <span>个人资料</span>
                  </a-menu-item>
                  <a-menu-item key="settings" class="dropdown-item">
                    <SettingOutlined />
                    <span>设置</span>
                  </a-menu-item>
                  <a-menu-divider />
                  <a-menu-item key="logout" @click="doLogout" class="dropdown-item logout">
                    <LogoutOutlined />
                    <span>退出登录</span>
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </div>
          <div v-else class="user-not-logged">
            <a-button type="primary" href="/user/login" class="login-btn">
              <LoginOutlined />
              登录
            </a-button>
            <a-button href="/user/register" class="register-btn">
              注册
            </a-button>
          </div>
        </div>
      </div>
    </div>
  </a-layout-header>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { userLogout } from '@/api/userController.ts'
import { 
  LogoutOutlined, 
  HomeOutlined, 
  UserOutlined, 
  SettingOutlined,
  LoginOutlined,
  DownOutlined
} from '@ant-design/icons-vue'

const loginUserStore = useLoginUserStore()
const router = useRouter()
const route = useRoute()
// 当前选中菜单
const selectedKeys = ref<string[]>(['/'])

// 初始化时获取用户信息
onMounted(async () => {
  try {
    await loginUserStore.fetchLoginUser()
  } catch (error) {
    // 确保用户状态为未登录
    loginUserStore.setLoginUser({
      userName: '未登录',
      id: undefined,
      userAccount: undefined
    })
  }
})

// 监听路由变化，更新当前选中菜单
watch(() => route.path, (newPath) => {
  selectedKeys.value = [newPath]
}, { immediate: true })

// 处理菜单点击
const handleMenuClick = (e: { key: string }) => {
  const key = e.key
  selectedKeys.value = [key]
  // 跳转到对应页面
  if (key.startsWith('/')) {
    router.push(key)
  }
}

// 退出登录
const doLogout = async () => {
  try {
    const res = await userLogout()
    if (res.data.code === 0) {
      // 使用新的clearUser方法清除用户状态
      loginUserStore.clearUser()
      message.success('退出登录成功')
      await router.push('/user/login')
    } else {
      message.error('退出登录失败，' + res.data.message)
    }
  } catch (error) {
    console.error('退出登录异常:', error)
    message.error('退出登录失败，请重试')
    // 即使API调用失败，也清除本地用户状态
    loginUserStore.clearUser()
  }
}

// 判断用户是否已登录
const isUserLoggedIn = computed(() => {
  const user = loginUserStore.loginUser;
  
  // 简化判断逻辑：只要有用户ID且不为0，就认为已登录
  const isLoggedIn = user && user.id && user.id > 0;
  return isLoggedIn;
});

// 获取用户初始字母
const getUserInitial = () => {
  const userName = loginUserStore.loginUser.userName;
  if (userName && 
      userName !== '未登录' && 
      userName !== '无名' && 
      userName.trim() !== '') {
    return userName.charAt(0).toUpperCase();
  }
  return 'U'; // 默认值
};

// 获取显示的用户名
const getDisplayUserName = () => {
  const user = loginUserStore.loginUser;
  
  // 如果用户未登录或信息不完整
  if (!user || !user.id || user.id <= 0) {
    return '未登录';
  }
  
  // 返回用户名，如果没有用户名则返回账号
  return user.userName || user.userAccount || '用户';
};
</script>

<style scoped>
.header {
  background: rgba(10, 10, 10, 0.95);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--border-neon);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.2);
  position: relative;
  z-index: 1000;
  height: 72px;
  display: flex;
  align-items: center;
}

.header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.05), transparent);
  animation: headerGlow 3s ease-in-out infinite;
  pointer-events: none;
}

@keyframes headerGlow {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 0.6; }
}

.header-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  width: 100%;
  box-sizing: border-box;
  position: relative;
  z-index: 2;
}

/* Logo区域 */
.header-left {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.logo-link {
  text-decoration: none;
  display: flex;
  align-items: center;
  transition: all var(--transition-normal);
  height: 100%;
  padding: 8px 0;
}

.logo-link:hover {
  transform: scale(1.02);
}

.logo-container {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 100%;
}

.logo-icon {
  width: 44px;
  height: 44px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logo-inner {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-purple) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.6);
  animation: logoPulse 2s ease-in-out infinite;
  position: relative;
  overflow: hidden;
}

.logo-inner::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(45deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  animation: logoShine 3s ease-in-out infinite;
}

@keyframes logoPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

@keyframes logoShine {
  0% { transform: translateX(-100%) rotate(45deg); }
  100% { transform: translateX(100%) rotate(45deg); }
}

.logo-text {
  color: var(--bg-dark);
  font-weight: 700;
  font-size: 18px;
  font-family: var(--font-mono);
  z-index: 1;
  position: relative;
  line-height: 1;
}

.brand-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  justify-content: center;
  height: 100%;
}

.site-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  color: var(--text-primary);
  text-shadow: 0 0 10px rgba(0, 212, 255, 0.5);
  line-height: 1.2;
}

.site-subtitle {
  font-size: 12px;
  margin: 0;
  color: var(--text-secondary);
  font-weight: 400;
  line-height: 1.2;
}

/* 导航菜单 */
.header-center {
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 1;
  max-width: 500px;
}

.nav-menu-container {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  width: 100%;
}

.nav-btn {
  height: 36px;
  padding: 0 20px;
  border-radius: 18px;
  font-weight: 500;
  font-size: 14px;
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  gap: 6px;
  border: 1px solid var(--border-neon);
  background: rgba(10, 10, 10, 0.8);
  color: var(--text-primary);
  backdrop-filter: blur(10px);
}

.nav-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.2), transparent);
  transition: left var(--transition-slow);
}

.nav-btn:hover::before {
  left: 100%;
}

.nav-btn:hover {
  transform: translateY(-2px);
  border-color: var(--neon-cyan);
  color: var(--neon-cyan);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.4);
  text-shadow: 0 0 10px var(--neon-cyan);
}

/* 主要按钮样式（选中状态） */
.nav-btn.ant-btn-primary {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-purple) 100%);
  border-color: var(--neon-blue);
  color: var(--bg-dark);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.5);
}

.nav-btn.ant-btn-primary:hover {
  background: linear-gradient(135deg, var(--neon-cyan) 0%, var(--neon-pink) 100%);
  border-color: var(--neon-cyan);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.8);
  color: var(--bg-dark);
}

/* 默认按钮样式（未选中状态） */
.nav-btn.ant-btn-default {
  background: rgba(10, 10, 10, 0.8);
  border-color: var(--border-neon);
  color: var(--text-secondary);
}

.nav-btn.ant-btn-default:hover {
  background: rgba(0, 212, 255, 0.1);
  border-color: var(--neon-cyan);
  color: var(--neon-cyan);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.4);
}

/* 图标样式 */
.nav-btn .anticon {
  font-size: 14px;
  transition: all var(--transition-fast);
}

.nav-btn:hover .anticon {
  transform: scale(1.1);
  filter: drop-shadow(0 0 5px var(--neon-cyan));
}

/* 用户操作区域 */
.header-right {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-not-logged {
  display: flex;
  gap: 8px;
}

.login-btn {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-purple) 100%);
  border: none;
  border-radius: 20px;
  height: 36px;
  padding: 0 20px;
  color: var(--bg-dark);
  font-weight: 500;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.4);
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-btn:hover {
  background: linear-gradient(135deg, var(--neon-cyan) 0%, var(--neon-pink) 100%);
  transform: translateY(-2px);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.6);
}

.register-btn {
  background: transparent;
  border: 1px solid var(--border-neon);
  border-radius: 20px;
  height: 36px;
  padding: 0 20px;
  color: var(--text-primary);
  font-weight: 500;
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  justify-content: center;
}

.register-btn:hover {
  border-color: var(--neon-cyan);
  color: var(--neon-cyan);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.3);
  transform: translateY(-2px);
}

/* 已登录用户样式 */
.user-logged-in {
  display: flex;
  align-items: center;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 20px;
  background: rgba(10, 10, 10, 0.8);
  border: 1px solid var(--border-neon);
  cursor: pointer;
  transition: all var(--transition-normal);
  height: 36px;
  backdrop-filter: blur(10px);
  position: relative;
  overflow: hidden;
}

.user-profile::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.2), transparent);
  transition: left var(--transition-slow);
}

.user-profile:hover::before {
  left: 100%;
}

.user-profile:hover {
  transform: translateY(-2px);
  border-color: var(--neon-cyan);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.4);
}

.user-avatar {
  border: 2px solid var(--neon-blue);
  box-shadow: 0 0 10px rgba(0, 212, 255, 0.5);
  flex-shrink: 0;
}

.user-name {
  color: var(--text-primary);
  font-weight: 500;
  font-size: 14px;
  white-space: nowrap;
  text-shadow: 0 0 8px rgba(0, 0, 0, 0.8);
}

.dropdown-arrow {
  color: var(--text-secondary);
  font-size: 12px;
  transition: transform var(--transition-fast);
  flex-shrink: 0;
}

.user-profile:hover .dropdown-arrow {
  transform: rotate(180deg);
  color: var(--neon-blue);
}

/* 下拉菜单样式 */
.user-dropdown {
  background: var(--bg-elevated);
  backdrop-filter: blur(20px);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-xl);
  padding: 8px;
}

.dropdown-item {
  border-radius: var(--radius-sm);
  margin: 2px 0;
  color: var(--text-primary);
  transition: all var(--transition-fast);
}

.dropdown-item:hover {
  background: rgba(0, 212, 255, 0.1);
  color: var(--neon-blue);
}

.dropdown-item.logout {
  color: var(--neon-pink);
}

.dropdown-item.logout:hover {
  background: rgba(255, 0, 255, 0.1);
  color: var(--neon-pink);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header-container {
    padding: 0 16px;
  }
  
  .site-subtitle {
    display: none;
  }
  
  .nav-menu-container {
    gap: 8px;
  }
  
  .nav-btn {
    padding: 0 12px;
    font-size: 12px;
    height: 32px;
    border-radius: 16px;
  }
  
  .nav-btn .anticon {
    font-size: 12px;
  }
  
  .user-actions {
    gap: 8px;
  }
  
  .login-btn,
  .register-btn {
    padding: 0 16px;
    font-size: 14px;
  }
  
  .logo-icon {
    width: 36px;
    height: 36px;
  }
  
  .logo-text {
    font-size: 16px;
  }
  
  .site-title {
    font-size: 16px;
  }
}

@media (max-width: 480px) {
  .header {
    height: 64px;
  }
  
  .nav-menu-container {
    gap: 6px;
  }
  
  .nav-btn {
    padding: 0 8px;
    font-size: 11px;
    height: 28px;
    border-radius: 14px;
  }
  
  .nav-btn .anticon {
    font-size: 11px;
  }
  
  .logo-icon {
    width: 32px;
    height: 32px;
  }
  
  .logo-text {
    font-size: 14px;
  }
  
  .site-title {
    font-size: 14px;
  }
  
  .login-btn,
  .register-btn {
    height: 32px;
    padding: 0 12px;
    font-size: 12px;
  }
}
</style>
