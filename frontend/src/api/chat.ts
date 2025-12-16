import request from '@/utils/request'

// 问答请求接口
export interface ChatRequest {
  content: string
  type: string
  model: string
  sessionId?: string
  knowledgeBaseId?: string
}

// 问答响应接口
export interface ChatResponse {
  id: string
  content: string
  sources?: Array<{
    id: string
    title: string
    snippet: string
    url?: string
  }>
  model: string
  timestamp: string
}

// 会话接口
export interface ChatSession {
  id: string
  title: string
  messageCount: number
  lastMessage: string
  createTime: string
  updateTime: string
  model: string
}

// 发送消息
export const sendMessage = (data: ChatRequest) => {
  return request.post<ChatResponse>('/chat/message', data)
}

// 获取会话列表
export const getChatSessions = () => {
  return request.get<ChatSession[]>('/chat/sessions')
}

// 获取会话详情
export const getChatSession = (sessionId: string) => {
  return request.get<{
    session: ChatSession
    messages: Array<{
      id: string
      type: 'user' | 'assistant'
      content: string
      timestamp: string
      sources?: Array<{
        id: string
        title: string
        snippet: string
        url?: string
      }>
    }>
  }>(`/chat/sessions/${sessionId}`)
}

// 创建新会话
export const createChatSession = (data: { title: string; model: string }) => {
  return request.post<ChatSession>('/chat/sessions', data)
}

// 删除会话
export const deleteChatSession = (sessionId: string) => {
  return request.delete(`/chat/sessions/${sessionId}`)
}

// 更新会话标题
export const updateChatSession = (sessionId: string, data: { title: string }) => {
  return request.put(`/chat/sessions/${sessionId}`, data)
}
