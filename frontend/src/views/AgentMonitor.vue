<template>
  <div class="agent-monitor-page">
    <el-row :gutter="20">
      <!-- Agent状态概览 -->
      <el-col :span="24">
        <el-card class="overview-card">
          <template #header>
            <div class="card-header">
              <span>多Agent协同系统监控</span>
              <div class="header-actions">
                <el-button type="primary" @click="refreshAllAgents">刷新状态</el-button>
                <el-button type="success" @click="startSystemTest">系统测试</el-button>
              </div>
            </div>
          </template>
          
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="stat-card">
                <div class="stat-number">{{ systemStats.totalAgents }}</div>
                <div class="stat-label">总Agent数</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-card">
                <div class="stat-number">{{ systemStats.onlineAgents }}</div>
                <div class="stat-label">在线Agent</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-card">
                <div class="stat-number">{{ systemStats.totalTasks }}</div>
                <div class="stat-label">总任务数</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-card">
                <div class="stat-number">{{ systemStats.avgSuccessRate }}%</div>
                <div class="stat-label">平均成功率</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- Agent详细状态 -->
      <el-col :span="12">
        <el-card title="Agent详细状态">
          <div v-for="agent in agentList" :key="agent.id" class="agent-detail">
            <div class="agent-header">
              <div class="agent-info">
                <h4>{{ agent.name }}</h4>
                <el-tag :type="getAgentStatusType(agent.status)">
                  {{ agent.status }}
                </el-tag>
              </div>
              <div class="agent-actions">
                <el-button size="small" @click="viewAgentDetails(agent)">详情</el-button>
                <el-button size="small" @click="restartAgent(agent)">重启</el-button>
              </div>
            </div>
            
            <div class="agent-metrics">
              <div class="metric-item">
                <span class="metric-label">成功率:</span>
                <el-progress 
                  :percentage="agent.successRate" 
                  :status="agent.successRate > 90 ? 'success' : agent.successRate > 70 ? 'warning' : 'exception'"
                  :show-text="false"
                />
                <span class="metric-value">{{ agent.successRate }}%</span>
              </div>
              
              <div class="metric-item">
                <span class="metric-label">处理任务:</span>
                <span class="metric-value">{{ agent.totalTasks }}</span>
              </div>
              
              <div class="metric-item">
                <span class="metric-label">响应时间:</span>
                <span class="metric-value">{{ agent.responseTime }}ms</span>
              </div>
              
              <div class="metric-item">
                <span class="metric-label">最后活跃:</span>
                <span class="metric-value">{{ agent.lastActive }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 处理流程监控 -->
      <el-col :span="12">
        <el-card title="处理流程监控">
          <el-steps :active="currentProcessStep" direction="vertical">
            <el-step 
              v-for="(step, index) in processSteps" 
              :key="index"
              :title="step.title" 
              :description="step.description"
              :status="step.status"
            />
          </el-steps>
          
          <div v-if="currentTask" class="current-task">
            <h4>当前任务</h4>
            <p><strong>任务ID:</strong> {{ currentTask.id }}</p>
            <p><strong>任务类型:</strong> {{ currentTask.type }}</p>
            <p><strong>开始时间:</strong> {{ currentTask.startTime }}</p>
            <p><strong>处理进度:</strong></p>
            <el-progress :percentage="currentTask.progress" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 实时日志 -->
      <el-col :span="24">
        <el-card title="实时日志">
          <div class="log-controls">
            <el-button size="small" @click="clearLogs">清空日志</el-button>
            <el-button size="small" @click="toggleAutoScroll">
              {{ autoScroll ? '停止自动滚动' : '开启自动滚动' }}
            </el-button>
            <el-select v-model="logLevel" size="small" style="width: 120px; margin-left: 10px;">
              <el-option label="全部" value="ALL" />
              <el-option label="INFO" value="INFO" />
              <el-option label="WARN" value="WARN" />
              <el-option label="ERROR" value="ERROR" />
            </el-select>
          </div>
          
          <div class="log-container" ref="logContainer">
            <div 
              v-for="log in filteredLogs" 
              :key="log.id" 
              class="log-item"
              :class="log.level.toLowerCase()"
            >
              <span class="log-time">{{ log.time }}</span>
              <span class="log-level">{{ log.level }}</span>
              <span class="log-agent">{{ log.agent }}</span>
              <span class="log-message">{{ log.message }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Agent详情对话框 -->
    <el-dialog
      v-model="showAgentDetail"
      :title="selectedAgent?.name + ' - 详细信息'"
      width="600px"
    >
      <div v-if="selectedAgent" class="agent-detail-dialog">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="Agent ID">{{ selectedAgent.id }}</el-descriptions-item>
          <el-descriptions-item label="Agent名称">{{ selectedAgent.name }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ selectedAgent.status }}</el-descriptions-item>
          <el-descriptions-item label="成功率">{{ selectedAgent.successRate }}%</el-descriptions-item>
          <el-descriptions-item label="总任务数">{{ selectedAgent.totalTasks }}</el-descriptions-item>
          <el-descriptions-item label="响应时间">{{ selectedAgent.responseTime }}ms</el-descriptions-item>
          <el-descriptions-item label="最后活跃">{{ selectedAgent.lastActive }}</el-descriptions-item>
          <el-descriptions-item label="支持任务类型">
            <el-tag v-for="taskType in selectedAgent.supportedTasks" :key="taskType" size="small">
              {{ taskType }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
        
        <div class="agent-capabilities">
          <h4>能力描述</h4>
          <p>{{ selectedAgent.description }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="showAgentDetail = false">关闭</el-button>
        <el-button type="primary" @click="restartAgent(selectedAgent)">重启Agent</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 响应式数据
const agentList = ref([
  {
    id: 1,
    name: 'DocumentParserAgent',
    status: '在线',
    successRate: 95,
    totalTasks: 120,
    responseTime: 150,
    lastActive: '2分钟前',
    supportedTasks: ['文档解析', '格式转换'],
    description: '负责解析各种格式的文档，提取文本内容和元数据'
  },
  {
    id: 2,
    name: 'ClassificationAgent',
    status: '在线',
    successRate: 92,
    totalTasks: 115,
    responseTime: 200,
    lastActive: '1分钟前',
    supportedTasks: ['智能分类', '标签生成'],
    description: '基于通义千问进行智能分类和标签生成'
  },
  {
    id: 3,
    name: 'EmbeddingAgent',
    status: '在线',
    successRate: 98,
    totalTasks: 130,
    responseTime: 300,
    lastActive: '30秒前',
    supportedTasks: ['向量化', '相似度计算'],
    description: '使用通义千问embedding进行文本向量化处理'
  },
  {
    id: 4,
    name: 'RAGAgent',
    status: '忙碌',
    successRate: 90,
    totalTasks: 85,
    responseTime: 500,
    lastActive: '正在处理',
    supportedTasks: ['智能问答', '知识检索'],
    description: '基于RAG的智能问答和知识检索'
  }
])

const systemStats = ref({
  totalAgents: 4,
  onlineAgents: 4,
  totalTasks: 450,
  avgSuccessRate: 94
})

const processSteps = ref([
  { title: '文档上传', description: '用户上传文档文件', status: 'success' },
  { title: '文档解析', description: 'DocumentParserAgent解析文档', status: 'success' },
  { title: '智能分类', description: 'ClassificationAgent进行分类', status: 'success' },
  { title: '向量化', description: 'EmbeddingAgent生成向量', status: 'process' },
  { title: '索引构建', description: '构建向量索引', status: 'wait' }
])

const currentProcessStep = ref(3)
const currentTask = ref({
  id: 'task_20241201_001',
  type: '文档处理',
  startTime: '10:30:15',
  progress: 75
})

const agentLogs = ref([
  { id: 1, time: '10:30:15', level: 'INFO', agent: 'DocumentParserAgent', message: '开始处理文档: test.pdf' },
  { id: 2, time: '10:30:16', level: 'INFO', agent: 'ClassificationAgent', message: '完成智能分类，分类: 技术文档' },
  { id: 3, time: '10:30:17', level: 'INFO', agent: 'EmbeddingAgent', message: '开始向量化处理' },
  { id: 4, time: '10:30:18', level: 'WARN', agent: 'RAGAgent', message: '处理时间较长，请稍候' },
  { id: 5, time: '10:30:19', level: 'INFO', agent: 'System', message: '系统运行正常' }
])

const showAgentDetail = ref(false)
const selectedAgent = ref(null)
const logLevel = ref('ALL')
const autoScroll = ref(true)
const logContainer = ref()

// 计算属性
const filteredLogs = computed(() => {
  if (logLevel.value === 'ALL') {
    return agentLogs.value
  }
  return agentLogs.value.filter(log => log.level === logLevel.value)
})

// 方法
const getAgentStatusType = (status: string) => {
  switch (status) {
    case '在线': return 'success'
    case '忙碌': return 'warning'
    case '离线': return 'danger'
    default: return 'info'
  }
}

const refreshAllAgents = () => {
  // 模拟刷新Agent状态
  agentList.value.forEach(agent => {
    agent.successRate = Math.floor(Math.random() * 20) + 80
    agent.totalTasks += Math.floor(Math.random() * 5)
    agent.responseTime = Math.floor(Math.random() * 200) + 100
  })
  
  addLog('INFO', 'System', 'Agent状态已刷新')
  ElMessage.success('Agent状态已刷新')
}

const startSystemTest = async () => {
  try {
    await ElMessageBox.confirm('确定要开始系统测试吗？', '系统测试', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    addLog('INFO', 'System', '开始系统测试')
    
    // 模拟系统测试
    for (let i = 0; i < agentList.value.length; i++) {
      const agent = agentList.value[i]
      agent.status = '忙碌'
      
      addLog('INFO', agent.name, '开始测试')
      
      await new Promise(resolve => setTimeout(resolve, 1000))
      
      agent.status = '在线'
      addLog('INFO', agent.name, '测试完成')
    }
    
    addLog('INFO', 'System', '系统测试完成')
    ElMessage.success('系统测试完成')
    
  } catch {
    // 用户取消
  }
}

const viewAgentDetails = (agent: any) => {
  selectedAgent.value = agent
  showAgentDetail.value = true
}

const restartAgent = async (agent: any) => {
  try {
    await ElMessageBox.confirm(`确定要重启 ${agent.name} 吗？`, '重启Agent', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    agent.status = '忙碌'
    addLog('INFO', agent.name, '正在重启...')
    
    // 模拟重启过程
    setTimeout(() => {
      agent.status = '在线'
      agent.totalTasks += 1
      addLog('INFO', agent.name, '重启完成')
      ElMessage.success(`${agent.name} 重启成功`)
    }, 2000)
    
  } catch {
    // 用户取消
  }
}

const addLog = (level: string, agent: string, message: string) => {
  const newLog = {
    id: agentLogs.value.length + 1,
    time: new Date().toLocaleTimeString(),
    level,
    agent,
    message
  }
  agentLogs.value.push(newLog)
  
  if (autoScroll.value) {
    nextTick(() => {
      if (logContainer.value) {
        logContainer.value.scrollTop = logContainer.value.scrollHeight
      }
    })
  }
}

const clearLogs = () => {
  agentLogs.value = []
  ElMessage.success('日志已清空')
}

const toggleAutoScroll = () => {
  autoScroll.value = !autoScroll.value
}

// 模拟实时日志
let logInterval: any = null

onMounted(() => {
  // 启动实时日志模拟
  logInterval = setInterval(() => {
    const agents = ['DocumentParserAgent', 'ClassificationAgent', 'EmbeddingAgent', 'RAGAgent']
    const messages = [
      '处理新任务',
      '任务完成',
      '状态检查',
      '性能监控'
    ]
    const levels = ['INFO', 'INFO', 'INFO', 'WARN']
    
    const randomAgent = agents[Math.floor(Math.random() * agents.length)]
    const randomMessage = messages[Math.floor(Math.random() * messages.length)]
    const randomLevel = levels[Math.floor(Math.random() * levels.length)]
    
    addLog(randomLevel, randomAgent, randomMessage)
  }, 3000)
})

onUnmounted(() => {
  if (logInterval) {
    clearInterval(logInterval)
  }
})
</script>

<style lang="scss" scoped>
.agent-monitor-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .overview-card {
    .stat-card {
      text-align: center;
      padding: 20px;
      background: #f8f9fa;
      border-radius: 8px;
      
      .stat-number {
        font-size: 32px;
        font-weight: bold;
        color: #409eff;
        margin-bottom: 8px;
      }
      
      .stat-label {
        font-size: 14px;
        color: #666;
      }
    }
  }
  
  .agent-detail {
    margin-bottom: 20px;
    padding: 15px;
    border: 1px solid #e4e7ed;
    border-radius: 8px;
    
    .agent-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;
      
      .agent-info {
        h4 {
          margin: 0 0 5px 0;
          font-size: 16px;
        }
      }
    }
    
    .agent-metrics {
      .metric-item {
        display: flex;
        align-items: center;
        margin-bottom: 10px;
        
        .metric-label {
          width: 80px;
          font-size: 12px;
          color: #666;
        }
        
        .metric-value {
          margin-left: 10px;
          font-size: 12px;
          color: #333;
        }
        
        .el-progress {
          flex: 1;
          margin: 0 10px;
        }
      }
    }
  }
  
  .current-task {
    margin-top: 20px;
    padding: 15px;
    background: #f8f9fa;
    border-radius: 8px;
    
    h4 {
      margin: 0 0 15px 0;
      color: #409eff;
    }
    
    p {
      margin: 5px 0;
      font-size: 14px;
    }
  }
  
  .log-controls {
    margin-bottom: 15px;
    display: flex;
    align-items: center;
  }
  
  .log-container {
    max-height: 400px;
    overflow-y: auto;
    background: #1e1e1e;
    color: #fff;
    padding: 10px;
    border-radius: 4px;
    font-family: 'Courier New', monospace;
    
    .log-item {
      display: flex;
      align-items: center;
      padding: 2px 0;
      font-size: 12px;
      
      .log-time {
        color: #888;
        margin-right: 10px;
        min-width: 80px;
      }
      
      .log-level {
        margin-right: 10px;
        padding: 2px 6px;
        border-radius: 3px;
        font-size: 10px;
        font-weight: bold;
        
        &.info {
          background: #409eff;
          color: #fff;
        }
        
        &.warn {
          background: #e6a23c;
          color: #fff;
        }
        
        &.error {
          background: #f56c6c;
          color: #fff;
        }
      }
      
      .log-agent {
        color: #67c23a;
        margin-right: 10px;
        min-width: 120px;
      }
      
      .log-message {
        flex: 1;
        color: #fff;
      }
    }
  }
  
  .agent-detail-dialog {
    .agent-capabilities {
      margin-top: 20px;
      
      h4 {
        margin: 0 0 10px 0;
        color: #409eff;
      }
      
      p {
        margin: 0;
        line-height: 1.6;
        color: #666;
      }
    }
  }
}
</style>