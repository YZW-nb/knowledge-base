<template>
  <el-dialog
    v-model="visible"
    title="选择要引用的文档"
    width="600px"
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <!-- 上传新文档 -->
    <div class="upload-section">
      <el-upload
        ref="uploadRef"
        class="upload-demo"
        drag
        :action="uploadUrl"
        :headers="{ Authorization: `Bearer ${token}` }"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :before-upload="beforeUpload"
        accept=".pdf,.md"
        :show-file-list="false"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          拖拽 PDF 或 Markdown 文件到此处，或 <em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">支持 PDF 和 Markdown 文件，大小不超过 50MB</div>
        </template>
      </el-upload>
    </div>

    <el-divider>或选择已有文档</el-divider>

    <!-- 文档列表 -->
    <div class="doc-list">
      <el-checkbox-group v-model="localCheckedIds">
        <el-scrollbar height="300px">
          <div 
            v-for="doc in availableDocs" 
            :key="doc.id"
            class="doc-item"
          >
            <el-checkbox :value="doc.id">
              <div class="doc-info">
                <el-icon><Document /></el-icon>
                <span class="doc-title">{{ doc.title }}</span>
              </div>
            </el-checkbox>
          </div>
          <el-empty v-if="availableDocs.length === 0" description="暂无文档，请先上传" />
        </el-scrollbar>
      </el-checkbox-group>
    </div>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleConfirm">确定选择 ({{ localCheckedIds.length }})</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled, Document } from '@element-plus/icons-vue'
import request from '@/utils/request'

const props = defineProps({
  modelValue: Boolean,
  availableDocs: {
    type: Array,
    default: () => []
  },
  checkedDocIds: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'confirm', 'upload-success'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const localCheckedIds = ref([...props.checkedDocIds])
const uploadRef = ref(null)
const uploadUrl = computed(() => '/api/documents/upload')
const token = localStorage.getItem('knowledge_base_token') || ''

watch(() => props.checkedDocIds, (val) => {
  localCheckedIds.value = [...val]
})

const handleConfirm = () => {
  emit('confirm', localCheckedIds.value)
  visible.value = false
}

const beforeUpload = (file) => {
  const isPDF = file.type === 'application/pdf'
  const isMarkdown = file.type === 'text/markdown' || file.name.toLowerCase().endsWith('.md')
  const isLt50M = file.size / 1024 / 1024 < 50

  if (!isPDF && !isMarkdown) {
    ElMessage.error('只能上传 PDF 或 Markdown 文件!')
    return false
  }
  if (!isLt50M) {
    ElMessage.error('文件大小不能超过 50MB!')
    return false
  }
  return true
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    ElMessage.success('文档上传成功')
    emit('upload-success', response.data)
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('文档上传失败')
}
</script>

<style lang="scss" scoped>
.upload-section {
  margin-bottom: 20px;
  
  :deep(.el-upload-dragger) {
    padding: 30px;
  }
}

.doc-list {
  .doc-item {
    padding: 10px 0;
    border-bottom: 1px solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .doc-info {
      display: flex;
      align-items: center;
      gap: 8px;
      
      .doc-title {
        font-size: 13px;
      }
    }
  }
}
</style>
