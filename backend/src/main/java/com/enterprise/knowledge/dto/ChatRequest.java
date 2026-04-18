package com.enterprise.knowledge.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

/**
 * 聊天请求DTO
 */
@Data
@Schema(description = "聊天请求")
public class ChatRequest {

    @Schema(description = "会话ID（新建会话时为空）")
    private Long conversationId;

    @NotBlank(message = "问题内容不能为空")
    @Schema(description = "用户问题")
    private String question;

    @Schema(description = "AI提供商：chatglm, openai, deepseek")
    private String provider;

    @Schema(description = "引用数量")
    private Integer topK = 3;
    
    @Schema(description = "指定要引用的文档ID列表")
    private List<Long> documentIds;
}
