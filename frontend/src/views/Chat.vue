<template>
  <div class="chat-page">
    <!-- 聊天工具栏 -->
    <div class="chat-toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="startNewChat" class="new-chat-btn">
          <el-icon><Plus /></el-icon>
          新对话
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-select v-model="selectedModel" placeholder="选择模型" size="small">
          <el-option
            v-for="model in availableModels"
            :key="model.value"
            :label="model.label"
            :value="model.value"
          />
        </el-select>
      </div>
    </div>

    <!-- 对话区域 -->
    <div class="chat-container">
      <!-- 欢迎界面 -->
      <div v-if="messages.length === 1" class="welcome-section">
        <div class="welcome-avatar">
          <div class="avatar-circle">
            <div class="avatar-eyes">
              <div class="eye"></div>
              <div class="eye"></div>
            </div>
            <div class="avatar-mouth"></div>
          </div>
        </div>
        <h2>欢迎使用AI知识助手</h2>
        <p>我是您的智能知识助手，可以帮助您查找、分析和理解知识库中的内容。</p>
        <div class="quick-questions">
          <h3>您可以问我：</h3>
          <div class="question-tags">
            <el-tag 
              v-for="question in quickQuestions" 
              :key="question"
              @click="askQuickQuestion(question)"
              class="question-tag"
            >
              {{ question }}
            </el-tag>
          </div>
        </div>
      </div>

      <!-- 消息列表 -->
      <div class="messages-container" ref="messagesContainer">
        <div 
          v-for="message in messages" 
          :key="message.id" 
          class="message"
          :class="message.type"
        >
          <div class="message-avatar">
            <el-avatar v-if="message.type === 'user'">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div v-else class="ai-avatar">
              <div class="ai-avatar-circle">
                <div class="ai-eyes">
                  <div class="eye"></div>
                  <div class="eye"></div>
                </div>
                <div class="ai-mouth"></div>
              </div>
            </div>
          </div>
          
          <div class="message-content">
            <div class="message-text">
              <div v-if="message.type === 'assistant' && message.showCursor" class="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
              <div v-else-if="message.content" class="message-text-content">
                {{ message.content }}
              </div>
            </div>
            
            <!-- 来源信息 -->
            <div v-if="message.sources && message.sources.length > 0" class="message-sources">
              <div class="sources-header">
                <el-icon><Document /></el-icon>
                <span>知识来源</span>
              </div>
              <div class="sources-list">
                <div 
                  v-for="source in message.sources" 
                  :key="source.id"
                  class="source-item"
                  @click="viewSource(source)"
                >
                  <div class="source-title">{{ source.title }}</div>
                  <div class="source-snippet">{{ source.snippet }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-container">
        <div class="input-wrapper">
          <el-input
            v-model="inputMessage"
            placeholder="请输入您的问题..."
            @keyup.enter="sendMessage"
            :disabled="isSending"
            class="message-input"
            size="large"
          >
            <template #suffix>
              <el-button 
                type="primary" 
                @click="sendMessage"
                :loading="isSending"
                :disabled="!inputMessage.trim()"
                class="send-button"
              >
                <el-icon><ArrowUp /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>
        <div class="input-tips">
          <span>按 Enter 发送，Shift + Enter 换行</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getChatSessions, createChatSession } from '@/api/chat'
import type { ChatSession } from '@/api/chat'
import request from '@/utils/request'


// 响应式数据
const isSending = ref(false)
const isTyping = ref(false)
const inputMessage = ref('')
const messagesContainer = ref<HTMLElement>()
const selectedModel = ref('qwen-turbo')
const currentSessionId = ref<string | null>(null)
const chatSessions = ref<ChatSession[]>([])

// 可用模型列表
const availableModels = ref([
  { label: '通义千问-Turbo', value: 'qwen-turbo' },
  { label: '通义千问-Plus', value: 'qwen-plus' },
  { label: '通义千问-Max', value: 'qwen-max' },
  { label: 'GPT-3.5 Turbo', value: 'gpt-3.5-turbo' },
  { label: 'GPT-4', value: 'gpt-4' }
])

// 快速问题
const quickQuestions = ref([
  '什么是人工智能？',
  '如何学习编程？',
  '推荐一些好书',
  '解释一下机器学习'
])

// 消息类型定义
interface Message {
  id: number
  type: 'user' | 'assistant'
  content: string | null
  expanded?: boolean
  showCursor?: boolean
  sources?: Array<{
    id: string
    title: string
    snippet: string
    url?: string
  }> | null
}

// 消息列表
const messages = ref<Message[]>([
  {
    id: 1,
    type: 'assistant',
    content: '您好！我是您的AI知识助手，可以帮助您查找、分析和理解知识库中的内容。请问有什么可以帮助您的吗？',
    sources: null
  }
])

// 方法
const startNewChat = () => {
  messages.value = [
    {
      id: 1,
      type: 'assistant',
      content: '您好！我是您的AI知识助手，可以帮助您查找、分析和理解知识库中的内容。请问有什么可以帮助您的吗？',
      sources: null
    }
  ]
  currentSessionId.value = null
  ElMessage.success('开始新对话')
}

// 加载会话列表
const loadChatSessions = async () => {
  try {
    const response = await getChatSessions()
    chatSessions.value = response.data
  } catch (error) {
    console.error('加载会话列表失败:', error)
  }
}

const askQuickQuestion = (question: string) => {
  inputMessage.value = question
  sendMessage()
}

const sendMessage = async () => {
  if (!inputMessage.value.trim()) return

  const userMessage: Message = {
    id: Date.now(),
    type: 'user',
    content: inputMessage.value
  }

  messages.value.push(userMessage)
  const question = inputMessage.value
  inputMessage.value = ''
  
  // 滚动到底部
  await nextTick()
  scrollToBottom()

  // 显示输入中状态
  isTyping.value = true
  isSending.value = true

  // 创建AI消息占位符
  const assistantMessage: Message = {
    id: Date.now() + 1,
    type: 'assistant',
    content: '',
    sources: null
  }
  messages.value.push(assistantMessage)

  try {
    // 如果是新对话，创建会话
    if (!currentSessionId.value) {
      const sessionResponse = await createChatSession({
        title: question.length > 20 ? question.substring(0, 20) + '...' : question,
        model: selectedModel.value
      })
      currentSessionId.value = sessionResponse.data.id
    }

    // 使用普通HTTP请求
    await sendHttpMessage(question, assistantMessage)
    
  } catch (error: any) {
    ElMessage.error(error.message || '发送失败，请重试')
    isTyping.value = false
    isSending.value = false
    // 确保消息内容不为null
    assistantMessage.content = assistantMessage.content || '抱歉，处理您的请求时出现了错误。'
  }
}

// 发送普通HTTP消息
const sendHttpMessage = async (question: string, assistantMessage: Message) => {
  try {
    isSending.value = true
    
    const response = await request.post('/chat/message', {
      content: question,
      type: 'user',
      model: selectedModel.value,
      sessionId: currentSessionId.value || undefined
    })
    
    console.log('HTTP响应:', response)
    
    if (response.data && response.data.content) {
      assistantMessage.content = response.data.content || ''
      assistantMessage.sources = response.data.sources
      
      console.log('更新消息内容:', assistantMessage.content)
      
      // 更新消息列表中的消息
      const messageIndex = messages.value.findIndex(msg => msg.id === assistantMessage.id)
      if (messageIndex !== -1) {
        messages.value[messageIndex] = { ...assistantMessage }
      }
      
      // 滚动到底部
      await nextTick()
      scrollToBottom()
    } else {
      console.error('响应错误:', response.data)
      ElMessage.error('请求失败')
    }
  } catch (error: any) {
    console.error('HTTP请求失败:', error)
    ElMessage.error('请求失败，请重试')
    // 确保消息内容不为null
    assistantMessage.content = assistantMessage.content || '抱歉，处理您的请求时出现了错误。'
  } finally {
    isSending.value = false
    isTyping.value = false
    assistantMessage.showCursor = false
    
    // 更新会话列表
    await loadChatSessions()
  }
}

const viewSource = (source: any) => {
  ElMessage.info(`查看知识: ${source.title}`)
  // 实际应该跳转到知识详情页面
}

// 滚动到底部
const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

onMounted(() => {
  loadChatSessions()
})
</script>

<style lang="scss" scoped>
.chat-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.chat-toolbar {
  background: white;
  border-bottom: 1px solid #e0e0e0;
  padding: 12px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .toolbar-left {
    .new-chat-btn {
      font-weight: 500;
    }
  }
  
  .toolbar-right {
    .el-select {
      width: 200px;
    }
  }
}

.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  .welcome-section {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-align: center;
    padding: 40px 20px;
    
    .welcome-avatar {
      margin-bottom: 30px;
      
      .avatar-circle {
        width: 80px;
        height: 80px;
        border-radius: 50%;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        display: flex;
        align-items: center;
        justify-content: center;
        position: relative;
        animation: float 3s ease-in-out infinite;
        
        .avatar-eyes {
          display: flex;
          gap: 8px;
          margin-bottom: 8px;
          
          .eye {
            width: 8px;
            height: 8px;
            background: white;
            border-radius: 50%;
            animation: blink 2s infinite;
          }
        }
        
        .avatar-mouth {
          width: 20px;
          height: 10px;
          border: 2px solid white;
          border-top: none;
          border-radius: 0 0 20px 20px;
        }
      }
    }
    
    h2 {
      color: #333;
      margin-bottom: 16px;
      font-size: 28px;
      font-weight: 600;
    }
    
    p {
      color: #666;
      font-size: 16px;
      margin-bottom: 30px;
      max-width: 500px;
      line-height: 1.6;
    }
    
    .quick-questions {
      h3 {
        color: #333;
        margin-bottom: 16px;
        font-size: 18px;
        font-weight: 500;
      }
      
      .question-tags {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        justify-content: center;
        
        .question-tag {
          cursor: pointer;
          transition: all 0.3s ease;
          
          &:hover {
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
          }
        }
      }
    }
  }
  
  .messages-container {
    flex: 1;
    overflow-y: auto;
    padding: 20px;
    
    .message {
      display: flex;
      margin-bottom: 20px;
      gap: 12px;
      
      &.user {
        flex-direction: row-reverse;
        
        .message-content {
          background: #667eea;
          color: white;
          border-radius: 18px 18px 4px 18px;
        }
      }
      
      &.assistant {
        .message-content {
          background: white;
          color: #333;
          border-radius: 18px 18px 18px 4px;
          border: 1px solid #e0e0e0;
        }
      }
      
      .message-avatar {
        flex-shrink: 0;
        
        .ai-avatar {
          width: 32px;
          height: 32px;
          
          .ai-avatar-circle {
            width: 100%;
            height: 100%;
            border-radius: 50%;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            display: flex;
            align-items: center;
            justify-content: center;
            position: relative;
            
            .ai-eyes {
              display: flex;
              gap: 4px;
              margin-bottom: 4px;
              
              .eye {
                width: 4px;
                height: 4px;
                background: white;
                border-radius: 50%;
              }
            }
            
            .ai-mouth {
              width: 10px;
              height: 5px;
              border: 1px solid white;
              border-top: none;
              border-radius: 0 0 10px 10px;
            }
          }
        }
      }
      
      .message-content {
        max-width: 70%;
        padding: 12px 16px;
        
        .message-text {
          .message-text-content {
            line-height: 1.6;
            word-wrap: break-word;
          }
          
          .typing-indicator {
            display: flex;
            gap: 4px;
            
            span {
              width: 6px;
              height: 6px;
              background: #999;
              border-radius: 50%;
              animation: typing 1.4s infinite;
              
              &:nth-child(2) {
                animation-delay: 0.2s;
              }
              
              &:nth-child(3) {
                animation-delay: 0.4s;
              }
            }
          }
        }
        
        .message-sources {
          margin-top: 12px;
          padding-top: 12px;
          border-top: 1px solid rgba(0, 0, 0, 0.1);
          
          .sources-header {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 12px;
            color: #666;
            margin-bottom: 8px;
          }
          
          .sources-list {
            .source-item {
              padding: 8px 12px;
              background: rgba(0, 0, 0, 0.05);
              border-radius: 8px;
              margin-bottom: 8px;
              cursor: pointer;
              transition: background 0.3s ease;
              
              &:hover {
                background: rgba(0, 0, 0, 0.1);
              }
              
              &:last-child {
                margin-bottom: 0;
              }
              
              .source-title {
                font-weight: 500;
                font-size: 14px;
                margin-bottom: 4px;
              }
              
              .source-snippet {
                font-size: 12px;
                color: #666;
                line-height: 1.4;
              }
            }
          }
        }
      }
    }
  }
  
  .input-container {
    background: white;
    border-top: 1px solid #e0e0e0;
    padding: 20px;
    
    .input-wrapper {
      .message-input {
        .send-button {
          border-radius: 50%;
          width: 36px;
          height: 36px;
          display: flex;
          align-items: center;
          justify-content: center;
        }
      }
    }
    
    .input-tips {
      text-align: center;
      margin-top: 8px;
      font-size: 12px;
      color: #999;
    }
  }
}

// 动画
@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
}

@keyframes blink {
  0%, 90%, 100% { opacity: 1; }
  95% { opacity: 0; }
}

@keyframes typing {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-10px); }
}
</style>