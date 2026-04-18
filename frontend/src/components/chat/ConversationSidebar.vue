<template>
  <div class="sidebar" :class="{ 'is-collapsed': collapsed }">
    <div class="sidebar-header">
      <h3 v-if="!collapsed">对话历史</h3>
      <div class="header-actions">
        <el-input
          v-if="!collapsed"
          v-model="localSearchQuery"
          placeholder="搜索对话..."
          size="small"
          :prefix-icon="Search"
          clearable
          class="search-input"
          @update:model-value="handleSearchChange"
        />
        <el-button 
          text 
          size="small" 
          @click="$emit('create-chat')"
          :icon="Plus"
          :circle="collapsed"
        >
          {{ collapsed ? '' : '新建' }}
        </el-button>
      </div>
    </div>
    
    <div class="conversation-list" v-if="!collapsed">
      <div 
        v-for="conv in filteredConversations" 
        :key="conv.id"
        class="conversation-item"
        :class="{ 'is-active': activeId === conv.id }"
        @click="$emit('select', conv)"
      >
        <el-icon><ChatDotRound /></el-icon>
        <div class="conv-content">
          <span class="conv-title">{{ conv.title || '新对话' }}</span>
          <span class="conv-time">{{ formatConvTime(conv.updateTime) }}</span>
        </div>
        <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, conv)">
          <el-icon class="more-icon" @click.stop><MoreFilled /></el-icon>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="rename">
                <el-icon><Edit /></el-icon>
                重命名
              </el-dropdown-item>
              <el-dropdown-item command="delete" divided>
                <el-icon><Delete /></el-icon>
                删除
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
      
      <el-empty v-if="filteredConversations.length === 0 && localSearchQuery" description="未找到匹配的对话" />
      <el-empty v-if="conversations.length === 0 && !localSearchQuery" description="暂无对话记录" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessageBox } from 'element-plus'
import { 
  Plus, MoreFilled, Edit, Delete, Search 
} from '@element-plus/icons-vue'
import { formatDate } from '@/utils/auth'

const props = defineProps({
  conversations: {
    type: Array,
    default: () => []
  },
  activeId: {
    type: Number,
    default: null
  },
  collapsed: {
    type: Boolean,
    default: false
  },
  searchQuery: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['select', 'create-chat', 'command', 'update:searchQuery'])

const localSearchQuery = ref(props.searchQuery)

watch(() => props.searchQuery, (val) => {
  localSearchQuery.value = val
})

const handleSearchChange = (val) => {
  emit('update:searchQuery', val)
}

const handleCommand = async (command, conv) => {
  if (command === 'rename') {
    try {
      const { value: newTitle } = await ElMessageBox.prompt(
        '请输入新的对话标题',
        '重命名对话',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputValue: conv.title || '新对话',
          inputPattern: /\S+/,
          inputErrorMessage: '标题不能为空'
        }
      )
      emit('command', 'rename', { ...conv, newTitle })
    } catch (e) {
      // 用户取消
    }
  } else if (command === 'delete') {
    emit('command', 'delete', conv)
  }
}

const filteredConversations = computed(() => {
  if (!localSearchQuery.value) return props.conversations
  const query = localSearchQuery.value.toLowerCase()
  return props.conversations.filter(conv => 
    conv.title && conv.title.toLowerCase().includes(query)
  )
})

const formatConvTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return formatDate(time, 'MM-DD')
}
</script>

<style lang="scss" scoped>
.sidebar {
  width: 280px;
  background: #f5f7fa;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  transition: width 0.3s;
  
  &.is-collapsed {
    width: 60px;
  }
  
  .sidebar-header {
    padding: 12px 16px;
    border-bottom: 1px solid #ebeef5;
    
    h3 {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 12px;
    }
    
    .header-actions {
      display: flex;
      gap: 8px;
      align-items: center;
      
      .search-input {
        flex: 1;
        
        :deep(.el-input__wrapper) {
          background: #fff;
        }
      }
    }
  }
  
  .conversation-list {
    flex: 1;
    overflow-y: auto;
    padding: 8px;
  }
  
  .conversation-item {
    display: flex;
    align-items: center;
    padding: 12px;
    border-radius: 8px;
    cursor: pointer;
    transition: background 0.2s;
    gap: 8px;
    
    &:hover {
      background: #e4e7ed;
      
      .more-icon {
        opacity: 1;
      }
    }
    
    &.is-active {
      background: #409eff;
      color: #fff;
      
      .conv-time {
        color: rgba(255, 255, 255, 0.7);
      }
    }
    
    .conv-content {
      flex: 1;
      display: flex;
      flex-direction: column;
      overflow: hidden;
      gap: 2px;
    }
    
    .conv-title {
      font-size: 13px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .conv-time {
      font-size: 11px;
      color: #c0c4cc;
    }
    
    .more-icon {
      opacity: 0;
      transition: opacity 0.2s;
    }
  }
}

.dark {
  .sidebar {
    background: var(--bg-primary);
    border-color: var(--border-color);
    
    .sidebar-header {
      border-color: var(--border-color);
    }
    
    .conversation-item {
      &:hover {
        background: var(--hover-bg);
      }
      
      &.is-active {
        background: var(--bg-tertiary);
      }
    }
  }
  
  .search-input {
    :deep(.el-input__wrapper) {
      background: var(--bg-tertiary);
      box-shadow: none;
      border: 1px solid var(--border-color);
    }
  }
}
</style>
