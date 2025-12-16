<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <!-- 统计卡片 -->
      <el-col :span="6" v-for="stat in stats" :key="stat.title">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: stat.color }">
              <el-icon><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-title">{{ stat.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <!-- 最近知识 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近知识</span>
              <el-button type="text" @click="$router.push('/layout/knowledge')">查看更多</el-button>
            </div>
          </template>
          <el-table :data="recentKnowledge" style="width: 100%">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="category" label="分类" width="100" />
            <el-table-column prop="createTime" label="创建时间" width="120" />
          </el-table>
        </el-card>
      </el-col>

      <!-- 快速问答 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>快速问答</span>
              <el-button type="text" @click="$router.push('/chat')">开始对话</el-button>
            </div>
          </template>
          <div class="quick-qa">
            <div class="qa-input">
              <el-input
                v-model="quickQuestion"
                placeholder="有什么问题尽管问..."
                @keyup.enter="handleQuickQuestion"
              >
                <template #append>
                  <el-button type="primary" @click="handleQuickQuestion">提问</el-button>
                </template>
              </el-input>
            </div>
            <div class="qa-suggestions">
              <el-tag
                v-for="suggestion in qaSuggestions"
                :key="suggestion"
                class="suggestion-tag"
                @click="selectSuggestion(suggestion)"
              >
                {{ suggestion }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <!-- 知识分类分布 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>知识分类分布</span>
          </template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 最近活动 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近活动</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="activity in recentActivities"
              :key="activity.id"
              :timestamp="activity.time"
              :type="activity.type"
            >
              {{ activity.content }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'

const router = useRouter()
const categoryChartRef = ref<HTMLElement>()
const quickQuestion = ref('')

// 统计数据
const stats = ref([
  {
    title: '知识总数',
    value: '1,234',
    icon: 'Document',
    color: '#409eff'
  },
  {
    title: '今日新增',
    value: '23',
    icon: 'Plus',
    color: '#67c23a'
  },
  {
    title: '今日对话',
    value: '15',
    icon: 'ChatDotRound',
    color: '#e6a23c'
  },
  {
    title: '知识分类',
    value: '8',
    icon: 'Folder',
    color: '#f56c6c'
  }
])

// 最近知识
const recentKnowledge = ref([
  {
    title: 'Spring Boot 微服务架构设计',
    category: '技术文档',
    createTime: '2024-01-15'
  },
  {
    title: 'Vue3 组合式API最佳实践',
    category: '前端开发',
    createTime: '2024-01-14'
  },
  {
    title: 'MySQL 性能优化指南',
    category: '数据库',
    createTime: '2024-01-13'
  }
])

// 问答建议
const qaSuggestions = ref([
  '什么是微服务架构？',
  '如何优化数据库性能？',
  'Vue3有哪些新特性？',
  'Spring Boot如何配置？',
  '如何设计RESTful API？',
  '什么是容器化部署？'
])

// 最近活动
const recentActivities = ref([
  {
    id: 1,
    content: '上传了新知识：Spring Boot 微服务架构设计',
    time: '2024-01-15 14:30',
    type: 'primary'
  },
  {
    id: 2,
    content: '完成了知识分类',
    time: '2024-01-15 14:25',
    type: 'success'
  },
  {
    id: 3,
    content: '用户登录系统',
    time: '2024-01-15 14:20',
    type: 'info'
  },
  {
    id: 4,
    content: '完成了知识同步',
    time: '2024-01-15 14:15',
    type: 'warning'
  }
])

// 处理快速问答
const handleQuickQuestion = () => {
  if (quickQuestion.value.trim()) {
    router.push({
      path: '/chat',
      query: { question: quickQuestion.value }
    })
  }
}

// 选择建议问题
const selectSuggestion = (suggestion: string) => {
  quickQuestion.value = suggestion
  handleQuickQuestion()
}

// 初始化图表
const initChart = () => {
  if (!categoryChartRef.value) return
  
  const chart = echarts.init(categoryChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '知识分类',
        type: 'pie',
        radius: '50%',
        data: [
          { value: 335, name: '技术文档' },
          { value: 310, name: '学习笔记' },
          { value: 234, name: '项目资料' },
          { value: 135, name: '个人收藏' },
          { value: 1548, name: '其他' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  
  chart.setOption(option)
  
  // 响应式调整
  window.addEventListener('resize', () => {
    chart.resize()
  })
}

onMounted(() => {
  nextTick(() => {
    initChart()
  })
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;
        
        .el-icon {
          font-size: 24px;
          color: white;
        }
      }
      
      .stat-info {
        .stat-value {
          font-size: 24px;
          font-weight: 600;
          color: var(--el-text-color-primary);
          margin-bottom: 4px;
        }
        
        .stat-title {
          font-size: 14px;
          color: var(--el-text-color-secondary);
        }
      }
    }
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .quick-qa {
    .qa-input {
      margin-bottom: 16px;
    }
    
    .qa-suggestions {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      
      .suggestion-tag {
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          background-color: var(--el-color-primary);
          color: white;
        }
      }
    }
  }
  
  .chart-container {
    height: 300px;
  }
}
</style>
