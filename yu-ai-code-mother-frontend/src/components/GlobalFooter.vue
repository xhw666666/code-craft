<template>
  <a-layout-footer class="footer">
    <div class="footer-container">
      <div class="footer-content">
        <div class="footer-section">
          <div class="footer-brand">
            <img src="/new_logo.png" alt="CodeCraft AI Logo" class="footer-logo" />
            <div class="footer-brand-info">
              <h3 class="footer-title">CodeCraft AI</h3>
              <p class="footer-description">AI驱动，代码生成 - 让创意快速落地</p>
              <p class="footer-slogan">Craft Code with AI Intelligence</p>
            </div>
          </div>
        </div>

        <div class="footer-section">
          <h4 class="footer-heading">产品功能</h4>
          <ul class="footer-links">
            <li><a href="#" class="footer-link">应用生成</a></li>
            <li><a href="#" class="footer-link">模板库</a></li>
            <li><a href="#" class="footer-link">代码编辑</a></li>
            <li><a href="#" class="footer-link">一键部署</a></li>
          </ul>
        </div>

        <div class="footer-section">
          <h4 class="footer-heading">开发者</h4>
          <ul class="footer-links">
            <li><a href="#" class="footer-link">API 文档</a></li>
            <li><a href="#" class="footer-link">SDK 下载</a></li>
            <li><a href="#" class="footer-link">开发者社区</a></li>
            <li><a href="#" class="footer-link">技术支持</a></li>
          </ul>
        </div>

        <div class="footer-section">
          <h4 class="footer-heading">关于我们</h4>
          <ul class="footer-links">
            <li><a href="#" class="footer-link">公司介绍</a></li>
            <li><a href="#" class="footer-link">团队故事</a></li>
            <li><a href="#" class="footer-link">招聘信息</a></li>
            <li><a href="#" class="footer-link">联系我们</a></li>
          </ul>
        </div>
      </div>

      <div class="footer-bottom">
        <div class="footer-copyright">
          <p class="copyright-text">
            © 2024 CodeCraft AI. 保留所有权利.
          </p>
          <p class="copyright-subtext">
            <a
              href="https://www.codefather.cn"
              target="_blank"
              rel="noopener noreferrer"
              class="author-link"
            >
              编程导航原创项目 by 程序员
            </a>
          </p>
        </div>

        <div class="footer-social">
          <a href="#" class="social-link" title="GitHub">
            <span class="social-icon">📱</span>
          </a>
          <a href="#" class="social-link" title="Twitter">
            <span class="social-icon">🐦</span>
          </a>
          <a href="#" class="social-link" title="Discord">
            <span class="social-icon">💬</span>
          </a>
        </div>
      </div>
    </div>
  </a-layout-footer>
</template>

<script setup lang="ts">
// 无需额外的响应式数据
</script>

<style scoped>
.footer {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  border-top: 1px solid rgba(255, 255, 255, 0.3);
  margin-top: 80px;
  position: relative;
}

.footer::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(79, 70, 229, 0.3), transparent);
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.footer-content {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 48px;
  padding: 60px 0 40px;
}

.footer-section {
  display: flex;
  flex-direction: column;
}

.footer-brand {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 16px;
}

.footer-logo {
  height: 48px;
  width: 48px;
  border-radius: 12px;
}

.footer-title {
  font-size: 20px;
  font-weight: 700;
  margin: 0;
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.footer-description {
  font-size: 14px;
  color: #64748b;
  margin: 0;
  line-height: 1.5;
}

.footer-slogan {
  font-size: 12px;
  color: #8b5cf6;
  font-weight: 600;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
  letter-spacing: 0.5px;
  opacity: 0.9;
  margin: 8px 0 0;
}

.footer-heading {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 20px;
}

.footer-links {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.footer-link {
  color: #64748b;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease;
  display: inline-block;
}

.footer-link:hover {
  color: #4f46e5;
  transform: translateX(4px);
}

.footer-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.3);
}

.footer-copyright {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.copyright-text {
  margin: 0;
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.copyright-subtext {
  margin: 0;
  font-size: 12px;
  color: #94a3b8;
}

.author-link {
  color: #94a3b8;
  text-decoration: none;
  transition: color 0.3s ease;
}

.author-link:hover {
  color: #4f46e5;
}

.footer-social {
  display: flex;
  gap: 16px;
}

.social-link {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(255, 255, 255, 0.3);
  transition: all 0.3s ease;
  text-decoration: none;
}

.social-link:hover {
  background: rgba(79, 70, 229, 0.1);
  border-color: rgba(79, 70, 229, 0.3);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(79, 70, 229, 0.2);
}

.social-icon {
  font-size: 18px;
  transition: transform 0.3s ease;
}

.social-link:hover .social-icon {
  transform: scale(1.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .footer-content {
    grid-template-columns: 1fr;
    gap: 32px;
    padding: 40px 0 24px;
  }

  .footer-bottom {
    flex-direction: column;
    gap: 20px;
    text-align: center;
  }

  .footer-brand {
    align-items: center;
    text-align: center;
  }

  .footer-section {
    text-align: center;
  }

  .footer-links {
    align-items: center;
  }
}

@media (max-width: 480px) {
  .footer-container {
    padding: 0 16px;
  }

  .footer-content {
    padding: 32px 0 20px;
  }

  .footer-bottom {
    padding: 20px 0;
  }
}
</style>
