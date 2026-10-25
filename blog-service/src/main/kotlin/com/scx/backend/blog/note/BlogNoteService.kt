package com.scx.backend.blog.note

import com.scx.backend.blog.entity.BlogNote
import com.scx.backend.blog.note.dto.AdminNoteQueryDto
import com.scx.backend.blog.note.dto.CreateNoteDto
import com.scx.backend.blog.note.dto.NoteAdminDto
import com.scx.backend.blog.note.dto.NoteAdminListResponseDto
import com.scx.backend.blog.note.dto.NotePublicListItemDto
import com.scx.backend.blog.note.dto.NotePublicListResponseDto
import com.scx.backend.blog.note.dto.PublicNoteQueryDto
import com.scx.backend.blog.note.dto.UpdateNoteDto
import com.scx.backend.blog.repository.BlogNoteRepository
import com.scx.backend.common.exception.SystemException
import com.scx.backend.common.util.IdGenerator
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

/**
 * @description 博客随笔服务（管理端 CRUD / 状态流转 + 公开列表）
 *
 * 状态流转：草稿(0) ⇄ 已发布(1) → 已归档(2)；软删除独立于状态机。
 * 公开可见 = status=1 且未删除；已删除随笔不再参与任何状态流转。
 */
@Service
class BlogNoteService(
    private val noteRepository: BlogNoteRepository,
) {

    /**
     * @description 公开随笔分页列表（仅已发布未删除；发布时间倒序，未发布回退创建时间）
     * @param dto 查询参数
     * @return NotePublicListResponseDto 分页列表
     */
    @Transactional(readOnly = true)
    fun publicList(dto: PublicNoteQueryDto): NotePublicListResponseDto {
        val pageable = PageRequest.of(
            dto.page - 1,
            dto.limit,
            Sort.by(Sort.Direction.DESC, "publishedAt").and(Sort.by(Sort.Direction.DESC, "createdAt")),
        )
        val page = noteRepository.findAllByDeletedAtIsNullAndStatus(BlogNote.STATUS_PUBLISHED, pageable)
        return NotePublicListResponseDto(
            list = page.content.map { toPublicListItem(it) },
            total = page.totalElements,
            page = dto.page,
            limit = dto.limit,
        )
    }

    /**
     * @description 管理端随笔分页列表（含草稿/归档；创建时间倒序，支持状态过滤）
     * @param dto 查询参数
     * @return NoteAdminListResponseDto 分页列表
     */
    @Transactional(readOnly = true)
    fun adminList(dto: AdminNoteQueryDto): NoteAdminListResponseDto {
        val pageable = PageRequest.of(dto.page - 1, dto.limit, Sort.by(Sort.Direction.DESC, "createdAt"))
        val page = if (dto.status != null) {
            noteRepository.findAllByDeletedAtIsNullAndStatus(dto.status, pageable)
        } else {
            noteRepository.findAllByDeletedAtIsNull(pageable)
        }
        return NoteAdminListResponseDto(
            list = page.content.map { NoteAdminDto.from(it) },
            total = page.totalElements,
            page = dto.page,
            limit = dto.limit,
        )
    }

    /**
     * @description 管理端随笔详情
     * @param id 随笔 ID
     * @return NoteAdminDto 详情
     */
    @Transactional(readOnly = true)
    fun adminGet(id: String): NoteAdminDto = NoteAdminDto.from(requireNote(id))

    /**
     * @description 创建随笔（初始为草稿）
     * @param dto 创建请求
     * @param authorId 创建管理员 ID（网关注入）
     * @return NoteAdminDto 创建后的详情
     */
    @Transactional
    fun create(dto: CreateNoteDto, authorId: String): NoteAdminDto {
        val note = noteRepository.save(
            BlogNote(
                id = IdGenerator.nextId(),
                content = dto.content,
                authorId = authorId,
                status = BlogNote.STATUS_DRAFT,
            ),
        )
        return NoteAdminDto.from(note)
    }

    /**
     * @description 更新随笔内容（不改变发布状态）
     * @param id 随笔 ID
     * @param dto 更新请求
     * @return NoteAdminDto 更新后的详情
     */
    @Transactional
    fun update(id: String, dto: UpdateNoteDto): NoteAdminDto {
        val note = requireNote(id)
        note.content = dto.content
        note.updatedAt = LocalDateTime.now()
        noteRepository.save(note)
        return NoteAdminDto.from(note)
    }

    /**
     * @description 发布随笔（草稿/归档 → 已发布；首次发布落发布时间）
     * @param id 随笔 ID
     * @return NoteAdminDto 发布后的详情
     */
    @Transactional
    fun publish(id: String): NoteAdminDto = transition(id) { note ->
        note.status = BlogNote.STATUS_PUBLISHED
        if (note.publishedAt == null) note.publishedAt = LocalDateTime.now()
    }

    /**
     * @description 撤回随笔（已发布 → 草稿；保留首次发布时间）
     * @param id 随笔 ID
     * @return NoteAdminDto 撤回后的详情
     */
    @Transactional
    fun withdraw(id: String): NoteAdminDto = transition(id) { note ->
        note.status = BlogNote.STATUS_DRAFT
    }

    /**
     * @description 归档随笔（任意状态 → 已归档；公开列表不再可见）
     * @param id 随笔 ID
     * @return NoteAdminDto 归档后的详情
     */
    @Transactional
    fun archive(id: String): NoteAdminDto = transition(id) { note ->
        note.status = BlogNote.STATUS_ARCHIVED
    }

    /**
     * @description 删除随笔（软删除；公开与管理列表均不再可见，也不再参与状态流转）
     * @param id 随笔 ID
     */
    @Transactional
    fun delete(id: String) {
        val note = requireNote(id)
        val now = LocalDateTime.now()
        note.deletedAt = now
        note.updatedAt = now
        noteRepository.save(note)
    }

    /**
     * @description 执行状态流转并返回详情（已删除随笔经 requireNote 统一 404，不会进入流转）
     * @param id 随笔 ID
     * @param mutate 变更函数
     * @return NoteAdminDto 变更后的详情
     */
    private fun transition(id: String, mutate: (BlogNote) -> Unit): NoteAdminDto {
        val note = requireNote(id)
        mutate(note)
        note.updatedAt = LocalDateTime.now()
        noteRepository.save(note)
        return NoteAdminDto.from(note)
    }

    /**
     * @description 查找未删除随笔，不存在抛 9002
     * @param id 随笔 ID
     * @return BlogNote 随笔实体
     */
    private fun requireNote(id: String): BlogNote =
        noteRepository.findFirstByIdAndDeletedAtIsNull(id)
            ?: throw SystemException.dataNotFound("随笔不存在")

    /**
     * @description 随笔实体转公开列表项
     * @param note 公开随笔实体
     * @return NotePublicListItemDto 列表项
     */
    private fun toPublicListItem(note: BlogNote): NotePublicListItemDto =
        NotePublicListItemDto(
            id = note.id,
            content = note.content,
            publishedAt = note.publishedAt,
            createdAt = note.createdAt,
        )
}
