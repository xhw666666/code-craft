<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import { useLoginUserStore } from '@/stores/loginUser'
import { addApp, listMyAppVoByPage, listGoodAppVoByPage } from '@/api/appController'
import { getDeployUrl } from '@/config/env'
import AppCard from '@/components/AppCard.vue'

const router = useRouter()
const loginUserStore = useLoginUserStore()

// 用户提示词
const userPrompt = ref('')
const creating = ref(false)

// 我的应用数据
const myApps = ref<API.AppVO[]>([])
const myAppsPage = reactive({
  current: 1,
  pageSize: 6,
  total: 0,
})

// 精选应用数据
const featuredApps = ref<API.AppVO[]>([])
const featuredAppsPage = reactive({
  current: 1,
  pageSize: 6,
  total: 0,
})

// 判断用户是否已登录
const isUserLoggedIn = computed(() => {
  const user = loginUserStore.loginUser;
  return user && user.id && user.userName && user.userName !== '未登录';
});

// 设置提示词
const setPrompt = (prompt: string) => {
  userPrompt.value = prompt
}

// 创建应用
const createApp = async () => {
  if (!userPrompt.value.trim()) {
    message.warning('请输入应用描述')
    return
  }

  if (!isUserLoggedIn.value) {
    showLoginModal()
    return
  }

  creating.value = true
  try {
    const res = await addApp({
      initPrompt: userPrompt.value.trim(),
    })

    if (res.data.code === 0 && res.data.data) {
      message.success('应用创建成功')
      // 跳转到对话页面，确保ID是字符串类型
      const appId = String(res.data.data)
      await router.push(`/app/chat/${appId}`)
    } else {
      message.error('创建失败：' + res.data.message)
    }
  } catch (error) {
    console.error('创建应用失败：', error)
    message.error('创建失败，请重试')
  } finally {
    creating.value = false
  }
}

// 显示登录弹窗
const showLoginModal = () => {
  Modal.confirm({
    title: '需要登录',
    content: '您需要先登录才能使用此功能。是否现在前往登录页面？',
    okText: '去登录',
    cancelText: '取消',
    centered: true,
    onOk: () => {
      router.push('/user/login')
    }
  })
}

// 加载我的应用
const loadMyApps = async () => {
  if (!isUserLoggedIn.value) {
    return
  }

  try {
    const res = await listMyAppVoByPage({
      pageNum: myAppsPage.current,
      pageSize: myAppsPage.pageSize,
      sortField: 'createTime',
      sortOrder: 'desc',
    })

    if (res.data.code === 0 && res.data.data) {
      myApps.value = res.data.data.records || []
      myAppsPage.total = res.data.data.totalRow || 0
    }
  } catch (error) {
    console.error('加载我的应用失败：', error)
  }
}

// 加载精选应用
const loadFeaturedApps = async () => {
  try {
    const res = await listGoodAppVoByPage({
      pageNum: featuredAppsPage.current,
      pageSize: featuredAppsPage.pageSize,
      sortField: 'createTime',
      sortOrder: 'desc',
    })

    if (res.data.code === 0 && res.data.data) {
      featuredApps.value = res.data.data.records || []
      featuredAppsPage.total = res.data.data.totalRow || 0
    }
  } catch (error) {
    console.error('加载精选应用失败：', error)
  }
}

// 查看对话
const viewChat = (appId: string | number | undefined) => {
  if (!isUserLoggedIn.value) {
    showLoginModal()
    return
  }
  
  if (appId) {
    router.push(`/app/chat/${appId}?view=1`)
  }
}

// 查看作品
const viewWork = (app: API.AppVO) => {
  if (app.deployKey) {
    const url = getDeployUrl(app.deployKey)
    window.open(url, '_blank')
  }
}

// 格式化时间函数已移除，不再需要显示创建时间

// 页面加载时获取数据
onMounted(() => {
  // 检查用户登录状态
  if (isUserLoggedIn.value) {
    loadMyApps()
  }
  loadFeaturedApps()

  // 鼠标跟随光效
  const handleMouseMove = (e: MouseEvent) => {
    const { clientX, clientY } = e
    const { innerWidth, innerHeight } = window
    const x = (clientX / innerWidth) * 100
    const y = (clientY / innerHeight) * 100

    document.documentElement.style.setProperty('--mouse-x', `${x}%`)
    document.documentElement.style.setProperty('--mouse-y', `${y}%`)
  }

  document.addEventListener('mousemove', handleMouseMove)

  // 清理事件监听器
  return () => {
    document.removeEventListener('mousemove', handleMouseMove)
  }
})
</script>

<template>
  <div id="homePage">
    <div class="container">
      <!-- 网站标题和描述 -->
      <div class="hero-section">
        <h1 class="hero-title">NeonForge</h1>
        <p class="hero-description">Forge Your AI Dreams</p>
        <p class="hero-subtitle">一句话轻松创建网站应用</p>
      </div>

      <!-- 用户提示词输入框 -->
      <div class="input-section">
        <a-textarea
          v-model:value="userPrompt"
          placeholder="帮我创建个人博客网站"
          :rows="4"
          :maxlength="1000"
          class="prompt-input"
        />
        <div class="input-actions">
          <a-button 
            type="primary" 
            size="small" 
            @click="createApp" 
            :loading="creating"
            class="submit-btn"
          >
            <template #icon>
              <span>↑</span>
            </template>
          </a-button>
        </div>
      </div>

      <!-- 快捷按钮 -->
      <div class="quick-actions">
        <a-button
          type="default"
          @click="
            setPrompt(
              '创建一个现代化的个人博客网站，包含文章列表、详情页、分类标签、搜索功能、评论系统和个人简介页面。采用简洁的设计风格，支持响应式布局，文章支持Markdown格式，首页展示最新文章和热门推荐。',
            )
          "
          >个人博客网站</a-button
        >
        <a-button
          type="default"
          @click="
            setPrompt(
              '设计一个专业的企业官网，包含公司介绍、产品服务展示、新闻资讯、联系我们等页面。采用商务风格的设计，包含轮播图、产品展示卡片、团队介绍、客户案例展示，支持多语言切换和在线客服功能。',
            )
          "
          >企业官网</a-button
        >
        <a-button
          type="default"
          @click="
            setPrompt(
              '构建一个功能完整的在线商城，包含商品展示、购物车、用户注册登录、订单管理、支付结算等功能。设计现代化的商品卡片布局，支持商品搜索筛选、用户评价、优惠券系统和会员积分功能。',
            )
          "
          >在线商城</a-button
        >
        <a-button
          type="default"
          @click="
            setPrompt(
              '制作一个精美的作品展示网站，适合设计师、摄影师、艺术家等创作者。包含作品画廊、项目详情页、个人简历、联系方式等模块。采用瀑布流或网格布局展示作品，支持图片放大预览和作品分类筛选。',
            )
          "
          >作品展示网站</a-button
        >
      </div>

      <!-- 我的作品 -->
      <div class="section">
        <h2 class="section-title">我的作品</h2>
        <div v-if="isUserLoggedIn" class="app-grid">
          <AppCard
            v-for="app in myApps"
            :key="app.id"
            :app="app"
            @view-chat="viewChat"
            @view-work="viewWork"
          />
        </div>
        <div v-else class="login-prompt">
          <div class="login-prompt-content">
            <div class="login-prompt-icon">🔐</div>
            <h3>登录后查看您的作品</h3>
            <p>登录账号后，您可以创建和管理自己的AI应用</p>
            <a-button type="primary" size="large" @click="showLoginModal" class="login-prompt-btn">
              立即登录
            </a-button>
          </div>
        </div>
        <div v-if="isUserLoggedIn && myAppsPage.total > 0" class="pagination-wrapper">
          <a-pagination
            v-model:current="myAppsPage.current"
            v-model:page-size="myAppsPage.pageSize"
            :total="myAppsPage.total"
            :show-size-changer="false"
            :show-total="(total: number) => `共 ${total} 个应用`"
            @change="loadMyApps"
          />
        </div>
      </div>

      <!-- 精选案例 -->
      <div class="section">
        <h2 class="section-title">精选案例</h2>
        <div class="featured-grid">
          <AppCard
            v-for="app in featuredApps"
            :key="app.id"
            :app="app"
            :featured="true"
            @view-chat="viewChat"
            @view-work="viewWork"
          />
        </div>
        <div class="pagination-wrapper">
          <a-pagination
            v-model:current="featuredAppsPage.current"
            v-model:page-size="featuredAppsPage.pageSize"
            :total="featuredAppsPage.total"
            :show-size-changer="false"
            :show-total="(total: number) => `共 ${total} 个案例`"
            @change="loadFeaturedApps"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
#homePage {
  width: 100%;
  margin: 0;
  padding: 0;
  min-height: 100vh;
  background: linear-gradient(135deg, var(--bg-dark) 0%, var(--bg-primary) 25%, var(--bg-secondary) 50%, var(--bg-tertiary) 75%, var(--bg-primary) 100%);
  background-size: 400% 400%;
  animation: gradientShift 20s ease infinite;
  position: relative;
  overflow: hidden;
}

/* 科技感网格背景 */
#homePage::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
    linear-gradient(rgba(0, 212, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 255, 0.1) 1px, transparent 1px),
    linear-gradient(rgba(255, 0, 255, 0.08) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 0, 255, 0.08) 1px, transparent 1px);
  background-size:
    100px 100px,
    100px 100px,
    20px 20px,
    20px 20px;
  pointer-events: none;
  animation: gridFloat 20s ease-in-out infinite;
  z-index: 1;
}

/* 动态光效 */
#homePage::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(
      600px circle at var(--mouse-x, 50%) var(--mouse-y, 50%),
      rgba(0, 212, 255, 0.15) 0%,
      rgba(255, 0, 255, 0.1) 40%,
      transparent 80%
    ),
    linear-gradient(45deg, transparent 30%, rgba(0, 212, 255, 0.08) 50%, transparent 70%),
    linear-gradient(-45deg, transparent 30%, rgba(255, 0, 255, 0.08) 50%, transparent 70%);
  pointer-events: none;
  animation: lightPulse 8s ease-in-out infinite alternate;
  z-index: 1;
}

@keyframes gridFloat {
  0%,
  100% {
    transform: translate(0, 0);
  }
  50% {
    transform: translate(5px, 5px);
  }
}

@keyframes lightPulse {
  0% {
    opacity: 0.4;
  }
  100% {
    opacity: 0.8;
  }
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  position: relative;
  z-index: 2;
  width: 100%;
  box-sizing: border-box;
}

/* 英雄区域 */
.hero-section {
  text-align: center;
  padding: 80px 0 60px;
  margin-bottom: 28px;
  color: var(--text-primary);
  position: relative;
  overflow: hidden;
}

.hero-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(ellipse 800px 400px at center, rgba(0, 212, 255, 0.2) 0%, transparent 70%),
    linear-gradient(45deg, transparent 30%, rgba(255, 0, 255, 0.1) 50%, transparent 70%),
    linear-gradient(-45deg, transparent 30%, rgba(0, 255, 136, 0.08) 50%, transparent 70%);
  animation: heroGlow 10s ease-in-out infinite alternate;
  z-index: -1;
}

@keyframes heroGlow {
  0% {
    opacity: 0.6;
    transform: scale(1);
  }
  100% {
    opacity: 1;
    transform: scale(1.02);
  }
}

/* 分页样式优化 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 32px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 16px;
  backdrop-filter: blur(20px);
  border: 1px solid rgba(0, 212, 255, 0.1);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.05);
  position: relative;
  overflow: hidden;
  flex-direction: row !important;
}

.pagination-wrapper::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.05), transparent);
  animation: paginationGlow 3s ease-in-out infinite;
  pointer-events: none;
}

@keyframes paginationGlow {
  0%, 100% { left: -100%; }
  50% { left: 100%; }
}

/* 分页文字样式优化 */
:deep(.ant-pagination) {
  color: #ffffff !important;
  position: relative;
  z-index: 2;
  display: flex !important;
  flex-direction: row !important;
  align-items: center !important;
  justify-content: center !important;
  flex-wrap: wrap !important;
}

:deep(.ant-pagination-total-text) {
  color: #ffffff !important;
  text-shadow: 0 0 8px rgba(0, 0, 0, 0.8) !important;
  font-weight: 500 !important;
  font-size: 14px !important;
  background: rgba(0, 212, 255, 0.08);
  padding: 8px 16px;
  border-radius: 20px;
  border: 1px solid rgba(0, 212, 255, 0.2);
  margin-right: 16px;
  backdrop-filter: blur(10px);
  white-space: nowrap !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  text-align: center !important;
  line-height: 1.2 !important;
  min-height: 36px !important;
}

:deep(.ant-pagination-item) {
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.8) !important;
  background: rgba(255, 255, 255, 0.08) !important;
  border: 1px solid rgba(0, 212, 255, 0.2) !important;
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
  flex-shrink: 0 !important;
  text-align: center !important;
  line-height: 1 !important;
}

:deep(.ant-pagination-item::before) {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

:deep(.ant-pagination-item:hover::before) {
  left: 100%;
}

:deep(.ant-pagination-item:hover) {
  border-color: var(--neon-blue) !important;
  background: rgba(0, 212, 255, 0.12) !important;
  color: var(--neon-blue) !important;
  text-shadow: 0 0 10px var(--neon-blue) !important;
  transform: translateY(-2px) !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.3) !important;
}

:deep(.ant-pagination-item-active) {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-cyan) 100%) !important;
  border-color: var(--neon-blue) !important;
  color: #000000 !important;
  text-shadow: none !important;
  box-shadow: 0 0 25px rgba(0, 212, 255, 0.6) !important;
  transform: scale(1.05) !important;
  font-weight: 600 !important;
}

:deep(.ant-pagination-prev),
:deep(.ant-pagination-next) {
  color: #ffffff !important;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.8) !important;
  background: rgba(255, 255, 255, 0.08) !important;
  border: 1px solid rgba(0, 212, 255, 0.2) !important;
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
  flex-shrink: 0 !important;
  text-align: center !important;
  line-height: 1 !important;
}

:deep(.ant-pagination-prev::before),
:deep(.ant-pagination-next::before) {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

:deep(.ant-pagination-prev:hover::before),
:deep(.ant-pagination-next:hover::before) {
  left: 100%;
}

:deep(.ant-pagination-prev:hover),
:deep(.ant-pagination-next:hover) {
  color: var(--neon-blue) !important;
  border-color: var(--neon-blue) !important;
  background: rgba(0, 212, 255, 0.12) !important;
  transform: translateY(-2px) !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.3) !important;
}

:deep(.ant-pagination-prev.ant-pagination-disabled),
:deep(.ant-pagination-next.ant-pagination-disabled) {
  color: rgba(255, 255, 255, 0.3) !important;
  background: rgba(255, 255, 255, 0.03) !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  cursor: not-allowed !important;
}

:deep(.ant-pagination-prev.ant-pagination-disabled:hover),
:deep(.ant-pagination-next.ant-pagination-disabled:hover) {
  transform: none !important;
  box-shadow: none !important;
}

/* 区域标题样式优化 */
.section-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 32px;
  color: #ffffff !important;
  text-shadow: 0 0 20px rgba(0, 212, 255, 0.5), 0 0 30px rgba(0, 0, 0, 0.8) !important;
  position: relative;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 0;
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, var(--neon-blue), var(--neon-cyan));
  border-radius: 2px;
  box-shadow: 0 0 10px var(--neon-blue);
}

/* 英雄区域文字优化 */
.hero-title {
  font-size: 56px;
  font-weight: 800;
  margin: 0 0 20px;
  line-height: 1.2;
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-cyan) 25%, var(--neon-green) 50%, var(--neon-pink) 75%, var(--neon-purple) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -1px;
  position: relative;
  z-index: 2;
  animation: titleShimmer 3s ease-in-out infinite;
  text-shadow: 0 0 30px rgba(0, 212, 255, 0.5);
  filter: drop-shadow(0 0 20px rgba(0, 0, 0, 0.8));
}

@keyframes titleShimmer {
  0%,
  100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

.hero-description {
  font-size: 20px;
  margin: 0 0 12px;
  opacity: 1;
  color: #ffffff !important;
  position: relative;
  z-index: 2;
  text-shadow: 0 0 15px rgba(0, 212, 255, 0.5), 0 0 25px rgba(0, 0, 0, 0.8) !important;
  font-weight: 600 !important;
}

.hero-subtitle {
  font-size: 16px;
  margin: 0;
  opacity: 1;
  color: #f0f0f0 !important;
  position: relative;
  z-index: 2;
  text-shadow: 0 0 10px rgba(0, 212, 255, 0.3), 0 0 20px rgba(0, 0, 0, 0.7) !important;
  font-weight: 500 !important;
}

/* 输入区域 */
.input-section {
  position: relative;
  margin: 0 auto 24px;
  max-width: 800px;
}

.prompt-input {
  border-radius: 16px;
  border: 1px solid var(--border-neon);
  font-size: 16px;
  padding: 20px 50px 20px 20px;
  background: rgba(10, 10, 10, 0.9);
  backdrop-filter: blur(20px);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.3);
  color: var(--text-primary);
  transition: all var(--transition-normal);
}

.prompt-input:focus {
  background: rgba(10, 10, 10, 1);
  box-shadow: 0 0 40px rgba(0, 212, 255, 0.6);
  transform: translateY(-2px);
  border-color: var(--neon-cyan);
}

.input-actions {
  position: absolute;
  bottom: 12px;
  right: 12px;
  display: flex;
  gap: 8px;
  align-items: center;
}

/* 提交按钮样式 */
.submit-btn {
  height: 32px !important;
  border-radius: 16px !important;
  padding: 0 12px !important;
  font-size: 13px !important;
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-purple) 100%) !important;
  border: none !important;
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.5) !important;
  transition: all 0.3s ease !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  min-width: 32px !important;
  color: var(--bg-dark) !important;
}

.submit-btn:hover {
  transform: translateY(-1px) !important;
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.8) !important;
  background: linear-gradient(135deg, var(--neon-cyan) 0%, var(--neon-pink) 100%) !important;
}

.submit-btn:focus {
  box-shadow: 0 0 40px rgba(0, 212, 255, 0.8) !important;
}

/* 快捷按钮 */
.quick-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-bottom: 60px;
  flex-wrap: wrap;
}

.quick-actions .ant-btn {
  border-radius: 25px;
  padding: 8px 20px;
  height: auto;
  background: rgba(10, 10, 10, 0.8);
  border: 1px solid var(--border-neon);
  color: var(--text-primary);
  backdrop-filter: blur(15px);
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.quick-actions .ant-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.2), transparent);
  transition: left 0.5s;
}

.quick-actions .ant-btn:hover::before {
  left: 100%;
}

.quick-actions .ant-btn:hover {
  background: rgba(10, 10, 10, 0.9);
  border-color: var(--neon-cyan);
  color: var(--neon-cyan);
  transform: translateY(-2px);
  box-shadow: 0 0 25px rgba(0, 212, 255, 0.4);
  text-shadow: 0 0 10px var(--neon-cyan);
}

/* 我的作品网格 */
.app-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

/* 精选案例网格 */
.featured-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hero-title {
    font-size: 32px;
  }

  .hero-description {
    font-size: 16px;
  }

  .app-grid,
  .featured-grid {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    justify-content: center;
  }
}

/* 登录弹窗样式优化 */
::deep(.ant-modal-confirm) {
  border-radius: var(--radius-xl);
  overflow: hidden;
  background: var(--bg-elevated);
  backdrop-filter: blur(20px);
}

/* 覆盖 AntD 默认白色弹窗背景 - 强制覆盖 */
::deep(.ant-modal) {
  backdrop-filter: blur(6px);
}

::deep(.ant-modal .ant-modal-content) {
  background: rgba(10, 10, 10, 0.92) !important;
  border: 1px solid rgba(0, 212, 255, 0.15) !important;
  border-radius: var(--radius-xl) !important;
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.15) !important;
}

::deep(.ant-modal .ant-modal-header),
::deep(.ant-modal .ant-modal-footer) {
  background: transparent !important;
  border: none !important;
}

::deep(.ant-modal-root .ant-modal-mask) {
  background: rgba(0, 0, 0, 0.6) !important;
}

/* 确保确认弹窗内容区域也是深色 */
::deep(.ant-modal-confirm .ant-modal-confirm-body) {
  background: transparent !important;
}

::deep(.ant-modal-confirm .ant-modal-confirm-content) {
  color: #ffffff !important;
}

::deep(.ant-modal-confirm .ant-modal-confirm-title) {
  color: #ffffff !important;
}

::deep(.ant-modal-confirm-title) {
  font-size: var(--text-xl);
  font-weight: 600;
  color: var(--text-primary);
  text-align: center;
}

::deep(.ant-modal-confirm-content) {
  font-size: var(--text-base);
  color: var(--text-secondary);
  text-align: center;
  line-height: var(--leading-relaxed);
  margin: var(--spacing-lg) 0;
}

::deep(.ant-modal-confirm-btns) {
  display: flex;
  gap: var(--spacing-md);
  justify-content: center;
  margin-top: var(--spacing-xl);
}

::deep(.ant-modal-confirm-btns .ant-btn) {
  height: 40px;
  padding: 0 var(--spacing-xl);
  border-radius: var(--radius-full);
  font-weight: 500;
  font-size: var(--text-base);
  transition: all var(--transition-normal);
}

::deep(.ant-modal-confirm-btns .ant-btn-primary) {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-purple) 100%);
  border: none;
  box-shadow: var(--shadow-sm);
  color: var(--bg-dark);
}

::deep(.ant-modal-confirm-btns .ant-btn-primary:hover) {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
  background: linear-gradient(135deg, var(--neon-cyan) 0%, var(--neon-pink) 100%);
}

::deep(.ant-modal-confirm-btns .ant-btn-default) {
  border: 2px solid var(--border-color);
  color: var(--text-secondary);
  background: transparent;
}

::deep(.ant-modal-confirm-btns .ant-btn-default:hover) {
  border-color: var(--neon-blue);
  color: var(--neon-blue);
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

/* 登录提示区域样式 */
.login-prompt {
  text-align: center;
  padding: var(--spacing-3xl);
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
  border-radius: var(--radius-xl);
  border: 1px solid rgba(0, 212, 255, 0.2);
  margin: var(--spacing-lg) 0;
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.1);
}

.login-prompt-content {
  max-width: 400px;
  margin: 0 auto;
}

.login-prompt-icon {
  font-size: var(--text-5xl);
  margin-bottom: var(--spacing-lg);
  animation: bounce 2s infinite;
  text-shadow: 0 0 20px var(--neon-blue);
}

.login-prompt h3 {
  font-size: var(--text-2xl);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--spacing-md);
  text-shadow: 0 0 15px rgba(0, 212, 255, 0.5);
}

.login-prompt p {
  font-size: var(--text-base);
  color: var(--text-secondary);
  margin-bottom: var(--spacing-xl);
  line-height: var(--leading-relaxed);
}

.login-prompt-btn {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-purple) 100%);
  border: none;
  border-radius: var(--radius-full);
  height: 48px;
  padding: 0 var(--spacing-2xl);
  font-size: var(--text-lg);
  font-weight: 600;
  box-shadow: var(--shadow-lg);
  transition: all var(--transition-normal);
  color: var(--bg-dark);
}

.login-prompt-btn:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-xl);
  background: linear-gradient(135deg, var(--neon-cyan) 0%, var(--neon-pink) 100%);
}

/* 覆盖 AntD 默认白色弹窗背景 */
::deep(.ant-modal) {
  backdrop-filter: blur(6px);
}

::deep(.ant-modal .ant-modal-content) {
  background: rgba(10, 10, 10, 0.92);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: var(--radius-xl);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.15);
}

::deep(.ant-modal .ant-modal-header),
::deep(.ant-modal .ant-modal-footer) {
  background: transparent;
  border: none;
}

::deep(.ant-modal-root .ant-modal-mask) {
  background: rgba(0, 0, 0, 0.6);
}
</style>
