<template>
  <div class="input-area">
    <!-- 编辑模式提示 -->
    <div v-if="isEditing" class="edit-mode-banner">
      <el-icon><Edit /></el-icon>
      <span>正在编辑消息，修改后发送将替换后续对话</span>
      <el-button size="small" text type="danger" @click="$emit('cancel-edit')">取消</el-button>
    </div>
    
    <div class="input-container">
      <div class="textarea-wrapper">
        <el-input
          v-model="localInput"
          type="textarea"
          :rows="3"
          :placeholder="isEditing ? '修改消息内容...' : '输入您的问题，@可引用文档...'"
          resize="none"
          @keydown.enter.exact.prevent="handleSend"
          @keydown.enter.shiftKey="handleNewLine"
          @keydown.ctrl.enter.prevent="handleSend"
          @keydown="handleMentionKeydown"
          @input="$emit('update:inputMessage', $event)"
          ref="inputRef"
        />
        <!-- 字数统计 -->
        <div class="char-count" :class="{ 'is-warning': localInput.length > 500 }">
          {{ localInput.length }}/1000
        </div>
      </div>
      
      <!-- 快捷键提示 -->
      <div class="shortcut-hints">
        <span v-if="isEditing"><kbd>Ctrl</kbd>+<kbd>Enter</kbd> 确认修改</span>
        <span v-else><kbd>Enter</kbd> 发送</span>
        <span><kbd>Shift</kbd>+<kbd>Enter</kbd> 换行</span>
        <span><kbd>@</kbd> 引用文档</span>
      </div>
      
      <!-- @引用文档下拉 -->
      <MentionPopup
        v-if="showMention"
        :docs="mentionDocs"
        :query="mentionQuery"
        :active-index="mentionIndex"
        @select="$emit('select-mention', $event)"
        @close="$emit('close-mention')"
      />
      
      <div class="input-actions">
        <span class="input-hint">
          <el-icon><InfoFilled /></el-icon>
          {{ selectedDocs.length > 0 ? `已选择 ${selectedDocs.length} 个文档` : '请先添加文档' }}
        </span>
        <div class="action-buttons">
          <el-button 
            v-if="isStreaming"
            type="danger"
            @click="$emit('stop')"
          >
            <el-icon><VideoPause /></el-icon>
            停止生成
          </el-button>
          <!-- 编辑模式确认按钮 -->
          <el-button 
            v-if="isEditing"
            type="success"
            :disabled="!localInput.trim() || isStreaming"
            @click="$emit('confirm-edit')"
          >
            <el-icon><Check /></el-icon>
            确认修改
          </el-button>
          <!-- 正常发送按钮 -->
          <el-button 
            v-else
            type="primary" 
            :disabled="!localInput.trim() || isStreaming || selectedDocs.length === 0"
            :loading="isStreaming"
            @click="handleSend"
          >
            <el-icon v-if="!isStreaming"><Promotion /></el-icon>
            {{ isStreaming ? '生成中...' : '发送' }}
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { 
  Edit, InfoFilled, VideoPause, Promotion, Check 
} from '@element-plus/icons-vue'
import MentionPopup from './MentionPopup.vue'

const props = defineProps({
  inputMessage: String,
  isEditing: Boolean,
  isStreaming: Boolean,
  selectedDocs: {
    type: Array,
    default: () => []
  },
  showMention: Boolean,
  mentionDocs: {
    type: Array,
    default: () => []
  },
  mentionQuery: String,
  mentionIndex: Number
})

const emit = defineEmits([
  'send', 'update:inputMessage', 'cancel-edit', 'confirm-edit', 
  'stop', 'select-mention', 'close-mention', 'typing'
])

const localInput = ref(props.inputMessage)
const inputRef = ref(null)

watch(() => props.inputMessage, (val) => {
  localInput.value = val
})

const handleSend = () => {
  if (!localInput.value.trim() || props.isStreaming) return
  emit('send', localInput.value.trim())
  localInput.value = ''  // 发送后清空输入框
  emit('update:inputMessage', '')
}

const handleNewLine = () => {
  // 允许默认换行行为
}

const handleMentionKeydown = (e) => {
  emit('typing', e)
}
</script>

<style lang="scss" scoped>
.input-area {
  padding: 16px 20px;
  border-top: 1px solid #ebeef5;
  background: #fff;
  
  .input-container {
    max-width: 800px;
    margin: 0 auto;
    position: relative;
    
    :deep(.el-textarea__inner) {
      border-radius: 12px;
      padding: 12px 16px;
      font-size: 14px;
      line-height: 1.6;
    }
    
    // 文本框包装器
    .textarea-wrapper {
      position: relative;
      
      :deep(.el-textarea__inner) {
        border-radius: 12px;
        padding: 12px 16px;
        padding-bottom: 28px;
        font-size: 14px;
        line-height: 1.6;
      }
      
      .char-count {
        position: absolute;
        bottom: 8px;
        right: 12px;
        font-size: 11px;
        color: #c0c4cc;
        pointer-events: none;
        
        &.is-warning {
          color: #e6a23c;
        }
      }
    }
    
    // 快捷键提示
    .shortcut-hints {
      display: flex;
      gap: 16px;
      margin-top: 8px;
      font-size: 11px;
      color: #c0c4cc;
      
      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
      
      kbd {
        background: #f5f7fa;
        border: 1px solid #dcdfe6;
        border-radius: 4px;
        padding: 1px 6px;
        font-size: 10px;
        font-family: inherit;
        color: #606266;
      }
    }
    
    .input-actions {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 12px;
      
      .input-hint {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 12px;
        color: #909399;
      }
      
      .action-buttons {
        display: flex;
        gap: 8px;
      }
    }
  }
}

// 编辑模式提示条
.edit-mode-banner {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 8px 16px;
  background: #fef0f0;
  border-bottom: 1px solid #fde2e2;
  color: #f56c6c;
  font-size: 13px;

  .el-icon {
    font-size: 16px;
  }
}

.dark {
  .input-area {
    background: var(--bg-primary);
    border-color: var(--border-color);
    
    :deep(.el-textarea__inner) {
      background: var(--bg-tertiary);
      color: var(--text-primary);
      border-color: var(--border-color);
      
      &::placeholder {
        color: var(--text-muted);
      }
    }
  }

  .edit-mode-banner {
    background: rgba(245, 108, 108, 0.15);
    border-color: rgba(245, 108, 108, 0.3);
    color: #f56c6c;
  }

  .char-count {
    color: var(--text-muted);
  }
}
</style>
