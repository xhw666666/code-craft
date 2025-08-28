<script setup lang="ts">
import BasicLayout from '@/layouts/BasicLayout.vue'
</script>

<template>
  <BasicLayout />
</template>

<style>
/* 全局样式优化 */
* {
  box-sizing: border-box;
}

html {
  scroll-behavior: smooth;
  overflow-x: hidden;
}

body {
  margin: 0;
  padding: 0;
  font-family:
    -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 'Oxygen', 'Ubuntu', 'Cantarell',
    'Fira Sans', 'Droid Sans', 'Helvetica Neue', 'Inter', 'SF Pro Display', sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  overflow-x: hidden;
  line-height: 1.6;
  color: #1e293b;
  background: #f8fafc;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: rgba(79, 70, 229, 0.3);
  border-radius: 4px;
  transition: background 0.3s ease;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(79, 70, 229, 0.5);
}

/* 全局链接样式 */
a {
  color: #4f46e5;
  text-decoration: none;
  transition: color 0.3s ease;
}

a:hover {
  color: #7c3aed;
}

/* 全局按钮样式优化 */
.ant-btn {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.ant-btn:hover {
  transform: translateY(-1px);
}

/* 全局输入框样式优化 */
.ant-input,
.ant-input-affix-wrapper,
.ant-select-selector {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.ant-input:focus,
.ant-input-affix-wrapper-focused,
.ant-select-focused .ant-select-selector {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

/* 全局卡片样式优化 */
.ant-card {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.ant-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

/* 全局模态框样式优化 */
.ant-modal-content {
  border-radius: 16px;
  overflow: hidden;
}

.ant-modal-header {
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

/* 全局分页样式优化 */
.ant-pagination-item {
  border-radius: 6px;
  transition: all 0.3s ease;
}

.ant-pagination-item:hover {
  border-color: #4f46e5;
}

.ant-pagination-item-active {
  background: #4f46e5;
  border-color: #4f46e5;
}

/* 全局加载状态样式 */
.ant-spin-dot-item {
  background-color: #4f46e5;
}

/* 全局消息提示样式 */
.ant-message-notice-content {
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

/* 全局通知样式 */
.ant-notification-notice {
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

/* 全局下拉菜单样式 */
.ant-dropdown-menu {
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(20px);
}

/* 全局表格样式 */
.ant-table {
  border-radius: 8px;
  overflow: hidden;
}

.ant-table-thead > tr > th {
  background: rgba(79, 70, 229, 0.05);
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

/* 全局表单样式 */
.ant-form-item-label > label {
  font-weight: 500;
  color: #374151;
}

/* 全局标签样式 */
.ant-tag {
  border-radius: 6px;
  font-weight: 500;
}

/* 全局进度条样式 */
.ant-progress-bg {
  background: linear-gradient(90deg, #4f46e5, #7c3aed);
}

/* 全局徽章样式 */
.ant-badge-count {
  background: linear-gradient(135deg, #ef4444, #f97316);
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.3);
}

/* 全局空状态样式 */
.ant-empty-description {
  color: #64748b;
}

/* 全局结果页样式 */
.ant-result-title {
  color: #1e293b;
  font-weight: 600;
}

.ant-result-subtitle {
  color: #64748b;
}

/* 全局描述列表样式 */
.ant-descriptions-item-label {
  font-weight: 500;
  color: #374151;
}

.ant-descriptions-item-content {
  color: #1e293b;
}

/* 全局时间选择器样式 */
.ant-picker {
  border-radius: 8px;
}

.ant-picker-focused {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

/* 全局上传组件样式 */
.ant-upload {
  border-radius: 8px;
}

.ant-upload-drag {
  border-radius: 8px;
}

/* 全局树形控件样式 */
.ant-tree {
  background: transparent;
}

.ant-tree-node-content-wrapper {
  border-radius: 4px;
}

/* 全局步骤条样式 */
.ant-steps-item-process .ant-steps-item-icon {
  background: #4f46e5;
  border-color: #4f46e5;
}

.ant-steps-item-finish .ant-steps-item-icon {
  background: #10b981;
  border-color: #10b981;
}

/* 全局面包屑样式 */
.ant-breadcrumb-link {
  color: #64748b;
}

.ant-breadcrumb-link:hover {
  color: #4f46e5;
}

/* 全局锚点样式 */
.ant-anchor-link-title {
  color: #64748b;
}

.ant-anchor-link-active .ant-anchor-link-title {
  color: #4f46e5;
}

/* 全局标签页样式 */
.ant-tabs-tab {
  border-radius: 6px 6px 0 0;
}

.ant-tabs-tab-active {
  background: rgba(79, 70, 229, 0.05);
}

/* 全局折叠面板样式 */
.ant-collapse {
  border-radius: 8px;
  overflow: hidden;
}

.ant-collapse-header {
  font-weight: 500;
}

/* 全局手风琴样式 */
.ant-collapse-item {
  border-radius: 8px;
  margin-bottom: 8px;
}

/* 全局滑块样式 */
.ant-slider-track {
  background: linear-gradient(90deg, #4f46e5, #7c3aed);
}

.ant-slider-handle {
  border-color: #4f46e5;
}

/* 全局开关样式 */
.ant-switch-checked {
  background: #4f46e5;
}

/* 全局单选框样式 */
.ant-radio-checked .ant-radio-inner {
  border-color: #4f46e5;
}

.ant-radio-checked .ant-radio-inner::after {
  background: #4f46e5;
}

/* 全局复选框样式 */
.ant-checkbox-checked .ant-checkbox-inner {
  background: #4f46e5;
  border-color: #4f46e5;
}

/* 全局选择器样式 */
.ant-select-item-option-selected:not(.ant-select-item-option-disabled) {
  background: rgba(79, 70, 229, 0.1);
}

.ant-select-item-option-active:not(.ant-select-item-option-disabled) {
  background: rgba(79, 70, 229, 0.05);
}

/* 全局日期选择器样式 */
.ant-picker-cell-in-view {
  color: #1e293b;
}

.ant-picker-cell-selected .ant-picker-cell-inner {
  background: #4f46e5;
}

/* 全局时间选择器样式 */
.ant-picker-time-panel-column {
  background: rgba(255, 255, 255, 0.95);
}

.ant-picker-time-panel-cell {
  color: #1e293b;
}

.ant-picker-time-panel-cell-selected {
  background: rgba(79, 70, 229, 0.1);
  color: #4f46e5;
}

/* 全局级联选择器样式 */
.ant-cascader-menu {
  border-radius: 8px;
}

.ant-cascader-menu-item-active {
  background: rgba(79, 70, 229, 0.1);
  color: #4f46e5;
}

/* 全局穿梭框样式 */
.ant-transfer-list {
  border-radius: 8px;
}

.ant-transfer-list-header {
  background: rgba(79, 70, 229, 0.05);
}

/* 全局评分组件样式 */
.ant-rate-star {
  color: #e5e7eb;
}

.ant-rate-star-full {
  color: #fbbf24;
}

/* 全局数字输入框样式 */
.ant-input-number {
  border-radius: 8px;
}

.ant-input-number-focused {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

/* 全局文本域样式 */
.ant-input-textarea {
  border-radius: 8px;
}

.ant-input-textarea:focus {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

/* 全局密码输入框样式 */
.ant-input-password {
  border-radius: 8px;
}

.ant-input-password:focus {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

/* 全局搜索框样式 */
.ant-input-search {
  border-radius: 8px;
}

.ant-input-search .ant-input:focus {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

/* 全局头像样式 */
.ant-avatar {
  border: 2px solid rgba(255, 255, 255, 0.8);
}

/* 全局徽章样式 */
.ant-badge {
  font-size: 12px;
}

/* 全局标签样式 */
.ant-tag {
  margin: 2px;
}

/* 全局进度条样式 */
.ant-progress {
  margin: 8px 0;
}

/* 全局统计数值样式 */
.ant-statistic-title {
  color: #64748b;
  font-size: 14px;
}

.ant-statistic-content {
  color: #1e293b;
  font-weight: 600;
}

/* 全局时间样式 */
.ant-time-picker {
  border-radius: 8px;
}

.ant-time-picker-focused {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

/* 全局颜色选择器样式 */
.ant-color-picker {
  border-radius: 8px;
}

.ant-color-picker-focused {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

/* 全局图片样式 */
.ant-image {
  border-radius: 8px;
  overflow: hidden;
}

/* 全局轮播图样式 */
.ant-carousel .slick-dots li button {
  background: rgba(79, 70, 229, 0.3);
}

.ant-carousel .slick-dots li.slick-active button {
  background: #4f46e5;
}

/* 全局抽屉样式 */
.ant-drawer-content {
  border-radius: 16px 0 0 16px;
}

.ant-drawer-header {
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

/* 全局气泡确认框样式 */
.ant-popover {
  border-radius: 8px;
}

.ant-popover-inner {
  border-radius: 8px;
}

/* 全局工具提示样式 */
.ant-tooltip {
  border-radius: 6px;
}

.ant-tooltip-inner {
  border-radius: 6px;
}

/* 全局消息样式 */
.ant-message {
  border-radius: 8px;
}

.ant-message-notice-content {
  border-radius: 8px;
}

/* 全局通知样式 */
.ant-notification {
  border-radius: 8px;
}

.ant-notification-notice {
  border-radius: 8px;
}

/* 全局加载样式 */
.ant-spin {
  color: #4f46e5;
}

.ant-spin-dot-item {
  background-color: #4f46e5;
}

/* 全局骨架屏样式 */
.ant-skeleton-element {
  border-radius: 8px;
}

.ant-skeleton-button {
  border-radius: 8px;
}

.ant-skeleton-input {
  border-radius: 8px;
}

.ant-skeleton-avatar {
  border-radius: 8px;
}

/* 全局评论样式 */
.ant-comment {
  border-radius: 8px;
}

.ant-comment-content-detail {
  color: #1e293b;
}

/* 全局列表样式 */
.ant-list {
  border-radius: 8px;
}

.ant-list-item {
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

/* 全局时间轴样式 */
.ant-timeline-item-head {
  border-color: #4f46e5;
}

.ant-timeline-item-head-blue {
  border-color: #4f46e5;
  background: #4f46e5;
}

/* 全局日历样式 */
.ant-picker-calendar {
  border-radius: 8px;
}

.ant-picker-calendar-date {
  border-radius: 4px;
}

.ant-picker-calendar-date-selected {
  background: rgba(79, 70, 229, 0.1);
}

/* 全局菜单样式 */
.ant-menu {
  border-radius: 8px;
}

.ant-menu-item {
  border-radius: 6px;
  margin: 2px 8px;
}

.ant-menu-item-selected {
  background: rgba(79, 70, 229, 0.1);
  color: #4f46e5;
}

.ant-menu-item:hover {
  background: rgba(79, 70, 229, 0.05);
}

/* 全局页头样式 */
.ant-page-header {
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20px);
}

.ant-page-header-heading-title {
  color: #1e293b;
  font-weight: 600;
}

/* 全局分割线样式 */
.ant-divider {
  border-color: rgba(0, 0, 0, 0.06);
}

/* 全局空间样式 */
.ant-space {
  gap: 8px;
}

/* 全局行样式 */
.ant-row {
  margin: 0 -8px;
}

.ant-col {
  padding: 0 8px;
}

/* 全局栅格样式 */
.ant-col {
  border-radius: 4px;
}

/* 全局响应式工具类 */
@media (max-width: 768px) {
  .ant-col {
    margin-bottom: 16px;
  }
  
  .ant-space {
    gap: 4px;
  }
}

/* 全局动画类 */
.fade-in {
  animation: fadeIn 0.5s ease-in-out;
}

.slide-up {
  animation: slideUp 0.5s ease-out;
}

.scale-in {
  animation: scaleIn 0.3s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideUp {
  from {
    transform: translateY(20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

@keyframes scaleIn {
  from {
    transform: scale(0.9);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

/* 全局工具类 */
.text-gradient {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.bg-glass {
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.shadow-soft {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.shadow-medium {
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.shadow-strong {
  box-shadow: 0 16px 50px rgba(0, 0, 0, 0.16);
}

.border-gradient {
  border: 2px solid;
  border-image: linear-gradient(135deg, #4f46e5, #7c3aed) 1;
}

.rounded-xl {
  border-radius: 16px;
}

.rounded-2xl {
  border-radius: 20px;
}

.rounded-3xl {
  border-radius: 24px;
}
</style>
