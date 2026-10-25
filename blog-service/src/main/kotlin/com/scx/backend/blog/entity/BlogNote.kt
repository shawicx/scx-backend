package com.scx.backend.blog.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDateTime

/**
 * @description 博客随笔实体（无标题/slug 的短内容记录）
 *
 * status：0 草稿 / 1 已发布 / 2 已归档。
 * 公开可见 = status=1 且 deletedAt 为空。
 * "authorId" 为跨服务逻辑引用（users 表），不建 JPA 关联。
 */
@Entity
@Table(name = "blog_notes")
class BlogNote(

    @Id
    @Column(name = "id", length = 30, nullable = false)
    var id: String,

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    var content: String,

    @Column(name = "\"authorId\"", length = 30)
    var authorId: String? = null,

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "status", nullable = false, columnDefinition = "smallint")
    var status: Int = STATUS_DRAFT,

    @Column(name = "\"publishedAt\"")
    var publishedAt: LocalDateTime? = null,

    @Column(name = "\"createdAt\"", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "\"updatedAt\"", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "\"deletedAt\"")
    var deletedAt: LocalDateTime? = null,
) {
    companion object {
        const val STATUS_DRAFT = 0
        const val STATUS_PUBLISHED = 1
        const val STATUS_ARCHIVED = 2
    }
}
