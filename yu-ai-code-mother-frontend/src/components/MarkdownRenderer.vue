<template>
  <div ref="rootEl" class="markdown-content">
    <!-- 使用v-html渲染Markdown内容 -->
    <div v-html="renderedMarkdown"></div>
    
    <!-- 代码块处理 -->
    <div v-for="(codeBlock, index) in extractedCodeBlocks" :key="index">
      <CodeBlock 
        :code="codeBlock.code" 
        :language="codeBlock.language"
        :max-lines="30"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, nextTick, ref, watch } from 'vue'
import MarkdownIt from 'markdown-it'
import CodeBlock from './CodeBlock.vue'

interface Props {
  content: string
}

const props = defineProps<Props>()
const rootEl = ref<HTMLElement | null>(null)

// 配置 markdown-it 实例
const md: MarkdownIt = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  highlight: function (str: string, lang: string): string {
    // 空代码块不渲染
    if (!str || str.trim().length === 0) return ''
    // 代码块将由CodeBlock组件处理，这里只返回占位符
    return `<div class="code-block-placeholder" data-lang="${lang || 'text'}"></div>`
  },
})

// 提取代码块
const extractedCodeBlocks = computed(() => {
  const codeBlocks: Array<{ code: string; language: string }> = []
  const content = props.content
  
  console.log('=== 代码块提取调试 ===')
  console.log('输入内容长度:', content?.length)
  console.log('输入内容预览:', content?.substring(0, 300))
  
  if (!content) {
    console.log('内容为空，返回空数组')
    return codeBlocks
  }
  
  // 使用正则表达式匹配代码块
  const codeBlockRegex = /```(\w+)?\n([\s\S]*?)```/g
  let match
  let matchCount = 0
  
  while ((match = codeBlockRegex.exec(content)) !== null) {
    matchCount++
    const language = match[1] || 'text'
    const code = match[2].trim()
    console.log(`匹配到代码块 ${matchCount}:`, { 
      language, 
      codeLength: code.length, 
      codePreview: code.substring(0, 100),
      fullMatch: match[0].substring(0, 200)
    })
    
    if (code && code.length > 0) {
      codeBlocks.push({ code, language })
    }
  }
  
  console.log('总共匹配到代码块数量:', matchCount)
  console.log('最终提取的代码块数量:', codeBlocks.length)
  console.log('提取的代码块:', codeBlocks)
  console.log('=== 代码块提取调试结束 ===')
  
  return codeBlocks
})

// 计算渲染后的 Markdown（移除代码块，避免重复显示）
const renderedMarkdown = computed(() => {
  let content = props.content
  
  // 移除代码块，避免重复显示
  content = content.replace(/```[\s\S]*?```/g, '')
  
  return md.render(content)
})



watch(renderedMarkdown, async () => {
  await nextTick()
  pruneEmptyCodeBlocks()
})

onMounted(() => {
  pruneEmptyCodeBlocks()
})

// 清理空代码块占位符
function pruneEmptyCodeBlocks() {
  const root = rootEl.value
  if (!root) return
  // 移除代码块占位符，因为代码块由CodeBlock组件处理
  const placeholders = Array.from(root.querySelectorAll<HTMLElement>('.code-block-placeholder'))
  placeholders.forEach(placeholder => {
    placeholder.remove()
  })
}
</script>

<style scoped>
.markdown-content {
  line-height: 1.6;
  color: #333;
  word-wrap: break-word;
}

/* 全局样式，影响 v-html 内容 */
.markdown-content :deep(h1),
.markdown-content :deep(h2),
.markdown-content :deep(h3),
.markdown-content :deep(h4),
.markdown-content :deep(h5),
.markdown-content :deep(h6) {
  margin: 0.8em 0 0.4em 0;
  font-weight: 600;
  line-height: 1.25;
}

.markdown-content :deep(h1) {
  font-size: 1.4em;
  border-bottom: 1px solid #eee;
  padding-bottom: 0.2em;
}

.markdown-content :deep(h2) {
  font-size: 1.2em;
  border-bottom: 1px solid #eee;
  padding-bottom: 0.2em;
}

.markdown-content :deep(h3) {
  font-size: 1.05em;
}

.markdown-content :deep(p) {
  margin: 0.35em 0;
}

.markdown-content :deep(p:empty) {
  margin: 0;
  display: none;
}

.markdown-content :deep(p:has(br:only-child)) {
  margin: 0;
  display: none;
}

.markdown-content :deep(ul),
.markdown-content :deep(ol) {
  margin: 0.4em 0;
  padding-left: 1.2em;
}

.markdown-content :deep(li) {
  margin: 0.3em 0;
}

.markdown-content :deep(blockquote) {
  margin: 0.4em 0;
  padding: 0.4em 0.8em;
  border-left: 4px solid #ddd;
  background-color: #f9f9f9;
  color: #666;
}

.markdown-content :deep(code) {
  background-color: #f1f1f1;
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 0.9em;
}

.markdown-content :deep(pre) {
  background-color: #f8f8f8;
  border: 1px solid #e1e1e1;
  border-radius: 6px;
  padding: 6px 8px;
  margin: 0;
}

.markdown-content :deep(pre code) {
  background-color: transparent;
  padding: 0;
  border-radius: 0;
  font-size: 0.88em;
  line-height: 1.35;
}

.markdown-content :deep(table) {
  border-collapse: collapse;
  margin: 1em 0;
  width: 100%;
}

.markdown-content :deep(table th),
.markdown-content :deep(table td) {
  border: 1px solid #ddd;
  padding: 0.5em 0.8em;
  text-align: left;
}

.markdown-content :deep(table th) {
  background-color: #f5f5f5;
  font-weight: 600;
}

.markdown-content :deep(table tr:nth-child(even)) {
  background-color: #f9f9f9;
}

.markdown-content :deep(a) {
  color: #1890ff;
  text-decoration: none;
}

.markdown-content :deep(a:hover) {
  text-decoration: underline;
}

.markdown-content :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
  margin: 0.5em 0;
}

.markdown-content :deep(hr) {
  border: none;
  border-top: 1px solid #eee;
  margin: 1.5em 0;
}

/* 代码块占位符样式 */
.markdown-content :deep(.code-block-placeholder) {
  display: none; /* 隐藏占位符，因为代码块由CodeBlock组件处理 */
}

/* 代码块与相邻段落的间距规则 */
.markdown-content :deep(p + pre) { margin-top: 2px; }
.markdown-content :deep(pre + p) { margin-top: 6px; }
</style>
