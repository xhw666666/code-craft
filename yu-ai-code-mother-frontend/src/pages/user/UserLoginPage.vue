<template>
  <div id="userLoginPage">
    <h2 class="title">NeonForge - 用户登录</h2>
    <div class="desc">Forge Your AI Dreams</div>
    <a-form :model="formState" name="basic" autocomplete="off" @finish="handleSubmit">
      <a-form-item name="userAccount" :rules="[{ required: true, message: '请输入账号' }]">
        <a-input v-model:value="formState.userAccount" placeholder="请输入账号" />
      </a-form-item>
      <a-form-item
        name="userPassword"
        :rules="[
          { required: true, message: '请输入密码' },
          { min: 8, message: '密码长度不能小于 8 位' },
        ]"
      >
        <a-input-password v-model:value="formState.userPassword" placeholder="请输入密码" />
      </a-form-item>
      <div class="tips">
        没有账号
        <RouterLink to="/user/register">去注册</RouterLink>
      </div>
      <a-form-item>
        <a-button type="primary" html-type="submit" style="width: 100%">登录</a-button>
      </a-form-item>
    </a-form>
  </div>
</template>
<script lang="ts" setup>
import { reactive } from 'vue'
import { userLogin } from '@/api/userController.ts'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'

const formState = reactive<API.UserLoginRequest>({
  userAccount: 'admin',
  userPassword: 'admin123',
})

const router = useRouter()
const loginUserStore = useLoginUserStore()

/**
 * 提交表单
 * @param values
 */
const handleSubmit = async (values: any) => {
  try {
    const res = await userLogin(values)
    
    // 登录成功，把登录态保存到全局状态中
    if (res.data.code === 0 && res.data.data) {
      // 先设置用户信息到store
      loginUserStore.setLoginUser(res.data.data)
      
      // 然后重新获取完整的用户信息
      await loginUserStore.fetchLoginUser()
      
      message.success('登录成功')
      router.push({
        path: '/',
        replace: true,
      })
    } else {
      message.error('登录失败，' + res.data.message)
    }
  } catch (error) {
    message.error('登录失败，请重试')
  }
}
</script>

<style scoped>
#userLoginPage {
  background: var(--bg-glass);
  backdrop-filter: blur(30px);
  max-width: 720px;
  width: 100%;
  padding: var(--spacing-3xl);
  margin: 0 auto;
  border-radius: var(--radius-2xl);
  box-shadow: var(--shadow-2xl);
  border: 1px solid rgba(0, 212, 255, 0.2);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 100%;
  box-sizing: border-box;
  animation: fadeInUp 0.8s var(--ease-out);
  position: relative;
  overflow: hidden;
}

#userLoginPage::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(0, 212, 255, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(255, 0, 255, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 40% 40%, rgba(0, 255, 136, 0.05) 0%, transparent 50%);
  animation: energyWave 4s ease-out infinite;
  pointer-events: none;
  z-index: -1;
}

.title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 16px;
  color: var(--text-primary);
  text-align: center;
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-cyan) 50%, var(--neon-green) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 0 0 30px rgba(0, 212, 255, 0.5);
  animation: neonPulse 3s ease-in-out infinite;
  position: relative;
  z-index: 2;
}

.desc {
  font-size: 16px;
  color: var(--text-secondary);
  margin-bottom: 32px;
  text-align: center;
  text-shadow: 0 0 10px rgba(0, 212, 255, 0.3);
  position: relative;
  z-index: 2;
}

/* 表单样式 */
:deep(.ant-form) {
  width: 100%;
  max-width: 400px;
  position: relative;
  z-index: 2;
}

:deep(.ant-form-item) {
  margin-bottom: 24px;
}

:deep(.ant-input),
:deep(.ant-input-password) {
  background: rgba(10, 10, 10, 0.8);
  border: 1px solid var(--border-neon);
  border-radius: 12px;
  padding: 12px 16px;
  font-size: 16px;
  color: var(--text-primary);
  transition: all var(--transition-normal);
  backdrop-filter: blur(10px);
}

:deep(.ant-input:focus),
:deep(.ant-input-password:focus),
:deep(.ant-input-affix-wrapper-focused) {
  border-color: var(--neon-cyan);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.5);
  background: rgba(10, 10, 10, 0.9);
  transform: translateY(-2px);
}

:deep(.ant-input::placeholder),
:deep(.ant-input-password::placeholder) {
  color: var(--text-tertiary);
}

/* 按钮样式 */
:deep(.ant-btn-primary) {
  background: linear-gradient(135deg, var(--neon-blue) 0%, var(--neon-purple) 100%);
  border: none;
  border-radius: 12px;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  color: var(--bg-dark);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.4);
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
}

:deep(.ant-btn-primary::before) {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left var(--transition-slow);
}

:deep(.ant-btn-primary:hover::before) {
  left: 100%;
}

:deep(.ant-btn-primary:hover) {
  background: linear-gradient(135deg, var(--neon-cyan) 0%, var(--neon-pink) 100%);
  transform: translateY(-3px);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.8);
}

:deep(.ant-btn-primary:active) {
  transform: translateY(-1px);
}

/* 提示文字样式 */
.tips {
  text-align: center;
  margin-bottom: 24px;
  color: var(--text-secondary);
  font-size: 14px;
  position: relative;
  z-index: 2;
}

.tips a {
  color: var(--neon-blue);
  text-decoration: none;
  font-weight: 500;
  transition: all var(--transition-fast);
  position: relative;
}

.tips a::after {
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

.tips a:hover::after {
  width: 100%;
}

.tips a:hover {
  color: var(--neon-cyan);
  text-shadow: 0 0 10px var(--neon-cyan);
}

/* 确保登录页面容器有深色科技背景 */
:deep(.basic-layout) {
  background: linear-gradient(135deg, var(--bg-dark) 0%, var(--bg-primary) 25%, var(--bg-secondary) 50%, var(--bg-tertiary) 75%, var(--bg-primary) 100%) !important;
  background-size: 400% 400%;
  animation: gradientShift 20s ease infinite;
  min-height: 100vh;
  position: relative;
}

:deep(.basic-layout)::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    linear-gradient(rgba(0, 212, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 255, 0.1) 1px, transparent 1px),
    linear-gradient(rgba(255, 0, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 0, 255, 0.05) 1px, transparent 1px);
  background-size: 50px 50px, 50px 50px, 10px 10px, 10px 10px;
  animation: gridMove 20s linear infinite;
  pointer-events: none;
  z-index: -1;
}

:deep(.main-content) {
  background: transparent !important;
  min-height: calc(100vh - 72px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-lg);
  box-sizing: border-box;
  position: relative;
}

/* 动态背景渐变动画 */
@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

/* 科技网格背景 */
@keyframes gridMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}

/* 能量波动画 */
@keyframes energyWave {
  0% {
    transform: scale(0);
    opacity: 1;
  }
  100% {
    transform: scale(4);
    opacity: 0;
  }
}

/* 霓虹脉冲动画 */
@keyframes neonPulse {
  0%, 100% {
    text-shadow: 0 0 10px var(--neon-blue), 0 0 20px var(--neon-blue), 0 0 30px var(--neon-blue);
  }
  50% {
    text-shadow: 0 0 20px var(--neon-blue), 0 0 30px var(--neon-blue), 0 0 40px var(--neon-blue);
  }
}

/* 淡入上升动画 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
