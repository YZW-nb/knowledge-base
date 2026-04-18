<template>
  <div class="chat-header">
    <el-button 
      text 
      class="toggle-sidebar"
      @click="$emit('toggle-sidebar')"
    >
      <el-icon size="20">
        <Expand v-if="sidebarCollapsed" />
        <Fold v-else />
      </el-icon>
    </el-button>
    
    <div class="chat-title">
      <h2>{{ currentTitle || '新对话' }}</h2>
      <el-tag size="small" type="info">RAG 问答</el-tag>
    </div>
    
    <div class="chat-actions">
      <!-- 主题切换 -->
      <el-tooltip :content="isDark ? '切换亮色' : '切换深色'" placement="bottom">
        <el-button text @click="toggleTheme" class="theme-toggle">
          <el-icon size="18">
            <Sunny v-if="isDark" />
            <Moon v-else />
          </el-icon>
        </el-button>
      </el-tooltip>
      
      <!-- 已选文档标签 -->
      <div v-if="selectedDocs.length > 0" class="selected-docs-tags">
        <el-tag
          v-for="doc in selectedDocs"
          :key="doc.id"
          size="small"
          closable
          @close="$emit('remove-doc', doc.id)"
          type="primary"
        >
          {{ doc.title }}
        </el-tag>
      </div>
      
      <el-button v-if="hasMessages" size="small" @click="$emit('export')" type="success" plain>
        <el-icon><Download /></el-icon>
        导出对话
      </el-button>
      
      <el-button v-if="hasMessages" size="small" @click="$emit('clear')" type="danger" plain>
        <el-icon><Delete /></el-icon>
        清空
      </el-button>
      
      <el-button size="small" @click="$emit('open-doc-dialog')">
        <el-icon><Document /></el-icon>
        添加文档
      </el-button>
      
      <el-select v-model="localProvider" placeholder="选择AI模型" size="small" @change="$emit('update:provider', $event)">
        <el-option label="SiliconFlow (DeepSeek-R1)" value="siliconflow" />
        <el-option label="ChatGLM" value="chatglm" />
        <el-option label="OpenAI" value="openai" />
        <el-option label="DeepSeek" value="deepseek" />
      </el-select>
      
      <!-- 打字机效果开关 -->
      <el-tooltip content="打字机效果" placement="bottom">
        <el-button 
          :type="typingEffect ? 'primary' : 'default'"
          text 
          size="small" 
          @click="toggleTypingEffect"
          class="typing-toggle"
        >
          <el-icon size="16">
            <VideoPlay v-if="typingEffect" />
            <VideoPause v-else />
          </el-icon>
        </el-button>
      </el-tooltip>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import {
  Expand, Fold, Sunny, Moon, Download, Delete, 
  Document, VideoPlay, VideoPause
} from '@element-plus/icons-vue'

const props = defineProps({
  currentTitle: String,
  sidebarCollapsed: Boolean,
  isDark: Boolean,
  selectedDocs: {
    type: Array,
    default: () => []
  },
  hasMessages: Boolean,
  provider: {
    type: String,
    default: 'siliconflow'
  }
})

const emit = defineEmits([
  'toggle-sidebar', 'update:isDark', 'remove-doc', 
  'export', 'clear', 'open-doc-dialog', 'update:provider'
])

const typingEffect = ref(localStorage.getItem('typingEffect') !== 'false')
const localProvider = ref(props.provider)

watch(() => props.provider, (val) => {
  localProvider.value = val
})

const toggleTheme = () => {
  emit('update:isDark', !props.isDark)
}

const toggleTypingEffect = () => {
  typingEffect.value = !typingEffect.value
  localStorage.setItem('typingEffect', typingEffect.value)
  emit('update:typingEffect', typingEffect.value)
}
</script>

<style lang="scss" scoped>
.chat-header {
  height: 60px;
  padding: 0 20px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  gap: 16px;
  
  .toggle-sidebar {
    padding: 8px;
  }

  .chat-title {
    display: flex;
    align-items: center;
    gap: 12px;
    
    h2 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }
  }

  .chat-actions {
    flex: 1;
    display: flex;
    justify-content: flex-end;
    align-items: center;
    gap: 12px;
    
    .selected-docs-tags {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
    }
  }
}

.dark {
  .chat-header {
    background: var(--bg-primary);
    border-color: var(--border-color);
    
    .chat-title h2 {
      color: var(--text-primary);
    }
  }
}
</style>
