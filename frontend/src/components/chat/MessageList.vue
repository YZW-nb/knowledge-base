<template>
  <div class="message-list" ref="messageListRef">
    <!-- 欢迎消息 -->
    <WelcomeMessage 
      v-if="messages.length === 0" 
      @select-suggestion="$emit('send-message', $event)"
    />

    <!-- 消息 -->
    <div 
      v-for="(msg, index) in messages" 
      :key="index"
      class="message-item"
      :class="{ 'is-user': msg.role === 'user', 'is-assistant': msg.role === 'assistant' }"
    >
      <div class="message-avatar">
        <!-- 用户头像 - 精美渐变人物 -->
        <div v-if="msg.role === 'user'" class="user-avatar">
          <svg viewBox="0 0 48 48" xmlns="http://www.w3.org/2000/svg">
            <defs>
              <linearGradient id="ug1" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="#4facfe"/>
                <stop offset="100%" stop-color="#00f2fe"/>
              </linearGradient>
              <linearGradient id="ug2" x1="0%" y1="100%" x2="100%" y2="0%">
                <stop offset="0%" stop-color="#43e97b"/>
                <stop offset="100%" stop-color="#38f9d7"/>
              </linearGradient>
              <filter id="ushadow">
                <feDropShadow dx="0" dy="2" stdDeviation="2" flood-color="#4facfe" flood-opacity="0.5"/>
              </filter>
            </defs>
            <circle cx="24" cy="24" r="23" fill="url(#ug1)" filter="url(#ushadow)"/>
            <circle cx="24" cy="24" r="20" fill="none" stroke="rgba(255,255,255,0.3)" stroke-width="1"/>
            <circle cx="24" cy="19" r="7" fill="white"/>
            <ellipse cx="24" cy="36" rx="11" ry="9" fill="white"/>
            <circle cx="21" cy="18" r="1.5" fill="#4facfe" opacity="0.6"/>
            <circle cx="27" cy="18" r="1.5" fill="#4facfe" opacity="0.6"/>
          </svg>
        </div>
        <!-- AI头像 - 精美渐变机器人 -->
        <div v-else class="ai-avatar">
          <svg viewBox="0 0 48 48" xmlns="http://www.w3.org/2000/svg">
            <defs>
              <linearGradient id="ag1" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="#a855f7"/>
                <stop offset="50%" stop-color="#ec4899"/>
                <stop offset="100%" stop-color="#f43f5e"/>
              </linearGradient>
              <linearGradient id="ag2" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="#fbbf24"/>
                <stop offset="100%" stop-color="#f97316"/>
              </linearGradient>
              <filter id="ashadow">
                <feDropShadow dx="0" dy="2" stdDeviation="2" flood-color="#a855f7" flood-opacity="0.5"/>
              </filter>
              <linearGradient id="ag3" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="#1e293b"/>
                <stop offset="100%" stop-color="#334155"/>
              </linearGradient>
            </defs>
            <circle cx="24" cy="24" r="23" fill="url(#ag1)" filter="url(#ashadow)"/>
            <circle cx="24" cy="24" r="20" fill="none" stroke="rgba(255,255,255,0.2)" stroke-width="1"/>
            <!-- 天线 -->
            <rect x="22" y="5" width="4" height="8" rx="2" fill="url(#ag2)"/>
            <circle cx="24" cy="4" r="2.5" fill="url(#ag2)"/>
            <!-- 脑袋 -->
            <rect x="10" y="16" width="28" height="20" rx="6" fill="url(#ag3)"/>
            <!-- 眼睛 -->
            <circle cx="17" cy="25" r="4" fill="url(#ag1)"/>
            <circle cx="17" cy="25" r="2" fill="white"/>
            <circle cx="31" cy="25" r="4" fill="url(#ag1)"/>
            <circle cx="31" cy="25" r="2" fill="white"/>
            <!-- 微笑 -->
            <path d="M18 33 Q24 38 30 33" stroke="url(#ag1)" stroke-width="2.5" fill="none" stroke-linecap="round"/>
            <!-- 耳朵 -->
            <rect x="6" y="22" width="4" height="8" rx="2" fill="url(#ag2)"/>
            <rect x="38" y="22" width="4" height="8" rx="2" fill="url(#ag2)"/>
          </svg>
        </div>
      </div>
      
      <div class="message-content">
        <div class="message-header">
          <span class="message-sender">
            {{ msg.role === 'user' ? '我' : 'AI 助手' }}
          </span>
          <span class="message-time">
            {{ formatTime(msg.createTime) }}
          </span>
        </div>
        
        <div class="message-bubble" v-html="formatMessageContent(msg.content)"></div>
        
        <!-- 消息操作栏 -->
        <div v-if="msg.role === 'assistant' && !isStreamingMessage(msg)" class="message-actions">
          <el-tooltip content="重新生成" placement="top">
            <el-icon @click="$emit('regenerate', index)">
              <RefreshRight />
            </el-icon>
          </el-tooltip>
          <el-tooltip content="复制内容" placement="top">
            <el-icon @click="copyContent(msg.content)">
              <CopyDocument />
            </el-icon>
          </el-tooltip>
        </div>

        <!-- 用户消息操作栏 -->
        <div v-if="msg.role === 'user' && !isStreaming" class="message-actions">
          <el-tooltip content="编辑消息" placement="top">
            <el-icon @click="$emit('edit', index, msg.content)">
              <Edit />
            </el-icon>
          </el-tooltip>
          <el-tooltip content="复制内容" placement="top">
            <el-icon @click="copyContent(msg.content)">
              <CopyDocument />
            </el-icon>
          </el-tooltip>
        </div>
        
        <!-- 打字机光标 -->
        <span v-if="isStreamingMessage(msg)" class="typing-cursor"></span>
        
        <!-- 内嵌式参考文档 -->
        <InlineReferences 
          v-if="msg.references && msg.references.length > 0"
          :references="msg.references"
        />
      </div>
    </div>

    <!-- 加载指示器 -->
    <div v-if="isStreaming && loadingStage" class="streaming-indicator">
      <div class="loading-dots">
        <span></span>
        <span></span>
        <span></span>
      </div>
      <span class="loading-stage">{{ loadingStage }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { CopyDocument, RefreshRight, Edit } from '@element-plus/icons-vue'
import { marked } from 'marked'
import hljs from 'highlight.js'
import { formatDate } from '@/utils/auth'
import WelcomeMessage from './WelcomeMessage.vue'
import InlineReferences from './InlineReferences.vue'

const props = defineProps({
  messages: {
    type: Array,
    default: () => []
  },
  isStreaming: Boolean,
  typingEffect: Boolean,
  loadingStage: String
})

const emit = defineEmits(['regenerate', 'edit', 'send-message'])

const messageListRef = ref(null)

// 全局复制函数
if (typeof window !== 'undefined') {
  window.copyCodeBlock = (btn, code) => {
    navigator.clipboard.writeText(code).then(() => {
      btn.textContent = '已复制!'
      setTimeout(() => {
        btn.textContent = '复制'
      }, 2000)
    })
  }
}

const formatMessageContent = (content) => {
  if (!content) return ''
  
  const renderer = new marked.Renderer()
  
  renderer.code = (code, language) => {
    const validLang = language && hljs.getLanguage(language) ? language : ''
    const highlighted = validLang 
      ? hljs.highlight(code, { language: validLang }).value 
      : code
    const langLabel = validLang || '代码'
    
    return `<div class="code-block">
      <div class="code-header">
        <span class="code-lang">${langLabel}</span>
        <button class="code-copy-btn" onclick="copyCodeBlock(this, \`${escapeHtml(code)}\`)">复制</button>
      </div>
      <pre><code class="hljs ${validLang ? `language-${validLang}` : ''}">${highlighted}</code></pre>
    </div>`
  }
  
  marked.setOptions({
    renderer,
    highlight: () => {},
    breaks: true
  })
  
  return marked.parse(content)
}

const escapeHtml = (str) => {
  return str.replace(/`/g, '\\`').replace(/\\/g, '\\\\').replace(/\$/g, '\\$')
}

const copyContent = async (content) => {
  try {
    await navigator.clipboard.writeText(content)
    ElMessage.success('已复制到剪贴板')
  } catch (error) {
    ElMessage.error('复制失败，请手动选择内容复制')
  }
}

const isStreamingMessage = (msg) => {
  if (!props.typingEffect) return false
  const lastMsg = props.messages[props.messages.length - 1]
  return props.isStreaming && lastMsg === msg && msg.role === 'assistant'
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  
  if (date.toDateString() === now.toDateString()) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  
  return formatDate(time, 'MM-DD HH:mm')
}

// 滚动到底部
const scrollToBottom = () => {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

watch(() => [props.messages, props.isStreaming], () => {
  nextTick(() => scrollToBottom())
}, { deep: true })

defineExpose({ scrollToBottom })
</script>

<style lang="scss" scoped>
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.message-item {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  
  &.is-user {
    flex-direction: row-reverse;
    
    .message-content {
      align-items: flex-end;
    }
    
    .message-bubble {
      background: #409eff;
      color: #fff;
      
      :deep(pre) {
        background: rgba(0, 0, 0, 0.2);
        
        code {
          color: #fff;
        }
      }
    }
  }
  
  &.is-assistant {
    .message-bubble {
      background: #f5f7fa;
      color: #303133;
    }
  }
  
  .message-avatar {
    flex-shrink: 0;
    
    .user-avatar,
    .ai-avatar {
      width: 40px;
      height: 40px;
      border-radius: 50%;
      overflow: hidden;
      transition: transform 0.2s ease;
      
      svg {
        width: 100%;
        height: 100%;
      }
      
      &:hover {
        transform: scale(1.1);
      }
    }
    
    .user-avatar {
      box-shadow: 0 4px 12px rgba(79, 172, 254, 0.5);
    }
    
    .ai-avatar {
      box-shadow: 0 4px 12px rgba(168, 85, 247, 0.5);
    }
  }

  .message-content {
    max-width: 70%;
    display: flex;
    flex-direction: column;
    gap: 8px;
    
    .message-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 12px;
      
      .message-sender {
        font-weight: 600;
        color: #303133;
      }
      
      .message-time {
        color: #c0c4cc;
      }
    }
    
    .message-bubble {
      padding: 12px 16px;
      border-radius: 12px;
      line-height: 1.6;
      
      :deep(.markdown-body) {
        font-size: 14px;
        margin: 0;
        
        p {
          margin: 0 0 8px;
          
          &:last-child {
            margin-bottom: 0;
          }
        }
        
        pre {
          margin: 8px 0;
          border-radius: 8px;
        }
      }
      
      // 代码块样式
      :deep(.code-block) {
        margin: 12px 0;
        border-radius: 8px;
        overflow: hidden;
        background: #1e1e1e;
        
        .code-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 8px 12px;
          background: #2d2d2d;
          
          .code-lang {
            font-size: 12px;
            color: #888;
          }
          
          .code-copy-btn {
            background: transparent;
            border: 1px solid #555;
            color: #888;
            padding: 4px 12px;
            border-radius: 4px;
            font-size: 11px;
            cursor: pointer;
            transition: all 0.2s;
            
            &:hover {
              background: #409eff;
              border-color: #409eff;
              color: #fff;
            }
          }
        }
        
        pre {
          margin: 0;
          padding: 12px 16px;
          overflow-x: auto;
          
          code {
            font-size: 13px;
            font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
          }
        }
      }
    }
    
    .message-actions {
      display: flex;
      gap: 8px;
      margin-top: 8px;
      justify-content: flex-end;
      
      .el-icon {
        font-size: 16px;
        color: #909399;
        cursor: pointer;
        padding: 4px;
        border-radius: 4px;
        transition: all 0.2s;
        
        &:hover {
          background: #e4e7ed;
          color: #409eff;
        }
      }
    }
    
    // 打字机光标
    .typing-cursor {
      display: inline-block;
      width: 2px;
      height: 1em;
      background: #409eff;
      margin-left: 2px;
      vertical-align: text-bottom;
      animation: blink 1s infinite;
    }
    
    @keyframes blink {
      0%, 50% { opacity: 1; }
      51%, 100% { opacity: 0; }
    }
  }
}

// 流式响应状态指示器
.streaming-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 0 16px 52px;
  font-size: 12px;
  color: #909399;

  .loading-dots {
    display: flex;
    gap: 4px;

    span {
      width: 6px;
      height: 6px;
      background: #c0c4cc;
      border-radius: 50%;
      animation: loadingPulse 1.4s ease-in-out infinite;

      &:nth-child(2) { animation-delay: 0.2s; }
      &:nth-child(3) { animation-delay: 0.4s; }
    }
  }

  @keyframes loadingPulse {
    0%, 80%, 100% { transform: scale(0.6); opacity: 0.5; }
    40% { transform: scale(1); opacity: 1; }
  }
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

.dark {
  .message-list {
    background: var(--bg-secondary);
  }

  .message-item {
    .message-bubble {
      background: var(--bg-tertiary);
      color: var(--text-primary);
    }
    
    &.is-user .message-bubble {
      background: #409eff;
      color: #fff;
    }
  }

  .message-actions .el-icon {
    color: var(--text-muted);
    
    &:hover {
      background: var(--bg-tertiary);
      color: #409eff;
    }
  }

  .streaming-indicator {
    color: var(--text-muted);
    
    .loading-dots span {
      background: var(--text-muted);
    }
  }
}
</style>
