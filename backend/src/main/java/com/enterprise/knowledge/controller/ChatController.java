package com.enterprise.knowledge.controller;

import com.enterprise.knowledge.annotation.RateLimiter;
import com.enterprise.knowledge.dto.ChatRequest;
import com.enterprise.knowledge.dto.ConversationUpdateRequest;
import com.enterprise.knowledge.entity.Conversation;
import com.enterprise.knowledge.service.ChatService;
import com.enterprise.knowledge.util.JwtUtil;
import com.enterprise.knowledge.vo.ConversationVO;
import com.enterprise.knowledge.vo.MessageVO;
import com.enterprise.knowledge.vo.ReferenceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * 聊天控制器
 */
@Slf4j
@Tag(name = "AI问答", description = "AI聊天问答接口")
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*")
public class ChatController {

    private final ChatService chatService;
    private final JwtUtil jwtUtil;

    /**
     * 发送消息（SSE流式响应）
     * 限制：每分钟10次（AI调用成本高）
     */
    @RateLimiter(key = "chat:stream:", window = 60, maxRequests = 10, message = "AI对话请求过于频繁，请稍后再试")
    @Operation(summary = "发送消息", description = "发送用户问题，获取AI流式响应")
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(
            @Valid @RequestBody ChatRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        // 从请求中获取用户ID（如果没有token，设置为匿名用户）
        Long userId = extractUserId(authHeader);
        return chatService.chatStream(request, userId);
    }

    /**
     * 发送消息（非流式）
     * 限制：每分钟10次（AI调用成本高）
     */
    @RateLimiter(key = "chat:nonstream:", window = 60, maxRequests = 10, message = "AI对话请求过于频繁，请稍后再试")
    @Operation(summary = "发送消息(非流式)", description = "发送用户问题，获取AI完整响应")
    @PostMapping
    public ResponseEntity<ApiResponse<MessageVO>> chat(
            @Valid @RequestBody ChatRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        Long userId = extractUserId(authHeader);
        MessageVO messageVO = chatService.chat(request, userId);
        return ResponseEntity.ok(ApiResponse.success(messageVO));
    }

    /**
     * 获取会话列表
     */
    @Operation(summary = "获取会话列表", description = "获取当前用户的所有会话")
    @GetMapping("/conversations")
    public ResponseEntity<ApiResponse<List<Conversation>>> listConversations(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        Long userId = extractUserId(authHeader);
        List<Conversation> conversations = chatService.listConversations(userId);
        return ResponseEntity.ok(ApiResponse.success(conversations));
    }

    /**
     * 获取会话详情
     */
    @Operation(summary = "获取会话详情", description = "获取会话及其所有消息")
    @GetMapping("/conversations/{id}")
    public ResponseEntity<ApiResponse<ConversationVO>> getConversation(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        Long userId = extractUserId(authHeader);
        ConversationVO conversationVO = chatService.getConversationDetail(id, userId);
        return ResponseEntity.ok(ApiResponse.success(conversationVO));
    }

    /**
     * 创建新会话
     */
    @Operation(summary = "创建会话", description = "创建一个新的对话会话")
    @PostMapping("/conversations")
    public ResponseEntity<ApiResponse<Conversation>> createConversation(
            @RequestParam(required = false) String title,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        Long userId = extractUserId(authHeader);
        Conversation conversation = chatService.createConversation(userId, title);
        return ResponseEntity.ok(ApiResponse.success(conversation));
    }

    /**
     * 删除会话
     */
    @Operation(summary = "删除会话", description = "删除指定的对话会话")
    @DeleteMapping("/conversations/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteConversation(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        Long userId = extractUserId(authHeader);
        boolean success = chatService.deleteConversation(id, userId);
        
        if (success) {
            return ResponseEntity.ok(ApiResponse.success("删除成功", null));
        } else {
            return ResponseEntity.ok(ApiResponse.error("删除失败"));
        }
    }

    /**
     * 更新会话
     */
    @Operation(summary = "更新会话", description = "更新会话标题等信息")
    @PutMapping("/conversations/{id}")
    public ResponseEntity<ApiResponse<Conversation>> updateConversation(
            @PathVariable Long id,
            @RequestBody ConversationUpdateRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        Long userId = extractUserId(authHeader);
        Conversation conversation = chatService.updateConversation(id, userId, request.getTitle());
        return ResponseEntity.ok(ApiResponse.success(conversation));
    }

    /**
     * 搜索参考文档
     * 限制：每分钟60次
     */
    @RateLimiter(key = "chat:search:", window = 60, maxRequests = 60, message = "搜索请求过于频繁，请稍后再试")
    @Operation(summary = "搜索参考文档", description = "根据问题搜索相关文档")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ReferenceVO>>> searchReferences(
            @RequestParam String question,
            @RequestParam(defaultValue = "3") Integer topK,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        Long userId = extractUserId(authHeader);
        List<ReferenceVO> references = chatService.searchReferences(question, userId, topK);
        return ResponseEntity.ok(ApiResponse.success(references));
    }

    /**
     * 从请求头中提取用户ID
     * 注意：0 或 null 表示匿名用户，匿名用户只能访问自己的会话
     */
    private Long extractUserId(String authHeader) {
        if (authHeader == null || authHeader.isEmpty() || !authHeader.startsWith("Bearer ")) {
            // 返回 0 表示匿名用户（未登录）
            log.debug("未提供认证信息，作为匿名用户处理");
            return 0L;
        }
        try {
            return jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        } catch (Exception e) {
            log.warn("Token解析失败，作为匿名用户处理", e);
            return 0L;
        }
    }
}
