package com.enterprise.knowledge.dto;

import lombok.Data;

/**
 * 会话更新请求
 */
@Data
public class ConversationUpdateRequest {
    
    /**
     * 会话标题
     */
    private String title;
}
