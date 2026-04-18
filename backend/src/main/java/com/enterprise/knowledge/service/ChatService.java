package com.enterprise.knowledge.service;

import com.enterprise.knowledge.dto.ChatRequest;
import com.enterprise.knowledge.entity.Conversation;
import com.enterprise.knowledge.entity.Message;
import com.enterprise.knowledge.vo.ConversationVO;
import com.enterprise.knowledge.vo.MessageVO;
import com.enterprise.knowledge.vo.ReferenceVO;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 聊天服务接口
 */
public interface ChatService {

    /**
     * 发送消息并获取流式响应（SSE）
     */
    SseEmitter chatStream(ChatRequest request, Long userId);

    /**
     * 发送消息并获取完整响应
     */
    MessageVO chat(ChatRequest request, Long userId);

    /**
     * 获取会话列表
     */
    List<Conversation> listConversations(Long userId);

    /**
     * 获取会话详情
     */
    ConversationVO getConversationDetail(Long conversationId, Long userId);

    /**
     * 创建新会话
     */
    Conversation createConversation(Long userId, String title);

    /**
     * 删除会话
     */
    boolean deleteConversation(Long conversationId, Long userId);

    /**
     * 更新会话
     */
    Conversation updateConversation(Long conversationId, Long userId, String title);

    /**
     * 获取检索到的参考文档
     */
    List<ReferenceVO> searchReferences(String question, Long userId, int topK);
}
