<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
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

// 设置提示词
const setPrompt = (prompt: string) => {
  userPrompt.value = prompt
}

// 优化提示词功能已移除

// 创建应用
const createApp = async () => {
  if (!userPrompt.value.trim()) {
    message.warning('请输入应用描述')
    return
  }

  if (!loginUserStore.loginUser.id) {
    message.warning('请先登录')
    await router.push('/user/login')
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

// 加载我的应用
const loadMyApps = async () => {
  if (!loginUserStore.loginUser.id) {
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
  loadMyApps()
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
        <div class="hero-content">
          <h1 class="hero-title">CodeCraft AI</h1>
                      <p class="hero-description">AI驱动，代码生成</p>
            <p class="hero-subtitle">让创意快速落地</p>
          <div class="hero-stats">
            <div class="stat-item">
              <span class="stat-number">1000+</span>
              <span class="stat-label">应用已生成</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">50+</span>
              <span class="stat-label">模板类型</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">99%</span>
              <span class="stat-label">用户满意度</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 用户提示词输入框 -->
      <div class="input-section">
        <div class="input-container">
          <a-textarea
            v-model:value="userPrompt"
            placeholder="描述你想要的网站应用，例如：帮我创建一个现代化的个人博客网站"
            :rows="4"
            :maxlength="1000"
            class="prompt-input"
            :auto-size="{ minRows: 4, maxRows: 6 }"
          />
          <div class="input-actions">
            <a-button
              type="primary"
              size="large"
              @click="createApp"
              :loading="creating"
              class="create-btn"
            >
              <template #icon>
                <span class="btn-icon">✨</span>
              </template>
              {{ creating ? '创建中...' : '开始创建' }}
            </a-button>
          </div>
        </div>
        <div class="input-tips">
                      <span class="tip-text">💡 提示：描述越详细，CodeCraft AI 生成的应用越符合你的需求</span>
            <p class="brand-slogan">Craft Code with AI Intelligence</p>
        </div>
      </div>

      <!-- 快捷按钮 -->
      <div class="quick-actions">
                  <h3 class="quick-title">CodeCraft AI 常用模板</h3>
        <div class="quick-buttons">
          <a-button
            type="default"
            @click="
              setPrompt(
                '创建一个现代化的个人博客网站，包含文章列表、详情页、分类标签、搜索功能、评论系统和个人简介页面。采用简洁的设计风格，支持响应式布局，文章支持Markdown格式，首页展示最新文章和热门推荐。',
              )
            "
            class="quick-btn"
          >
            <span class="quick-icon">📝</span>
            <span class="quick-text">个人博客</span>
          </a-button>
          <a-button
            type="default"
            @click="
              setPrompt(
                '设计一个专业的企业官网，包含公司介绍、产品服务展示、新闻资讯、联系我们等页面。采用商务风格的设计，包含轮播图、产品展示卡片、团队介绍、客户案例展示，支持多语言切换和在线客服功能。',
              )
            "
            class="quick-btn"
          >
            <span class="quick-icon">🏢</span>
            <span class="quick-text">企业官网</span>
          </a-button>
          <a-button
            type="default"
            @click="
              setPrompt(
                '构建一个功能完整的在线商城，包含商品展示、购物车、用户注册登录、订单管理、支付结算等功能。设计现代化的商品卡片布局，支持商品搜索筛选、用户评价、优惠券系统和会员积分功能。',
              )
            "
            class="quick-btn"
          >
            <span class="quick-icon">🛒</span>
            <span class="quick-text">在线商城</span>
          </a-button>
          <a-button
            type="default"
            @click="
              setPrompt(
                '制作一个精美的作品展示网站，适合设计师、摄影师、艺术家等创作者。包含作品画廊、项目详情页、个人简历、联系方式等模块。采用瀑布流或网格布局展示作品，支持图片放大预览和作品分类筛选。',
              )
            "
            class="quick-btn"
          >
            <span class="quick-icon">🎨</span>
            <span class="quick-text">作品展示</span>
          </a-button>
        </div>
      </div>

      <!-- 我的作品 -->
      <div class="section" v-if="myApps.length > 0">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-icon">🎯</span>
            CodeCraft AI 作品
          </h2>
          <p class="section-subtitle">你创建的所有应用都在这里</p>
        </div>
        <div class="app-grid">
          <AppCard
            v-for="app in myApps"
            :key="app.id"
            :app="app"
            @view-chat="viewChat"
            @view-work="viewWork"
          />
        </div>
        <div class="pagination-wrapper">
          <a-pagination
            v-model:current="myAppsPage.current"
            v-model:page-size="myAppsPage.pageSize"
            :total="myAppsPage.total"
            :show-size-changer="false"
            :show-total="(total: number) => `共 ${total} 个应用`"
            @change="loadMyApps"
            class="custom-pagination"
          />
        </div>
      </div>

      <!-- 精选案例 -->
      <div class="section">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-icon">⭐</span>
            CodeCraft AI 精选案例
          </h2>
          <p class="section-subtitle">来自社区的优秀作品，为你提供灵感</p>
        </div>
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
            class="custom-pagination"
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
  background:
    linear-gradient(135deg, #a8c0ff 0%, #b8a9f9 25%, #f4c4f5 50%, #ffb3ba 75%, #8fd3f4 100%);
  position: relative;
  overflow: hidden;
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
      800px circle at var(--mouse-x, 50%) var(--mouse-y, 50%),
      rgba(255, 255, 255, 0.1) 0%,
      rgba(255, 255, 255, 0.05) 40%,
      transparent 80%
    );
  pointer-events: none;
  animation: lightPulse 8s ease-in-out infinite alternate;
}

@keyframes lightPulse {
  0% {
    opacity: 0.3;
  }
  100% {
    opacity: 0.7;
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

/* 移除居中光束效果 */

/* 英雄区域 */
.hero-section {
  text-align: center;
  padding: 20px 0 15px;
  margin-bottom: 10px;
  color: #1e293b;
  position: relative;
  overflow: hidden;
}

.hero-content {
  text-align: center;
  max-width: 800px;
  margin: 0 auto;
  padding: 20px 20px;
  position: relative;
  z-index: 2;
}

.hero-title {
  font-size: 4rem;
  font-weight: 800;
  margin-bottom: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: titleShimmer 3s ease-in-out infinite alternate;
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
  margin: 0 0 8px;
  opacity: 0.8;
  color: #64748b;
  position: relative;
  z-index: 2;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
}

.hero-subtitle {
  font-size: 16px;
  margin: 0 0 15px;
  opacity: 0.7;
  color: #94a3b8;
  position: relative;
  z-index: 2;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
  font-style: italic;
}

.hero-stats {
  display: flex;
  justify-content: center;
  gap: 48px;
  margin-top: 15px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.stat-number {
  font-size: 32px;
  font-weight: 700;
  color: #4f46e5;
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-label {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

/* 输入区域 */
.input-section {
  position: relative;
  margin: 0 auto 15px;
  max-width: 800px;
}

.input-container {
  position: relative;
  margin-bottom: 16px;
}

.prompt-input {
  border-radius: 20px;
  border: 2px solid rgba(255, 255, 255, 0.4);
  font-size: 16px;
  padding: 24px 140px 24px 24px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  box-shadow: 0 15px 50px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
  resize: none;
}

.prompt-input:focus {
  background: rgba(255, 255, 255, 1);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  transform: translateY(-3px);
  border-color: rgba(255, 255, 255, 0.8);
}

.input-actions {
  position: absolute;
  bottom: 12px;
  right: 12px;
  display: flex;
  gap: 8px;
  align-items: center;
}

.create-btn {
  border-radius: 16px;
  height: 48px;
  padding: 0 24px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
}

.create-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 35px rgba(102, 126, 234, 0.5);
  background: linear-gradient(135deg, #5a67d8 0%, #6b46c1 100%);
}

.btn-icon {
  font-size: 18px;
}

.input-tips {
  text-align: center;
  margin-top: 16px;
  color: #64748b;
  font-size: 14px;
}

.brand-slogan {
  font-size: 14px;
  color: #8b5cf6;
  font-weight: 600;
  margin-top: 8px;
  opacity: 0.8;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
  letter-spacing: 0.5px;
}

.tip-text {
  opacity: 0.8;
  font-weight: 500;
}

/* 快捷按钮 */
.quick-actions {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 20px;
}

.quick-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 12px;
  color: white;
  text-align: center;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.quick-buttons {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 20px;
  justify-content: center;
  max-width: 800px;
  width: 100%;
}

.quick-btn {
  border-radius: 16px;
  padding: 20px 24px;
  height: auto;
  background: rgba(255, 255, 255, 0.95);
  border: 2px solid rgba(255, 255, 255, 0.4);
  color: #475569;
  backdrop-filter: blur(20px);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  justify-content: center;
  min-height: 100px;
  text-align: center;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
}

.quick-btn:hover {
  background: rgba(255, 255, 255, 1);
  border-color: rgba(255, 255, 255, 0.8);
  color: #a8c0ff;
  transform: translateY(-6px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.25);
}

.quick-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(168, 192, 255, 0.1), transparent);
  transition: left 0.6s ease;
}

.quick-btn:hover::before {
  left: 100%;
}

.quick-icon {
  font-size: 32px;
  transition: transform 0.3s ease;
}

.quick-btn:hover .quick-icon {
  transform: scale(1.1);
}

.quick-text {
  font-size: 16px;
  font-weight: 600;
  transition: color 0.3s ease;
  line-height: 1.2;
}

/* 区域标题 */
.section {
  margin-bottom: 20px;
}

.section-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  margin-bottom: 15px;
}

.section-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 10px;
  color: white;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  font-size: 28px;
}

.section-subtitle {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.8);
  max-width: 600px;
  line-height: 1.6;
}

/* 应用网格 */
.app-grid,
.featured-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 24px;
  margin-bottom: 15px;
}

/* 分页样式 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 15px;
}

.custom-pagination .ant-pagination-item {
  border-radius: 8px;
  border: 1px solid rgba(79, 70, 229, 0.2);
  transition: all 0.3s ease;
}

.custom-pagination .ant-pagination-item:hover {
  border-color: rgba(79, 70, 229, 0.4);
  transform: translateY(-2px);
}

.custom-pagination .ant-pagination-item-active {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  border-color: transparent;
  box-shadow: 0 4px 15px rgba(79, 70, 229, 0.3);
}

.custom-pagination .ant-pagination-item-active a {
  color: white;
  font-weight: 600;
}

.custom-pagination .ant-pagination-prev,
.custom-pagination .ant-pagination-next {
  border-radius: 8px;
  border: 1px solid rgba(79, 70, 229, 0.2);
  transition: all 0.3s ease;
}

.custom-pagination .ant-pagination-prev:hover,
.custom-pagination .ant-pagination-next:hover {
  border-color: rgba(79, 70, 229, 0.4);
  transform: translateY(-2px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hero-title {
    font-size: 36px;
  }

  .hero-description {
    font-size: 16px;
    margin-bottom: 30px;
  }

  .hero-stats {
    gap: 24px;
    margin-top: 30px;
  }

  .stat-number {
    font-size: 24px;
  }

  .stat-label {
    font-size: 12px;
  }

  .app-grid,
  .featured-grid {
    grid-template-columns: 1fr;
    gap: 24px;
  }

  .quick-buttons {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    max-width: 600px;
  }

  .quick-btn {
    min-height: 80px;
    padding: 16px 20px;
  }

  .quick-icon {
    font-size: 28px;
  }

  .quick-text {
    font-size: 14px;
  }

  .section-title {
    font-size: 28px;
  }

  .section-subtitle {
    font-size: 16px;
  }

  .prompt-input {
    padding: 20px 120px 20px 20px;
    font-size: 14px;
  }

  .create-btn {
    height: 40px;
    padding: 0 20px;
    font-size: 14px;
  }

  .container {
    padding: 16px;
  }
}

@media (max-width: 480px) {
  .hero-title {
    font-size: 28px;
  }

  .hero-description {
    font-size: 14px;
  }

  .hero-stats {
    flex-direction: column;
    gap: 16px;
  }

  .quick-buttons {
    grid-template-columns: 1fr;
    gap: 12px;
    max-width: 320px;
  }

  .quick-btn {
    min-height: 70px;
    padding: 14px 16px;
  }

  .quick-icon {
    font-size: 24px;
  }

  .quick-text {
    font-size: 13px;
  }

  .prompt-input {
    padding: 16px 100px 16px 16px;
  }

  .create-btn {
    height: 36px;
    padding: 0 16px;
    font-size: 13px;
  }
}
</style>
