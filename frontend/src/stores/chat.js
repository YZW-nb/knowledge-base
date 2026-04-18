import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useChatStore = defineStore('chat', () => {
  // State
  const conversations = ref([])
  const currentConversation = ref(null)
  const messages = ref([])
  const isLoading = ref(false)
  const isStreaming = ref(false)
  
  // 全局流式状态（切换页面时保持）
  const streamingData = ref({
    active: false,
    conversationId: null,
    currentResponse: '',
    messageId: null,
    callbacks: []
  })

  // Getters
  const currentMessages = computed(() => messages.value)
  const hasConversations = computed(() => conversations.value.length > 0)
  const isGlobalStreaming = computed(() => streamingData.value.active)

  // Actions
  /**
   * 设置当前会话
   */
  function setCurrentConversation(conversation) {
    currentConversation.value = conversation
    if (conversation) {
      messages.value = conversation.messages || []
    } else {
      messages.value = []
    }
  }

  /**
   * 添加消息
   */
  function addMessage(message) {
    messages.value.push(message)
  }

  /**
   * 更新消息
   */
  function updateMessage(messageId, updates) {
    const index = messages.value.findIndex(m => m.id === messageId)
    if (index !== -1) {
      messages.value[index] = { ...messages.value[index], ...updates }
    }
  }

  /**
   * 清空消息
   */
  function clearMessages() {
    messages.value = []
  }

  /**
   * 设置会话列表
   */
  function setConversations(list) {
    conversations.value = list
  }

  /**
   * 添加会话
   */
  function addConversation(conversation) {
    conversations.value.unshift(conversation)
  }

  /**
   * 删除会话
   */
  function removeConversation(conversationId) {
    const index = conversations.value.findIndex(c => c.id === conversationId)
    if (index !== -1) {
      conversations.value.splice(index, 1)
    }
    if (currentConversation.value?.id === conversationId) {
      currentConversation.value = null
      messages.value = []
    }
  }

  /**
   * 更新会话标题
   */
  function updateConversationTitle(conversationId, title) {
    const conversation = conversations.value.find(c => c.id === conversationId)
    if (conversation) {
      conversation.title = title
    }
  }

  /**
   * 设置加载状态
   */
  function setLoading(loading) {
    isLoading.value = loading
  }

  /**
   * 设置流式响应状态
   */
  function setStreaming(streaming) {
    isStreaming.value = streaming
  }
  
  // ========== 全局流式响应管理 ==========
  
  /**
   * 开始全局流式响应
   */
  function startGlobalStream(conversationId, messageId) {
    streamingData.value = {
      active: true,
      conversationId,
      currentResponse: '',
      messageId,
      callbacks: []
    }
  }
  
  /**
   * 添加流式内容片段
   */
  function appendStreamChunk(chunk) {
    if (!streamingData.value.active) return
    streamingData.value.currentResponse += chunk
    // 通知所有回调
    streamingData.value.callbacks.forEach(cb => cb(streamingData.value.currentResponse))
  }
  
  /**
   * 完成全局流式响应
   */
  function finishGlobalStream(conversationId) {
    if (streamingData.value.conversationId === conversationId) {
      streamingData.value.active = false
      streamingData.value.callbacks = []
    }
  }
  
  /**
   * 注册流式响应回调
   */
  function onStreamUpdate(callback) {
    if (streamingData.value.active) {
      callback(streamingData.value.currentResponse)
    }
    streamingData.value.callbacks.push(callback)
    return () => {
      const index = streamingData.value.callbacks.indexOf(callback)
      if (index > -1) {
        streamingData.value.callbacks.splice(index, 1)
      }
    }
  }
  
  /**
   * 获取当前流式响应内容
   */
  function getStreamContent() {
    return streamingData.value.currentResponse
  }

  return {
    // State
    conversations,
    currentConversation,
    messages,
    isLoading,
    isStreaming,
    streamingData,
    // Getters
    currentMessages,
    hasConversations,
    isGlobalStreaming,
    // Actions
    setCurrentConversation,
    addMessage,
    updateMessage,
    clearMessages,
    setConversations,
    addConversation,
    removeConversation,
    updateConversationTitle,
    setLoading,
    setStreaming,
    // Global stream
    startGlobalStream,
    appendStreamChunk,
    finishGlobalStream,
    onStreamUpdate,
    getStreamContent
  }
})
