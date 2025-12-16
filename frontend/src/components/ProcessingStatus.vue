<template>
  <div class="processing-status">
    <div v-if="status" class="status-card">
      <!-- 状态标题 -->
      <div class="status-header">
        <h3>处理状态</h3>
        <el-tag :type="getStatusType(status.status)">
          {{ getStatusText(status.status) }}
        </el-tag>
      </div>

      <!-- 进度条 -->
      <div class="progress-section">
        <el-progress 
          :percentage="status.progress" 
          :status="getProgressStatus(status.status)"
          :show-text="true"
        />
        <p class="current-step">{{ status.currentStep }}</p>
      </div>

      <!-- 详细信息 -->
      <div class="status-details">
        <div class="detail-item">
          <span class="label">更新时间：</span>
          <span class="value">{{ formatTime(status.updateTime) }}</span>
        </div>
        
        <div v-if="status.estimatedCompletionTime" class="detail-item">
          <span class="label">预计完成：</span>
          <span class="value">{{ formatTime(status.estimatedCompletionTime) }}</span>
        </div>

        <div v-if="status.result" class="detail-item">
          <span class="label">处理结果：</span>
          <span class="value">{{ status.result }}</span>
        </div>

        <div v-if="status.errorMessage" class="detail-item error">
          <span class="label">错误信息：</span>
          <span class="value">{{ status.errorMessage }}</span>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="actions">
        <el-button 
          v-if="status.status === 'PROCESSING'" 
          @click="refreshStatus"
          :loading="refreshing"
        >
          刷新状态
        </el-button>
        
        <el-button 
          v-if="status.status === 'COMPLETED'" 
          type="primary"
          @click="viewResult"
        >
          查看结果
        </el-button>
        
        <el-button 
          v-if="status.status === 'FAILED'" 
          type="danger"
          @click="retryProcessing"
        >
          重试处理
        </el-button>
      </div>
    </div>

    <!-- 无状态信息 -->
    <div v-else class="no-status">
      <el-empty description="暂无处理状态信息" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useStatusStore } from '@/stores/status'
import { ElMessage } from 'element-plus'

interface Props {
  knowledgeId: number
}

const props = defineProps<Props>()
const statusStore = useStatusStore()

const refreshing = ref(false)

// 获取状态
const status = computed(() => statusStore.getStatus(props.knowledgeId))

// 获取状态类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'PROCESSING': return 'warning'
    case 'COMPLETED': return 'success'
    case 'FAILED': return 'danger'
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  switch (status) {
    case 'PROCESSING': return '处理中'
    case 'COMPLETED': return '已完成'
    case 'FAILED': return '处理失败'
    case 'PENDING': return '等待处理'
    default: return '未知状态'
  }
}

// 获取进度条状态
const getProgressStatus = (status: string) => {
  switch (status) {
    case 'PROCESSING': return undefined
    case 'COMPLETED': return 'success'
    case 'FAILED': return 'exception'
    default: return undefined
  }
}

// 格式化时间
const formatTime = (timeStr: string) => {
  return new Date(timeStr).toLocaleString('zh-CN')
}

// 刷新状态
const refreshStatus = async () => {
  refreshing.value = true
  try {
    await statusStore.updateStatus(props.knowledgeId)
    ElMessage.success('状态已刷新')
  } catch (error) {
    ElMessage.error('刷新状态失败')
  } finally {
    refreshing.value = false
  }
}

// 查看结果
const viewResult = () => {
  // 跳转到知识详情页面
  // router.push(`/knowledge/${props.knowledgeId}`)
  ElMessage.info('跳转到知识详情页面')
}

// 重试处理
const retryProcessing = () => {
  // 重新发送处理请求
  ElMessage.info('重新发送处理请求')
}

// 组件挂载时开始轮询
onMounted(() => {
  if (props.knowledgeId) {
    statusStore.startPolling([props.knowledgeId])
  }
})

// 组件卸载时停止轮询
onUnmounted(() => {
  statusStore.stopPolling()
})
</script>

<style scoped>
.processing-status {
  padding: 20px;
}

.status-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  background: #fff;
}

.status-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.status-header h3 {
  margin: 0;
  color: #303133;
}

.progress-section {
  margin-bottom: 20px;
}

.current-step {
  margin-top: 10px;
  color: #606266;
  font-size: 14px;
}

.status-details {
  margin-bottom: 20px;
}

.detail-item {
  display: flex;
  margin-bottom: 8px;
  font-size: 14px;
}

.detail-item.error {
  color: #f56c6c;
}

.label {
  font-weight: 500;
  color: #606266;
  min-width: 80px;
}

.value {
  color: #303133;
}

.actions {
  display: flex;
  gap: 10px;
}

.no-status {
  text-align: center;
  padding: 40px;
}
</style>
