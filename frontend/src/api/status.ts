import request from '@/utils/request'

/**
 * 知识处理状态API
 */
export interface KnowledgeStatus {
  knowledgeId: number
  userId: number
  status: string
  currentStep: string
  progress: number
  result?: string
  errorMessage?: string
  updateTime: string
  estimatedCompletionTime?: string
}

/**
 * 获取知识处理状态
 */
export function getKnowledgeStatus(knowledgeId: number): Promise<KnowledgeStatus> {
  return request.get(`/knowledge/status/${knowledgeId}`)
}

/**
 * 批量获取知识处理状态
 */
export function getBatchKnowledgeStatus(knowledgeIds: number[]): Promise<KnowledgeStatus[]> {
  return request.post('/knowledge/status/batch', knowledgeIds)
}
