<template>
  <div class="home-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>文档管理</h1>
      <p>上传和管理您的企业文档，构建知识库</p>
    </div>

    <!-- 上传区域 -->
    <div class="upload-section">
      <el-card class="upload-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>
              <el-icon><Upload /></el-icon>
              上传文档
            </span>
            <span class="upload-tip">支持 PDF 格式，单个文件不超过 50MB</span>
          </div>
        </template>
        
        <div 
          class="upload-area"
          :class="{ 'is-dragover': isDragover }"
          @click="triggerUpload"
          @dragover.prevent="isDragover = true"
          @dragleave="isDragover = false"
          @drop.prevent="handleDrop"
        >
          <el-icon class="upload-icon"><UploadFilled /></el-icon>
          <p class="upload-text">将 PDF 或 Markdown 文件拖到此处，或<span>点击上传</span></p>
          <p class="upload-hint">正在处理中...</p>
        </div>
        
        <!-- 上传时选择分类 -->
        <div v-if="pendingFile" class="upload-category">
          <el-select v-model="uploadCategory" placeholder="选择文档分类（可选）" clearable size="small">
            <el-option
              v-for="cat in categories"
              :key="cat"
              :label="cat"
              :value="cat"
            />
          </el-select>
        </div>
        
        <input
          ref="fileInputRef"
          type="file"
          accept=".pdf,.md"
          style="display: none"
          @change="handleFileChange"
        />
        
        <!-- 上传进度 -->
        <div v-if="uploading" class="upload-progress">
          <el-progress :percentage="uploadProgress" :status="uploadProgress === 100 ? 'success' : ''" />
          <span class="progress-text">正在上传和解析文档...</span>
        </div>
      </el-card>
    </div>

    <!-- 文档列表 -->
    <div class="document-section">
      <div class="section-header">
        <h2>
          <el-icon><Document /></el-icon>
          我的文档
        </h2>
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索文档..."
            prefix-icon="Search"
            clearable
            @input="handleSearch"
          />
        </div>
      </div>

      <div v-loading="loading" class="document-list">
        <template v-if="documents.length > 0">
          <el-row :gutter="20">
            <el-col 
              v-for="doc in documents" 
              :key="doc.id" 
              :xs="24" :sm="12" :md="8" :lg="6"
            >
              <el-card class="document-card" shadow="hover">
                <div class="document-icon">
                  <el-icon><Document /></el-icon>
                </div>
                <div class="document-info">
                  <h3 class="document-title" :title="doc.title">
                    {{ doc.title }}
                  </h3>
                  <p class="document-meta">
                    <span>{{ formatFileSize(doc.fileSize) }}</span>
                    <span>{{ formatDate(doc.createTime) }}</span>
                  </p>
                  <div class="document-status">
                    <el-tag v-if="doc.category" type="info" size="small" class="category-tag">
                      {{ doc.category }}
                    </el-tag>
                    <el-tag :type="doc.status === 1 ? 'success' : 'warning'" size="small">
                      {{ doc.status === 1 ? '已处理' : '处理中' }}
                    </el-tag>
                  </div>
                </div>
                <div class="document-actions">
                  <el-tooltip content="查看详情" placement="top">
                    <el-button 
                      type="primary" 
                      :icon="View" 
                      circle 
                      size="small"
                      @click="viewDocument(doc)"
                    />
                  </el-tooltip>
                  <el-tooltip content="删除" placement="top">
                    <el-button 
                      type="danger" 
                      :icon="Delete" 
                      circle 
                      size="small"
                      @click="handleDelete(doc)"
                    />
                  </el-tooltip>
                </div>
              </el-card>
            </el-col>
          </el-row>
          
          <!-- 分页 -->
          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[8, 16, 24, 32]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handlePageChange"
            />
          </div>
        </template>
        
        <el-empty v-else description="暂无文档，请先上传文档" />
      </div>
    </div>

    <!-- 文档详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="文档详情"
      width="700px"
      destroy-on-close
    >
      <div v-if="currentDocument" class="document-detail">
        <div class="detail-header">
          <h3>{{ currentDocument.title }}</h3>
          <el-tag :type="currentDocument.status === 1 ? 'success' : 'warning'">
            {{ currentDocument.status === 1 ? '已处理' : '处理中' }}
          </el-tag>
        </div>
        
        <div class="detail-meta">
          <div class="meta-item">
            <el-icon><Document /></el-icon>
            <span>{{ currentDocument.fileName }}</span>
          </div>
          <div class="meta-item">
            <el-icon><Size /></el-icon>
            <span>{{ formatFileSize(currentDocument.fileSize) }}</span>
          </div>
          <div class="meta-item">
            <el-icon><Clock /></el-icon>
            <span>{{ formatDate(currentDocument.createTime) }}</span>
          </div>
        </div>
        
        <div class="detail-content">
          <h4>文档内容预览</h4>
          <div class="content-preview markdown-body">
            {{ currentDocument.content || '暂无内容' }}
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="goToChat">向此文档提问</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UploadFilled, View, Delete } from '@element-plus/icons-vue'
import { 
  getDocumentList, 
  uploadDocument, 
  deleteDocument 
} from '@/api/document'
import { formatDate, formatFileSize } from '@/utils/auth'

const router = useRouter()

// 状态
const loading = ref(false)
const uploading = ref(false)
const uploadProgress = ref(0)
const isDragover = ref(false)
const fileInputRef = ref(null)
const pendingFile = ref(null)
const uploadCategory = ref('')
const categories = ref(['技术文档', 'HR制度', '财务相关', '产品说明', '培训资料', '规章制度', '其他'])

// 文档列表
const documents = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const searchKeyword = ref('')

// 文档详情
const detailDialogVisible = ref(false)
const currentDocument = ref(null)

// 加载文档列表
const loadDocuments = async () => {
  loading.value = true
  try {
    const res = await getDocumentList({
      page: currentPage.value,
      size: pageSize.value
    })
    
    if (res.code === 200) {
      documents.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载文档列表失败', error)
  } finally {
    loading.value = false
  }
}

// 触发文件上传
const triggerUpload = () => {
  fileInputRef.value?.click()
}

// 处理文件选择
const handleFileChange = async (event) => {
  const file = event.target.files?.[0]
  if (file) {
    // 先记录待上传文件，等待用户选择分类
    pendingFile.value = file
    // 如果用户选择了分类则立即上传，否则等待用户选择
    if (uploadCategory.value) {
      await uploadFile(file)
    }
  }
  // 清空 input
  event.target.value = ''
}

// 确认上传（当用户选择了分类后调用）
const confirmUpload = () => {
  if (pendingFile.value) {
    uploadFile(pendingFile.value)
  }
}

// 监听分类变化，自动上传
watch(uploadCategory, (newVal) => {
  if (newVal && pendingFile.value) {
    confirmUpload()
  }
})

// 处理拖拽上传
const handleDrop = async (event) => {
  isDragover.value = false
  const file = event.dataTransfer.files?.[0]
  
  if (file) {
    const isPDF = file.name.toLowerCase().endsWith('.pdf')
    const isMarkdown = file.name.toLowerCase().endsWith('.md')
    if (!isPDF && !isMarkdown) {
      ElMessage.error('只支持上传 PDF 或 Markdown 文件')
      return
    }
    await uploadFile(file)
  }
}

// 上传文件
const uploadFile = async (file) => {
  if (file.size > 50 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过 50MB')
    return
  }
  
  uploading.value = true
  uploadProgress.value = 0
  
  // 模拟进度（实际进度由后端返回）
  const progressTimer = setInterval(() => {
    if (uploadProgress.value < 90) {
      uploadProgress.value += Math.random() * 10
    }
  }, 500)
  
  try {
    const res = await uploadDocument(file, uploadCategory.value)
    clearInterval(progressTimer)
    uploadProgress.value = 100
    
    if (res.code === 200) {
      ElMessage.success('上传成功')
      pendingFile.value = null
      uploadCategory.value = ''
      loadDocuments()
    }
  } catch (error) {
    clearInterval(progressTimer)
    ElMessage.error('上传失败: ' + (error.message || '未知错误'))
  } finally {
    setTimeout(() => {
      uploading.value = false
      uploadProgress.value = 0
    }, 1000)
  }
}

// 搜索
let searchTimer = null
const handleSearch = () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    loadDocuments()
  }, 300)
}

// 分页
const handlePageChange = (page) => {
  currentPage.value = page
  loadDocuments()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadDocuments()
}

// 查看文档
const viewDocument = (doc) => {
  currentDocument.value = doc
  detailDialogVisible.value = true
}

// 删除文档
const handleDelete = async (doc) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除文档「${doc.title}」吗？删除后无法恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await deleteDocument(doc.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadDocuments()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error)
    }
  }
}

// 跳转到问答页面
const goToChat = () => {
  detailDialogVisible.value = false
  router.push('/chat')
}

onMounted(() => {
  loadDocuments()
})
</script>

<style lang="scss" scoped>
.home-container {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
  
  h1 {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
  }
  
  p {
    color: #909399;
    font-size: 14px;
  }
}

.upload-section {
  margin-bottom: 24px;
  
  .upload-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      span:first-child {
        display: flex;
        align-items: center;
        gap: 8px;
        font-weight: 600;
      }
      
      .upload-tip {
        font-size: 12px;
        color: #909399;
        font-weight: normal;
      }
    }
    
    .upload-area {
      border: 2px dashed #dcdfe6;
      border-radius: 12px;
      padding: 40px;
      text-align: center;
      cursor: pointer;
      transition: all 0.3s;
      background: #fafafa;
      
      &:hover, &.is-dragover {
        border-color: #409eff;
        background: #ecf5ff;
      }
      
      .upload-icon {
        font-size: 48px;
        color: #c0c4cc;
        margin-bottom: 16px;
      }
      
      .upload-text {
        font-size: 14px;
        color: #606266;
        
        span {
          color: #409eff;
        }
      }
      
      .upload-hint {
        font-size: 12px;
        color: #c0c4cc;
        margin-top: 8px;
      }
    }
    
    .upload-category {
      margin-top: 12px;
      text-align: center;
      
      .el-select {
        width: 200px;
      }
    }
    
    .upload-progress {
      margin-top: 16px;
      
      .progress-text {
        display: block;
        text-align: center;
        font-size: 12px;
        color: #909399;
        margin-top: 8px;
      }
    }
  }
}

.document-section {
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h2 {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 18px;
      font-weight: 600;
      color: #303133;
    }
    
    .search-box {
      width: 280px;
    }
  }
}

.document-list {
  min-height: 300px;
}

.document-card {
  margin-bottom: 20px;
  transition: transform 0.3s, box-shadow 0.3s;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
    
    .document-actions {
      opacity: 1;
    }
  }
  
  .document-icon {
    width: 100%;
    height: 80px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 16px;
    
    .el-icon {
      font-size: 36px;
      color: #fff;
    }
  }
  
  .document-info {
    .document-title {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .document-meta {
      display: flex;
      justify-content: space-between;
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;
    }
    
    .document-status {
      margin-top: 8px;
      display: flex;
      flex-wrap: wrap;
      gap: 4px;
      
      .category-tag {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border: none;
        color: #fff;
      }
    }
  }
  
  .document-actions {
    display: flex;
    justify-content: center;
    gap: 8px;
    margin-top: 12px;
    opacity: 0;
    transition: opacity 0.3s;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.document-detail {
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
    }
  }
  
  .detail-meta {
    display: flex;
    gap: 24px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 20px;
    
    .meta-item {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 13px;
      color: #606266;
      
      .el-icon {
        color: #909399;
      }
    }
  }
  
  .detail-content {
    h4 {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 12px;
    }
    
    .content-preview {
      max-height: 400px;
      overflow-y: auto;
      padding: 16px;
      background: #fafafa;
      border-radius: 8px;
      font-size: 13px;
      line-height: 1.8;
      white-space: pre-wrap;
      word-break: break-all;
    }
  }
}
</style>
