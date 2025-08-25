<template>
  <a-layout-footer class="footer">
    <div class="footer-container">
      <div class="footer-content">
        <!-- 主要信息区域 -->
        <div class="footer-main">
          <div class="footer-brand">
            <div class="footer-logo">
              <div class="footer-logo-icon">
                <span>AI</span>
              </div>
            </div>
            <div class="footer-brand-info">
              <h3 class="footer-title">应用生成平台</h3>
              <p class="footer-description">
                AI驱动的应用开发平台，让创意快速变为现实
              </p>
            </div>
          </div>
          
          <div class="footer-links">
            <div class="footer-section">
              <h4 class="footer-section-title">产品</h4>
              <ul class="footer-link-list">
                <li><a href="#" class="footer-link">应用生成</a></li>
                <li><a href="#" class="footer-link">AI对话</a></li>
                <li><a href="#" class="footer-link">代码助手</a></li>
                <li><a href="#" class="footer-link">模板库</a></li>
              </ul>
            </div>
            
            <div class="footer-section">
              <h4 class="footer-section-title">资源</h4>
              <ul class="footer-link-list">
                <li><a href="#" class="footer-link">开发文档</a></li>
                <li><a href="#" class="footer-link">API参考</a></li>
                <li><a href="#" class="footer-link">最佳实践</a></li>
                <li><a href="#" class="footer-link">社区论坛</a></li>
              </ul>
            </div>
            
            <div class="footer-section">
              <h4 class="footer-section-title">支持</h4>
              <ul class="footer-link-list">
                <li><a href="#" class="footer-link">帮助中心</a></li>
                <li><a href="#" class="footer-link">联系我们</a></li>
                <li><a href="#" class="footer-link">状态页面</a></li>
                <li><a href="#" class="footer-link">反馈建议</a></li>
              </ul>
            </div>
            
            <div class="footer-section">
              <h4 class="footer-section-title">公司</h4>
              <ul class="footer-link-list">
                <li><a href="#" class="footer-link">关于我们</a></li>
                <li><a href="#" class="footer-link">团队介绍</a></li>
                <li><a href="#" class="footer-link">招聘信息</a></li>
                <li><a href="#" class="footer-link">新闻动态</a></li>
              </ul>
            </div>
          </div>
        </div>
        
        <!-- 底部版权和社交链接 -->
        <div class="footer-bottom">
          <div class="footer-copyright">
            <p>&copy; 2024 应用生成平台. 保留所有权利.</p>
            <div class="footer-legal">
              <a href="#" class="footer-legal-link">隐私政策</a>
              <span class="footer-legal-separator">•</span>
              <a href="#" class="footer-legal-link">服务条款</a>
              <span class="footer-legal-separator">•</span>
              <a href="#" class="footer-legal-link">Cookie政策</a>
            </div>
          </div>
          
          <div class="footer-social">
            <a href="#" class="social-link" title="GitHub">
              <div class="social-icon github">
                <svg viewBox="0 0 24 24" fill="currentColor">
                  <path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/>
                </svg>
              </div>
            </a>
            <a href="#" class="social-link" title="Twitter">
              <div class="social-icon twitter">
                <svg viewBox="0 0 24 24" fill="currentColor">
                  <path d="M23.953 4.57a10 10 0 01-2.825.775 4.958 4.958 0 002.163-2.723c-.951.555-2.005.959-3.127 1.184a4.92 4.92 0 00-8.384 4.482C7.69 8.095 4.067 6.13 1.64 3.162a4.822 4.822 0 00-.666 2.475c0 1.71.87 3.213 2.188 4.096a4.904 4.904 0 01-2.228-.616v.06a4.923 4.923 0 003.946 4.827 4.996 4.996 0 01-2.212.085 4.936 4.936 0 004.604 3.417 9.867 9.867 0 01-6.102 2.105c-.39 0-.779-.023-1.17-.067a13.995 13.995 0 007.557 2.209c9.053 0 13.998-7.496 13.998-13.985 0-.21 0-.42-.015-.63A9.935 9.935 0 0024 4.59z"/>
                </svg>
              </div>
            </a>
            <a href="#" class="social-link" title="LinkedIn">
              <div class="social-icon linkedin">
                <svg viewBox="0 0 24 24" fill="currentColor">
                  <path d="M20.447 20.452h-3.554v-5.569c0-1.328-.027-3.037-1.852-3.037-1.853 0-2.136 1.445-2.136 2.939v5.667H9.351V9h3.414v1.561h.046c.477-.9 1.637-1.85 3.37-1.85 3.601 0 4.267 2.37 4.267 5.455v6.286zM5.337 7.433c-1.144 0-2.063-.926-2.063-2.065 0-1.138.92-2.063 2.063-2.063 1.14 0 2.064.925 2.064 2.063 0 1.139-.925 2.065-2.064 2.065zm1.782 13.019H3.555V9h3.564v11.452zM22.225 0H1.771C.792 0 0 .774 0 1.729v20.542C0 23.227.792 24 1.771 24h20.451C23.2 24 24 23.227 24 22.271V1.729C24 .774 23.2 0 22.222 0h.003z"/>
                </svg>
              </div>
            </a>
          </div>
        </div>
      </div>
    </div>
  </a-layout-footer>
</template>

<script setup lang="ts">
// 组件逻辑
</script>

<style scoped>
.footer {
  background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%);
  color: #f8fafc;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  position: relative;
  overflow: hidden;
}

.footer::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(99, 102, 241, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(139, 92, 246, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 40% 40%, rgba(6, 182, 212, 0.06) 0%, transparent 50%);
  pointer-events: none;
}

.footer-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 var(--spacing-lg);
  position: relative;
  z-index: 1;
}

.footer-content {
  padding: var(--spacing-3xl) 0 var(--spacing-2xl);
}

/* 主要信息区域 */
.footer-main {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: var(--spacing-3xl);
  margin-bottom: var(--spacing-3xl);
}

.footer-brand {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.footer-logo-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  border-radius: var(--radius-xl);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(99, 102, 241, 0.3);
}

.footer-logo-icon span {
  color: white;
  font-weight: 700;
  font-size: 18px;
  letter-spacing: -0.5px;
}

.footer-title {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #f8fafc;
  line-height: 1.2;
}

.footer-description {
  margin: var(--spacing-sm) 0 0;
  font-size: 16px;
  line-height: 1.6;
  color: #cbd5e1;
  max-width: 300px;
}

/* 链接区域 */
.footer-links {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-xl);
}

.footer-section-title {
  margin: 0 0 var(--spacing-lg);
  font-size: 16px;
  font-weight: 600;
  color: #f8fafc;
  position: relative;
}

.footer-section-title::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 0;
  width: 24px;
  height: 2px;
  background: linear-gradient(90deg, var(--primary-color), var(--secondary-color));
  border-radius: 1px;
}

.footer-link-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.footer-link-list li {
  margin-bottom: var(--spacing-sm);
}

.footer-link {
  color: #cbd5e1;
  text-decoration: none;
  font-size: 14px;
  transition: all var(--transition-fast);
  position: relative;
  padding-left: 0;
}

.footer-link::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  width: 0;
  height: 1px;
  background: linear-gradient(90deg, var(--primary-color), var(--secondary-color));
  transition: width var(--transition-fast);
  transform: translateY(-50%);
}

.footer-link:hover {
  color: #f8fafc;
  padding-left: var(--spacing-sm);
}

.footer-link:hover::before {
  width: 8px;
}

/* 底部版权和社交链接 */
.footer-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: var(--spacing-xl);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.footer-copyright {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.footer-copyright p {
  margin: 0;
  font-size: 14px;
  color: #94a3b8;
}

.footer-legal {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.footer-legal-link {
  color: #94a3b8;
  text-decoration: none;
  font-size: 12px;
  transition: color var(--transition-fast);
}

.footer-legal-link:hover {
  color: #cbd5e1;
}

.footer-legal-separator {
  color: #64748b;
  font-size: 12px;
}

/* 社交链接 */
.footer-social {
  display: flex;
  gap: var(--spacing-md);
}

.social-link {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
}

.social-link::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.1), transparent);
  transition: left var(--transition-slow);
}

.social-link:hover::before {
  left: 100%;
}

.social-link:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);
}

.social-icon {
  width: 20px;
  height: 20px;
  color: #94a3b8;
  transition: color var(--transition-fast);
}

.social-link:hover .social-icon {
  color: #f8fafc;
}

.social-icon.github:hover {
  color: #f8fafc;
}

.social-icon.twitter:hover {
  color: #1da1f2;
}

.social-icon.linkedin:hover {
  color: #0077b5;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .footer-main {
    grid-template-columns: 1fr;
    gap: var(--spacing-2xl);
  }
  
  .footer-links {
    grid-template-columns: repeat(2, 1fr);
    gap: var(--spacing-lg);
  }
}

@media (max-width: 768px) {
  .footer-container {
    padding: 0 var(--spacing-md);
  }
  
  .footer-content {
    padding: var(--spacing-2xl) 0 var(--spacing-xl);
  }
  
  .footer-links {
    grid-template-columns: 1fr;
    gap: var(--spacing-lg);
  }
  
  .footer-bottom {
    flex-direction: column;
    gap: var(--spacing-lg);
    text-align: center;
  }
  
  .footer-legal {
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .footer-main {
    gap: var(--spacing-xl);
  }
  
  .footer-brand {
    text-align: center;
  }
  
  .footer-logo {
    justify-content: center;
  }
  
  .footer-description {
    max-width: none;
  }
}
</style>
