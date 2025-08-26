<template>
  <footer class="footer">
    <div class="footer-container">
      <div class="footer-content">
        <div class="footer-section">
          <h3 class="footer-title">NeonForge</h3>
          <p class="footer-description">Forge Your AI Dreams</p>
        </div>
        <div class="footer-section">
          <h4 class="footer-subtitle">技术栈</h4>
          <ul class="footer-links">
            <li><a href="#" class="footer-link">Vue 3</a></li>
            <li><a href="#" class="footer-link">TypeScript</a></li>
            <li><a href="#" class="footer-link">Ant Design</a></li>
          </ul>
        </div>
        <div class="footer-section">
          <h4 class="footer-subtitle">功能特性</h4>
          <ul class="footer-links">
            <li><a href="#" class="footer-link">AI对话</a></li>
            <li><a href="#" class="footer-link">代码生成</a></li>
            <li><a href="#" class="footer-link">应用部署</a></li>
          </ul>
        </div>
      </div>
      <div class="footer-bottom">
        <div class="footer-copyright">
          © 2024 AI Code Generator. All rights reserved.
        </div>
        <div class="footer-social">
          <a href="#" class="social-link">
            <span class="social-icon">🚀</span>
          </a>
          <a href="#" class="social-link">
            <span class="social-icon">💻</span>
          </a>
          <a href="#" class="social-link">
            <span class="social-icon">🔮</span>
          </a>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup lang="ts">
// 组件逻辑
</script>

<style scoped>
.footer {
  background: rgba(10, 10, 10, 0.95);
  backdrop-filter: blur(20px);
  border-top: 1px solid var(--border-neon);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.1);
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
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.03), transparent);
  animation: footerGlow 4s ease-in-out infinite;
  pointer-events: none;
}

@keyframes footerGlow {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 0.6; }
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px 20px;
}

.footer-content {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 40px;
  margin-bottom: 40px;
}

.footer-section {
  text-align: center;
}

.footer-title {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 16px;
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-cyan) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 0 0 20px rgba(0, 212, 255, 0.5);
  filter: drop-shadow(0 0 15px rgba(0, 0, 0, 0.8));
}

.footer-description {
  font-size: 14px;
  color: #ffffff !important;
  margin: 0;
  line-height: 1.6;
  text-shadow: 0 0 8px rgba(0, 0, 0, 0.8) !important;
  font-weight: 500 !important;
}

.footer-subtitle {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 16px;
  color: #ffffff !important;
  text-shadow: 0 0 15px rgba(0, 212, 255, 0.5), 0 0 25px rgba(0, 0, 0, 0.8) !important;
}

.footer-links {
  list-style: none;
  padding: 0;
  margin: 0;
}

.footer-links li {
  margin-bottom: 8px;
}

.footer-link {
  color: #f0f0f0 !important;
  text-decoration: none;
  font-size: 14px;
  transition: all var(--transition-fast);
  position: relative;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
  font-weight: 500 !important;
}

.footer-link::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 2px;
  background: var(--neon-blue);
  transition: width var(--transition-normal);
  box-shadow: 0 0 10px var(--neon-blue);
}

.footer-link:hover::after {
  width: 100%;
}

.footer-link:hover {
  color: var(--neon-blue) !important;
  text-shadow: 0 0 10px var(--neon-blue), 0 0 20px var(--neon-blue) !important;
}

.footer-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
  flex-wrap: wrap;
  gap: 20px;
}

.footer-copyright {
  color: #f0f0f0 !important;
  font-size: 14px;
  text-shadow: 0 0 6px rgba(0, 0, 0, 0.7) !important;
  font-weight: 500 !important;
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
  background: rgba(0, 212, 255, 0.1);
  border: 1px solid var(--border-neon);
  transition: all var(--transition-normal);
  text-decoration: none;
}

.social-link:hover {
  background: rgba(0, 212, 255, 0.2);
  border-color: var(--neon-cyan);
  transform: translateY(-2px);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.4);
}

.social-icon {
  font-size: 18px;
  filter: grayscale(100%);
  transition: filter var(--transition-normal);
}

.social-link:hover .social-icon {
  filter: grayscale(0%);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .footer-content {
    grid-template-columns: 1fr;
    gap: 30px;
  }
  
  .footer-bottom {
    flex-direction: column;
    text-align: center;
  }
  
  .footer-social {
    justify-content: center;
  }
}
</style>
