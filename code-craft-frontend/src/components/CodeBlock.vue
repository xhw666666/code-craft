<template>
  <div class="code-block" :class="{ collapsed: isCollapsed }">
    <!-- 代码块头部 -->
    <div class="code-header">
      <div class="code-info">
        <span class="language-tag">{{ language }}</span>
        <span class="code-size">{{ codeLines }} 行</span>
      </div>
      <div class="code-actions">
        <a-button
          type="text"
          size="small"
          @click="toggleCollapse"
          class="action-btn"
        >
          <template #icon>
            <component :is="isCollapsed ? DownOutlined : UpOutlined" />
          </template>
          {{ isCollapsed ? '展开' : '收起' }}
        </a-button>
        <a-button
          type="text"
          size="small"
          @click="copyCode"
          class="action-btn"
          :class="{ 'copied': isCopied }"
        >
          <template #icon>
            <CopyOutlined />
          </template>
          {{ isCopied ? '已复制' : '复制' }}
        </a-button>
      </div>
    </div>

    <!-- 代码内容 -->
    <div class="code-content" :class="{ 'collapsed': isCollapsed }">
      <div class="code-wrapper">
        <pre class="hljs"><code class="hljs language-{{ language }}" v-html="highlightedCode"></code></pre>
      </div>
      
      <!-- 展开提示 -->
      <div v-if="isCollapsed" class="expand-hint">
        <a-button type="link" size="small" @click="toggleCollapse">
          点击展开查看完整代码 ({{ codeLines }} 行)
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { 
  CopyOutlined, 
  UpOutlined, 
  DownOutlined 
} from '@ant-design/icons-vue'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

interface Props {
  code: string
  language?: string
  maxLines?: number
}

const props = withDefaults(defineProps<Props>(), {
  language: 'text',
  maxLines: 20
})

const isCollapsed = ref(false)
const isCopied = ref(false)

// 计算代码行数
const codeLines = computed(() => {
  return props.code.split('\n').length
})

// 判断是否需要折叠
const shouldCollapse = computed(() => {
  return codeLines.value > props.maxLines
})

// 高亮代码
const highlightedCode = computed(() => {
  try {
    const result = hljs.highlight(props.code, { 
      language: props.language || 'text' 
    })
    return result.value
  } catch (error) {
    // 如果高亮失败，返回原始代码
    return props.code.replace(/&/g, '&amp;')
                     .replace(/</g, '&lt;')
                     .replace(/>/g, '&gt;')
  }
})

// 切换折叠状态
const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

// 复制代码
const copyCode = async () => {
  try {
    await navigator.clipboard.writeText(props.code)
    isCopied.value = true
    message.success('代码已复制到剪贴板')
    
    // 2秒后重置复制状态
    setTimeout(() => {
      isCopied.value = false
    }, 2000)
  } catch (error) {
    // 降级方案
    const textArea = document.createElement('textarea')
    textArea.value = props.code
    document.body.appendChild(textArea)
    textArea.select()
    document.execCommand('copy')
    document.body.removeChild(textArea)
    
    isCopied.value = true
    message.success('代码已复制到剪贴板')
    
    setTimeout(() => {
      isCopied.value = false
    }, 2000)
  }
}

// 组件挂载时自动折叠长代码
onMounted(() => {
  if (shouldCollapse.value) {
    isCollapsed.value = true
  }
})
</script>

<style scoped>
.code-block {
  border: 1px solid #e1e4e8;
  border-radius: 6px;
  margin: 16px 0;
  background: #ffffff;
  overflow: hidden;
  transition: all 0.3s ease;
}

.code-block:hover {
  border-color: #0366d6;
  box-shadow: 0 2px 8px rgba(3, 102, 214, 0.1);
}

.code-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #f6f8fa;
  border-bottom: 1px solid #e1e4e8;
  font-size: 12px;
}

.code-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.language-tag {
  background: #0366d6;
  color: white;
  padding: 2px 6px;
  border-radius: 3px;
  font-weight: 500;
  text-transform: uppercase;
}

.code-size {
  color: #586069;
}

.code-actions {
  display: flex;
  gap: 4px;
}

.action-btn {
  padding: 2px 6px;
  height: 24px;
  font-size: 12px;
  color: #586069;
}

.action-btn:hover {
  color: #0366d6;
  background: #f1f8ff;
}

.action-btn.copied {
  color: #28a745;
}

.code-content {
  position: relative;
  transition: max-height 0.3s ease;
}

.code-content.collapsed {
  max-height: 300px;
  overflow: hidden;
}

.code-wrapper {
  padding: 12px;
  background: #f8f8f8;
  overflow-x: auto;
}

.code-wrapper pre {
  margin: 0;
  padding: 0;
  background: transparent;
  border: none;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 13px;
  line-height: 1.4;
}

.code-wrapper code {
  background: transparent;
  padding: 0;
  border: none;
  color: #333;
}

.expand-hint {
  text-align: center;
  padding: 12px;
  background: #f6f8fa;
  border-top: 1px solid #e1e4e8;
}

.expand-hint .ant-btn {
  color: #0366d6;
  font-size: 12px;
}

.expand-hint .ant-btn:hover {
  color: #024ea4;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .code-header {
    flex-direction: column;
    gap: 8px;
    align-items: flex-start;
  }
  
  .code-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .code-wrapper {
    padding: 8px;
  }
  
  .code-wrapper pre {
    font-size: 12px;
  }
}

/* 代码高亮样式增强 */
:deep(.hljs) {
  background: #f8f8f8 !important;
  border-radius: 4px;
  padding: 8px !important;
}

:deep(.hljs-keyword) { color: #d73a49; }
:deep(.hljs-string) { color: #032f62; }
:deep(.hljs-number) { color: #005cc5; }
:deep(.hljs-comment) { color: #6a737d; font-style: italic; }
:deep(.hljs-function) { color: #6f42c1; }
:deep(.hljs-class) { color: #6f42c1; }
:deep(.hljs-variable) { color: #e36209; }
:deep(.hljs-operator) { color: #d73a49; }
:deep(.hljs-punctuation) { color: #586069; }
</style>
