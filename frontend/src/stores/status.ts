import { defineStore } from 'pinia'
import { getKnowledgeStatus, getBatchKnowledgeStatus, type KnowledgeStatus } from '@/api/status'

export const useStatusStore = defineStore('status', {
  state: () => ({
    // 状态映射表：knowledgeId -> status
    statusMap: new Map<number, KnowledgeStatus>(),
    // 轮询间隔（毫秒）
    pollingInterval: 2000,
    // 轮询定时器
    pollingTimer: null as NodeJS.Timeout | null
  }),

  getters: {
    /**
     * 获取指定知识的状态
     */
    getStatus: (state) => (knowledgeId: number): KnowledgeStatus | null => {
      return state.statusMap.get(knowledgeId) || null
    },

    /**
     * 获取所有正在处理的知识ID
     */
    getProcessingKnowledgeIds: (state): number[] => {
      return Array.from(state.statusMap.entries())
        .filter(([_, status]) => status.status === 'PROCESSING')
        .map(([knowledgeId, _]) => knowledgeId)
    }
  },

  actions: {
    /**
     * 更新单个知识状态
     */
    async updateStatus(knowledgeId: number) {
      try {
        const status = await getKnowledgeStatus(knowledgeId)
        this.statusMap.set(knowledgeId, status)
        return status
      } catch (error) {
        console.error('获取知识状态失败:', error)
        return null
      }
    },

    /**
     * 批量更新知识状态
     */
    async updateBatchStatus(knowledgeIds: number[]) {
      try {
        const statuses = await getBatchKnowledgeStatus(knowledgeIds)
        statuses.forEach(status => {
          this.statusMap.set(status.knowledgeId, status)
        })
        return statuses
      } catch (error) {
        console.error('批量获取知识状态失败:', error)
        return []
      }
    },

    /**
     * 开始轮询状态
     */
    startPolling(knowledgeIds: number[]) {
      this.stopPolling() // 先停止之前的轮询
      
      this.pollingTimer = setInterval(async () => {
        const processingIds = this.getProcessingKnowledgeIds
        if (processingIds.length > 0) {
          await this.updateBatchStatus(processingIds)
        } else {
          this.stopPolling() // 没有正在处理的知识，停止轮询
        }
      }, this.pollingInterval)
    },

    /**
     * 停止轮询状态
     */
    stopPolling() {
      if (this.pollingTimer) {
        clearInterval(this.pollingTimer)
        this.pollingTimer = null
      }
    },

    /**
     * 清理状态
     */
    clearStatus(knowledgeId?: number) {
      if (knowledgeId) {
        this.statusMap.delete(knowledgeId)
      } else {
        this.statusMap.clear()
      }
    }
  }
})
