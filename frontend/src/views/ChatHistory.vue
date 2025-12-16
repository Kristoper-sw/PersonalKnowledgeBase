<template>
  <div class="chat-history">
    <div class="page-header">
      <h1>问答历史</h1>
      <p>查看您的历史对话记录</p>
    </div>
    
    <div class="history-content">
      <div class="search-section">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索历史对话..."
          @input="handleSearch"
          class="search-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
      
      <div class="history-list" v-loading="loading">
        <div
          v-for="session in filteredSessions"
          :key="session.id"
          class="history-item"
          @click="loadSession(session)"
        >
          <div class="session-header">
            <h3>{{ session.title }}</h3>
            <div class="session-meta">
              <span class="session-time">{{ formatTime(session.updateTime) }}</span>
              <el-tag size="small" :type="getModelType(session.model)">{{ session.model }}</el-tag>
            </div>
          </div>
          <div class="session-preview">
            <p>{{ session.lastMessage }}</p>
          </div>
          <div class="session-stats">
            <span>{{ session.messageCount }} 条消息</span>
            <span>{{ formatTime(session.createTime) }}</span>
          </div>
          <div class="session-actions">
            <el-button type="text" size="small" @click.stop="deleteSession(session)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </div>
        </div>
      </div>
      
      <div v-if="filteredSessions.length === 0" class="empty-state">
        <el-icon size="64"><ChatDotRound /></el-icon>
        <h3>暂无历史对话</h3>
        <p>开始您的第一次对话吧！</p>
        <el-button type="primary" @click="startNewChat">开始新对话</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getChatSessions, deleteChatSession } from '@/api/chat'
import type { ChatSession } from '@/api/chat'

const router = useRouter()
const searchKeyword = ref('')

const chatSessions = ref<ChatSession[]>([])
const loading = ref(false)

const filteredSessions = computed(() => {
  if (!searchKeyword.value) {
    return chatSessions.value
  }
  
  return chatSessions.value.filter(session =>
    session.title.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
    session.lastMessage.toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
})

const handleSearch = () => {
  // 搜索逻辑已在computed中处理
}

const loadSession = (session: ChatSession) => {
  ElMessage.info(`加载对话: ${session.title}`)
  router.push({
    path: '/chat',
    query: { sessionId: session.id }
  })
}

const startNewChat = () => {
  router.push('/chat')
}

// 加载会话列表
const loadChatSessions = async () => {
  try {
    loading.value = true
    const response = await getChatSessions()
    chatSessions.value = response.data
  } catch (error) {
    ElMessage.error('加载会话列表失败')
    console.error('加载会话列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 删除会话
const deleteSession = async (session: ChatSession) => {
  try {
    await deleteChatSession(session.id)
    await loadChatSessions()
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error('删除失败')
    console.error('删除会话失败:', error)
  }
}

// 格式化时间
const formatTime = (timeString: string) => {
  const date = new Date(timeString)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (days === 1) {
    return '昨天 ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (days < 7) {
    return `${days}天前`
  } else {
    return date.toLocaleDateString('zh-CN')
  }
}

// 获取模型类型
const getModelType = (model: string) => {
  const modelMap: Record<string, string> = {
    'deepseek-v3': 'primary',
    'gpt-4': 'success',
    'claude-3': 'warning',
    'gemini-pro': 'info'
  }
  return modelMap[model] || 'primary'
}

onMounted(() => {
  loadChatSessions()
})
</script>

<style lang="scss" scoped>
.chat-history {
  padding: 24px;
  max-width: 1000px;
  margin: 0 auto;
  
  .page-header {
    text-align: center;
    margin-bottom: 32px;
    
    h1 {
      font-size: 28px;
      color: #333;
      margin-bottom: 8px;
    }
    
    p {
      color: #666;
      font-size: 16px;
    }
  }
  
  .history-content {
    .search-section {
      margin-bottom: 24px;
      
      .search-input {
        max-width: 400px;
      }
    }
    
    .history-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
      
      .history-item {
        background: white;
        border: 1px solid #e5e5e5;
        border-radius: 12px;
        padding: 20px;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
          transform: translateY(-2px);
          
          .session-actions {
            opacity: 1;
          }
        }
        
        .session-header {
          display: flex;
          justify-content: space-between;
          align-items: flex-start;
          margin-bottom: 12px;
          
          h3 {
            font-size: 18px;
            color: #333;
            margin: 0;
            flex: 1;
          }
          
          .session-meta {
            display: flex;
            flex-direction: column;
            align-items: flex-end;
            gap: 8px;
            
            .session-time {
              font-size: 12px;
              color: #999;
            }
          }
        }
        
        .session-preview {
          margin-bottom: 12px;
          
          p {
            color: #666;
            line-height: 1.5;
            margin: 0;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
          }
        }
        
        .session-stats {
          display: flex;
          gap: 16px;
          font-size: 12px;
          color: #999;
        }
        
        .session-actions {
          position: absolute;
          top: 12px;
          right: 12px;
          opacity: 0;
          transition: opacity 0.3s;
        }
      }
    }
    
    .empty-state {
      text-align: center;
      padding: 60px 20px;
      
      .el-icon {
        color: #ccc;
        margin-bottom: 16px;
      }
      
      h3 {
        color: #666;
        margin-bottom: 8px;
      }
      
      p {
        color: #999;
        margin-bottom: 24px;
      }
    }
  }
}
</style>
