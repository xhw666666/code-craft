import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getLoginUser } from '@/api/userController.ts'

/**
 * 登录用户信息
 */
export const useLoginUserStore = defineStore('loginUser', () => {
  // 默认值 - 确保所有必要字段都有默认值
  const loginUser = ref<API.LoginUserVO>({
    id: undefined,
    userAccount: undefined,
    userName: '未登录',
    userAvatar: undefined,
    userProfile: undefined,
    userRole: undefined,
    createTime: undefined,
    updateTime: undefined
  })

  // 获取登录用户信息
  async function fetchLoginUser() {
    try {
      const res = await getLoginUser()
      if (res.data.code === 0 && res.data.data) {
        const userData = res.data.data
        
        // 验证用户数据的完整性
        if (userData.id && userData.id > 0) {
          loginUser.value = userData
        } else {
          resetToDefault()
        }
      } else {
        resetToDefault()
      }
    } catch (error) {
      resetToDefault()
    }
  }

  // 更新登录用户信息
  function setLoginUser(newLoginUser: Partial<API.LoginUserVO>) {
    // 验证新用户数据的有效性
    if (newLoginUser.id && newLoginUser.id > 0) {
      loginUser.value = { ...loginUser.value, ...newLoginUser }
    } else {
      resetToDefault()
    }
  }

  // 重置为默认状态
  function resetToDefault() {
    loginUser.value = {
      id: undefined,
      userAccount: undefined,
      userName: '未登录',
      userAvatar: undefined,
      userProfile: undefined,
      userRole: undefined,
      createTime: undefined,
      updateTime: undefined
    }
  }

  // 清除用户信息（登出时使用）
  function clearUser() {
    resetToDefault()
  }

  return { 
    loginUser, 
    fetchLoginUser, 
    setLoginUser, 
    resetToDefault,
    clearUser
  }
})
