import request from '@/request'
import { API_BASE_URL } from '@/config/env'

// 聊天对话相关接口

// 创建新对话
export interface CreateChatResponse {
  success: boolean
  data: {
    id: string
  }
  message?: string
}

export const createChatAPI = async (): Promise<CreateChatResponse> => {
  try {
    const response = await request.post('/chat/create')
    return {
      success: response.data?.code === 0,
      data: {
        id: response.data?.data?.toString() || ''
      },
      message: response.data?.message || '创建成功'
    }
  } catch (error) {
    return {
      success: false,
      data: { id: '' },
      message: '创建失败'
    }
  }
}

// 获取用户对话列表
export interface ChatListItem {
  id: string
  title: string
  createdAt: number
  updatedAt: number
}

export interface GetChatListResponse {
  success: boolean
  data: ChatListItem[]
  message?: string
}

export const getChatListAPI = async (): Promise<GetChatListResponse> => {
  try {
    const response = await request.get('/chat/list')
    
    const records = response.data?.data || []
    const chatListItems: ChatListItem[] = records.map((item: any) => {
      console.log('处理对话项:', item)
      
      // 后端返回的是 chatId，不是 id
      const id = item.chatId?.toString() || item.id?.toString()
      if (!id || id.trim() === '') {
        console.warn('发现无效的对话ID:', item.chatId || item.id, '原始数据:', item)
        return null
      }
      
      return {
        id: id,
        title: item.title || '新对话',
        createdAt: new Date(item.editTime || item.createTime).getTime(),
        updatedAt: new Date(item.editTime || item.updateTime).getTime()
      }
    }).filter(Boolean) // 过滤掉null值

    return {
      success: true,
      data: chatListItems,
      message: '获取成功'
    }
  } catch (error) {
    return {
      success: false,
      data: [],
      message: '获取失败'
    }
  }
}

// 获取对话历史消息
export interface GetChatHistoryRequest {
  chatId: string
  pageNumber?: number
  pageSize?: number
}

export interface ChatHistoryMessage {
  id: string
  chatId: string
  messageType: 'user' | 'ai' | 'error'
  message: string
  createTime: string
}

export interface GetChatHistoryResponse {
  success: boolean
  data: {
    records: ChatHistoryMessage[]
    total: number
    pageNumber: number
    pageSize: number
  }
  message?: string
}

export const getChatHistoryAPI = async (data: GetChatHistoryRequest): Promise<GetChatHistoryResponse> => {
  try {
    const response = await request.get('/chat/history', {
      params: {
        chatId: data.chatId,
        pageNumber: data.pageNumber || 1,
        pageSize: data.pageSize || 10
      }
    })

    // 检查响应状态
    if (response.data?.code !== 0) {
      return {
        success: false,
        data: {
          records: [],
          total: 0,
          pageNumber: data.pageNumber || 1,
          pageSize: data.pageSize || 10
        },
        message: response.data?.message || '获取失败'
      }
    }

    const responseData = response.data?.data || {}
    const records = responseData.records || []
    
    // 映射数据格式
    const chatHistoryMessages: ChatHistoryMessage[] = records.map((item: any) => ({
      id: item.id?.toString() || '',
      chatId: item.chatId?.toString() || '',
      messageType: item.messageType || 'user',
      message: item.message || '',
      createTime: item.createTime || new Date().toISOString()
    }))

    return {
      success: true,
      data: {
        records: chatHistoryMessages,
        total: responseData.totalRow || 0,
        pageNumber: responseData.pageNumber || data.pageNumber || 1,
        pageSize: responseData.pageSize || data.pageSize || 10
      },
      message: '获取成功'
    }
  } catch (error: any) {
    console.error('获取对话历史失败:', error)
    return {
      success: false,
      data: {
        records: [],
        total: 0,
        pageNumber: data.pageNumber || 1,
        pageSize: data.pageSize || 10
      },
      message: error?.response?.data?.message || error?.message || '获取失败'
    }
  }
}

// 删除对话
export interface DeleteChatRequest {
  chatId: string
}

export interface DeleteChatResponse {
  success: boolean
  message?: string
}

export const deleteChatAPI = async (data: DeleteChatRequest): Promise<DeleteChatResponse> => {
  try {
    const response = await request.post(`/chat/delete/${data.chatId}`)
    return {
      success: response.data?.code === 0,
      message: response.data?.message || '删除成功'
    }
  } catch (error) {
    return {
      success: false,
      message: '删除失败'
    }
  }
}

// 发送消息（SSE流式响应）
export interface SendMessageRequest {
  chatId?: string
  message: string
}

export interface SendMessageResponse {
  success: boolean
  data: {
    content: string
    chatId?: string
    title?: string
  }
  message?: string
}

// SSE流式处理函数
export const sendMessageSSE = async (
  data: SendMessageRequest,
  onMessage: (chunk: string) => void,
  onTitle: (title: string, chatId: string) => void,
  onDone: () => void,
  onError: (error: string) => void
) => {
  try {
    const params = new URLSearchParams()
    if (data.chatId) {
      params.append('chatId', data.chatId)
    }
    params.append('message', data.message)

    const response = await fetch(`${API_BASE_URL}/chat/send`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify(data)
    })

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const reader = response.body?.getReader()
    if (!reader) {
      throw new Error('No reader available')
    }

    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) {
        console.log('SSE流结束')
        break
      }

      const chunk = decoder.decode(value, { stream: true })
      console.log('SSE原始chunk:', chunk)
      buffer += chunk
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        console.log('SSE原始行:', line)
        console.log('行长度:', line.length)
        console.log('行开始:', line.substring(0, 10))
        
        // 处理事件行（如 event: done）
        if (line.startsWith('event:')) {
          const eventName = line.substring(6).trim()
          console.log('SSE事件:', eventName)
          if (eventName === 'done') {
            console.log('调用onDone')
            onDone()
          }
          continue
        }
        
        // 更宽松的匹配条件
        if (line.includes('data:')) {
          const dataIndex = line.indexOf('data:')
          const data = line.substring(dataIndex + 5).trim()
          console.log('SSE数据:', data)
          if (data === '') continue

          try {
            const parsed = JSON.parse(data)
            console.log('SSE解析结果:', parsed)
            
            if (parsed.event === 'title') {
              console.log('调用onTitle:', parsed.title, parsed.chatId)
              onTitle(parsed.title, parsed.chatId)
            } else if (parsed.event === 'done') {
              console.log('调用onDone')
              onDone()
            } else if (parsed.d) {
              console.log('调用onMessage:', parsed.d)
              onMessage(parsed.d)
            }
          } catch (e) {
            console.warn('Failed to parse SSE data:', data, e)
          }
        }
      }
    }
  } catch (error) {
    onError(error instanceof Error ? error.message : '发送消息失败')
  }
}

// 兼容旧的API调用方式
export const callAIAPI = async (data: { chatId: string; message: string }): Promise<SendMessageResponse> => {
  return new Promise((resolve, reject) => {
    let content = ''
    let chatId = data.chatId
    let title = ''

    sendMessageSSE(
      { chatId: data.chatId, message: data.message },
      (chunk) => {
        content += chunk
      },
      (newTitle, newChatId) => {
        title = newTitle
        chatId = newChatId
      },
      () => {
        resolve({
          success: true,
          data: { content, chatId, title },
          message: '发送成功'
        })
      },
      (error) => {
        reject(new Error(error))
      }
    )
  })
}

// 更新对话标题（后端自动处理，这里保留兼容性）
export interface UpdateChatTitleRequest {
  chatId: string
  title: string
}

export interface UpdateChatTitleResponse {
  success: boolean
  message?: string
}

export const updateChatTitleAPI = async (data: UpdateChatTitleRequest): Promise<UpdateChatTitleResponse> => {
  // 后端自动处理标题更新，这里返回成功
  return Promise.resolve({
    success: true,
    message: '更新成功'
  })
}
