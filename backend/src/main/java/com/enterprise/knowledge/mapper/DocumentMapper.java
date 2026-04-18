package com.enterprise.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enterprise.knowledge.entity.Document;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文档 Mapper 接口
 */
@Mapper
public interface DocumentMapper extends BaseMapper<Document> {

    /**
     * 分页查询用户文档
     */
    IPage<Document> selectDocumentPage(Page<Document> page, @Param("userId") Long userId);

    /**
     * 全文搜索文档
     */
    List<Document> searchDocuments(@Param("keyword") String keyword, @Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 根据ID列表查询文档
     */
    List<Document> selectByIds(@Param("ids") List<Long> ids);
}
