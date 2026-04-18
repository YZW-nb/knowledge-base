package com.enterprise.knowledge.service;

import com.enterprise.knowledge.dto.ChatRequest;
import com.enterprise.knowledge.entity.Conversation;
import com.enterprise.knowledge.vo.MessageVO;
import com.enterprise.knowledge.vo.ReferenceVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ChatService 单元测试
 */
@SpringBootTest
class ChatServiceTest {

    @Autowired
    private ChatService chatService;

    @Test
    void testCreateConversation() {
        // 创建会话
        Conversation conv = chatService.createConversation(1L, "测试会话");
        
        assertNotNull(conv);
        assertEquals("测试会话", conv.getTitle());
        assertEquals(1L, conv.getUserId());
    }

    @Test
    void testSearchReferences() {
        // 测试搜索参考文档
        List<ReferenceVO> refs = chatService.searchReferences("测试", 1L, 3);
        
        assertNotNull(refs);
        // 不应抛出异常
    }

    @Test
    void testListConversations_AnonymousUser() {
        // 匿名用户不应获取会话列表
        List<Conversation> conversations = chatService.listConversations(null);
        assertTrue(conversations.isEmpty());
        
        List<Conversation> conversations2 = chatService.listConversations(0L);
        assertTrue(conversations2.isEmpty());
    }

    @Test
    void testChatRequest() {
        // 测试请求对象构建
        ChatRequest request = new ChatRequest();
        request.setQuestion("这是一个测试问题");
        request.setProvider("siliconflow");
        request.setTopK(5);
        
        assertEquals("这是一个测试问题", request.getQuestion());
        assertEquals("siliconflow", request.getProvider());
        assertEquals(5, request.getTopK());
    }

    @Test
    void testMessageVO() {
        // 测试消息VO构建
        MessageVO vo = MessageVO.builder()
                .id(1L)
                .conversationId(100L)
                .role("assistant")
                .content("测试回复内容")
                .references(Arrays.asList(
                        ReferenceVO.builder()
                                .documentId(1L)
                                .title("测试文档")
                                .score(0.95)
                                .build()
                ))
                .build();
        
        assertNotNull(vo);
        assertEquals(1L, vo.getId());
        assertEquals("assistant", vo.getRole());
        assertEquals(1, vo.getReferences().size());
    }
}
