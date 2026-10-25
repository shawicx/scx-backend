package com.scx.backend.blog.repository

import com.scx.backend.blog.entity.BlogNote
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

/**
 * @description 博客随笔仓库（公开列表 + 管理端列表/详情）
 */
interface BlogNoteRepository : JpaRepository<BlogNote, String> {

    /**
     * @description 按 id 查未删除随笔（管理端）
     * @param id 随笔 ID
     * @return BlogNote? 未删除的随笔
     */
    fun findFirstByIdAndDeletedAtIsNull(id: String): BlogNote?

    /**
     * @description 未删除随笔分页（管理列表，无状态过滤）
     * @param pageable 分页与排序参数
     * @return Page<BlogNote> 分页结果
     */
    fun findAllByDeletedAtIsNull(pageable: Pageable): Page<BlogNote>

    /**
     * @description 指定状态的未删除随笔分页（公开列表传已发布，管理列表按状态过滤）
     * @param status 随笔状态
     * @param pageable 分页与排序参数
     * @return Page<BlogNote> 分页结果
     */
    fun findAllByDeletedAtIsNullAndStatus(status: Int, pageable: Pageable): Page<BlogNote>
}
