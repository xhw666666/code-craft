<template>
  <div id="appManagePage">
    <!-- 搜索表单 -->
    <div class="search-section">
      <div class="search-row">
        <a-form layout="inline" :model="searchParams" @finish="doSearch" class="search-form">
          <a-form-item label="应用名称">
            <a-input v-model:value="searchParams.appName" placeholder="输入应用名称" class="search-input" />
          </a-form-item>
          <a-form-item label="创建者">
            <a-input v-model:value="searchParams.userId" placeholder="输入用户ID" class="search-input" />
          </a-form-item>
          <a-form-item label="生成类型">
            <a-select
              v-model:value="searchParams.codeGenType"
              placeholder="选择生成类型"
              class="search-select"
            >
              <a-select-option value="">全部</a-select-option>
              <a-select-option
                v-for="option in CODE_GEN_TYPE_OPTIONS"
                :key="option.value"
                :value="option.value"
              >
                {{ option.label }}
              </a-select-option>
            </a-select>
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

    <!-- 统计信息 -->
    <div class="stats-section">
      <div class="stats-card">
        <div class="stats-item">
          <span class="stats-label">总应用数：</span>
          <span class="stats-value">{{ total }}</span>
        </div>
        <div class="stats-item">
          <span class="stats-label">精选应用：</span>
          <span class="stats-value featured-count">{{ featuredCount }}</span>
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
        :scroll="{ x: 1310 }"
        class="data-table"
        :row-key="(record: API.AppVO) => record.id?.toString() || ''"
        :row-class-name="getRowClassName"
        :style="{ textAlign: 'center' }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'cover'">
            <div class="cover-cell">
              <a-image v-if="record.cover" :src="record.cover" :width="80" :height="60" />
              <div v-else class="no-cover">无封面</div>
            </div>
          </template>
          <template v-else-if="column.dataIndex === 'appName'">
            <div class="app-name-cell" :class="{ 'featured-app-name': record.priority === 99 }">
              <span class="app-name-text">{{ record.appName }}</span>
              <span v-if="record.priority === 99" class="featured-indicator">🔥</span>
            </div>
          </template>
          <template v-else-if="column.dataIndex === 'initPrompt'">
            <a-tooltip :title="record.initPrompt">
              <div class="prompt-text">{{ record.initPrompt }}</div>
            </a-tooltip>
          </template>
          <template v-else-if="column.dataIndex === 'codeGenType'">
            <span class="type-cell">{{ formatCodeGenType(record.codeGenType) }}</span>
          </template>
          <template v-else-if="column.dataIndex === 'priority'">
            <div class="priority-cell">
              <div v-if="record.priority === 99" class="featured-badge">
                <span class="featured-icon">⭐</span>
                <span class="featured-text">精选</span>
              </div>
              <div v-else class="normal-priority">
                <span class="priority-dash">—</span>
              </div>
            </div>
          </template>
          <template v-else-if="column.dataIndex === 'deployedTime'">
            <span v-if="record.deployedTime" class="time-cell">
              {{ formatTime(record.deployedTime) }}
            </span>
            <span v-else class="text-gray">未部署</span>
          </template>
          <template v-else-if="column.dataIndex === 'createTime'">
            <span class="time-cell">{{ formatTime(record.createTime) }}</span>
          </template>
          <template v-else-if="column.dataIndex === 'user'">
            <div class="user-cell">
              <UserInfo :user="record.user" size="small" />
            </div>
          </template>
          <template v-else-if="column.key === 'action'">
            <div class="action-cell">
              <a-space>
                <a-button 
                  type="primary" 
                  size="small" 
                  @click="editApp(record)" 
                  :class="{ 'edit-btn-featured': record.priority === 99 }"
                  class="action-btn"
                >
                  编辑
                </a-button>
                <a-button
                  :type="record.priority === 99 ? 'primary' : 'default'"
                  size="small"
                  @click="toggleFeatured(record)"
                  :class="{ 'unfeature-btn': record.priority === 99, 'feature-btn': record.priority !== 99 }"
                  class="action-btn"
                >
                  {{ record.priority === 99 ? '取消精选' : '精选' }}
                </a-button>
                <a-popconfirm title="确定要删除这个应用吗？" @confirm="deleteApp(record.id)">
                  <a-button danger size="small" class="action-btn">删除</a-button>
                </a-popconfirm>
              </a-space>
            </div>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { listAppVoByPageByAdmin, deleteAppByAdmin, updateAppByAdmin } from '@/api/appController'
import { CODE_GEN_TYPE_OPTIONS, formatCodeGenType } from '@/utils/codeGenTypes'
import { formatTime } from '@/utils/time'
import UserInfo from '@/components/UserInfo.vue'

const router = useRouter()

const columns = [
  {
    title: 'ID',
    dataIndex: 'id',
    width: 120,
    fixed: 'left',
    align: 'center',
  },
  {
    title: '应用名称',
    dataIndex: 'appName',
    width: 140,
    align: 'center',
  },
  {
    title: '封面',
    dataIndex: 'cover',
    width: 90,
    align: 'center',
  },
  {
    title: '初始提示词',
    dataIndex: 'initPrompt',
    width: 180,
    align: 'center',
  },
  {
    title: '生成类型',
    dataIndex: 'codeGenType',
    width: 110,
    align: 'center',
  },
  {
    title: '优先级',
    dataIndex: 'priority',
    width: 80,
    align: 'center',
  },
  {
    title: '部署时间',
    dataIndex: 'deployedTime',
    width: 140,
    align: 'center',
  },
  {
    title: '创建者',
    dataIndex: 'user',
    width: 110,
    align: 'center',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 140,
    align: 'center',
  },
  {
    title: '操作',
    key: 'action',
    width: 180,
    fixed: 'right',
    align: 'center',
  },
]

// 数据
const data = ref<API.AppVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.AppQueryRequest>({
  pageNum: 1,
  pageSize: 10,
})

// 获取数据
const fetchData = async () => {
  try {
    const res = await listAppVoByPageByAdmin({
      ...searchParams,
    })
    if (res.data.data) {
      data.value = res.data.data.records ?? []
      total.value = res.data.data.totalRow ?? 0
    } else {
      message.error('获取数据失败，' + res.data.message)
    }
  } catch (error) {
    console.error('获取数据失败：', error)
    message.error('获取数据失败')
  }
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
})

// 分页参数
const pagination = computed(() => {
  return {
    current: searchParams.pageNum ?? 1,
    pageSize: searchParams.pageSize ?? 10,
    total: total.value,
    showSizeChanger: true,
    showQuickJumper: true,
    showTotal: (total: number) => `共 ${total} 条`,
    position: ['bottomCenter'],
  }
})

// 表格变化处理
const doTableChange = (page: { current: number; pageSize: number }) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

// 搜索
const doSearch = () => {
  // 重置页码
  searchParams.pageNum = 1
  fetchData()
}

// 编辑应用
const editApp = (app: API.AppVO) => {
  router.push(`/app/edit/${app.id}`)
}

// 切换精选状态
const toggleFeatured = async (app: API.AppVO) => {
  if (!app.id) return

  const newPriority = app.priority === 99 ? 0 : 99

  try {
    const res = await updateAppByAdmin({
      id: app.id,
      priority: newPriority,
    })

    if (res.data.code === 0) {
      message.success(newPriority === 99 ? '已设为精选' : '已取消精选')
      // 刷新数据
      fetchData()
    } else {
      message.error('操作失败：' + res.data.message)
    }
  } catch (error) {
    console.error('操作失败：', error)
    message.error('操作失败')
  }
}

// 删除应用
const deleteApp = async (id: number | undefined) => {
  if (!id) return

  try {
    const res = await deleteAppByAdmin({ id })
    if (res.data.code === 0) {
      message.success('删除成功')
      // 刷新数据
      fetchData()
    } else {
      message.error('删除失败：' + res.data.message)
    }
  } catch (error) {
    console.error('删除失败：', error)
    message.error('删除失败')
  }
}

// 获取行类名
const getRowClassName = (record: API.AppVO) => {
  if (record.priority === 99) {
    return 'featured-row'
  }
  return ''
}

// 计算精选应用数量
const featuredCount = computed(() => {
  return data.value.filter(app => app.priority === 99).length
})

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
</script>

<style scoped>
#appManagePage {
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

.search-form .ant-form-item {
  margin-bottom: 0;
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.search-input .ant-input {
  width: 160px;
}

.search-select .ant-select {
  width: 120px;
}

.search-btn .ant-btn {
  width: 80px;
}

.search-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  gap: 32px;
  flex-wrap: nowrap;
}

.search-form {
  flex: 0 1 auto;
  display: flex;
  flex-wrap: nowrap;
  gap: 12px;
  align-items: center;
  min-width: 0;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
  white-space: nowrap;
  min-width: 0;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 16px;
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
  width: 80px;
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
  gap: 8px;
}

.jumper-label {
  color: #fff;
  font-size: 14px;
}

.jumper-input {
  width: 50px;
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
}

.stats-section {
  margin-bottom: 16px;
}

.stats-card {
  display: flex;
  gap: 24px;
  padding: 16px;
  background: linear-gradient(135deg, #2a2a2a 0%, #1a1a1a 100%);
  border-radius: 8px;
  border: 1px solid #404040;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.stats-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stats-label {
  font-size: 14px;
  color: #6c757d;
  font-weight: 500;
}

.stats-value {
  font-size: 18px;
  font-weight: bold;
  color: #495057;
}

.featured-count {
  color: #d48806;
  text-shadow: 0 1px 2px rgba(255, 193, 7, 0.2);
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

.cover-cell {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 60px;
}

.no-cover {
  width: 80px;
  height: 60px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 12px;
  border-radius: 4px;
}

.prompt-text {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.type-cell {
  color: #1890ff;
  font-weight: bold;
}

.priority-cell {
  display: flex;
  align-items: center;
}

.normal-priority {
  display: flex;
  align-items: center;
  justify-content: center;
}

.priority-dash {
  color: #d9d9d9;
  font-size: 16px;
  font-weight: normal;
}

.priority-value {
  margin-left: 8px;
  font-weight: bold;
  color: #333;
}

.priority-tag {
  margin-right: 8px;
}

.time-cell {
  color: #555;
}

.text-gray {
  color: #999;
}

.unfeature-btn {
  background: linear-gradient(135deg, #ff4d4f 0%, #cf1322 100%) !important;
  border-color: #ff4d4f !important;
  color: white !important;
  font-weight: bold;
  box-shadow: 0 2px 4px rgba(255, 77, 79, 0.3);
  transition: all 0.3s ease;
}

.unfeature-btn:hover {
  background: linear-gradient(135deg, #cf1322 0%, #a8071a 100%) !important;
  border-color: #cf1322 !important;
  box-shadow: 0 4px 8px rgba(255, 77, 79, 0.4);
  transform: translateY(-1px);
}

.feature-btn {
  background: linear-gradient(135deg, #52c41a 0%, #389e0d 100%) !important;
  border-color: #52c41a !important;
  color: white !important;
  font-weight: bold;
  box-shadow: 0 2px 4px rgba(82, 196, 26, 0.3);
  transition: all 0.3s ease;
}

.feature-btn:hover {
  background: linear-gradient(135deg, #389e0d 0%, #237804 100%) !important;
  border-color: #389e0d !important;
  box-shadow: 0 4px 8px rgba(82, 196, 26, 0.4);
  transform: translateY(-1px);
}

.edit-btn-featured {
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%) !important;
  border-color: #1890ff !important;
  color: white !important;
  font-weight: bold;
  box-shadow: 0 2px 4px rgba(24, 144, 255, 0.3);
  transition: all 0.3s ease;
}

.edit-btn-featured:hover {
  background: linear-gradient(135deg, #096dd9 0%, #0050b3 100%) !important;
  border-color: #096dd9 !important;
  box-shadow: 0 4px 8px rgba(24, 144, 255, 0.4);
  transform: translateY(-1px);
}

.action-cell {
  display: flex;
  justify-content: flex-end;
}

.action-btn {
  margin-left: 8px;
}

.user-cell {
  display: flex;
  align-items: center;
}

.featured-row {
  background: linear-gradient(135deg, #fffbe6 0%, #fff7d6 100%); /* 渐变背景 */
  border: 2px solid #ffd666; /* 更粗的边框 */
  box-shadow: 0 4px 12px rgba(255, 193, 7, 0.3); /* 更强的阴影效果 */
  font-weight: 500; /* 适中的字体粗细 */
  position: relative;
  transition: all 0.3s ease;
}

.featured-row:hover {
  box-shadow: 0 6px 16px rgba(255, 193, 7, 0.4);
  transform: translateY(-1px);
}

.featured-row::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: linear-gradient(180deg, #ffd666 0%, #ffc107 100%);
}

.featured-badge {
  display: inline-flex;
  align-items: center;
  background: linear-gradient(135deg, #ffd666 0%, #ffc107 100%);
  color: #8b4513;
  padding: 4px 8px;
  border-radius: 12px;
  font-weight: bold;
  font-size: 12px;
  box-shadow: 0 2px 4px rgba(255, 193, 7, 0.3);
  animation: pulse 2s infinite;
}

.featured-icon {
  margin-right: 4px;
  font-size: 14px;
}

.featured-text {
  font-weight: bold;
  text-shadow: 0 1px 2px rgba(255, 255, 255, 0.5);
}

@keyframes pulse {
  0% {
    box-shadow: 0 2px 4px rgba(255, 193, 7, 0.3);
  }
  50% {
    box-shadow: 0 2px 8px rgba(255, 193, 7, 0.6);
  }
  100% {
    box-shadow: 0 2px 4px rgba(255, 193, 7, 0.3);
  }
}

.app-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.featured-app-name {
  position: relative;
}

.featured-app-name .app-name-text {
  color: #d48806;
  font-weight: bold;
  text-shadow: 0 1px 2px rgba(255, 193, 7, 0.2);
}

.featured-indicator {
  font-size: 16px;
  animation: bounce 1s infinite;
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-3px);
  }
  60% {
    transform: translateY(-2px);
  }
}

/* 分页样式 */
.data-table .ant-pagination {
  text-align: center;
  margin-top: 16px;
}

.data-table .ant-pagination .ant-pagination-total-text {
  text-align: center !important;
  color: #fff;
  font-weight: 500;
}

.data-table .ant-pagination .ant-pagination-options {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  border-radius: 4px;
}

.data-table .ant-pagination .ant-pagination-options .ant-select {
  background: #2a2a2a !important;
  color: #fff !important;
}

.data-table .ant-pagination .ant-pagination-options .ant-select .ant-select-selector {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
}

.data-table .ant-pagination .ant-pagination-options .ant-select .ant-select-selection-item {
  color: #fff !important;
}

.data-table .ant-pagination .ant-pagination-item {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
}

.data-table .ant-pagination .ant-pagination-item:hover {
  border-color: #1890ff !important;
}

.data-table .ant-pagination .ant-pagination-item-active {
  background: #1890ff !important;
  border-color: #1890ff !important;
}

.data-table .ant-pagination .ant-pagination-prev,
.data-table .ant-pagination .ant-pagination-next {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
}

.data-table .ant-pagination .ant-pagination-prev:hover,
.data-table .ant-pagination .ant-pagination-next:hover {
  border-color: #1890ff !important;
  color: #1890ff !important;
}

/* 快速跳转输入框样式 */
.data-table .ant-pagination .ant-pagination-options-quick-jumper {
  background: #2a2a2a !important;
  color: #fff !important;
}

.data-table .ant-pagination .ant-pagination-options-quick-jumper input {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
}

.data-table .ant-pagination .ant-pagination-options-quick-jumper input:focus {
  border-color: #1890ff !important;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2) !important;
}

.data-table .ant-pagination .ant-pagination-options-quick-jumper input::placeholder {
  color: #999 !important;
}

/* 分页选项容器样式 */
.data-table .ant-pagination .ant-pagination-options {
  display: flex !important;
  align-items: center !important;
  gap: 8px !important;
}

/* 全局分页样式覆盖 */
:deep(.ant-pagination) {
  background: #2a2a2a !important;
  color: #fff !important;
  display: flex !important;
  justify-content: space-between !important;
  align-items: center !important;
  padding: 16px !important;
  border-radius: 8px !important;
  margin-top: 16px !important;
  width: 100% !important;
}

:deep(.ant-pagination .ant-pagination-options) {
  margin-left: auto !important;
  display: flex !important;
  align-items: center !important;
  gap: 16px !important;
}

:deep(.ant-pagination .ant-pagination-total-text) {
  background: #2a2a2a !important;
  color: #fff !important;
  text-align: center !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  width: 100% !important;
  font-weight: 500 !important;
}

:deep(.ant-pagination .ant-pagination-item) {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
  font-weight: 500 !important;
  font-size: 14px !important;
}

:deep(.ant-pagination .ant-pagination-item a) {
  color: #fff !important;
  font-weight: 500 !important;
  font-size: 14px !important;
}

:deep(.ant-pagination .ant-pagination-item:hover) {
  border-color: #1890ff !important;
  color: #1890ff !important;
}

:deep(.ant-pagination .ant-pagination-item-active) {
  background: #1890ff !important;
  border-color: #1890ff !important;
  color: #fff !important;
}

:deep(.ant-pagination .ant-pagination-prev),
:deep(.ant-pagination .ant-pagination-next) {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
  font-weight: 500 !important;
  font-size: 14px !important;
}

:deep(.ant-pagination .ant-pagination-prev .ant-pagination-item-link),
:deep(.ant-pagination .ant-pagination-next .ant-pagination-item-link) {
  color: #fff !important;
  font-weight: 500 !important;
  font-size: 14px !important;
}

:deep(.ant-pagination .ant-pagination-prev:hover),
:deep(.ant-pagination .ant-pagination-next:hover) {
  border-color: #1890ff !important;
  color: #1890ff !important;
}

:deep(.ant-pagination .ant-pagination-options) {
  background: #2a2a2a !important;
  color: #fff !important;
  margin-left: auto !important;
  display: flex !important;
  align-items: center !important;
  gap: 16px !important;
}

:deep(.ant-pagination .ant-pagination-options .ant-select) {
  background: #2a2a2a !important;
  color: #fff !important;
}

:deep(.ant-pagination .ant-pagination-options .ant-select .ant-select-selector) {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
}

:deep(.ant-pagination .ant-pagination-options .ant-select .ant-select-selection-item) {
  color: #fff !important;
}

:deep(.ant-pagination .ant-pagination-options-quick-jumper) {
  background: #2a2a2a !important;
  color: #fff !important;
}

:deep(.ant-pagination .ant-pagination-options-quick-jumper input) {
  background: #2a2a2a !important;
  border: 1px solid #404040 !important;
  color: #fff !important;
}

:deep(.ant-pagination .ant-pagination-options-quick-jumper input:focus) {
  border-color: #1890ff !important;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2) !important;
}

:deep(.ant-pagination .ant-pagination-options-quick-jumper input::placeholder) {
  color: #999 !important;
}

:deep(.ant-pagination .ant-pagination-options-quick-jumper span) {
  color: #fff !important;
}
</style>
