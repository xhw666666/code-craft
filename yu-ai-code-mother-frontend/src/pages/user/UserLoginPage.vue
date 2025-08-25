<template>
  <div id="userLoginPage">
    <h2 class="title"> AI 应用生成 - 用户登录</h2>
    <div class="desc">不写一行代码，生成完整应用</div>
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
  userAccount: '',
  userPassword: '',
})

const router = useRouter()
const loginUserStore = useLoginUserStore()

/**
 * 提交表单
 * @param values
 */
const handleSubmit = async (values: any) => {
  const res = await userLogin(values)
  // 登录成功，把登录态保存到全局状态中
  if (res.data.code === 0 && res.data.data) {
    await loginUserStore.fetchLoginUser()
    message.success('登录成功')
    router.push({
      path: '/',
      replace: true,
    })
  } else {
    message.error('登录失败，' + res.data.message)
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

/* 确保登录页面容器有浅色背景 */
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

/* 确保登录页面在main-content中完全居中 */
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
  #userLoginPage {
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
  #userLoginPage {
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
