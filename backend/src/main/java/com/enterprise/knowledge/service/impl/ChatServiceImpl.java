package com.enterprise.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.enterprise.knowledge.config.AIConfig;
import com.enterprise.knowledge.dto.ChatRequest;
import com.enterprise.knowledge.entity.Conversation;
import com.enterprise.knowledge.entity.Document;
import com.enterprise.knowledge.entity.Message;
import com.enterprise.knowledge.exception.BusinessException;
import com.enterprise.knowledge.mapper.ConversationMapper;
import com.enterprise.knowledge.mapper.DocumentMapper;
import com.enterprise.knowledge.mapper.MessageMapper;
import com.enterprise.knowledge.service.ChatService;
import com.enterprise.knowledge.vo.ConversationVO;
import com.enterprise.knowledge.vo.MessageVO;
import com.enterprise.knowledge.vo.ReferenceVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 聊天服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ConversationMapper conversationMapper;
    private final MessageMapper messageMapper;
    private final DocumentMapper documentMapper;
    private final AIConfig aiConfig;
    private final ObjectMapper objectMapper;
    private final JdbcTemplate jdbcTemplate;

    private static final long SSE_TIMEOUT = 300_000L; // 5分钟超时

    @Override
    public SseEmitter chatStream(ChatRequest request, Long userId) {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        try {
            // 1. 获取或创建会话
            Conversation conversation = getOrCreateConversation(request.getConversationId(), userId);

            // 2. 检索相关文档（优先使用指定的文档ID）
            List<ReferenceVO> references;
            if (request.getDocumentIds() != null && !request.getDocumentIds().isEmpty()) {
                // 使用指定的文档
                references = getReferencesByIds(request.getDocumentIds());
            } else {
                // 搜索相关文档
                references = searchReferences(
                        request.getQuestion(), 
                        userId, 
                        request.getTopK() != null ? request.getTopK() : 3
                );
            }

            // 3. 构建上下文
            String context = buildContext(references);
            
            // 4. 获取历史消息
            List<Message> historyMessages = messageMapper.selectRecentMessages(conversation.getId(), 10);

            // 5. 保存用户消息
            Message userMessage = Message.builder()
                    .conversationId(conversation.getId())
                    .role("user")
                    .content(request.getQuestion())
                    .refIds(references.stream()
                            .map(r -> String.valueOf(r.getDocumentId()))
                            .collect(Collectors.joining(",")))
                    .referenceContent(toJsonString(references))
                    .build();
            messageMapper.insert(userMessage);

            // 6. 构建提示词
            String prompt = buildPrompt(context, historyMessages, request.getQuestion());

            // 7. 流式调用 AI
            AtomicReference<String> fullResponse = new AtomicReference<>("");
            
            aiConfig.chatStream(prompt, request.getProvider())
                    .subscribe(
                        // onNext
                        chunk -> {
                            if (chunk != null && !"[DONE]".equals(chunk)) {
                                fullResponse.updateAndGet(v -> v + chunk);
                                try {
                                    emitter.send(SseEmitter.event()
                                            .name("message")
                                            .data(chunk));
                                } catch (IOException e) {
                                    log.error("SSE 发送失败", e);
                                }
                            }
                        },
                        // onError
                        error -> {
                            log.error("AI 调用失败", error);
                            try {
                                emitter.send(SseEmitter.event()
                                        .name("error")
                                        .data("AI 调用失败: " + error.getMessage()));
                                emitter.completeWithError(error);
                            } catch (IOException e) {
                                log.error("SSE 发送失败", e);
                            }
                        },
                        // onComplete
                        () -> {
                            try {
                                // 保存 AI 回复
                                String aiResponse = fullResponse.get();
                                Message aiMessage = Message.builder()
                                        .conversationId(conversation.getId())
                                        .role("assistant")
                                        .content(aiResponse.isEmpty() ? "[无响应]" : aiResponse)
                                        .refIds(references.stream()
                                                .map(r -> String.valueOf(r.getDocumentId()))
                                                .collect(Collectors.joining(",")))
                                        .referenceContent(toJsonString(references))
                                        .build();
                                messageMapper.insert(aiMessage);

                                // 更新会话标题（如果还没有标题）
                                if (conversation.getTitle() == null || conversation.getTitle().isEmpty()) {
                                    String title = request.getQuestion().length() > 30 
                                            ? request.getQuestion().substring(0, 30) + "..." 
                                            : request.getQuestion();
                                    conversation.setTitle(title);
                                    conversationMapper.updateById(conversation);
                                }

                                emitter.send(SseEmitter.event()
                                        .name("complete")
                                        .data("{\"conversationId\": " + conversation.getId() + "}"));
                                emitter.complete();
                            } catch (Exception e) {
                                log.error("SSE 完成失败", e);
                                emitter.completeWithError(e);
                            }
                        }
                    );

        } catch (Exception e) {
            log.error("聊天处理失败", e);
            try {
                emitter.send(SseEmitter.event()
                        .name("error")
                        .data("处理失败: " + e.getMessage()));
                emitter.complete();
            } catch (IOException ex) {
                log.error("SSE 发送失败", ex);
            }
        }

        return emitter;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageVO chat(ChatRequest request, Long userId) {
        // 1. 获取或创建会话
        Conversation conversation = getOrCreateConversation(request.getConversationId(), userId);

        // 2. 检索相关文档（优先使用指定的文档ID）
        List<ReferenceVO> references;
        if (request.getDocumentIds() != null && !request.getDocumentIds().isEmpty()) {
            references = getReferencesByIds(request.getDocumentIds());
        } else {
            references = searchReferences(
                    request.getQuestion(),
                    userId,
                    request.getTopK() != null ? request.getTopK() : 3
            );
        }

        // 3. 构建上下文
        String context = buildContext(references);

        // 4. 获取历史消息
        List<Message> historyMessages = messageMapper.selectRecentMessages(conversation.getId(), 10);

        // 5. 保存用户消息
        Message userMessage = Message.builder()
                .conversationId(conversation.getId())
                .role("user")
                .content(request.getQuestion())
                .refIds(references.stream()
                        .map(r -> String.valueOf(r.getDocumentId()))
                        .collect(Collectors.joining(",")))
                .referenceContent(toJsonString(references))
                .build();
        messageMapper.insert(userMessage);

        // 6. 构建提示词并调用 AI
        String prompt = buildPrompt(context, historyMessages, request.getQuestion());
        String aiResponse = aiConfig.chat(prompt, request.getProvider());

        // 7. 保存 AI 回复
        Message aiMessage = Message.builder()
                .conversationId(conversation.getId())
                .role("assistant")
                .content(aiResponse)
                .refIds(references.stream()
                        .map(r -> String.valueOf(r.getDocumentId()))
                        .collect(Collectors.joining(",")))
                .referenceContent(toJsonString(references))
                .build();
        messageMapper.insert(aiMessage);

        // 8. 更新会话标题
        if (conversation.getTitle() == null || conversation.getTitle().isEmpty()) {
            String title = request.getQuestion().length() > 30
                    ? request.getQuestion().substring(0, 30) + "..."
                    : request.getQuestion();
            conversation.setTitle(title);
            conversationMapper.updateById(conversation);
        }

        // 9. 返回结果
        return MessageVO.builder()
                .id(aiMessage.getId())
                .conversationId(conversation.getId())
                .role("assistant")
                .content(aiResponse)
                .references(references)
                .createTime(aiMessage.getCreateTime())
                .build();
    }

    @Override
    public List<Conversation> listConversations(Long userId) {
        // 匿名用户（userId=0 或 null）不允许获取会话列表
        if (userId == null || userId <= 0) {
            log.warn("匿名用户尝试获取会话列表");
            return new ArrayList<>();
        }
        
        List<Conversation> conversations = conversationMapper.selectList(
                new LambdaQueryWrapper<Conversation>()
                        .eq(Conversation::getUserId, userId)
                        .eq(Conversation::getDeleted, 0)
                        .orderByDesc(Conversation::getUpdateTime)
        );
        
        // 使用 LinkedHashMap 去重，保留首次出现的会话
        return conversations.stream()
                .collect(java.util.stream.Collectors.collectingAndThen(
                        java.util.stream.Collectors.toMap(
                                Conversation::getId,
                                c -> c,
                                (a, b) -> a,
                                LinkedHashMap::new
                        ),
                        map -> new ArrayList<>(map.values())
                ));
    }

    @Override
    public ConversationVO getConversationDetail(Long conversationId, Long userId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException("会话不存在");
        }
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该会话");
        }

        List<Message> messages = messageMapper.selectByConversationId(conversationId);
        List<MessageVO> messageVOs = messages.stream()
                .map(this::convertToMessageVO)
                .collect(Collectors.toList());

        return ConversationVO.builder()
                .id(conversation.getId())
                .title(conversation.getTitle())
                .createTime(conversation.getCreateTime())
                .messages(messageVOs)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Conversation createConversation(Long userId, String title) {
        Conversation conversation = Conversation.builder()
                .title(title != null && !title.isEmpty() ? title : "新对话")
                .userId(userId)
                .build();
        conversationMapper.insert(conversation);
        return conversation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteConversation(Long conversationId, Long userId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException("会话不存在");
        }
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该会话");
        }

        // 物理删除会话下的所有消息
        jdbcTemplate.update("DELETE FROM kb_message WHERE conversation_id = ?", conversationId);

        // 物理删除会话
        jdbcTemplate.update("DELETE FROM kb_conversation WHERE id = ?", conversationId);
        
        log.info("物理删除会话: id={}, userId={}", conversationId, userId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Conversation updateConversation(Long conversationId, Long userId, String title) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException("会话不存在");
        }
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException("无权修改该会话");
        }

        conversation.setTitle(title);
        conversationMapper.updateById(conversation);
        
        log.info("更新会话: id={}, title={}", conversationId, title);
        return conversation;
    }

    @Override
    public List<ReferenceVO> searchReferences(String question, Long userId, int topK) {
        // 搜索相关文档
        List<Document> documents = documentMapper.searchDocuments(question, userId, topK * 2);

        // 如果没有找到文档，返回空列表
        if (documents == null || documents.isEmpty()) {
            return new ArrayList<>();
        }

        // 计算相似度并排序（简单的关键词匹配）
        List<ReferenceVO> references = documents.stream()
                .map(doc -> {
                    double score = calculateRelevance(question, doc.getContent());
                    String snippet = extractSnippet(doc.getContent(), question);
                    return ReferenceVO.builder()
                            .documentId(doc.getId())
                            .title(doc.getTitle())
                            .content(snippet)
                            .score(score)
                            .build();
                })
                .sorted(Comparator.comparingDouble(ReferenceVO::getScore).reversed())
                .limit(topK)
                .collect(Collectors.toList());

        return references;
    }

    /**
     * 根据指定文档ID获取引用
     */
    private List<ReferenceVO> getReferencesByIds(List<Long> documentIds) {
        if (documentIds == null || documentIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Document> documents = documentMapper.selectBatchIds(documentIds);
        if (documents == null || documents.isEmpty()) {
            return new ArrayList<>();
        }
        
        return documents.stream()
                .map(doc -> {
                    String snippet = extractSnippet(doc.getContent(), "");
                    return ReferenceVO.builder()
                            .documentId(doc.getId())
                            .title(doc.getTitle())
                            .content(snippet)
                            .score(1.0) // 指定文档默认相关度为100%
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取或创建会话
     */
    private Conversation getOrCreateConversation(Long conversationId, Long userId) {
        if (conversationId != null && conversationId > 0) {
            Conversation conversation = conversationMapper.selectById(conversationId);
            if (conversation != null && conversation.getUserId().equals(userId)) {
                return conversation;
            }
            // 会话不存在或不属于当前用户，不再自动创建新会话
            log.warn("会话不存在或无权访问: conversationId={}, userId={}", conversationId, userId);
            throw new BusinessException("会话不存在或无权访问");
        }
        // conversationId 为空或 0 时创建新会话
        return createConversation(userId, null);
    }

    /**
     * 构建上下文
     */
    private String buildContext(List<ReferenceVO> references) {
        if (references == null || references.isEmpty()) {
            return "没有找到相关的文档内容。";
        }

        StringBuilder context = new StringBuilder();
        context.append("以下是相关的文档内容：\n\n");

        for (int i = 0; i < references.size(); i++) {
            ReferenceVO ref = references.get(i);
            context.append(String.format("【文档 %d】%s\n%s\n\n", 
                    i + 1, ref.getTitle(), ref.getContent()));
        }

        return context.toString();
    }

    /**
     * 构建提示词
     */
    private String buildPrompt(String context, List<Message> history, String question) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("你是一个专业的企业知识库问答助手。请根据提供的文档内容来回答用户的问题。\n\n");
        prompt.append("【重要规则】\n");
        prompt.append("1. 只根据提供的文档内容回答，不要编造信息\n");
        prompt.append("2. 如果文档中没有相关内容，请明确告知用户\n");
        prompt.append("3. 回答要准确、简洁、有条理\n");
        prompt.append("4. 如果需要，可以在回答中标注文档来源\n\n");
        
        prompt.append("【相关文档内容】\n");
        prompt.append(context);
        prompt.append("\n\n");

        // 添加历史对话
        if (history != null && !history.isEmpty()) {
            prompt.append("【对话历史】\n");
            for (Message msg : history) {
                String role = msg.getRole().equals("user") ? "用户" : "助手";
                prompt.append(role).append(": ").append(msg.getContent()).append("\n");
            }
            prompt.append("\n");
        }

        prompt.append("【当前问题】\n");
        prompt.append(question);

        return prompt.toString();
    }

    /**
     * 计算相关性分数
     */
    private double calculateRelevance(String query, String content) {
        if (content == null || content.isEmpty()) {
            return 0.0;
        }

        String[] queryWords = query.toLowerCase().split("\\s+");
        String contentLower = content.toLowerCase();
        
        int matchCount = 0;
        for (String word : queryWords) {
            if (contentLower.contains(word)) {
                matchCount++;
            }
        }
        
        return (double) matchCount / queryWords.length;
    }

    /**
     * 提取相关片段
     */
    private String extractSnippet(String content, String query, int contextLength) {
        if (content == null || content.isEmpty()) {
            return "";
        }

        // 找到第一个匹配的关键词位置
        String contentLower = content.toLowerCase();
        String queryLower = query.toLowerCase();
        
        int matchIndex = -1;
        String[] queryWords = queryLower.split("\\s+");
        for (String word : queryWords) {
            if (word.length() > 2) {
                int idx = contentLower.indexOf(word);
                if (idx >= 0 && (matchIndex < 0 || idx < matchIndex)) {
                    matchIndex = idx;
                }
            }
        }

        if (matchIndex < 0) {
            // 没有找到匹配，返回开头部分
            return content.length() > contextLength 
                    ? content.substring(0, contextLength) + "..." 
                    : content;
        }

        // 以匹配位置为中心提取片段
        int start = Math.max(0, matchIndex - contextLength / 4);
        int end = Math.min(content.length(), matchIndex + contextLength * 3 / 4);
        
        String snippet = content.substring(start, end);
        if (start > 0) {
            snippet = "..." + snippet;
        }
        if (end < content.length()) {
            snippet = snippet + "...";
        }
        
        return snippet;
    }

    private String extractSnippet(String content, String query) {
        return extractSnippet(content, query, 500);
    }

    /**
     * 安全地将对象转换为 JSON 字符串
     */
    private String toJsonString(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.warn("JSON 序列化失败: {}", e.getMessage());
            return "[]";
        }
    }

    /**
     * 转换消息为 VO
     */
    private MessageVO convertToMessageVO(Message message) {
        List<ReferenceVO> references = new ArrayList<>();
        if (message.getReferenceContent() != null && !message.getReferenceContent().isEmpty()) {
            try {
                references = objectMapper.readValue(
                        message.getReferenceContent(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, ReferenceVO.class)
                );
            } catch (Exception e) {
                log.warn("解析引用内容失败", e);
            }
        }

        return MessageVO.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .role(message.getRole())
                .content(message.getContent())
                .references(references)
                .createTime(message.getCreateTime())
                .build();
    }
}
