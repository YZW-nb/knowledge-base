<template>
  <div class="chat-container">
    <!-- 左侧会话列表 -->
    <ConversationSidebar
      :conversations="conversations"
      :active-id="currentConversation?.id"
      :collapsed="sidebarCollapsed"
      :search-query="searchQuery"
      @update:search-query="searchQuery = $event"
      @select="selectConversation"
      @create-chat="createNewChat"
      @command="handleConversationCommand"
    />

    <!-- 右侧聊天区域 -->
    <div class="chat-main">
      <!-- 聊天头部 -->
      <ChatHeader
        :current-title="currentConversation?.title"
        :sidebar-collapsed="sidebarCollapsed"
        :is-dark="isDark"
        :selected-docs="selectedDocs"
        :has-messages="messages.length > 0"
        :provider="selectedProvider"
        @toggle-sidebar="sidebarCollapsed = !sidebarCollapsed"
        @update:is-dark="handleThemeChange"
        @remove-doc="removeSelectedDoc"
        @export="exportConversation"
        @clear="clearConversation"
        @open-doc-dialog="showDocDialog"
        @update:provider="selectedProvider = $event"
      />

      <!-- 消息列表 -->
      <MessageList
        ref="messageListRef"
        :messages="messages"
        :is-streaming="isStreaming"
        :typing-effect="typingEffect"
        :loading-stage="loadingStage"
        @regenerate="regenerateMessage"
        @edit="editMessage"
        @send-message="sendMessage"
      />

      <!-- 输入区域 -->
      <ChatInput
        v-model:input-message="inputMessage"
        :is-editing="isEditing"
        :is-streaming="isStreaming"
        :selected-docs="selectedDocs"
        :show-mention="showMentionPopup"
        :mention-docs="mentionDocs"
        :mention-query="mentionQuery"
        :mention-index="mentionIndex"
        @send="sendMessage"
        @cancel-edit="cancelEdit"
        @confirm-edit="confirmEdit"
        @stop="stopGeneration"
        @select-mention="selectMention"
        @close-mention="showMentionPopup = false"
        @typing="handleInputChange"
      />
    </div>

    <!-- 添加文档对话框 -->
    <DocSelectDialog
      v-model="docDialogVisible"
      :available-docs="availableDocs"
      :checked-doc-ids="checkedDocIds"
      @confirm="confirmSelectDocs"
      @upload-success="handleUploadSuccess"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 组件
import ConversationSidebar from '@/components/chat/ConversationSidebar.vue'
import ChatHeader from '@/components/chat/ChatHeader.vue'
import MessageList from '@/components/chat/MessageList.vue'
import ChatInput from '@/components/chat/ChatInput.vue'
import DocSelectDialog from '@/components/chat/DocSelectDialog.vue'

// Store & Utils
import { useChatStore } from '@/stores/chat'
import request from '@/utils/request'

const chatStore = useChatStore()

// ============ 状态 ============
const sidebarCollapsed = ref(false)
const conversations = ref([])
const currentConversation = ref(null)
const messages = ref([])
const inputMessage = ref('')
const isStreaming = ref(false)
const isDark = ref(localStorage.getItem('theme') === 'dark')
const isEditing = ref(false)
const editingIndex = ref(-1)
const typingEffect = ref(localStorage.getItem('typingEffect') !== 'false')
const loadingStage = ref('')
const selectedProvider = ref('siliconflow')
const searchQuery = ref('')
const messageListRef = ref(null)

// @引用文档相关
const showMentionPopup = ref(false)
const mentionQuery = ref('')
const mentionIndex = ref(0)
const mentionStartIndex = ref(-1)
const inputRef = ref(null)

// 文档相关状态
const docDialogVisible = ref(false)
const availableDocs = ref([])
const checkedDocIds = ref([])
const selectedDocs = ref([])

// ============ 计算属性 ============
const mentionDocs = computed(() => {
  if (!mentionQuery.value) return availableDocs.value.slice(0, 10)
  const query = mentionQuery.value.toLowerCase()
  return availableDocs.value.filter(doc => 
    doc.title.toLowerCase().includes(query)
  ).slice(0, 10)
})

// ============ 主题相关 ============
const handleThemeChange = (dark) => {
  isDark.value = dark
  if (isDark.value) {
    document.documentElement.classList.add('dark')
    localStorage.setItem('theme', 'dark')
  } else {
    document.documentElement.classList.remove('dark')
    localStorage.setItem('theme', 'light')
  }
}

// ============ 消息编辑 ============
const editMessage = (index, content) => {
  isEditing.value = true
  editingIndex.value = index
  inputMessage.value = content
  nextTick(() => {
    inputRef.value?.focus()
  })
}

const cancelEdit = () => {
  isEditing.value = false
  editingIndex.value = -1
  inputMessage.value = ''
}

const confirmEdit = () => {
  if (!inputMessage.value.trim()) return
  
  messages.value = messages.value.slice(0, editingIndex.value + 1)
  const editedContent = inputMessage.value.trim()
  cancelEdit()
  sendMessage(editedContent)
}

// ============ 对话操作 ============
const loadConversations = async () => {
  try {
    const res = await request({ url: '/chat/conversations', method: 'get' })
    if (res.code === 200) {
      const seen = new Map()
      conversations.value = (res.data || []).filter(conv => {
        if (!conv.id || seen.has(conv.id)) return false
        seen.set(conv.id, true)
        return true
      })
    }
  } catch (error) {
    console.error('加载会话列表失败', error)
  }
}

const selectConversation = async (conv) => {
  currentConversation.value = conv
  try {
    const res = await request({ url: `/chat/conversations/${conv.id}`, method: 'get' })
    if (res.code === 200) {
      messages.value = res.data.messages || []
      scrollToBottom()
    }
  } catch (error) {
    console.error('加载会话详情失败', error)
  }
}

const createNewChat = async () => {
  try {
    const res = await request({
      url: '/chat/conversations',
      method: 'post',
      params: { title: '新对话' }
    })
    if (res.code === 200) {
      conversations.value.unshift(res.data)
      currentConversation.value = res.data
      messages.value = []
      selectedDocs.value = []
    }
  } catch (error) {
    console.error('创建会话失败', error)
  }
}

const handleConversationCommand = async (command, conv) => {
  if (command === 'delete') {
    try {
      await ElMessageBox.confirm('确定要删除这个对话吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      
      const res = await request({ url: `/chat/conversations/${conv.id}`, method: 'delete' })
      if (res.code === 200) {
        ElMessage.success('删除成功')
        conversations.value = conversations.value.filter(c => c.id !== conv.id)
        if (currentConversation.value?.id === conv.id) {
          currentConversation.value = null
          messages.value = []
          selectedDocs.value = []
        }
      }
    } catch (error) {
      if (error !== 'cancel') console.error('删除失败', error)
    }
  } else if (command === 'rename') {
    // 处理重命名
    try {
      const res = await request({
        url: `/chat/conversations/${conv.id}`,
        method: 'PUT',
        data: { title: conv.newTitle }
      })
      if (res.code === 200) {
        ElMessage.success('重命名成功')
        // 更新本地列表中的标题
        const index = conversations.value.findIndex(c => c.id === conv.id)
        if (index !== -1) {
          conversations.value[index].title = conv.newTitle
        }
        if (currentConversation.value?.id === conv.id) {
          currentConversation.value.title = conv.newTitle
        }
      }
    } catch (error) {
      console.error('重命名失败', error)
      ElMessage.error('重命名失败')
    }
  }
}

// ============ 文档操作 ============
const showDocDialog = async () => {
  docDialogVisible.value = true
  checkedDocIds.value = selectedDocs.value.map(d => d.id)
  await loadAvailableDocs()
}

const loadAvailableDocs = async () => {
  try {
    const res = await request({ url: '/documents', method: 'get' })
    if (res.code === 200) {
      availableDocs.value = res.data.records || res.data || []
    }
  } catch (error) {
    console.error('加载文档列表失败', error)
  }
}

const confirmSelectDocs = (ids) => {
  selectedDocs.value = availableDocs.value.filter(doc => ids.includes(doc.id))
  if (selectedDocs.value.length > 0) {
    ElMessage.success(`已选择 ${selectedDocs.value.length} 个文档`)
  }
}

const removeSelectedDoc = (docId) => {
  selectedDocs.value = selectedDocs.value.filter(d => d.id !== docId)
}

const handleUploadSuccess = (newDoc) => {
  if (newDoc && newDoc.id) {
    if (!selectedDocs.value.find(d => d.id === newDoc.id)) {
      selectedDocs.value.push(newDoc)
    }
    checkedDocIds.value.push(newDoc.id)
  }
}

// ============ @引用文档 ============
const handleInputChange = (e) => {
  const text = inputMessage.value
  const cursorPos = e?.target?.selectionStart ?? text.length
  
  const textBeforeCursor = text.substring(0, cursorPos)
  const lastAtIndex = textBeforeCursor.lastIndexOf('@')
  
  if (lastAtIndex !== -1) {
    const textAfterAt = textBeforeCursor.substring(lastAtIndex + 1)
    if (!textAfterAt.includes(' ') && !textAfterAt.includes('\n')) {
      mentionStartIndex.value = lastAtIndex
      mentionQuery.value = textAfterAt
      mentionIndex.value = 0
      showMentionPopup.value = true
      return
    }
  }
  
  showMentionPopup.value = false
  mentionQuery.value = ''
}

const selectMention = (doc) => {
  if (mentionStartIndex.value === -1) return
  
  if (!selectedDocs.value.find(d => d.id === doc.id)) {
    selectedDocs.value.push(doc)
  }
  
  const before = inputMessage.value.substring(0, mentionStartIndex.value)
  const after = inputMessage.value.substring(
    inputMessage.value.indexOf(' ', mentionStartIndex.value) === -1 
    ? inputMessage.value.length 
    : inputMessage.value.indexOf(' ', mentionStartIndex.value)
  )
  
  inputMessage.value = before + `@[${doc.title}]` + after
  showMentionPopup.value = false
  mentionQuery.value = ''
  
  nextTick(() => inputRef.value?.focus())
}

// ============ 消息发送 ============
const abortController = ref(null)

const sendMessage = async (text) => {
  if (!text && !inputMessage.value.trim()) return
  if (isStreaming.value) return
  
  // 如果没有选择文档，提示用户但不强制
  if (selectedDocs.value.length === 0) {
    const confirmed = await ElMessageBox.confirm(
      '当前未选择引用文档，将基于通用知识回答。是否要选择文档以获得更精准的回答？',
      '提示',
      {
        confirmButtonText: '继续提问',
        cancelButtonText: '选择文档',
        type: 'info'
      }
    ).catch(() => false)
    
    if (!confirmed) {
      // 用户选择取消，打开文档选择对话框
      showDocDialog()
      return
    }
    // 用户选择继续，不阻止发送
  }
  
  const question = text || inputMessage.value.trim()
  
  const userMessage = {
    role: 'user',
    content: question,
    createTime: new Date().toISOString()
  }
  messages.value.push(userMessage)
  
  if (!text) {
    inputMessage.value = ''
  }
  
  await nextTick()
  scrollToBottom()
  
  isStreaming.value = true
  loadingStage.value = '正在检索文档...'
  
  let fullResponse = chatStore.getStreamContent()
  let hasFirstChunk = fullResponse.length > 0
  
  if (fullResponse && chatStore.streamingData.messageId) {
    const existingMsg = messages.value.find(m => m.role === 'assistant')
    if (existingMsg) existingMsg.content = fullResponse
  }

  try {
    await sendMessageStream(
      {
        question,
        conversationId: currentConversation.value?.id,
        provider: selectedProvider.value,
        topK: selectedDocs.value.length,
        documentIds: selectedDocs.value.map(d => d.id)
      },
      (data) => {
        if (!hasFirstChunk) {
          loadingStage.value = 'AI 思考中...'
          setTimeout(() => {
            if (isStreaming.value) loadingStage.value = '正在生成回答...'
          }, 500)
          hasFirstChunk = true
        }
        
        if (typeof data === 'string') {
          fullResponse += data
        } else if (data.content) {
          fullResponse += data.content
        }
        chatStore.appendStreamChunk(typeof data === 'string' ? data : (data.content || ''))
        updateLastAssistantMessage(fullResponse)
        scrollToBottom()
      },
      (conversationId) => {
        loadingStage.value = ''
        if (conversationId && !currentConversation.value?.id) {
          currentConversation.value = currentConversation.value || {}
          currentConversation.value.id = conversationId
        }
        chatStore.finishGlobalStream(conversationId)
        finishStreaming()
      },
      (error) => {
        if (error.name === 'AbortError') {
          loadingStage.value = ''
          return
        }
        loadingStage.value = ''
        ElMessage.error('请求失败: ' + error.message)
        isStreaming.value = false
        chatStore.finishGlobalStream(null)
      }
    )
  } catch (error) {
    if (error.name === 'AbortError') {
      loadingStage.value = ''
      return
    }
    loadingStage.value = ''
    ElMessage.error('发送消息失败')
    isStreaming.value = false
    chatStore.finishGlobalStream(null)
  }
}

const sendMessageStream = (data, onMessage, onComplete, onError) => {
  abortController.value = new AbortController()
  const token = localStorage.getItem('knowledge_base_token') || ''
  
  return fetch('/api/chat/stream', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': token ? `Bearer ${token}` : ''
    },
    body: JSON.stringify(data),
    signal: abortController.value.signal
  })
    .then(response => {
      if (!response.ok) throw new Error('请求失败')
      
      const reader = response.body.getReader()
      const decoder = new TextDecoder()
      let buffer = ''
      let currentEvent = ''

      function read() {
        return reader.read().then(({ done, value }) => {
          if (done) {
            if (onComplete) onComplete()
            return
          }

          buffer += decoder.decode(value, { stream: true })
          
          while (buffer.includes('\n')) {
            const lineEnd = buffer.indexOf('\n')
            const line = buffer.substring(0, lineEnd).trim()
            buffer = buffer.substring(lineEnd + 1)
            
            if (line.startsWith('event:')) {
              currentEvent = line.slice(6).trim()
            } else if (line.startsWith('data:')) {
              let data = line.slice(5).trim()
              if (data === '') continue
              
              if (currentEvent === 'complete') {
                try {
                  const jsonData = JSON.parse(data)
                  if (jsonData.conversationId && onComplete) {
                    onComplete(jsonData.conversationId)
                  }
                } catch (e) {}
              } else if (currentEvent === 'error') {
                if (onError) onError(new Error(data))
              } else {
                try {
                  const parsed = JSON.parse(data)
                  if (onMessage) onMessage(parsed)
                } catch (e) {
                  if (onMessage) onMessage(data)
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

const updateLastAssistantMessage = (content) => {
  const lastIndex = messages.value.length - 1
  if (lastIndex >= 0 && messages.value[lastIndex].role === 'user') {
    messages.value.push({ role: 'assistant', content, createTime: new Date().toISOString() })
  } else if (lastIndex >= 0) {
    messages.value[lastIndex].content = content
  }
}

const finishStreaming = () => {
  isStreaming.value = false
  loadingStage.value = ''
  
  if (currentConversation.value && !currentConversation.value.title) {
    const title = messages.value[1]?.content?.slice(0, 30) || '新对话'
    currentConversation.value.title = title + (title.length >= 30 ? '...' : '')
  }
}

// ============ 其他操作 ============
const stopGeneration = () => {
  if (abortController.value) {
    abortController.value.abort()
    abortController.value = null
    isStreaming.value = false
    loadingStage.value = ''
    chatStore.finishGlobalStream(null)
    ElMessage.warning('已停止生成')
  }
}

const regenerateMessage = (msgIndex) => {
  if (msgIndex < 1) return
  const userMsg = messages.value[msgIndex - 1]
  if (userMsg.role !== 'user') return
  
  messages.value = messages.value.slice(0, msgIndex)
  sendMessage(userMsg.content)
}

const clearConversation = async () => {
  try {
    await ElMessageBox.confirm('确定要清空当前对话吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    messages.value = []
    ElMessage.success('对话已清空')
  } catch (error) {}
}

const exportConversation = () => {
  if (messages.value.length === 0) {
    ElMessage.warning('没有可导出的对话')
    return
  }

  const formatTime = (date) => {
    if (!date) return ''
    const d = new Date(date)
    return d.toLocaleString('zh-CN', {
      year: 'numeric', month: '2-digit', day: '2-digit',
      hour: '2-digit', minute: '2-digit'
    })
  }

  let md = `# ${currentConversation.value?.title || '新对话'}\n\n`
  md += `> 导出时间：${formatTime(new Date())}\n\n---\n\n`

  messages.value.forEach((msg) => {
    const role = msg.role === 'user' ? '👤 用户' : '🤖 AI 助手'
    md += `## ${role} · ${formatTime(msg.createTime)}\n\n${msg.content}\n\n`
    
    if (msg.references?.length > 0) {
      md += `### 📚 参考文档\n\n`
      msg.references.forEach((ref, i) => {
        md += `${i + 1}. **${ref.title}** (相关度 ${Math.round(ref.score * 100)}%)\n`
        md += `   > ${ref.content}\n`
      })
      md += `\n`
    }
    md += `---\n\n`
  })

  const blob = new Blob([md], { type: 'text/markdown;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `对话_${currentConversation.value?.title || '新对话'}_${new Date().toLocaleDateString('zh-CN').replace(/\//g, '-')}.md`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)

  ElMessage.success('对话已导出为 Markdown 文件')
}

const scrollToBottom = () => {
  messageListRef.value?.scrollToBottom()
}

// ============ 生命周期 ============
onMounted(() => {
  const token = localStorage.getItem('knowledge_base_token')
  if (token) {
    loadConversations()
  }
  
  if (chatStore.isGlobalStreaming) {
    const content = chatStore.getStreamContent()
    if (content) {
      updateLastAssistantMessage(content)
      isStreaming.value = true
      nextTick(() => scrollToBottom())
    }
  }
})
</script>

<style lang="scss" scoped>
.chat-container {
  display: flex;
  height: calc(100vh - 80px);
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.dark {
  .chat-container {
    background: var(--bg-secondary);
  }
}
</style>
