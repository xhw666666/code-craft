<template>
  <div class="html-renderer">
    <!-- 调试信息 -->
    <div style="background: #f0f0f0; padding: 8px; margin: 8px 0; border-radius: 4px; font-size: 12px;">
      <strong>调试信息:</strong><br>
      hasHtmlCode: {{ hasHtmlCode }}<br>
      extractedHtml长度: {{ extractedHtml.length }}<br>
      sanitizedHtml长度: {{ sanitizedHtml.length }}<br>
      内容长度: {{ contentLength }}
    </div>
    
    <!-- 原始内容 -->
    <div class="original-content">
      <slot></slot>
    </div>
    
    <!-- HTML预览区域 -->
    <div v-if="hasHtmlCode" class="html-preview-section">
      <div class="html-preview-header">
        <span class="preview-title">HTML 预览</span>
        <div class="preview-actions">
          <a-button 
            type="text" 
            size="small" 
            @click="togglePreview"
            class="toggle-btn"
          >
            <template #icon>
              <component :is="isPreviewVisible ? EyeInvisibleOutlined : EyeOutlined" />
            </template>
            {{ isPreviewVisible ? '隐藏预览' : '显示预览' }}
          </a-button>
          <a-button 
            type="text" 
            size="small" 
            @click="openInNewTab"
            class="new-tab-btn"
          >
            <template #icon>
              <ExportOutlined />
            </template>
            新窗口打开
          </a-button>
        </div>
      </div>
      
      <div v-show="isPreviewVisible" class="html-preview-container">
        <div class="preview-frame-wrapper">
          <iframe
            ref="previewFrame"
            :srcdoc="sanitizedHtml"
            :style="{ height: iframeHeight + 'px' }"
            class="preview-frame"
            sandbox="allow-scripts allow-same-origin"
            title="HTML预览"
            @load="onIframeLoad"
          ></iframe>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch, nextTick } from 'vue'
import { EyeOutlined, EyeInvisibleOutlined, ExportOutlined } from '@ant-design/icons-vue'

interface Props {
  content: string
}

const props = defineProps<Props>()
const previewFrame = ref<HTMLIFrameElement | null>(null)
const isPreviewVisible = ref(true)
const iframeHeight = ref(400)

// 内容长度，用于调试和监听
const contentLength = computed(() => props.content?.length || 0)

// 检测内容是否稳定（AI回复是否完成）
const checkContentStability = () => {
  // 清除之前的定时器
  if (contentStableTimer.value) {
    clearTimeout(contentStableTimer.value)
    contentStableTimer.value = null
  }
  
  // 如果内容长度发生变化，说明AI还在回复
  if (contentLength.value !== lastContentLength.value) {
    lastContentLength.value = contentLength.value
    isContentStable.value = false
    
    // 设置新的定时器，等待内容稳定
    contentStableTimer.value = setTimeout(() => {
      isContentStable.value = true
      console.log('内容已稳定，AI回复完成，开始显示HTML预览')
    }, stabilityDelay)
  }
}

// 检测是否包含HTML代码
const hasHtmlCode = computed(() => {
  if (!props.content) return false
  
  // 检测HTML标签
  const htmlTagRegex = /<[^>]+>/g
  const htmlTags = props.content.match(htmlTagRegex)
  
  if (!htmlTags) return false
  
  // 检查是否包含完整的HTML文档结构
  if (props.content.includes('<!DOCTYPE html>') || props.content.includes('<html>')) {
    return true
  }
  
  // 检查是否包含有意义的HTML标签组合
  const meaningfulTags = htmlTags.filter(tag => {
    const tagName = tag.replace(/[<>\/]/g, '').split(' ')[0].toLowerCase()
    // 包含这些标签就认为是有意义的HTML
    const meaningfulTagNames = ['div', 'span', 'p', 'h1', 'h2', 'h3', 'h4', 'h5', 'h6', 'table', 'form', 'button', 'input', 'a', 'ul', 'ol', 'li']
    return meaningfulTagNames.includes(tagName)
  })
  
  return meaningfulTags.length > 0
})

// 提取HTML代码
const extractedHtml = computed(() => {
  if (!hasHtmlCode.value) return ''
  
  const content = props.content
  
  // 尝试提取完整的HTML文档
  const htmlDocRegex = /<!DOCTYPE html>[\s\S]*?<\/html>/i
  const htmlDocMatch = content.match(htmlDocRegex)
  
  if (htmlDocMatch) {
    return htmlDocMatch[0]
  }
  
  // 尝试提取HTML片段，优先提取有意义的HTML块
  const htmlFragmentRegex = /<[^>]+>[\s\S]*?<\/[^>]+>/g
  const htmlFragments = content.match(htmlFragmentRegex)
  
  if (htmlFragments && htmlFragments.length > 0) {
    // 过滤掉一些简单的标签组合，但保留有意义的HTML
    const meaningfulFragments = htmlFragments.filter(fragment => {
      const textContent = fragment.replace(/<[^>]+>/g, '').trim()
      const hasStyle = fragment.includes('style=')
      const hasClass = fragment.includes('class=')
      const hasId = fragment.includes('id=')
      const hasAttributes = hasStyle || hasClass || hasId
      
      // 保留有文本内容或有属性的标签
      return textContent.length > 0 || hasAttributes
    })
    
    if (meaningfulFragments.length > 0) {
      const htmlContent = meaningfulFragments.join('\n')
      return wrapInHtmlDocument(htmlContent)
    }
  }
  
  // 尝试提取包含样式的HTML内容
  const styledHtmlRegex = /<[^>]+style\s*=\s*["'][^"']*["'][^>]*>[\s\S]*?<\/[^>]+>/g
  const styledHtml = content.match(styledHtmlRegex)
  
  if (styledHtml && styledHtml.length > 0) {
    const htmlContent = styledHtml.join('\n')
    return wrapInHtmlDocument(htmlContent)
  }
  
  // 尝试提取任何有意义的HTML标签组合
  const anyHtmlRegex = /<[^>]+>[\s\S]*?<\/[^>]+>/g
  const anyHtml = content.match(anyHtmlRegex)
  
  if (anyHtml && anyHtml.length > 0) {
    const htmlContent = anyHtml.join('\n')
    return wrapInHtmlDocument(htmlContent)
  }
  
  return ''
})

// 调试信息
console.log('HtmlRenderer props.content:', props.content)
console.log('HtmlRenderer hasHtmlCode:', hasHtmlCode.value)
console.log('HtmlRenderer extractedHtml:', extractedHtml.value)

// 将HTML片段包装成完整的HTML文档
const wrapInHtmlDocument = (htmlContent: string) => {
  return `<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>HTML预览</title>
    <style>
        body {
            margin: 0;
            padding: 20px;
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
            line-height: 1.6;
            color: #333;
        }
        /* 确保所有元素都有基本样式 */
        * {
            box-sizing: border-box;
        }
        /* 表格样式 */
        table {
            border-collapse: collapse;
            width: 100%;
            margin: 10px 0;
        }
        th, td {
            border: 1px solid #ddd;
            padding: 8px;
            text-align: left;
        }
        th {
            background-color: #f5f5f5;
            font-weight: bold;
        }
        /* 表单样式 */
        input, textarea, select, button {
            padding: 8px;
            border: 1px solid #ddd;
            border-radius: 4px;
            font-size: 14px;
        }
        button {
            background-color: #007bff;
            color: white;
            cursor: pointer;
        }
        button:hover {
            background-color: #0056b3;
        }
        /* 链接样式 */
        a {
            color: #007bff;
            text-decoration: none;
        }
        a:hover {
            text-decoration: underline;
        }
        /* 图片样式 */
        img {
            max-width: 100%;
            height: auto;
        }
    </style>
</head>
<body>
    ${htmlContent}
</body>
</html>`
}

// 清理和安全的HTML内容
const sanitizedHtml = computed(() => {
  if (!extractedHtml.value) return ''
  
  let html = extractedHtml.value
  
  // 移除潜在的恶意脚本
  html = html.replace(/<script\b[^<]*(?:(?!<\/script>)<[^<]*)*<\/script>/gi, '')
  
  // 移除on*事件处理器
  html = html.replace(/\s+on\w+\s*=\s*["'][^"']*["']/gi, '')
  
  // 移除javascript:协议
  html = html.replace(/javascript:/gi, '')
  
  return html
})

// 切换HTML预览显示/隐藏
const togglePreview = () => {
  isPreviewVisible.value = !isPreviewVisible.value
}

// 在新标签页中打开HTML预览
const openInNewTab = () => {
  if (sanitizedHtml.value) {
    const newWindow = window.open('', '_blank')
    if (newWindow) {
      newWindow.document.write(sanitizedHtml.value)
      newWindow.document.close()
    }
  }
}

// 监听内容变化，自动显示预览
watch(() => props.content, (newContent, oldContent) => {
  console.log('HtmlRenderer content changed:', { 
    newLength: newContent?.length,
    oldLength: oldContent?.length
  })
  
  if (hasHtmlCode.value) {
    isPreviewVisible.value = true
    console.log('HTML预览已显示')
    
    // 实时更新iframe
    nextTick(() => {
      if (previewFrame.value) {
        previewFrame.value.srcdoc = sanitizedHtml.value
        console.log('iframe内容已更新，长度:', sanitizedHtml.value.length)
      }
    })
  }
}, { immediate: true, deep: true })

// 监听HTML代码变化，实时更新iframe
watch(sanitizedHtml, (newHtml, oldHtml) => {
  if (newHtml && newHtml !== oldHtml) {
    console.log('HTML代码已更新，长度:', newHtml.length)
    nextTick(() => {
      if (previewFrame.value) {
        previewFrame.value.srcdoc = newHtml
        console.log('iframe内容已更新')
      }
    })
  }
}, { immediate: true })

// 调整iframe高度
const adjustIframeHeight = () => {
  if (previewFrame.value) {
    try {
      const iframe = previewFrame.value
      if (iframe.contentDocument && iframe.contentDocument.body) {
        const height = iframe.contentDocument.body.scrollHeight
        iframeHeight.value = Math.max(height + 40, 400) // 至少400px，加上一些padding
      }
    } catch (error) {
      console.log('无法访问iframe内容，使用默认高度')
    }
  }
}

// 监听iframe加载完成
const onIframeLoad = () => {
  nextTick(() => {
    adjustIframeHeight()
  })
}
</script>

<style scoped>
.html-renderer {
  width: 100%;
}

.original-content {
  width: 100%;
}

.html-preview-section {
  margin-top: 16px;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  background: #fafafa;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.html-preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f5f5;
  border-bottom: 1px solid #e8e8e8;
}

.preview-title {
  font-weight: 600;
  color: #333;
  font-size: 14px;
}

.preview-actions {
  display: flex;
  gap: 8px;
}

.toggle-btn,
.new-tab-btn {
  font-size: 12px;
  height: 28px;
  padding: 0 8px;
}

.html-preview-container {
  padding: 16px;
  background: white;
  overflow: visible;
}

.preview-frame-wrapper {
  border: 1px solid #d9d9d9;
  border-radius: 6px;
  overflow: visible;
  background: white;
}

.preview-frame {
  width: 100%;
  min-height: 400px;
  height: auto;
  border: none;
  background: white;
  overflow: visible;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .html-preview-header {
    padding: 10px 12px;
  }
  
  .preview-actions {
    gap: 4px;
  }
  
  .toggle-btn,
  .new-tab-btn {
    font-size: 11px;
    height: 24px;
    padding: 0 6px;
  }
  
  .html-preview-container {
    padding: 12px;
  }
  
  .preview-frame {
    min-height: 200px;
  }
}
</style>
