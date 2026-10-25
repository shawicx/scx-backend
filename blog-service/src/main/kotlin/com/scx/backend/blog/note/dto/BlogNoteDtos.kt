package com.scx.backend.blog.note.dto

import com.scx.backend.blog.entity.BlogNote
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

/**
 * @description 博客随笔相关 DTO（管理端 CRUD / 列表查询 / 公开列表）
 */

/** 公开随笔列表查询参数（经网关白名单匿名可访问） */
@Schema(description = "公开随笔列表查询参数")
data class PublicNoteQueryDto(
    @Schema(description = "页码，从 1 开始", defaultValue = "1")
    val page: Int = 1,

    @Schema(description = "每页条数（上限 50）", defaultValue = "20")
    @field:Max(value = 50, message = "每页条数不能超过50")
    val limit: Int = 20,
)

/** 公开随笔列表项 */
@Schema(description = "公开随笔列表项")
data class NotePublicListItemDto(
    @Schema(description = "随笔 ID") val id: String,
    @Schema(description = "随笔内容") val content: String,
    @Schema(description = "发布时间") val publishedAt: LocalDateTime?,
    @Schema(description = "创建时间") val createdAt: LocalDateTime,
)

/** 公开随笔列表响应 */
@Schema(description = "公开随笔列表响应")
data class NotePublicListResponseDto(
    @Schema(description = "随笔列表（发布时间倒序）") val list: List<NotePublicListItemDto>,
    @Schema(description = "总数") val total: Long,
    @Schema(description = "页码") val page: Int,
    @Schema(description = "每页条数") val limit: Int,
)

/** 管理端随笔列表查询参数 */
@Schema(description = "管理端随笔列表查询参数")
data class AdminNoteQueryDto(
    @Schema(description = "页码，从 1 开始", defaultValue = "1")
    val page: Int = 1,

    @Schema(description = "每页条数", defaultValue = "10")
    val limit: Int = 10,

    @Schema(description = "按状态过滤（0 草稿 / 1 已发布 / 2 已归档）")
    @field:Min(value = 0, message = "状态取值只能为0、1或2")
    @field:Max(value = 2, message = "状态取值只能为0、1或2")
    val status: Int? = null,
)

/** 管理端随笔项 */
@Schema(description = "管理端随笔项")
data class NoteAdminDto(
    @Schema(description = "随笔 ID") val id: String,
    @Schema(description = "随笔内容") val content: String,
    @Schema(description = "状态（0 草稿 / 1 已发布 / 2 已归档）") val status: Int,
    @Schema(description = "发布时间（未发布为 null）") val publishedAt: LocalDateTime?,
    @Schema(description = "创建时间") val createdAt: LocalDateTime,
    @Schema(description = "更新时间") val updatedAt: LocalDateTime,
) {
    companion object {
        /**
         * @description 实体转管理端随笔 DTO
         * @param note 随笔实体
         * @return NoteAdminDto 管理端随笔项
         */
        fun from(note: BlogNote): NoteAdminDto = NoteAdminDto(
            id = note.id,
            content = note.content,
            status = note.status,
            publishedAt = note.publishedAt,
            createdAt = note.createdAt,
            updatedAt = note.updatedAt,
        )
    }
}

/** 管理端随笔列表响应 */
@Schema(description = "管理端随笔列表响应")
data class NoteAdminListResponseDto(
    @Schema(description = "随笔列表（创建时间倒序）") val list: List<NoteAdminDto>,
    @Schema(description = "总数") val total: Long,
    @Schema(description = "页码") val page: Int,
    @Schema(description = "每页条数") val limit: Int,
)

/** 创建随笔请求（创建后为草稿，发布走独立接口） */
@Schema(description = "创建随笔请求")
data class CreateNoteDto(
    @Schema(description = "随笔内容", required = true)
    @field:NotBlank(message = "随笔内容不能为空")
    @field:Size(max = 10000, message = "随笔内容不能超过10000个字符")
    val content: String,
)

/** 更新随笔请求（不改变发布状态） */
@Schema(description = "更新随笔请求")
data class UpdateNoteDto(
    @Schema(description = "随笔内容", required = true)
    @field:NotBlank(message = "随笔内容不能为空")
    @field:Size(max = 10000, message = "随笔内容不能超过10000个字符")
    val content: String,
)
