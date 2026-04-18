package com.enterprise.knowledge.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 文档实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("kb_document")
public class Document {

    /**
     * 文档ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 文档标题
     */
    private String title;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文档内容（提取的文本）
     */
    private String content;

    /**
     * 文档摘要
     */
    private String summary;

    /**
     * 上传用户ID
     */
    private Long userId;

/**
     * 文档状态：0-处理中，1-已完成，2-失败
     */
    private Integer status;

    /**
     * 文档分类/标签（如：技术、HR、财务、规章制度等）
     */
    private String category;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记
     */
    @TableLogic
    private Integer deleted;
}
