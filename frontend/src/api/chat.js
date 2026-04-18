import request from '@/utils/request'

/**
 * 发送消息（非流式）
 */
export function sendMessage(data) {
  return request({
    url: '/chat',
    method: 'post',
    data
  })
}

/**
 * 发送消息（流式 - SSE）
 */
export function sendMessageStream(data, onMessage, onComplete, onError) {
  const token = localStorage.getItem('knowledge_base_token')
  
  return fetch('/api/chat/stream', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': token ? `Bearer ${token}` : ''
    },
    body: JSON.stringify(data)
  })
    .then(response => {
      if (!response.ok) {
        throw new Error('请求失败')
      }
      
      const reader = response.body.getReader()
      const decoder = new TextDecoder()
      let buffer = ''

      function read() {
        return reader.read().then(({ done, value }) => {
          if (done) {
            if (onComplete) onComplete()
            return
          }

          buffer += decoder.decode(value, { stream: true })
          const lines = buffer.split('\n')
          buffer = lines.pop() || ''

          // 解析带事件名称的行，格式: event: name\ndata: {...}\n
          for (const line of lines) {
            if (line.startsWith('data:')) {
              const data = line.slice(5).trim()
              
              if (data === '') continue
              
              try {
                const parsed = JSON.parse(data)
                if (onMessage) onMessage(parsed)
              } catch (e) {
                // 可能是不完整的 JSON，尝试作为普通文本处理
                if (onMessage) onMessage(data)
              }
            }
            
            // 处理 complete 事件，提取会话ID
            if (line.startsWith('event: complete')) {
              // 下一行应该有 data
              const nextLine = lines[lines.indexOf(line) + 1]
              if (nextLine && nextLine.startsWith('data:')) {
                try {
                  const data = JSON.parse(nextLine.slice(5).trim())
                  if (data.conversationId && onComplete) {
                    onComplete(data.conversationId)
                  }
                } catch (e) {
                  // JSON 解析失败，忽略
                }
              }
            }
          }

          return read()
        })
      }

      return read()
    })
    .catch(error => {
      if (onError) onError(error)
      throw error
    })
}

/**
 * 获取会话列表
 */
export function getConversations() {
  return request({
    url: '/chat/conversations',
    method: 'get'
  })
}

/**
 * 获取会话详情
 */
export function getConversationDetail(id) {
  return request({
    url: `/chat/conversations/${id}`,
    method: 'get'
  })
}

/**
 * 创建新会话
 */
export function createConversation(title) {
  return request({
    url: '/chat/conversations',
    method: 'post',
    params: { title }
  })
}

/**
 * 删除会话
 */
export function deleteConversation(id) {
  return request({
    url: `/chat/conversations/${id}`,
    method: 'delete'
  })
}

/**
 * 搜索参考文档
 */
export function searchReferences(params) {
  return request({
    url: '/chat/search',
    method: 'get',
    params
  })
}
