<template>
  <div id="chatPage">
    <!-- 顶部栏 -->
    <div class="header-bar">
      <div class="header-left">
        <a-button type="text" class="collapse-btn" @click="toggleHistory">
          <template #icon>
            <component :is="historyCollapsed ? UnfoldOutlined : FoldOutlined" />
          </template>
        </a-button>
        <h1 class="chat-title">智能对话</h1>
        <a-tag color="blue" class="chat-type-tag">AI助手</a-tag>
      </div>
      <div class="header-right">
        <a-switch
          v-model:checked="docMode"
          checked-children="文档模式"
          un-checked-children="聊天模式"
        />
        <a-button type="default" @click="clearChat" :disabled="messages.length === 0">
          <template #icon>
            <DeleteOutlined />
          </template>
          清空对话
        </a-button>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content" :class="{ 'doc-mode': docMode }">
      <!-- 左侧历史对话列表 -->
      <div class="history-section" :class="{ collapsed: historyCollapsed }">
        <div class="history-header">
          <h3>历史对话</h3>
          <a-button type="link" size="small" @click="refreshHistory">
            <template #icon>
              <ReloadOutlined />
            </template>
            刷新
          </a-button>
        </div>
        <div class="history-list">
          <div v-if="isLoadingHistory" class="loading-history">
            <a-spin size="small" />
            <span style="margin-left: 8px;">加载中...</span>
          </div>
          <div v-else-if="chatHistory.length === 0" class="empty-history">
            <HistoryOutlined class="empty-icon" />
            <p>暂无历史对话</p>
          </div>
          <div
            v-else
            v-for="chat in chatHistory"
            :key="chat.id"
            class="history-item"
            :class="{ active: currentChatId === chat.id }"
            @click="() => {
              console.log('点击历史对话:', chat.id, '类型:', typeof chat.id, '值:', JSON.stringify(chat.id));
              if (chat.id && chat.id.trim() !== '') {
                loadChat(chat.id);
              } else {
                console.error('chat.id 为空或无效:', chat.id);
                message.error('对话ID无效，无法加载对话');
              }
            }"
          >
            <div class="history-item-content">
              <div class="history-title">{{ chat.title || '新对话' }}</div>
              <div class="history-time">{{ formatTime(chat.updatedAt) }}</div>
            </div>
            <div class="history-actions">
              <a-button
                type="text"
                size="small"
                @click.stop="deleteChat(chat.id)"
                class="delete-btn"
              >
                <template #icon>
                  <DeleteOutlined />
                </template>
              </a-button>
            </div>
          </div>
        </div>
        <div class="history-footer">
          <a-button type="primary" block @click="createNewChat">
            <template #icon>
              <PlusOutlined />
            </template>
            新建对话
          </a-button>
          <!-- 调试按钮 -->
          <a-button type="dashed" block @click="addTestMessage" style="margin-top: 8px;">
            添加测试消息
          </a-button>
          <a-button type="dashed" block @click="addHtmlTestMessage" style="margin-top: 8px;">
            添加HTML测试
          </a-button>
          <a-button type="dashed" block @click="testLoadChat" style="margin-top: 8px;">
            测试加载对话
          </a-button>
        </div>
      </div>

      <!-- 右侧对话区域 -->
      <div class="chat-section" :class="{ 'doc-mode': docMode }">
        <!-- 消息区域 -->
        <div class="messages-container" ref="messagesContainer">
          <!-- 加载状态 -->
          <div v-if="isLoadingChat" class="loading-chat">
            <a-spin size="large" />
            <p>正在加载对话...</p>
          </div>
          <!-- 欢迎消息 -->
          <div v-else-if="messages.length === 0" class="welcome-message">
            <div class="welcome-icon">🤖</div>
            <h2>欢迎使用智能助手</h2>
            <p>我是您的AI助手，可以回答各种问题，帮助您解决问题。</p>
            <div class="suggestions">
              <div class="suggestion-title">您可以尝试：</div>
              <div class="suggestion-items">
                <a-button
                  v-for="suggestion in suggestions"
                  :key="suggestion"
                  type="dashed"
                  size="small"
                  @click="sendSuggestion(suggestion)"
                  class="suggestion-btn"
                >
                  {{ suggestion }}
                </a-button>
              </div>
            </div>
          </div>

          <!-- 加载更多按钮 -->
          <div v-if="currentChatId && hasMoreMessages && !isLoadingChat && messages.length > 0" class="load-more-container">
            <a-button
              type="dashed"
              size="small"
              @click="loadMoreMessages"
              :loading="isLoadingMore"
              block
            >
              <template #icon>
                <ReloadOutlined />
              </template>
              {{ isLoadingMore ? '加载中...' : '加载更多历史消息' }}
            </a-button>
          </div>

          <!-- 消息列表 -->
          <div v-for="(message, index) in messages" :key="message.id" class="message-item">
            <div v-if="message.type === 'user'" class="user-message">
              <div class="message-content">
                <div class="user-content">{{ message.content }}</div>
              </div>
              <div class="message-avatar">
                <a-avatar :src="loginUserStore.loginUser.userAvatar" />
              </div>
            </div>
            <div v-else-if="message.type === 'error'" class="error-message">
              <div class="message-avatar">
                <a-avatar style="background-color: #ff4d4f;">
                  <template #icon>
                    <ExclamationCircleOutlined />
                  </template>
                </a-avatar>
              </div>
              <div class="message-content">
                <div class="error-content">
                  <MarkdownRenderer :content="message.content" />
                </div>
              </div>
            </div>
            <div v-else class="ai-message">
              <div class="message-avatar">
                <a-avatar :src="aiAvatar" />
              </div>
              <div class="message-content">
                <div v-if="message.content" class="ai-content">
                  <HtmlRenderer :content="message.content">
                    <MarkdownRenderer :content="message.content" />
                  </HtmlRenderer>
                </div>
                <div v-if="message.loading && !message.content" class="loading-indicator">
                  <a-spin size="small" />
                  <span>AI 正在思考...</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 用户消息输入框 -->
        <div class="input-container">
          <div class="input-wrapper">
            <a-textarea
                v-model:value="userInput"
                placeholder="请输入您的问题..."
                :rows="4"
                :maxlength="2000"
                @keydown.enter.prevent="() => sendMessage()"
                :disabled="isGenerating"
            />
            <div class="input-actions">
              <a-button
                  type="primary"
                  @click="() => sendMessage()"
                  :loading="isGenerating"
                  :disabled="!userInput.trim()"
              >
                <template #icon>
                  <SendOutlined />
                </template>
                发送
              </a-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部预留空间 -->
    <div class="bottom-space"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted, onUnmounted, watch } from 'vue'
import { message } from 'ant-design-vue'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import {
  SendOutlined,
  DeleteOutlined,
  ReloadOutlined,
  HistoryOutlined,
  PlusOutlined,
  ExclamationCircleOutlined
} from '@ant-design/icons-vue'
import { MenuFoldOutlined as FoldOutlined, MenuUnfoldOutlined as UnfoldOutlined } from '@ant-design/icons-vue'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import HtmlRenderer from '@/components/HtmlRenderer.vue'
import aiAvatar from '@/assets/aiAvatar.png'
import {
  createChatAPI,
  getChatListAPI,
  getChatHistoryAPI,
  deleteChatAPI,
  sendMessageSSE,
  updateChatTitleAPI
} from '@/api/chatController.ts'

const loginUserStore = useLoginUserStore()

// 响应式数据
const messages = ref<Array<{
  id: string
  type: 'user' | 'ai' | 'error'
  content: string
  loading?: boolean
  timestamp: number
}>>([])
const docMode = ref(true)
const userInput = ref('')
const isGenerating = ref(false)
const messagesContainer = ref<HTMLElement>()
// 当用户滚动到接近底部时，启用自动滚动；上滑后则禁用
const autoScrollEnabled = ref(true)

// 历史对话相关
const historyCollapsed = ref(false)
const chatHistory = ref<Array<{
  id: string
  title: string
  createdAt: number
  updatedAt: number
}>>([])
const currentChatId = ref<string>('')
const isLoadingHistory = ref(false)
const isLoadingChat = ref(false)

// 分页相关
const currentPage = ref(1)
const pageSize = ref(20)
const hasMoreMessages = ref(true)
const isLoadingMore = ref(false)

// 建议问题
const suggestions = [
  '你好，请介绍一下你自己',
  '帮我写一个简单的Python函数',
  '解释一下什么是人工智能',
  '推荐一些学习编程的资源',
  '帮我分析一下这个代码有什么问题'
]

// 格式化时间
const formatTime = (timestamp: number) => {
  const date = new Date(timestamp)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  if (diff < 60000) { // 1分钟内
    return '刚刚'
  } else if (diff < 3600000) { // 1小时内
    return `${Math.floor(diff / 60000)}分钟前`
  } else if (diff < 86400000) { // 1天内
    return `${Math.floor(diff / 3600000)}小时前`
  } else {
    return date.toLocaleDateString()
  }
}

// 创建新对话
const createNewChat = async () => {
  try {
    const newChat = await createChatAPI()

    if (newChat.success) {
      currentChatId.value = newChat.data.id
      messages.value = []
      // 重置分页状态
      currentPage.value = 1
      hasMoreMessages.value = false
      await loadChatHistory()
      message.success('创建新对话成功')
    }
  } catch (error) {
    console.error('创建对话失败:', error)
    message.error('创建对话失败')
  }
}

// 加载对话历史
const loadChatHistory = async () => {
  console.log('=== 开始加载对话历史 ===')
  isLoadingHistory.value = true
  try {
    const response = await getChatListAPI()
    console.log('对话列表API响应:', response)

    if (response.success) {
      console.log('设置历史对话列表:', response.data)
      chatHistory.value = response.data

      // 检查是否有无效的对话ID
      const invalidChats = response.data.filter(chat => !chat.id || chat.id.trim() === '')
      if (invalidChats.length > 0) {
        console.warn('发现无效对话ID:', invalidChats)
      }
    } else {
      console.error('获取对话列表失败:', response.message)
    }
  } catch (error) {
    console.error('加载历史对话失败:', error)
    message.error('加载历史对话失败')
  } finally {
    isLoadingHistory.value = false
  }
}

// 加载最新对话
const loadLatestChat = async () => {
  console.log('=== 开始加载最新对话 ===')
  
  if (chatHistory.value.length === 0) {
    console.log('没有历史对话，跳过加载最新对话')
    return
  }

  try {
    // 按updatedAt排序，找到最新的对话
    const sortedChats = [...chatHistory.value].sort((a, b) => b.updatedAt - a.updatedAt)
    const latestChat = sortedChats[0]
    
    console.log('最新对话:', latestChat)
    
    if (latestChat && latestChat.id) {
      await loadChat(latestChat.id)
      console.log('成功加载最新对话:', latestChat.id)
    }
  } catch (error) {
    console.error('加载最新对话失败:', error)
    message.error('加载最新对话失败')
  }
}

// 加载指定对话
const loadChat = async (chatId: string, isLoadMore = false) => {
  try {
    console.log('开始加载对话:', chatId, '类型:', typeof chatId, isLoadMore ? '(加载更多)' : '')

    // 验证chatId
    if (!chatId || chatId === '') {
      console.error('chatId无效:', chatId)
      message.error('对话ID无效')
      return
    }

    // 如果不是加载更多，且点击的是当前对话，不做任何操作
    if (!isLoadMore && currentChatId.value === chatId) {
      console.log('当前对话已选中，无需重新加载')
      return
    }

    if (isLoadMore) {
      isLoadingMore.value = true
    } else {
      isLoadingChat.value = true
      // 重置分页状态
      currentPage.value = 1
      hasMoreMessages.value = true
    }

    console.log('调用API参数:', {
      chatId: chatId,
      pageNumber: isLoadMore ? currentPage.value + 1 : 1,
      pageSize: pageSize.value
    })

    const response = await getChatHistoryAPI({
      chatId: chatId,
      pageNumber: isLoadMore ? currentPage.value + 1 : 1,
      pageSize: pageSize.value
    })

    console.log('API响应:', response)

    if (response.success) {
      console.log('对话历史数据:', response.data)

      if (!isLoadMore) {
        currentChatId.value = chatId
      }

      const newMessages = response.data.records.map((msg: any) => ({
        id: msg.id,
        type: msg.messageType,
        content: msg.message,
        timestamp: new Date(msg.createTime).getTime()
      }))

      console.log('原始消息顺序:', newMessages.map(m => ({ id: m.id, timestamp: m.timestamp })))

      if (isLoadMore) {
        // 加载更多时，将新消息添加到末尾（这些是更早的消息）
        messages.value.push(...newMessages)
        currentPage.value++
      } else {
        // 初始加载，直接设置消息列表
        // 后端返回的是按时间倒序（最新在前），需要反转顺序
        messages.value = newMessages.reverse()
      }

      // 确保消息按时间戳排序（从早到晚）
      messages.value.sort((a, b) => a.timestamp - b.timestamp)

      console.log('排序后的消息列表:', messages.value.map(m => ({ id: m.id, timestamp: m.timestamp })))

      // 检查是否还有更多消息
      hasMoreMessages.value = response.data.records.length === pageSize.value

      console.log('转换后的消息列表:', messages.value)

      await nextTick()
      if (!isLoadMore) {
        // 初次加载当前对话时强制滚动到底部
        scrollToBottom(true)
      }

      if (!isLoadMore) {
        message.success('加载对话成功')
      }
    } else {
      message.error(response.message || '加载对话失败')
    }
  } catch (error) {
    console.error('加载对话失败:', error)
    message.error('加载对话失败')
  } finally {
    if (isLoadMore) {
      isLoadingMore.value = false
    } else {
      isLoadingChat.value = false
    }
  }
}

// 加载更多历史消息
const loadMoreMessages = async () => {
  if (!currentChatId.value || isLoadingMore.value || !hasMoreMessages.value) {
    return
  }

  await loadChat(currentChatId.value, true)
}

// 测试加载对话功能
const testLoadChat = async () => {
  console.log('=== 测试加载对话功能 ===')
  console.log('当前历史对话列表:', chatHistory.value)

  if (chatHistory.value.length === 0) {
    message.warning('没有历史对话，请先创建一些对话')
    return
  }

  const firstChat = chatHistory.value[0]
  console.log('测试加载第一个对话:', firstChat)

  try {
    await loadChat(firstChat.id)
    message.success('测试加载对话成功')
  } catch (error) {
    console.error('测试加载对话失败:', error)
    message.error('测试加载对话失败')
  }
}

// 删除对话
const deleteChat = async (chatId: string) => {
  try {
    const response = await deleteChatAPI({
      chatId: chatId
    })

    if (response.success) {
      if (currentChatId.value === chatId) {
        currentChatId.value = ''
        messages.value = []
        // 重置分页状态
        currentPage.value = 1
        hasMoreMessages.value = true
      }
      await loadChatHistory()
      message.success('删除对话成功')
    }
  } catch (error) {
    console.error('删除对话失败:', error)
    message.error('删除对话失败')
  }
}

// 刷新历史
const refreshHistory = () => {
  loadChatHistory()
}

// 发送建议问题
const sendSuggestion = (suggestion: string) => {
  sendMessage(suggestion)
}

// 发送消息
const sendMessage = async (content?: string) => {
  const messageContent = content || userInput.value.trim()
  if (!messageContent || isGenerating.value) return

  // 如果没有当前对话，创建新对话
  if (!currentChatId.value) {
    await createNewChat()
  }

  const messageId = `user-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`

  // 先清空输入框，确保UI及时更新（仅当来源于输入框时）
  if (!content) {
    userInput.value = ''
    await nextTick()
  }

  // 添加用户消息
  const userMessage = {
    id: messageId,
    type: 'user' as const,
    content: messageContent,
    timestamp: Date.now()
  }
  messages.value.push(userMessage)

  // 添加AI消息（带加载状态）
  const aiMessageId = `ai-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
  const aiMessage = {
    id: aiMessageId,
    type: 'ai' as const,
    content: '',
    loading: true,
    timestamp: Date.now()
  }
  messages.value.push(aiMessage)

  isGenerating.value = true

  try {
    // 滚动到底部
    await nextTick()
    scrollToBottom()

    console.log('开始SSE处理，chatId:', currentChatId.value)

    // 添加超时机制
    const timeout = setTimeout(() => {
      console.log('SSE超时，强制结束')
      isGenerating.value = false
      const aiMsg = messages.value.find(msg => msg.id === aiMessageId)
      if (aiMsg) {
        aiMsg.loading = false
      }
    }, 30000) // 30秒超时

    // 使用SSE流式处理
    await sendMessageSSE(
      {
        chatId: currentChatId.value,
        message: messageContent
      },
      (chunk) => {
        // 更新AI消息内容
        console.log('收到SSE数据块:', chunk)
        const aiMsg = messages.value.find(msg => msg.id === aiMessageId)
        if (aiMsg) {
          // 累加内容
          aiMsg.content += chunk
          // 确保loading状态为false，让内容显示
          aiMsg.loading = false
          console.log('AI消息内容更新:', aiMsg.content)
          console.log('当前消息列表:', messages.value)
          
          // 强制触发响应式更新
          messages.value = [...messages.value]
          
          // 等待DOM更新后滚动到底部
          nextTick(() => {
            scrollToBottom()
          })
        } else {
          console.error('找不到AI消息:', aiMessageId)
          console.log('当前消息列表:', messages.value)
        }
      },
      (title, chatId) => {
        // 处理标题更新
        console.log('收到标题更新:', title, chatId)
        currentChatId.value = chatId
        loadChatHistory()
      },
      () => {
        // 处理完成
        console.log('SSE流完成')
        clearTimeout(timeout) // 清除超时
        const aiMsg = messages.value.find(msg => msg.id === aiMessageId)
        if (aiMsg) {
          // 确保loading状态为false
          aiMsg.loading = false
          // 如果内容为空，设置一个默认提示
          if (!aiMsg.content || aiMsg.content.trim() === '') {
            aiMsg.content = 'AI回复完成，但内容为空。'
          }
        }
        isGenerating.value = false
        
        // 最终滚动到底部
        nextTick(() => {
          scrollToBottom()
        })
      },
      (error) => {
        // 处理错误
        console.error('发送消息失败:', error)
        clearTimeout(timeout) // 清除超时
        message.error('发送消息失败，请重试')
        
        // 移除失败的消息
        messages.value = messages.value.filter(msg => msg.id !== messageId && msg.id !== aiMessageId)
        isGenerating.value = false
      }
    )
  } catch (error) {
    console.error('发送消息失败:', error)
    message.error('发送消息失败，请重试')
    // 移除失败的消息
    messages.value = messages.value.filter(msg => msg.id !== messageId && msg.id !== aiMessageId)
    isGenerating.value = false
  }
}

// 清空对话
const clearChat = () => {
  messages.value = []
  currentChatId.value = ''
  message.success('对话已清空')
}

// 添加测试消息（调试用）
const addTestMessage = () => {
  const testMessage = {
    id: `test-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
    type: 'ai' as const,
    content: '这是一条测试消息，用于验证消息显示功能。',
    timestamp: Date.now()
  }
  messages.value.push(testMessage)
  console.log('添加测试消息:', testMessage)
  console.log('当前消息列表:', messages.value)
  message.success('测试消息已添加')
}

// 添加HTML测试消息（调试用）
const addHtmlTestMessage = () => {
  const htmlTestMessage = {
    id: `html-test-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
    type: 'ai' as const,
    content: `这是一个HTML测试消息，包含一些HTML代码：

<h1 style="color: #1890ff;">欢迎使用HTML预览功能</h1>
<p>这是一个段落，包含<strong>粗体文本</strong>和<em>斜体文本</em>。</p>

<div style="background: #f0f0f0; padding: 20px; border-radius: 8px; margin: 16px 0;">
  <h3>样式化区块</h3>
  <p>这个区块有自定义的背景色、内边距和圆角。</p>
</div>

<p>HTML预览功能现在可以正常工作了！🎉</p>`,
    timestamp: Date.now()
  }
  messages.value.push(htmlTestMessage)
  console.log('添加HTML测试消息:', htmlTestMessage)
  console.log('当前消息列表:', messages.value)
  message.success('HTML测试消息已添加')
}

// 滚动到底部
const isNearBottom = (el: HTMLElement, threshold = 60) => {
  const distance = el.scrollHeight - (el.scrollTop + el.clientHeight)
  return distance <= threshold
}

const scrollToBottom = (force = false) => {
  const el = messagesContainer.value
  if (!el) return
  if (force || autoScrollEnabled.value) {
    el.scrollTop = el.scrollHeight
  }
}

// 监听滚动，动态启用/禁用自动滚动
const handleScroll = () => {
  const el = messagesContainer.value
  if (!el) return
  autoScrollEnabled.value = isNearBottom(el)
}

// 监听消息变化，自动滚动
watch(messages, () => {
  nextTick(() => {
    scrollToBottom()
  })
}, { deep: true })

// 组件挂载时加载历史对话
onMounted(async () => {
  // 确保用户已登录
  await loginUserStore.fetchLoginUser()
  
  // 先加载对话历史列表
  await loadChatHistory()
  
  // 然后自动加载最新的对话
  await loadLatestChat()
  
  scrollToBottom(true)
  if (messagesContainer.value) {
    messagesContainer.value.addEventListener('scroll', handleScroll, { passive: true })
  }
})

onUnmounted(() => {
  if (messagesContainer.value) {
    messagesContainer.value.removeEventListener('scroll', handleScroll)
  }
})

// 折叠/展开历史侧栏
const toggleHistory = () => {
  historyCollapsed.value = !historyCollapsed.value
}
</script>

<style scoped>
#chatPage {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f5f5;
}

.header-bar {
  background: white;
  border-bottom: 1px solid #e8e8e8;
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chat-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
}

.chat-type-tag {
  font-size: 12px;
  padding: 2px 8px;
}

.header-right {
  display: flex;
  gap: 12px;
}

.collapse-btn {
  margin-right: 8px;
}

.main-content {
  flex: 1;
  display: flex;
  overflow: hidden;
  min-height: 0;
}

.main-content.doc-mode {
  justify-content: stretch;
}

.history-section {
  width: 280px;
  background: white;
  border-right: 1px solid #e8e8e8;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  transition: width 0.2s ease;
}

.history-section.collapsed {
  width: 0;
  border-right: none;
}
.history-section.collapsed .history-header,
.history-section.collapsed .history-list,
.history-section.collapsed .history-footer {
  display: none;
}

.history-header {
  padding: 16px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.history-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.history-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.loading-history {
  text-align: center;
  padding: 40px 20px;
  color: #6b7280;
}

.empty-history {
  text-align: center;
  padding: 40px 20px;
  color: #6b7280;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-history p {
  margin: 0;
  font-size: 14px;
}

.history-item {
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.history-item:hover {
  background: #f3f4f6;
}

.history-item.active {
  background: #e0e7ff;
  border-left: 3px solid #667eea;
}

.history-item-content {
  flex: 1;
  min-width: 0;
}

.history-title {
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.history-time {
  font-size: 12px;
  color: #6b7280;
}

.history-actions {
  opacity: 0;
  transition: opacity 0.2s ease;
}

.history-item:hover .history-actions {
  opacity: 1;
}

.delete-btn {
  color: #ef4444;
  padding: 4px;
  height: auto;
}

.delete-btn:hover {
  background: #fef2f2;
}

.history-footer {
  padding: 16px;
  border-top: 1px solid #e8e8e8;
  flex-shrink: 0;
}

.chat-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
  margin: 16px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.chat-section.doc-mode {
  max-width: none;
  width: 100%;
  margin: 0; /* 去除左右外边距 */
  border-radius: 0;
  box-shadow: none;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 14px; /* 收紧聊天容器内边距 */
  background: #fafafa;
}

.chat-section.doc-mode .messages-container {
  padding: 8px 10px; /* 进一步收紧左右留白 */
}

.loading-chat {
  text-align: center;
  padding: 40px 20px;
  color: #6b7280;
}

.loading-chat p {
  margin-top: 16px;
  font-size: 14px;
}

.welcome-message {
  text-align: center;
  padding: 40px 20px;
  color: #6b7280;
}

.welcome-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.welcome-message h2 {
  margin: 0 0 12px 0;
  color: #1f2937;
  font-size: 24px;
  font-weight: 600;
}

.welcome-message p {
  margin: 0 0 24px 0;
  font-size: 16px;
  line-height: 1.6;
}

.suggestions {
  max-width: 400px;
  margin: 0 auto;
}

.suggestion-title {
  font-weight: 600;
  margin-bottom: 12px;
  color: #374151;
}

.suggestion-items {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.suggestion-btn {
  font-size: 12px;
  height: 28px;
  padding: 0 12px;
}

.message-item {
  margin-bottom: 14px; /* 更紧凑的消息间距 */
  display: flex;
  gap: 10px;
}

.user-message {
  display: flex;
  justify-content: flex-end;
  align-items: flex-start;
  gap: 12px;
  width: 100%;
}

.ai-message {
  display: flex;
  justify-content: flex-start;
  align-items: flex-start;
  gap: 12px;
  width: 100%;
  padding-left: 20px; /* 为AI消息添加左边空白区域 */
}

.message-content {
  max-width: 70%;
  padding: 8px 12px; /* 进一步收紧 */
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
  word-wrap: break-word;
}

.user-message .message-content {
  background: #667eea;
  color: white;
  border-bottom-right-radius: 4px;
}

.ai-message .message-content {
  background: transparent;
  color: #1f2937;
  border: none;
  border-bottom-left-radius: 0;
  max-width: 100%;
  padding: 0;
}

/* 文档模式：取消AI气泡外观，转为卡片式内容区 */
.doc-mode .ai-message .message-content {
  max-width: 100%;
  width: 100%;
  border: none;
  background: transparent;
  padding: 0;
}

.doc-mode .message-item {
  gap: 0;
}

.doc-mode .ai-message {
  justify-content: flex-start; /* 改为左对齐，与聊天模式保持一致 */
  padding-left: 20px; /* 文档模式下也保持左边距 */
}

.doc-mode .ai-message .message-avatar { display: none; }

.doc-mode .ai-content { padding: 0; border: none; background: transparent; }

.message-avatar {
  flex-shrink: 0;
}

.loading-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #6b7280;
  font-size: 14px;
}

.input-container {
  border-top: 1px solid #e5e7eb;
  padding: 16px;
  background: white;
  flex-shrink: 0;
}

.input-wrapper {
  position: relative;
}

.input-actions {
  position: absolute;
  bottom: 8px;
  right: 8px;
  display: flex;
  gap: 8px;
}

.load-more-container {
  text-align: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

/* Markdown内容样式优化 */
.ai-content {
  line-height: 1.6;
}

.ai-content :deep(p) {
  margin: 0.25em 0; /* 缩小段落间距 */
}

/* 去掉气泡内首尾元素的额外空白 */
.ai-content :deep(> *:first-child) {
  margin-top: 0 !important;
}
.ai-content :deep(> *:last-child) {
  margin-bottom: 0 !important;
}

.ai-content :deep(code) {
  background-color: #f1f1f1;
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 0.9em;
}

.ai-content :deep(pre) {
  background-color: #f8f8f8;
  border: 1px solid #e1e1e1;
  border-radius: 6px;
  padding: 8px 10px; /* 与组件统一，减少空白 */
  overflow-x: auto;
  margin: 2px 0; /* 还原为更小外边距，而非贴边 */
}

.ai-content :deep(pre code) {
  background-color: transparent;
  padding: 0;
  border-radius: 0;
}

.ai-content :deep(blockquote) {
  margin: 0.5em 0;
  padding: 0.5em 1em;
  border-left: 4px solid #ddd;
  background-color: #f9f9f9;
  color: #666;
}

.ai-content :deep(ul), .ai-content :deep(ol) {
  margin: 0.5em 0;
  padding-left: 1.5em;
}

.ai-content :deep(li) {
  margin: 0.2em 0;
}

.ai-content :deep(table) {
  border-collapse: collapse;
  margin: 0.5em 0;
  width: 100%;
  font-size: 0.9em;
}

.ai-content :deep(table th), .ai-content :deep(table td) {
  border: 1px solid #ddd;
  padding: 0.3em 0.6em;
  text-align: left;
}

.ai-content :deep(table th) {
  background-color: #f5f5f5;
  font-weight: 600;
}

/* 用户消息内容样式 */
.user-content {
  white-space: pre-wrap;
  word-wrap: break-word;
}

/* 错误消息样式 */
.error-message {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 16px;
}

.error-content {
  background-color: #fff2f0;
  border: 1px solid #ffccc7;
  border-radius: 8px;
  padding: 12px;
  color: #cf1322;
  line-height: 1.6;
}

.error-content :deep(p) {
  margin: 0.5em 0;
}

.error-content :deep(code) {
  background-color: #ffebee;
  color: #d32f2f;
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 0.9em;
}

.error-content :deep(pre) {
  background-color: #ffebee;
  border: 1px solid #ffcdd2;
  border-radius: 6px;
  padding: 1em;
  overflow-x: auto;
  margin: 0.5em 0;
}

.error-content :deep(pre code) {
  background-color: transparent;
  padding: 0;
  border-radius: 0;
  color: #d32f2f;
}

.bottom-space {
  height: 60px;
  background: #f5f5f5;
  flex-shrink: 0;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .history-section {
    width: 240px;
  }
}

@media (max-width: 768px) {
  .header-bar {
    padding: 12px 16px;
  }

  .chat-title {
    font-size: 18px;
  }

  .history-section {
    width: 200px;
  }

  .chat-section {
    margin: 8px;
  }

  .messages-container {
    padding: 16px;
  }

  .ai-message {
    padding-left: 16px; /* 移动端减少左边距 */
  }

  .doc-mode .ai-message {
    padding-left: 16px; /* 文档模式移动端也减少左边距 */
  }

  .message-content {
    max-width: 85%;
  }

  .welcome-message {
    padding: 20px 16px;
  }

  .welcome-icon {
    font-size: 36px;
  }

  .welcome-message h2 {
    font-size: 20px;
  }

  .suggestion-items {
    flex-direction: column;
    align-items: center;
  }

  .bottom-space {
    height: 40px;
  }
}

@media (max-width: 480px) {
  .header-bar {
    padding: 8px 12px;
  }

  .chat-title {
    font-size: 16px;
  }

  .chat-type-tag {
    display: none;
  }

  .history-section {
    display: none;
  }

  .messages-container {
    padding: 12px;
  }

  .ai-message {
    padding-left: 12px; /* 小屏幕进一步减少左边距 */
  }

  .doc-mode .ai-message {
    padding-left: 12px; /* 文档模式小屏幕也进一步减少左边距 */
  }

  .message-content {
    max-width: 90%;
    font-size: 13px;
  }

  .input-container {
    padding: 12px;
  }

  .bottom-space {
    height: 20px;
  }
}
</style>
