package com.enterprise.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.enterprise.knowledge.entity.Document;
import com.enterprise.knowledge.exception.BusinessException;
import com.enterprise.knowledge.mapper.DocumentMapper;
import com.enterprise.knowledge.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 文档服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> implements DocumentService {

    private final DocumentMapper documentMapper;
    private final JdbcTemplate jdbcTemplate;

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    /**
     * 默认分类选项
     */
    private static final String[] DEFAULT_CATEGORIES = {
        "技术文档", "HR制度", "财务相关", "产品说明", "培训资料", "规章制度", "其他"
    };

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Document uploadDocument(MultipartFile file, Long userId) {
        return uploadDocument(file, userId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Document uploadDocument(MultipartFile file, Long userId, String category) {
        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || (!originalFilename.toLowerCase().endsWith(".pdf") 
                && !originalFilename.toLowerCase().endsWith(".md"))) {
            throw new BusinessException("只支持上传 PDF 或 Markdown 文件");
        }

        // 验证文件大小（50MB）
        if (file.getSize() > 50 * 1024 * 1024) {
            throw new BusinessException("文件大小不能超过 50MB");
        }

        try {
            // 创建上传目录
            String datePath = LocalDate.now().toString().replace("-", "/");
            Path uploadDir = Paths.get(uploadPath, datePath);
            Files.createDirectories(uploadDir);

            // 生成唯一文件名
            String uniqueFileName = UUID.randomUUID().toString() + "_" + originalFilename;
            Path filePath = uploadDir.resolve(uniqueFileName);
            
            // 保存文件 - 使用流复制方式
            Files.copy(file.getInputStream(), filePath);

            // 提取文本内容
            String content;
            if (originalFilename.toLowerCase().endsWith(".md")) {
                // Markdown 文件直接读取内容
                content = extractTextFromMarkdown(filePath.toFile());
            } else {
                // PDF 文件使用 PDFBox 提取
                content = extractTextFromPdf(filePath.toFile());
            }
            
            String summary = content.length() > 500 ? content.substring(0, 500) + "..." : content;
            
            // 提取标题（去掉扩展名）
            String title = originalFilename.replace(".pdf", "").replace(".PDF", "")
                    .replace(".md", "").replace(".MD", "");

            // 保存文档信息到数据库
            Document document = Document.builder()
                    .title(title)
                    .fileName(originalFilename)
                    .filePath(filePath.toString())
                    .fileSize(file.getSize())
                    .fileType(originalFilename.toLowerCase().endsWith(".md") ? "text/markdown" : "application/pdf")
                    .content(content)
                    .summary(summary)
                    .userId(userId)
                    .status(1) // 直接标记为已完成
                    .category(category)
                    .build();

            this.save(document);
            log.info("文档上传成功: {}, 用户: {}", originalFilename, userId);

            return document;

        } catch (IOException e) {
            log.error("文档上传失败", e);
            throw new BusinessException("文档上传失败: " + e.getMessage());
        }
    }

    @Override
    public IPage<Document> listDocuments(Page<Document> page, Long userId) {
        return documentMapper.selectDocumentPage(page, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteDocument(Long documentId, Long userId) {
        Document document = this.getById(documentId);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }

        if (!document.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该文档");
        }

        // 删除文件
        try {
            Files.deleteIfExists(Paths.get(document.getFilePath()));
        } catch (IOException e) {
            log.warn("删除文件失败: {}", document.getFilePath());
        }

        // 物理删除数据库记录
        jdbcTemplate.update("DELETE FROM kb_document WHERE id = ?", documentId);
        log.info("物理删除文档: id={}, userId={}", documentId, userId);
        return true;
    }

    @Override
    public List<Document> searchDocuments(String keyword, Long userId, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        return documentMapper.searchDocuments(keyword, userId, limit);
    }

    @Override
    public Document getDocument(Long documentId) {
        Document document = this.getById(documentId);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }
        return document;
    }

    @Override
    public List<Document> listUserDocuments(Long userId) {
        return this.list(new LambdaQueryWrapper<Document>()
                .eq(Document::getUserId, userId)
                .eq(Document::getDeleted, 0)
                .eq(Document::getStatus, 1)
                .orderByDesc(Document::getCreateTime));
    }

    @Override
    public List<String> listUserCategories(Long userId) {
        List<Document> documents = this.list(new LambdaQueryWrapper<Document>()
                .eq(Document::getUserId, userId)
                .eq(Document::getDeleted, 0)
                .isNotNull(Document::getCategory)
                .select(Document::getCategory)
                .groupBy(Document::getCategory));
        
        // 合并默认分类和用户已有的分类
        Set<String> categorySet = new java.util.HashSet<>();
        for (String cat : DEFAULT_CATEGORIES) {
            categorySet.add(cat);
        }
        for (Document doc : documents) {
            if (doc.getCategory() != null && !doc.getCategory().isEmpty()) {
                categorySet.add(doc.getCategory());
            }
        }
        
        return new java.util.ArrayList<>(categorySet);
    }

    /**
     * 从 PDF 文件中提取文本内容
     */
    private String extractTextFromPdf(File pdfFile) {
        StringBuilder text = new StringBuilder();
        
        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            int totalPages = document.getNumberOfPages();
            log.info("PDF 总页数: {}", totalPages);
            
            PDFTextStripper stripper = new PDFTextStripper();
            
            // PDFBox 3.0 逐页提取
            for (int i = 1; i <= totalPages; i++) {
                try {
                    stripper.setStartPage(i);
                    stripper.setEndPage(i);
                    String pageText = stripper.getText(document);
                    text.append(pageText).append("\n\n");
                } catch (Exception e) {
                    log.warn("提取第 {} 页失败: {}", i, e.getMessage());
                }
            }
            
        } catch (IOException e) {
            log.error("PDF 文本提取失败", e);
            throw new BusinessException("PDF 文本提取失败: " + e.getMessage());
        }
        
        return text.toString().trim();
    }

    /**
     * 从 Markdown 文件中提取文本内容
     * 保留标题层级关系，方便后续检索
     */
    private String extractTextFromMarkdown(File mdFile) {
        try {
            String content = Files.readString(mdFile.toPath());
            log.info("Markdown 文件内容长度: {} 字符", content.length());
            return content;
        } catch (IOException e) {
            log.error("Markdown 文件读取失败", e);
            throw new BusinessException("Markdown 文件读取失败: " + e.getMessage());
        }
    }
}
