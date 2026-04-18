package com.enterprise.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息响应VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "消息")
public class MessageVO {

    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "会话ID")
    private Long conversationId;

    @Schema(description = "角色：user, assistant")
    private String role;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "引用列表")
    private List<ReferenceVO> references;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
