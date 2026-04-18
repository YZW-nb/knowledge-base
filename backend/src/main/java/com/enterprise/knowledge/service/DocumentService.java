package com.enterprise.knowledge.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.enterprise.knowledge.entity.Document;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文档服务接口
 */
public interface DocumentService extends IService<Document> {

    /**
     * 上传并处理文档
     * @param file 上传的文件
     * @param userId 用户ID
     * @param category 文档分类（可选）
     */
    Document uploadDocument(MultipartFile file, Long userId, String category);

    /**
     * 上传并处理文档（兼容旧接口）
     */
    Document uploadDocument(MultipartFile file, Long userId);

    /**
     * 分页查询用户文档
     */
    IPage<Document> listDocuments(Page<Document> page, Long userId);

    /**
     * 删除文档
     */
    boolean deleteDocument(Long documentId, Long userId);

    /**
     * 搜索文档
     */
    List<Document> searchDocuments(String keyword, Long userId, Integer limit);

    /**
     * 根据ID获取文档
     */
    Document getDocument(Long documentId);

    /**
     * 获取用户文档列表（不分页）
     */
    List<Document> listUserDocuments(Long userId);
    
    /**
     * 获取用户的所有文档分类
     */
    List<String> listUserCategories(Long userId);
}
