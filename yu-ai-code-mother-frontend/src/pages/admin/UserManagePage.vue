<template>
  <div id="userManagePage">
    <!-- 搜索表单 -->
    <div class="search-section">
      <div class="search-row">
        <a-form layout="inline" :model="searchParams" @finish="doSearch" class="search-form">
          <a-form-item label="账号">
            <a-input v-model:value="searchParams.userAccount" placeholder="输入账号" class="search-input" />
          </a-form-item>
          <a-form-item label="用户名">
            <a-input v-model:value="searchParams.userName" placeholder="输入用户名" class="search-input" />
          </a-form-item>
          <a-form-item>
            <a-button type="primary" html-type="submit" class="search-btn">搜索</a-button>
          </a-form-item>
        </a-form>
        
        <!-- 分页操作 -->
        <div class="pagination-controls">
          <span class="total-count">共 {{ total }} 条</span>
          
          <!-- 分页导航 -->
          <div class="pagination-nav">
            <a-button
              :disabled="(searchParams.pageNum || 1) <= 1"
              @click="handlePrevPage"
              class="nav-btn prev-btn"
            >
              ‹
            </a-button>
            
            <!-- 页码按钮 -->
            <div class="page-numbers">
              <a-button
                v-for="page in getPageNumbers()"
                :key="page"
                :type="page === searchParams.pageNum ? 'primary' : 'default'"
                @click="handlePageChange(page)"
                class="page-btn"
                :class="{ 'active': page === searchParams.pageNum }"
              >
                {{ page }}
              </a-button>
            </div>
            
            <a-button
              :disabled="(searchParams.pageNum || 1) >= Math.ceil(total / (searchParams.pageSize || 10))"
              @click="handleNextPage"
              class="nav-btn next-btn"
            >
              ›
            </a-button>
          </div>
          
          <a-select
            v-model:value="searchParams.pageSize"
            @change="handlePageSizeChange"
            class="page-size-select"
          >
            <a-select-option :value="10">10 / 页</a-select-option>
            <a-select-option :value="20">20 / 页</a-select-option>
            <a-select-option :value="50">50 / 页</a-select-option>
          </a-select>
          <div class="quick-jumper">
            <span class="jumper-label">前往</span>
            <a-input
              v-model:value="jumpPage"
              @pressEnter="handleJumpPage"
              @blur="handleJumpPage"
              placeholder="页"
              class="jumper-input"
            />
            <span class="jumper-text">页</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 表格 -->
    <div class="table-section">
      <a-table
        :columns="columns"
        :data-source="data"
        :pagination="false"
        @change="doTableChange"
        class="data-table"
        :row-key="(record: API.UserVO) => record.id?.toString() || ''"
        :style="{ textAlign: 'center' }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'userAvatar'">
            <div class="avatar-cell">
              <a-avatar v-if="record.userAvatar" :src="record.userAvatar" :size="40" />
              <a-avatar v-else :size="40" class="default-avatar">
                {{ record.userName ? record.userName.charAt(0).toUpperCase() : 'U' }}
              </a-avatar>
            </div>
          </template>
          <template v-else-if="column.dataIndex === 'userRole'">
            <div class="role-cell">
              <a-tag v-if="record.userRole === 'admin'" color="green" class="role-tag">管理员</a-tag>
              <a-tag v-else color="blue" class="role-tag">普通用户</a-tag>
            </div>
          </template>
          <template v-else-if="column.dataIndex === 'createTime'">
            <span class="time-cell">{{ dayjs(record.createTime).format('YYYY-MM-DD HH:mm:ss') }}</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-button danger @click="doDelete(record.id)" class="delete-btn">删除</a-button>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>
<script lang="ts" setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { deleteUser, listUserVoByPage } from '@/api/userController.ts'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'

const columns = [
  {
    title: 'id',
    dataIndex: 'id',
  },
  {
    title: '账号',
    dataIndex: 'userAccount',
  },
  {
    title: '用户名',
    dataIndex: 'userName',
  },
  {
    title: '头像',
    dataIndex: 'userAvatar',
  },
  {
    title: '简介',
    dataIndex: 'userProfile',
  },
  {
    title: '用户角色',
    dataIndex: 'userRole',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
  },
  {
    title: '操作',
    key: 'action',
  },
]

// 展示的数据
const data = ref<API.UserVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.UserQueryRequest>({
  pageNum: 1,
  pageSize: 10,
})

// 获取数据
const fetchData = async () => {
  const res = await listUserVoByPage({
    ...searchParams,
  })
  if (res.data.data) {
    data.value = res.data.data.records ?? []
    total.value = res.data.data.totalRow ?? 0
  } else {
    message.error('获取数据失败，' + res.data.message)
  }
}

// 分页参数
const pagination = computed(() => {
  return {
    current: searchParams.pageNum || 1,
    pageSize: searchParams.pageSize || 10,
    total: total.value,
    showSizeChanger: true,
    showTotal: (total: number) => `共 ${total} 条`,
  }
})

// 表格分页变化时的操作
const doTableChange = (page: { current: number; pageSize: number }) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

// 搜索数据
const doSearch = () => {
  // 重置页码
  searchParams.pageNum = 1
  fetchData()
}

// 删除数据
const doDelete = async (id: number) => {
  if (!id) {
    return
  }
  const res = await deleteUser({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    // 刷新数据
    fetchData()
  } else {
    message.error('删除失败')
  }
}

// 快速跳转页码
const jumpPage = ref<string>('')

// 处理每页条数变化
const handlePageSizeChange = (pageSize: number) => {
  searchParams.pageSize = pageSize
  searchParams.pageNum = 1
  fetchData()
}

// 处理快速跳转
const handleJumpPage = () => {
  const page = parseInt(jumpPage.value)
  const pageSize = searchParams.pageSize || 10
  if (page && page > 0 && page <= Math.ceil(total.value / pageSize)) {
    searchParams.pageNum = page
    fetchData()
    jumpPage.value = ''
  }
}

// 处理上一页
const handlePrevPage = () => {
  if (searchParams.pageNum && searchParams.pageNum > 1) {
    searchParams.pageNum--
    fetchData()
  }
}

// 处理下一页
const handleNextPage = () => {
  const pageSize = searchParams.pageSize || 10
  const maxPage = Math.ceil(total.value / pageSize)
  if (searchParams.pageNum && searchParams.pageNum < maxPage) {
    searchParams.pageNum++
    fetchData()
  }
}

// 处理页码变化
const handlePageChange = (page: number) => {
  searchParams.pageNum = page
  fetchData()
}

// 获取页码数组
const getPageNumbers = () => {
  const pageSize = searchParams.pageSize || 10
  const totalPages = Math.ceil(total.value / pageSize)
  const currentPage = searchParams.pageNum || 1
  
  const pages: number[] = []
  const maxVisible = 5
  
  if (totalPages <= maxVisible) {
    for (let i = 1; i <= totalPages; i++) {
      pages.push(i)
    }
  } else {
    if (currentPage <= 3) {
      for (let i = 1; i <= 5; i++) {
        pages.push(i)
      }
    } else if (currentPage >= totalPages - 2) {
      for (let i = totalPages - 4; i <= totalPages; i++) {
        pages.push(i)
      }
    } else {
      for (let i = currentPage - 2; i <= currentPage + 2; i++) {
        pages.push(i)
      }
    }
  }
  
  return pages
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
#userManagePage {
  padding: 24px;
  background: white;
  margin-top: 16px;
}

.search-section {
  margin-bottom: 16px;
  padding: 16px;
  background: #f5f5f5;
  border-radius: 4px;
}

.search-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  gap: 24px;
  flex-wrap: nowrap;
}

.search-form {
  flex: 0 0 auto;
  display: flex;
  flex-wrap: nowrap;
  gap: 8px;
  align-items: center;
  min-width: 0;
}

.search-form .ant-form-item {
  margin-bottom: 0;
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.search-input .ant-input {
  width: 140px;
}

.search-btn .ant-btn {
  width: 70px;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
  white-space: nowrap;
  min-width: 0;
  flex: 1;
  justify-content: flex-end;
}

.total-count {
  color: #fff;
  font-size: 14px;
  font-weight: 500;
}

.pagination-nav {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-btn {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-btn:hover:not(:disabled) {
  border-color: #1890ff !important;
  color: #1890ff !important;
}

.nav-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-numbers {
  display: flex;
  align-items: center;
  gap: 4px;
}

.page-btn {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.page-btn:hover {
  border-color: #1890ff !important;
  color: #1890ff !important;
}

.page-btn.active {
  background: #1890ff !important;
  border-color: #1890ff !important;
  color: #fff !important;
}

.page-size-select {
  width: 90px;
}

.page-size-select :deep(.ant-select-selector) {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
}

.page-size-select :deep(.ant-select-selection-item) {
  color: #fff !important;
}

.page-size-select :deep(.ant-select-arrow) {
  color: #fff !important;
}

.quick-jumper {
  display: flex;
  align-items: center;
  gap: 6px;
}

.jumper-label {
  color: #fff;
  font-size: 14px;
  white-space: nowrap;
}

.jumper-input {
  width: 60px;
}

.jumper-input :deep(.ant-input) {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
}

.jumper-input :deep(.ant-input::placeholder) {
  color: #999 !important;
}

.jumper-input :deep(.ant-input:focus) {
  border-color: #1890ff !important;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2) !important;
}

.jumper-text {
  color: #fff;
  font-size: 14px;
  white-space: nowrap;
}

.table-section {
  padding: 16px;
  background: #f5f5f5;
  border-radius: 4px;
}

.data-table .ant-table-thead > tr > th {
  background: #f0f0f0;
  font-weight: bold;
  color: #333;
  text-align: center !important;
}

.data-table .ant-table-thead > tr > th .ant-table-column-title {
  text-align: center !important;
  justify-content: center !important;
  display: flex !important;
  align-items: center !important;
}

.data-table .ant-table-thead > tr > th .ant-table-column-sorters {
  justify-content: center !important;
  display: flex !important;
  align-items: center !important;
}

.data-table .ant-table-thead > tr > th .ant-table-column-sorter {
  margin-left: auto !important;
  margin-right: auto !important;
}

.data-table .ant-table-thead > tr > th .ant-table-column-title > div {
  text-align: center !important;
  width: 100% !important;
}

.data-table .ant-table-tbody > tr > td {
  vertical-align: middle;
  text-align: center !important;
}

.data-table .ant-table-tbody > tr > td .ant-table-cell {
  text-align: center !important;
  justify-content: center !important;
}

/* 全局表格居中样式 */
.data-table .ant-table {
  text-align: center;
}

.data-table .ant-table-thead > tr > th,
.data-table .ant-table-tbody > tr > td {
  text-align: center !important;
}

.data-table .ant-table-thead > tr > th > *,
.data-table .ant-table-tbody > tr > td > * {
  text-align: center !important;
  justify-content: center !important;
}

.avatar-cell {
  display: flex;
  align-items: center;
  justify-content: center;
}

.default-avatar {
  background-color: #1890ff;
}

.role-cell {
  display: flex;
  align-items: center;
  justify-content: center;
}

.role-tag {
  font-size: 14px;
}

.time-cell {
  font-size: 14px;
  color: #555;
}

.delete-btn {
  margin-left: 0;
}
</style>
