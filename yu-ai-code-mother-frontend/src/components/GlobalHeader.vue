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
              <h1 class="site-title">应用生成</h1>
              <p class="site-subtitle">AI驱动的应用开发平台</p>
            </div>
          </div>
        </RouterLink>
      </div>

      <!-- 中间：导航菜单 -->
      <div class="header-center">
        <div class="nav-menu-container">
          <a-menu
            v-model:selectedKeys="selectedKeys"
            mode="horizontal"
            class="nav-menu"
          >
            <a-menu-item key="/" @click="() => handleMenuClick({ key: '/' } as any)">
              <HomeOutlined />
              主页
            </a-menu-item>
            <a-menu-item 
              v-if="loginUserStore.loginUser.userRole === 'admin'"
              key="/admin/userManage" 
              @click="() => handleMenuClick({ key: '/admin/userManage' } as any)"
            >
              用户管理
            </a-menu-item>
            <a-menu-item 
              v-if="loginUserStore.loginUser.userRole === 'admin'"
              key="/admin/appManage" 
              @click="() => handleMenuClick({ key: '/admin/appManage' } as any)"
            >
              应用管理
            </a-menu-item>
          </a-menu>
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
                  :size="28"
                  class="user-avatar"
                >
                  {{ getUserInitial() }}
                </a-avatar>
                <span class="user-name">{{ loginUserStore.loginUser.userName }}</span>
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
    console.log('用户未登录或获取用户信息失败')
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

// 获取用户初始字母
const getUserInitial = () => {
  if (loginUserStore.loginUser.userName && loginUserStore.loginUser.userName !== '未登录') {
    return loginUserStore.loginUser.userName.charAt(0).toUpperCase();
  }
  return 'U'; // 默认值
};

// 判断用户是否已登录
const isUserLoggedIn = computed(() => {
  const user = loginUserStore.loginUser;
  console.log('用户状态:', user); // 调试信息
  return user && user.id && user.userName && user.userName !== '未登录';
});
</script>

<style scoped>
.header {
  background: var(--bg-glass);
  backdrop-filter: blur(30px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: var(--shadow-lg);
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: all var(--transition-normal);
  overflow: hidden;
}

.header-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 var(--spacing-lg);
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 72px;
  gap: var(--spacing-lg);
  position: relative;
  border: none;
  outline: none;
}

/* 确保没有多余的边框和线条 */
.header :deep(.ant-layout-header) {
  border: none !important;
  border-bottom: none !important;
  outline: none !important;
  background: transparent !important;
}

.header :deep(.ant-menu) {
  border: none !important;
  border-bottom: none !important;
  outline: none !important;
  background: transparent !important;
}

.header :deep(.ant-menu-horizontal) {
  border: none !important;
  border-bottom: none !important;
  outline: none !important;
  background: transparent !important;
}

/* 全局清除所有可能的边框 */
.header :deep(*) {
  border-bottom: none !important;
}

.header :deep(.ant-menu-item),
.header :deep(.ant-menu-submenu),
.header :deep(.ant-menu-submenu-title) {
  border: none !important;
  border-bottom: none !important;
  outline: none !important;
}

/* 确保没有默认的Ant Design边框 */
.header :deep(.ant-menu-horizontal > .ant-menu-item::after),
.header :deep(.ant-menu-horizontal > .ant-menu-submenu::after) {
  display: none !important;
  border: none !important;
}

.header :deep(.ant-menu-horizontal > .ant-menu-item:hover::after),
.header :deep(.ant-menu-horizontal > .ant-menu-submenu:hover::after) {
  display: none !important;
  border: none !important;
}

.header :deep(.ant-menu-horizontal > .ant-menu-item-selected::after),
.header :deep(.ant-menu-horizontal > .ant-menu-submenu-selected::after) {
  display: none !important;
  border: none !important;
}

/* 左侧Logo区域 */
.header-left {
  flex-shrink: 0;
  min-width: 200px;
}

.logo-link {
  text-decoration: none;
  color: inherit;
  transition: all var(--transition-normal);
}

.logo-link:hover {
  transform: translateY(-2px);
}

.logo-container {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.logo-icon {
  position: relative;
  width: 44px;
  height: 44px;
  flex-shrink: 0;
}

.logo-inner {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  border-radius: var(--radius-xl);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-glow);
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
}

.logo-inner::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: linear-gradient(45deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transform: rotate(45deg);
  animation: logoShine 4s ease-in-out infinite;
}

.logo-text {
  color: white;
  font-weight: 700;
  font-size: var(--text-lg);
  letter-spacing: -0.5px;
  z-index: 1;
}

.brand-info {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
  min-width: 0;
}

.site-title {
  margin: 0;
  font-size: var(--text-xl);
  font-weight: 700;
  color: var(--text-primary);
  line-height: var(--leading-tight);
  white-space: nowrap;
}

.site-subtitle {
  margin: 0;
  font-size: var(--text-sm);
  color: var(--text-secondary);
  font-weight: 400;
  line-height: var(--leading-tight);
  white-space: nowrap;
}

/* 中间导航菜单 */
.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  min-width: 0;
  position: relative;
}

.nav-menu-container {
  width: 100%;
  max-width: 600px;
  display: flex;
  justify-content: center;
  position: relative;
}

.nav-menu {
  background: transparent;
  border: none;
  font-weight: 500;
  line-height: 72px;
  display: flex;
  align-items: center;
  width: 100%;
  position: relative;
}

.nav-menu :deep(.ant-menu-horizontal) {
  border-bottom: none !important;
  background: transparent;
  display: flex;
  align-items: center;
  width: 100%;
  justify-content: center;
  position: relative;
}

.nav-menu :deep(.ant-menu) {
  border-bottom: none !important;
  background: transparent;
  position: relative;
}

.nav-menu :deep(.ant-menu-root) {
  border-bottom: none !important;
  background: transparent;
  position: relative;
}

.nav-menu :deep(.ant-menu-item) {
  margin: 0 var(--spacing-sm);
  padding: 0 var(--spacing-lg);
  height: 40px;
  line-height: 40px;
  border-radius: var(--radius-full);
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
  color: var(--text-secondary);
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 80px;
  white-space: nowrap;
  font-size: var(--text-sm);
  border-bottom: none !important;
  border: none !important;
}

.nav-menu :deep(.ant-menu-item::before) {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  opacity: 0;
  transition: opacity var(--transition-normal);
  z-index: -1;
}

.nav-menu :deep(.ant-menu-item:hover::before),
.nav-menu :deep(.ant-menu-item-selected::before) {
  opacity: 1;
}

.nav-menu :deep(.ant-menu-item:hover),
.nav-menu :deep(.ant-menu-item-selected) {
  color: white !important;
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
  border-bottom: none !important;
  border: none !important;
}

.nav-menu :deep(.ant-menu-item::after) {
  display: none !important;
}

.nav-menu :deep(.ant-menu-item .anticon) {
  margin-right: var(--spacing-sm);
  font-size: var(--text-lg);
}

/* 右侧用户区域 */
.header-right {
  flex-shrink: 0;
  min-width: 200px;
  display: flex;
  justify-content: flex-end;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.user-logged-in {
  display: flex;
  align-items: center;
}

.user-profile {
  display: flex !important;
  align-items: center !important;
  gap: var(--spacing-sm) !important;
  padding: var(--spacing-sm) var(--spacing-md) !important;
  border-radius: var(--radius-full) !important;
  background: var(--bg-glass) !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  cursor: pointer !important;
  transition: all var(--transition-normal) !important;
  min-width: 0 !important;
  height: 40px !important;
  backdrop-filter: blur(20px) !important;
}

.user-profile:hover {
  background: rgba(255, 255, 255, 0.95) !important;
  transform: translateY(-2px) !important;
  box-shadow: var(--shadow-lg) !important;
}

.user-avatar {
  border: 2px solid var(--primary-color) !important;
  box-shadow: var(--shadow-sm) !important;
  flex-shrink: 0 !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  font-weight: 600 !important;
  color: white !important;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%) !important;
  width: 32px !important;
  height: 32px !important;
  font-size: var(--text-sm) !important;
}

.user-name {
  font-weight: 500;
  color: var(--text-primary);
  font-size: var(--text-sm);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100px;
}

.dropdown-arrow {
  color: var(--text-secondary);
  font-size: var(--text-xs);
  transition: transform var(--transition-fast);
  flex-shrink: 0;
}

.user-profile:hover .dropdown-arrow {
  transform: rotate(180deg);
}

.user-dropdown {
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-xl);
  border: 1px solid var(--border-light);
  padding: var(--spacing-sm) 0;
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
}

.dropdown-item {
  padding: var(--spacing-sm) var(--spacing-lg);
  margin: 0 var(--spacing-sm);
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
  font-size: var(--text-sm);
}

.dropdown-item:hover {
  background: rgba(30, 64, 175, 0.1);
  transform: translateX(4px);
}

.dropdown-item.logout {
  color: var(--error-color);
}

.dropdown-item.logout:hover {
  background: rgba(220, 38, 38, 0.1);
}

.user-not-logged {
  display: flex;
  gap: var(--spacing-sm);
}

.login-btn {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%) !important;
  border: none !important;
  border-radius: var(--radius-full) !important;
  height: 40px !important;
  padding: 0 var(--spacing-lg) !important;
  font-weight: 500 !important;
  font-size: var(--text-sm) !important;
  box-shadow: var(--shadow-sm) !important;
  transition: all var(--transition-normal) !important;
  display: flex !important;
  align-items: center !important;
  gap: var(--spacing-sm) !important;
  color: white !important;
}

.login-btn:hover {
  transform: translateY(-2px) !important;
  box-shadow: var(--shadow-lg) !important;
  background: linear-gradient(135deg, var(--primary-hover) 0%, var(--primary-dark) 100%) !important;
}

.register-btn {
  border: 2px solid var(--primary-color) !important;
  color: var(--primary-color) !important;
  background: transparent !important;
  border-radius: var(--radius-full) !important;
  height: 40px !important;
  padding: 0 var(--spacing-lg) !important;
  font-weight: 500 !important;
  font-size: var(--text-sm) !important;
  transition: all var(--transition-normal) !important;
  display: flex !important;
  align-items: center !important;
  gap: var(--spacing-sm) !important;
}

.register-btn:hover {
  background: var(--primary-color) !important;
  color: white !important;
  transform: translateY(-2px) !important;
  box-shadow: var(--shadow-lg) !important;
}

/* 动画 */
@keyframes logoShine {
  0%, 100% {
    transform: rotate(45deg) translateX(-100%);
  }
  50% {
    transform: rotate(45deg) translateX(100%);
  }
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .header-container {
    padding: 0 var(--spacing-md);
    gap: var(--spacing-md);
  }
  
  .header-left {
    min-width: 180px;
  }
  
  .header-right {
    min-width: 180px;
  }
}

@media (max-width: 1024px) {
  .header-container {
    padding: 0 var(--spacing-sm);
    gap: var(--spacing-sm);
  }
  
  .site-subtitle {
    display: none;
  }
  
  .nav-menu :deep(.ant-menu-item) {
    margin: 0 2px;
    padding: 0 var(--spacing-sm);
    min-width: 60px;
    font-size: var(--text-xs);
  }
  
  .header-left {
    min-width: 160px;
  }
  
  .header-right {
    min-width: 160px;
  }
}

@media (max-width: 768px) {
  .header-container {
    height: 64px;
    padding: 0 var(--spacing-sm);
    gap: var(--spacing-sm);
  }
  
  .logo-icon {
    width: 36px;
    height: 36px;
  }
  
  .logo-text {
    font-size: var(--text-sm);
  }
  
  .site-title {
    font-size: var(--text-lg);
  }
  
  /* 移除导航菜单的隐藏，改为调整样式 */
  .header-center {
    display: flex;
    min-width: 120px;
  }
  
  .nav-menu-container {
    max-width: 200px;
  }
  
  .nav-menu :deep(.ant-menu-item) {
    margin: 0 1px;
    padding: 0 var(--spacing-sm);
    min-width: 50px;
    font-size: var(--text-xs);
    height: 36px;
    line-height: 36px;
  }
  
  .user-name {
    display: none;
  }
  
  .register-btn {
    display: none;
  }
  
  .header-left {
    min-width: 120px;
  }
  
  .header-right {
    min-width: 120px;
  }
  
  .user-profile {
    padding: var(--spacing-xs) var(--spacing-sm);
    gap: var(--spacing-xs);
  }
  
  .user-avatar {
    width: 28px;
    height: 28px;
    font-size: var(--text-xs);
  }
  
  .login-btn {
    height: 36px;
    padding: 0 var(--spacing-md);
    font-size: var(--text-xs);
  }
}

@media (max-width: 480px) {
  .header-container {
    padding: 0 var(--spacing-xs);
    gap: var(--spacing-xs);
    height: 56px;
  }
  
  .header-left {
    min-width: 100px;
  }
  
  .header-right {
    min-width: 100px;
  }
  
  .header-center {
    min-width: 80px;
  }
  
  .nav-menu :deep(.ant-menu-item) {
    margin: 0;
    padding: 0 var(--spacing-xs);
    min-width: 40px;
    font-size: var(--text-xs);
    height: 32px;
    line-height: 32px;
  }
  
  .site-title {
    font-size: var(--text-base);
  }
  
  .logo-icon {
    width: 32px;
    height: 32px;
  }
  
  .logo-text {
    font-size: var(--text-xs);
  }
  
  .user-avatar {
    width: 24px;
    height: 24px;
    font-size: var(--text-xs);
  }
  
  .login-btn {
    height: 32px;
    padding: 0 var(--spacing-sm);
    font-size: var(--text-xs);
  }
}

/* 滚动时的样式变化 */
.header.scrolled {
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(40px);
  box-shadow: var(--shadow-xl);
}
</style>
