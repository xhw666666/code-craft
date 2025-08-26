<template>
  <div id="userRegisterPage">
    <h2 class="title">NeonForge - 用户注册</h2>
    <div class="desc">Forge Your AI Dreams</div>
    <a-form :model="formState" name="basic" autocomplete="off" @finish="handleSubmit">
      <a-form-item name="userAccount" :rules="[{ required: true, message: '请输入账号' }]">
        <a-input v-model:value="formState.userAccount" placeholder="请输入账号" />
      </a-form-item>
      <a-form-item
        name="userPassword"
        :rules="[
          { required: true, message: '请输入密码' },
          { min: 8, message: '密码不能小于 8 位' },
        ]"
      >
        <a-input-password v-model:value="formState.userPassword" placeholder="请输入密码" />
      </a-form-item>
      <a-form-item
        name="checkPassword"
        :rules="[
          { required: true, message: '请确认密码' },
          { min: 8, message: '密码不能小于 8 位' },
          { validator: validateCheckPassword },
        ]"
      >
        <a-input-password v-model:value="formState.checkPassword" placeholder="请确认密码" />
      </a-form-item>
      <div class="tips">
        已有账号？
        <RouterLink to="/user/login">去登录</RouterLink>
      </div>
      <a-form-item>
        <a-button type="primary" html-type="submit" style="width: 100%">注册</a-button>
      </a-form-item>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { userRegister } from '@/api/userController.ts'
import { message } from 'ant-design-vue'
import { reactive } from 'vue'

const router = useRouter()

const formState = reactive<API.UserRegisterRequest>({
  userAccount: 'admin',
  userPassword: 'admin123',
  checkPassword: 'admin123',
})

/**
 * 验证确认密码
 * @param rule
 * @param value
 * @param callback
 */
const validateCheckPassword = (rule: unknown, value: string, callback: (error?: Error) => void) => {
  if (value && value !== formState.userPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

/**
 * 提交表单
 * @param values
 */
const handleSubmit = async (values: API.UserRegisterRequest) => {
  const res = await userRegister(values)
  // 注册成功，跳转到登录页面
  if (res.data.code === 0) {
    message.success('注册成功')
    router.push({
      path: '/user/login',
      replace: true,
    })
  } else {
    message.error('注册失败，' + res.data.message)
  }
}
</script>

<style scoped>
#userRegisterPage {
  background: var(--bg-glass);
  backdrop-filter: blur(30px);
  max-width: 720px;
  width: 100%;
  padding: var(--spacing-3xl);
  margin: 0 auto;
  border-radius: var(--radius-2xl);
  box-shadow: var(--shadow-2xl);
  border: 1px solid rgba(255, 255, 255, 0.2);
  /* 确保表单在容器中完全居中 */
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 100%;
  box-sizing: border-box;
  animation: fadeInUp 0.8s var(--ease-out);
}

/* 确保注册页面容器有浅色背景 */
:deep(.basic-layout) {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%) !important;
  min-height: 100vh;
}

:deep(.main-content) {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%) !important;
  min-height: calc(100vh - 72px); /* 减去header高度 */
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-lg);
  box-sizing: border-box;
}

/* 确保注册页面在main-content中完全居中 */
:deep(.main-content.auth-page) {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: calc(100vh - 72px);
  padding: var(--spacing-lg);
}

/* 表单容器样式 */
:deep(.ant-form) {
  width: 100%;
  max-width: 400px;
}

.title {
  text-align: center;
  margin-bottom: var(--spacing-md);
  color: var(--text-primary);
  font-size: var(--text-4xl);
  font-weight: 700;
  width: 100%;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: var(--spacing-lg);
}

.desc {
  text-align: center;
  color: var(--text-secondary);
  margin-bottom: var(--spacing-2xl);
  font-size: var(--text-lg);
  width: 100%;
  line-height: var(--leading-relaxed);
}

.tips {
  text-align: right;
  color: var(--text-secondary);
  font-size: var(--text-sm);
  margin-bottom: var(--spacing-md);
  width: 100%;
}

.tips a {
  color: var(--primary-color);
  text-decoration: none;
  margin-left: var(--spacing-xs);
  font-weight: 500;
  transition: all var(--transition-fast);
}

.tips a:hover {
  color: var(--secondary-color);
  text-decoration: underline;
  transform: translateY(-1px);
}

/* 表单样式优化 */
:deep(.ant-form-item) {
  margin-bottom: var(--spacing-lg);
  width: 100%;
}

:deep(.ant-input), :deep(.ant-input-affix-wrapper) {
  height: 48px;
  border-radius: var(--radius-lg);
  border: 2px solid var(--border-color);
  font-size: var(--text-base);
  width: 100%;
  background: var(--bg-primary);
  transition: all var(--transition-normal);
  box-shadow: var(--shadow-sm);
}

:deep(.ant-input:focus), :deep(.ant-input-affix-wrapper:focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 4px rgba(30, 64, 175, 0.1);
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow);
}

:deep(.ant-btn-primary) {
  height: 48px;
  border-radius: var(--radius-lg);
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  border: none;
  font-size: var(--text-lg);
  font-weight: 600;
  box-shadow: var(--shadow-lg);
  transition: all var(--transition-normal);
  width: 100%;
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
  transform: translateY(-3px);
  box-shadow: var(--shadow-xl);
  background: linear-gradient(135deg, var(--primary-hover) 0%, var(--primary-dark) 100%);
}

:deep(.ant-btn-primary:active) {
  transform: translateY(-1px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  #userRegisterPage {
    padding: var(--spacing-2xl);
    margin: var(--spacing-md);
  }
  
  .title {
    font-size: var(--text-3xl);
  }
  
  .desc {
    font-size: var(--text-base);
  }
}

@media (max-width: 480px) {
  #userRegisterPage {
    padding: var(--spacing-xl);
    margin: var(--spacing-sm);
  }
  
  .title {
    font-size: var(--text-2xl);
  }
  
  .desc {
    font-size: var(--text-sm);
  }
}
</style>
