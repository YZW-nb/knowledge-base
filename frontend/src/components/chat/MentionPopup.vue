<template>
  <div class="mention-popup">
    <div class="mention-header">选择要引用的文档</div>
    <div class="mention-list">
      <div 
        v-for="(doc, index) in docs" 
        :key="doc.id"
        class="mention-item"
        :class="{ 'is-active': activeIndex === index }"
        @click="$emit('select', doc)"
      >
        <el-icon><Document /></el-icon>
        <span>{{ doc.title }}</span>
      </div>
      <div v-if="docs.length === 0" class="mention-empty">
        暂无匹配的文档
      </div>
    </div>
  </div>
</template>

<script setup>
import { Document } from '@element-plus/icons-vue'

defineProps({
  docs: {
    type: Array,
    default: () => []
  },
  activeIndex: {
    type: Number,
    default: 0
  }
})

defineEmits(['select', 'close'])
</script>

<style lang="scss" scoped>
.mention-popup {
  position: absolute;
  bottom: 100%;
  left: 0;
  right: 0;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 8px;
  max-height: 280px;
  overflow: hidden;
  z-index: 100;
  
  .mention-header {
    padding: 8px 12px;
    font-size: 12px;
    color: #909399;
    background: #f5f7fa;
    border-bottom: 1px solid #ebeef5;
  }
  
  .mention-list {
    max-height: 240px;
    overflow-y: auto;
  }
  
  .mention-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 12px;
    cursor: pointer;
    transition: background 0.2s;
    
    &:hover, &.is-active {
      background: #f5f7fa;
    }
    
    .el-icon {
      color: #409eff;
    }
    
    span {
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
  
  .mention-empty {
    padding: 20px;
    text-align: center;
    color: #909399;
    font-size: 13px;
  }
}

.dark {
  .mention-popup {
    background: var(--bg-primary);
    border-color: var(--border-color);
    
    .mention-item {
      &:hover, &.is-active {
        background: var(--hover-bg);
      }
    }
  }
}
</style>
