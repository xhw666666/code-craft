// Shiki Web Worker: 接收 {id, code, lang}，返回 {id, html}
import { getHighlighter } from 'shiki'

let highlighterPromise: Promise<import('shiki').Highlighter> | null = null

function ensureHighlighter() {
  if (!highlighterPromise) {
    highlighterPromise = getHighlighter({
      themes: ['github-light', 'github-dark'],
      langs: ['javascript', 'typescript', 'java', 'json', 'bash', 'xml', 'html', 'css', 'python', 'markdown'],
    })
  }
  return highlighterPromise
}

self.onmessage = async (e: MessageEvent) => {
  const { id, code, lang } = e.data as { id: number; code: string; lang: string }
  console.log('Shiki Worker: Processing', { id, lang, codeLength: code.length })
  try {
    const highlighter = await ensureHighlighter()
    const safeLang = highlighter.getLoadedLanguages().includes(lang as any) ? lang : 'text'
    const html = highlighter.codeToHtml(code, { lang: safeLang, theme: 'github-light' })
    console.log('Shiki Worker: Success', { id, htmlLength: html.length })
    ;(self as any).postMessage({ id, html })
  } catch (err) {
    console.error('Shiki Worker: Error', err)
    // 失败时退回原文
    const escaped = code
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
    const html = `<pre class="shiki"><code>${escaped}</code></pre>`
    console.log('Shiki Worker: Fallback', { id })
    ;(self as any).postMessage({ id, html })
  }
}
