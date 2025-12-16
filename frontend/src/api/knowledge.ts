import request from '@/utils/request'

// 知识库相关API接口

/**
 * 知识库实体
 */
export interface KnowledgeBase {
  id: number
  title: string
  content: string
  summary: string
  tags: string[]
  category: string
  createTime: string
  viewCount: number
  likeCount: number
  shareCount: number
}

/**
 * 知识创建请求
 */
export interface KnowledgeCreateRequest {
  title: string
  content: string
  summary?: string
  categoryId?: number
  tags?: string[]
  author?: string
  language?: string
  sourceUrl?: string
}

/**
 * 知识更新请求
 */
export interface KnowledgeUpdateRequest {
  title?: string
  content?: string
  summary?: string
  categoryId?: number
  tags?: string[]
  author?: string
  language?: string
  sourceUrl?: string
}

/**
 * 知识查询请求
 */
export interface KnowledgeQueryRequest {
  keyword?: string
  categoryId?: number
  tags?: string[]
  startDate?: string
  endDate?: string
  sortBy?: string
  sortOrder?: 'asc' | 'desc'
}

/**
 * 多Agent协同处理结果
 */
export interface KnowledgeProcessResult {
  success: boolean
  message: string
  knowledge?: KnowledgeBase
  parseResult?: any
  classificationResult?: any
  embeddingResults?: any[]
}

/**
 * RAG问答结果
 */
export interface RAGResult {
  question: string
  answer: string
  context: string
  sources: Source[]
  confidence: string
  reasoning: string
  metadata: Record<string, any>
}

/**
 * 来源信息
 */
export interface Source {
  id: string
  title: string
  content: string
  score: number
  type: string
  metadata: Record<string, any>
}

/**
 * 知识关联
 */
export interface KnowledgeRelation {
  sourceId: number
  targetId: number
  relationType: string
  confidence: string
  reasoning: string
}

/**
 * 创建知识
 */
export function createKnowledge(data: KnowledgeCreateRequest) {
  return request.post<KnowledgeBase>('/knowledge', data)
}

/**
 * 更新知识
 */
export function updateKnowledge(id: number, data: KnowledgeUpdateRequest) {
  return request.put<KnowledgeBase>(`/knowledge/${id}`, data)
}

/**
 * 删除知识
 */
export function deleteKnowledge(id: number) {
  return request.delete(`/knowledge/${id}`)
}

/**
 * 获取知识详情
 */
export function getKnowledgeDetail(id: number) {
  return request.get<KnowledgeBase>(`/knowledge/${id}`)
}

/**
 * 分页查询知识列表
 */
export function getKnowledgeList(params: KnowledgeQueryRequest & {
  current?: number
  size?: number
}) {
  return request.get<{
    records: KnowledgeBase[]
    total: number
    current: number
    size: number
  }>('/knowledge/list', { params })
}

/**
 * 搜索知识
 */
export function searchKnowledge(keyword: string, current = 1, size = 10) {
  return request.get<{
    records: KnowledgeBase[]
    total: number
    current: number
    size: number
  }>('/knowledge/search', {
    params: { keyword, current, size }
  })
}

/**
 * 语义搜索知识
 */
export function semanticSearchKnowledge(query: string, current = 1, size = 10) {
  return request.get<{
    records: KnowledgeBase[]
    total: number
    current: number
    size: number
    sources: Source[]
  }>('/knowledge/semantic-search', {
    params: { query, current, size }
  })
}

/**
 * 获取用户知识统计
 */
export function getUserKnowledgeStats() {
  return request.get<{
    totalKnowledge: number
    totalViews: number
    totalLikes: number
    totalShares: number
    categoryStats: Array<{
      categoryId: number
      categoryName: string
      count: number
    }>
    tagStats: Array<{
      tag: string
      count: number
    }>
  }>('/knowledge/stats')
}

/**
 * 点赞知识
 */
export function likeKnowledge(id: number) {
  return request.post(`/knowledge/${id}/like`)
}

/**
 * 取消点赞
 */
export function unlikeKnowledge(id: number) {
  return request.delete(`/knowledge/${id}/like`)
}

/**
 * 分享知识
 */
export function shareKnowledge(id: number) {
  return request.post(`/knowledge/${id}/share`)
}

/**
 * 获取相关知识
 */
export function getRelatedKnowledge(id: number, limit = 5) {
  return request.get<KnowledgeBase[]>(`/knowledge/${id}/related`, {
    params: { limit }
  })
}

/**
 * 批量删除知识
 */
export function batchDeleteKnowledge(ids: number[]) {
  return request.delete('/knowledge/batch', { data: ids })
}

/**
 * 批量更新知识分类
 */
export function batchUpdateCategory(ids: number[], categoryId: number) {
  return request.put('/knowledge/batch/category', null, {
    params: { ids: ids.join(','), categoryId }
  })
}

/**
 * 多Agent协同文档上传
 */
export function uploadDocument(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<KnowledgeProcessResult>('/knowledge/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 异步多Agent协同文档上传
 */
export function uploadDocumentAsync(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<string>('/knowledge/upload/async', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 多Agent协同智能问答
 */
export function askQuestion(question: string, sourceIds?: string[]) {
  return request.post<RAGResult>('/knowledge/qa', null, {
    params: { question, sourceIds: sourceIds?.join(',') }
  })
}

/**
 * 多轮对话
 */
export function continueConversation(
  question: string, 
  conversationHistory?: string[], 
  sourceIds?: string[]
) {
  return request.post<RAGResult>('/knowledge/conversation', null, {
    params: { 
      question, 
      conversationHistory: conversationHistory?.join(','),
      sourceIds: sourceIds?.join(',')
    }
  })
}

/**
 * 批量文档处理
 */
export function batchUploadDocuments(files: File[]) {
  const formData = new FormData()
  files.forEach(file => {
    formData.append('files', file)
  })
  return request.post<KnowledgeProcessResult[]>('/knowledge/batch-upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 智能知识关联发现
 */
export function discoverRelations(knowledgeIds: number[]) {
  return request.post<KnowledgeRelation[]>('/knowledge/discover-relations', null, {
    params: { knowledgeIds: knowledgeIds.join(',') }
  })
}

/**
 * 获取Agent状态
 */
export function getAgentStatus() {
  return request.get<{
    totalAgents: number
    onlineAgents: number
    offlineAgents: number
    busyAgents: number
    totalTasks: number
    avgSuccessRate: number
  }>('/knowledge/agent-status')
}

/**
 * 获取Agent详细状态
 */
export function getAgentDetails() {
  return request.get<Array<{
    id: string
    name: string
    status: string
    successRate: number
    totalTasks: number
    responseTime: number
    lastActive: string
    supportedTasks: string[]
    description: string
  }>>('/agent-coordinator/agents')
}

/**
 * 重启Agent
 */
export function restartAgent(agentId: string) {
  return request.post(`/agent-coordinator/agents/${agentId}/restart`)
}

/**
 * 获取系统统计信息
 */
export function getSystemStats() {
  return request.get<{
    totalAgents: number
    onlineAgents: number
    offlineAgents: number
    busyAgents: number
    totalTasks: number
    avgSuccessRate: number
  }>('/agent-coordinator/stats')
}
