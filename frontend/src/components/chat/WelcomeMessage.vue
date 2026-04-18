<template>
  <div class="welcome-message">
    <div class="welcome-icon">
      <el-icon><ChatDotRound /></el-icon>
    </div>
    <h2>欢迎使用企业知识库问答</h2>
    <p>请先"添加文档"选择要引用的文档，然后提问</p>
    <div class="suggestion-list">
      <div 
        v-for="suggestion in suggestions" 
        :key="suggestion"
        class="suggestion-item"
        @click="$emit('select-suggestion', suggestion)"
      >
        {{ suggestion }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ChatDotRound } from '@element-plus/icons-vue'

defineEmits(['select-suggestion'])

const suggestions = [
  '系统有哪些主要功能？',
  '如何使用文档管理功能？',
  '技术架构是什么样的？'
]
</script>

<style lang="scss" scoped>
.welcome-message {
  text-align: center;
  padding: 60px 20px;
  
  .welcome-icon {
    width: 80px;
    height: 80px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 24px;
    
    .el-icon {
      font-size: 40px;
      color: #fff;
    }
  }
  
  h2 {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
  }
  
  p {
    color: #909399;
    margin-bottom: 32px;
  }
  
  .suggestion-list {
    display: flex;
    justify-content: center;
    flex-wrap: wrap;
    gap: 12px;
    
    .suggestion-item {
      padding: 10px 20px;
      background: #f5f7fa;
      border-radius: 20px;
      font-size: 13px;
      color: #606266;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        background: #409eff;
        color: #fff;
        transform: translateY(-2px);
      }
    }
  }
}

.dark {
  .welcome-message {
    background: var(--bg-secondary);
    
    .welcome-icon {
      background: var(--bg-tertiary);
      color: var(--text-primary);
    }
    
    h2, p {
      color: var(--text-primary);
    }
    
    .suggestion-item {
      background: var(--bg-primary);
      border-color: var(--border-color);
      color: var(--text-primary);
      
      &:hover {
        border-color: #409eff;
        background: var(--hover-bg);
      }
    }
  }
}
</style>
