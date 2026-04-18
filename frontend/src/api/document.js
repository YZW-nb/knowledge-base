import request from '@/utils/request'

/**
 * 上传文档
 */
export function uploadDocument(file, category = null) {
  const formData = new FormData()
  formData.append('file', file)
  if (category) {
    formData.append('category', category)
  }
  
  return request({
    url: '/documents/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 120000 // 2分钟超时，大文件上传需要更多时间
  })
}

/**
 * 获取文档列表（分页）
 */
export function getDocumentList(params) {
  return request({
    url: '/documents',
    method: 'get',
    params
  })
}

/**
 * 获取文档详情
 */
export function getDocument(id) {
  return request({
    url: `/documents/${id}`,
    method: 'get'
  })
}

/**
 * 删除文档
 */
export function deleteDocument(id) {
  return request({
    url: `/documents/${id}`,
    method: 'delete'
  })
}

/**
 * 搜索文档
 */
export function searchDocuments(params) {
  return request({
    url: '/documents/search',
    method: 'get',
    params
  })
}

/**
 * 获取用户所有文档
 */
export function getAllDocuments() {
  return request({
    url: '/documents/all',
    method: 'get'
  })
}

/**
 * 获取用户文档分类列表
 */
export function getCategories() {
  return request({
    url: '/documents/categories',
    method: 'get'
  })
}
