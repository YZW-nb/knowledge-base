package com.enterprise.knowledge.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enterprise.knowledge.annotation.RateLimiter;
import com.enterprise.knowledge.entity.Document;
import com.enterprise.knowledge.service.DocumentService;
import com.enterprise.knowledge.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文档控制器
 */
@Tag(name = "文档管理", description = "文档上传、查询、删除接口")
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*")
@SecurityRequirement(name = "bearerAuth")
public class DocumentController {

    private final DocumentService documentService;
    private final JwtUtil jwtUtil;

    /**
     * 上传文档
     * 限制：每分钟20次
     */
    @RateLimiter(key = "doc:upload:", window = 60, maxRequests = 20, message = "上传请求过于频繁，请稍后再试")
    @Operation(summary = "上传文档", description = "上传PDF/Markdown文档，自动提取文本内容")
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Document>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "category", required = false) String category,
            @RequestHeader("Authorization") String authHeader) {
        
        Long userId = jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        Document document = documentService.uploadDocument(file, userId, category);
        
        return ResponseEntity.ok(ApiResponse.success("上传成功", document));
    }

    /**
     * 分页查询文档列表
     */
    @Operation(summary = "查询文档列表", description = "分页查询当前用户的文档")
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> listDocuments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestHeader("Authorization") String authHeader) {
        
        Long userId = jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        Page<Document> pageParam = new Page<>(page, size);
        IPage<Document> result = documentService.listDocuments(pageParam, userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pages", result.getPages());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * 获取文档详情
     */
    @Operation(summary = "获取文档详情", description = "根据ID获取文档详细信息")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Document>> getDocument(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        
        Long userId = jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        Document document = documentService.getDocument(id);
        
        // 验证权限
        if (!document.getUserId().equals(userId)) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("无权访问该文档"));
        }
        
        return ResponseEntity.ok(ApiResponse.success(document));
    }

    /**
     * 删除文档
     */
    @Operation(summary = "删除文档", description = "删除指定的文档")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        
        Long userId = jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        boolean success = documentService.deleteDocument(id, userId);
        
        if (success) {
            return ResponseEntity.ok(ApiResponse.success("删除成功", null));
        } else {
            return ResponseEntity.ok(ApiResponse.error("删除失败"));
        }
    }

    /**
     * 搜索文档
     */
    @Operation(summary = "搜索文档", description = "根据关键词搜索文档")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Document>>> searchDocuments(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestHeader("Authorization") String authHeader) {
        
        Long userId = jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        List<Document> documents = documentService.searchDocuments(keyword, userId, limit);
        
        return ResponseEntity.ok(ApiResponse.success(documents));
    }

    /**
     * 获取用户所有文档（不分页）
     */
    @Operation(summary = "获取所有文档", description = "获取当前用户的所有文档")
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<Document>>> getAllDocuments(
            @RequestHeader("Authorization") String authHeader) {
        
        Long userId = jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        List<Document> documents = documentService.listUserDocuments(userId);
        
        return ResponseEntity.ok(ApiResponse.success(documents));
    }

    /**
     * 获取用户文档分类列表
     */
    @Operation(summary = "获取分类列表", description = "获取当前用户的所有文档分类")
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<String>>> getCategories(
            @RequestHeader("Authorization") String authHeader) {
        
        Long userId = jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        List<String> categories = documentService.listUserCategories(userId);
        
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
}
