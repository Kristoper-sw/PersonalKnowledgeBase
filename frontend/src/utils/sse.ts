/**
 * Server-Sent Events 工具类
 */
export interface SSEEvent {
  type: string
  data: string
  id?: string
}

export class SSEClient {
  private eventSource: EventSource | null = null
  private onMessage?: (event: SSEEvent) => void
  private onError?: (error: Event) => void
  private onComplete?: () => void
  private currentEventType: string = 'data'
  private currentEventData: string = ''

  constructor(
    private url: string,
    private options: {
      method?: string
      headers?: Record<string, string>
      body?: any
    } = {}
  ) {}

  /**
   * 连接SSE
   */
  connect(): Promise<void> {
    return new Promise((resolve, reject) => {
      try {
        // 构建完整的URL
        const fullUrl = this.buildUrl()
        
        this.eventSource = new EventSource(fullUrl)
        
        this.eventSource.onopen = () => {
          console.log('SSE连接已建立')
          resolve()
        }
        
        this.eventSource.onmessage = (event) => {
          this.handleMessage(event)
        }
        
        this.eventSource.onerror = (error) => {
          console.error('SSE连接错误:', error)
          this.onError?.(error)
          reject(error)
        }
        
        // 监听自定义事件
        this.eventSource.addEventListener('start', (event) => {
          this.handleCustomEvent('start', event)
        })
        
        this.eventSource.addEventListener('thinking', (event) => {
          this.handleCustomEvent('thinking', event)
        })
        
        this.eventSource.addEventListener('content', (event) => {
          this.handleCustomEvent('content', event)
        })
        
        this.eventSource.addEventListener('complete', (event) => {
          this.handleCustomEvent('complete', event)
        })
        
        this.eventSource.addEventListener('error', (event) => {
          this.handleCustomEvent('error', event)
        })
        
      } catch (error) {
        console.error('创建SSE连接失败:', error)
        reject(error)
      }
    })
  }

  /**
   * 处理消息
   */
  private handleMessage(event: MessageEvent) {
    const sseEvent: SSEEvent = {
      type: 'message',
      data: event.data,
      id: event.lastEventId
    }
    this.onMessage?.(sseEvent)
  }

  /**
   * 处理自定义事件
   */
  private handleCustomEvent(type: string, event: MessageEvent) {
    const sseEvent: SSEEvent = {
      type,
      data: event.data,
      id: event.lastEventId
    }
    this.onMessage?.(sseEvent)
  }

  /**
   * 构建URL
   */
  private buildUrl(): string {
    const url = new URL(this.url, window.location.origin)
    
    // 如果是POST请求，需要特殊处理
    if (this.options.method === 'POST') {
      // 对于POST请求，我们需要使用fetch + ReadableStream
      // 这里先返回URL，实际请求在send方法中处理
      return url.toString()
    }
    
    return url.toString()
  }

  /**
   * 发送POST请求并建立SSE连接
   */
  async send(): Promise<void> {
    if (this.options.method === 'POST') {
      try {
        console.log('发送SSE POST请求到:', this.url)
        console.log('请求体:', this.options.body)
        
        const response = await fetch(this.url, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'text/event-stream',
            'Cache-Control': 'no-cache',
            ...this.options.headers
          },
          body: JSON.stringify(this.options.body)
        })

        console.log('响应状态:', response.status)
        console.log('响应头:', response.headers)

        if (!response.ok) {
          const errorText = await response.text()
          console.error('响应错误:', errorText)
          throw new Error(`HTTP error! status: ${response.status}, message: ${errorText}`)
        }

        const reader = response.body?.getReader()
        if (!reader) {
          throw new Error('无法获取响应流')
        }

        const decoder = new TextDecoder()
        let buffer = ''

        while (true) {
          const { done, value } = await reader.read()
          
          if (done) {
            console.log('SSE流结束')
            this.onComplete?.()
            break
          }

          buffer += decoder.decode(value, { stream: true })
          const lines = buffer.split('\n')
          buffer = lines.pop() || ''

          for (const line of lines) {
            this.parseSSELine(line)
          }
        }
      } catch (error) {
        console.error('SSE请求失败:', error)
        this.onError?.(error as Event)
        throw error
      }
    } else {
      return this.connect()
    }
  }

  /**
   * 解析SSE行
   */
  private parseSSELine(line: string) {
    console.log('解析SSE行:', line)

    // 空行表示事件结束
    if (line.trim() === '') {
      if (this.currentEventData) {
        const sseEvent: SSEEvent = {
          type: this.currentEventType || 'data',
          data: this.currentEventData
        }
        console.log('发送SSE事件:', sseEvent)
        this.onMessage?.(sseEvent)
        this.currentEventData = ''
      }
      return
    }

    const colonIndex = line.indexOf(':')
    if (colonIndex === -1) return

    const field = line.substring(0, colonIndex).trim()
    const value = line.substring(colonIndex + 1).trim()

    if (field === 'event') {
      // 处理事件类型
      this.currentEventType = value
    } else if (field === 'data') {
      // 累积数据
      if (this.currentEventData) {
        this.currentEventData += '\n' + value
      } else {
        this.currentEventData = value
      }
    }
  }

  /**
   * 设置消息处理器
   */
  on(event: 'message' | 'error' | 'complete', handler: (event: SSEEvent) => void): void
  on(event: 'error', handler: (error: Event) => void): void
  on(event: 'complete', handler: () => void): void
  on(event: string, handler: any): void {
    switch (event) {
      case 'message':
        this.onMessage = handler
        break
      case 'error':
        this.onError = handler
        break
      case 'complete':
        this.onComplete = handler
        break
    }
  }

  /**
   * 关闭连接
   */
  close(): void {
    if (this.eventSource) {
      this.eventSource.close()
      this.eventSource = null
    }
  }

  /**
   * 检查连接状态
   */
  get readyState(): number {
    return this.eventSource?.readyState || EventSource.CLOSED
  }
}

/**
 * 创建SSE客户端
 */
export function createSSEClient(url: string, options?: {
  method?: string
  headers?: Record<string, string>
  body?: any
}): SSEClient {
  return new SSEClient(url, options)
}
