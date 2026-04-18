<template>
  <div class="inline-references">
    <div class="ref-header">
      <el-icon><Document /></el-icon>
      <span>参考文档</span>
    </div>
    <div 
      v-for="(ref, refIdx) in references" 
      :key="ref.documentId"
      class="ref-card"
    >
      <div class="ref-card-header">
        <el-tag size="small" type="info">{{ refIdx + 1 }}</el-tag>
        <span class="ref-title">{{ ref.title }}</span>
        <span class="ref-score">相关度 {{ Math.round(ref.score * 100) }}%</span>
      </div>
      <div class="ref-content">{{ ref.content }}</div>
    </div>
  </div>
</template>

<script setup>
import { Document } from '@element-plus/icons-vue'

defineProps({
  references: {
    type: Array,
    default: () => []
  }
})
</script>

<style lang="scss" scoped>
.inline-references {
  margin-top: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  overflow: hidden;
  background: #fafafa;
  
  .ref-header {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 14px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
    font-size: 13px;
    font-weight: 600;
    
    .el-icon {
      font-size: 16px;
    }
  }
  
  .ref-card {
    padding: 12px 14px;
    border-bottom: 1px solid #ebeef5;
    
    &:last-child {
      border-bottom: none;
    }
    
    .ref-card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;
      
      .ref-title {
        flex: 1;
        font-size: 13px;
        font-weight: 600;
        color: #303133;
      }
      
      .ref-score {
        font-size: 11px;
        color: #909399;
        background: #f5f7fa;
        padding: 2px 8px;
        border-radius: 10px;
      }
    }
    
    .ref-content {
      font-size: 13px;
      color: #606266;
      line-height: 1.6;
      padding: 10px 12px;
      background: #fff;
      border-radius: 8px;
      border-left: 3px solid #667eea;
    }
  }
}

.dark {
  .inline-references {
    border-color: var(--border-color);
    background: var(--bg-primary);
    
    .ref-card {
      background: var(--bg-tertiary);
    }
    
    .ref-title {
      color: var(--text-primary);
    }
  }
}
</style>
