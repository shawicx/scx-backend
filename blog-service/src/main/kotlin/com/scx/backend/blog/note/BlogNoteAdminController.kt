package com.scx.backend.blog.note

import com.scx.backend.blog.note.dto.AdminNoteQueryDto
import com.scx.backend.blog.note.dto.CreateNoteDto
import com.scx.backend.blog.note.dto.NoteAdminDto
import com.scx.backend.blog.note.dto.NoteAdminListResponseDto
import com.scx.backend.blog.note.dto.UpdateNoteDto
import com.scx.backend.blog.security.AuthGuards
import com.scx.backend.common.dto.MessageDto
import com.scx.backend.commonaudit.annotation.OperationLog
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * @description 博客随笔管理控制器（管理员，经网关 RBAC 校验后转发）
 *
 * 管理接口统一挂 /blog/admin 前缀（不在网关公开白名单内）；
 * 身份经网关注入的 X-User-* 头解析，写操作要求管理员。
 */
@Tag(name = "博客管理-随笔", description = "随笔 CRUD 与发布/撤回/归档（需管理员）")
@RestController
@RequestMapping("/blog/admin/notes", produces = [MediaType.APPLICATION_JSON_VALUE])
class BlogNoteAdminController(
    private val noteService: BlogNoteService,
) {

    @Operation(summary = "随笔管理列表", description = "含草稿/归档；支持状态过滤")
    @GetMapping
    fun list(dto: AdminNoteQueryDto, request: HttpServletRequest): NoteAdminListResponseDto {
        AuthGuards.requireAdmin(request)
        return noteService.adminList(dto)
    }

    @Operation(summary = "随笔详情", description = "按 ID 查随笔")
    @GetMapping("/{id}")
    fun detail(
        @Parameter(description = "随笔 ID", required = true) @PathVariable id: String,
        request: HttpServletRequest,
    ): NoteAdminDto {
        AuthGuards.requireAdmin(request)
        return noteService.adminGet(id)
    }

    @OperationLog(module = "博客随笔", action = "创建随笔")
    @Operation(summary = "创建随笔", description = "创建后为草稿状态；发布走独立接口")
    @PostMapping(consumes = [MediaType.APPLICATION_JSON_VALUE])
    fun create(
        @Valid @RequestBody dto: CreateNoteDto,
        request: HttpServletRequest,
    ): NoteAdminDto {
        val principal = AuthGuards.requireAdmin(request)
        return noteService.create(dto, principal.userId)
    }

    @OperationLog(module = "博客随笔", action = "更新随笔")
    @Operation(summary = "更新随笔", description = "仅更新内容，不改变发布状态")
    @PutMapping("/{id}", consumes = [MediaType.APPLICATION_JSON_VALUE])
    fun update(
        @Parameter(description = "随笔 ID", required = true) @PathVariable id: String,
        @Valid @RequestBody dto: UpdateNoteDto,
        request: HttpServletRequest,
    ): NoteAdminDto {
        AuthGuards.requireAdmin(request)
        return noteService.update(id, dto)
    }

    @OperationLog(module = "博客随笔", action = "发布随笔")
    @Operation(summary = "发布随笔", description = "草稿/归档 → 已发布；首次发布落发布时间并出现在公开列表")
    @PostMapping("/{id}/publish")
    fun publish(
        @Parameter(description = "随笔 ID", required = true) @PathVariable id: String,
        request: HttpServletRequest,
    ): NoteAdminDto {
        AuthGuards.requireAdmin(request)
        return noteService.publish(id)
    }

    @OperationLog(module = "博客随笔", action = "撤回随笔")
    @Operation(summary = "撤回随笔", description = "已发布 → 草稿；公开列表立即不可见（保留首次发布时间）")
    @PostMapping("/{id}/withdraw")
    fun withdraw(
        @Parameter(description = "随笔 ID", required = true) @PathVariable id: String,
        request: HttpServletRequest,
    ): NoteAdminDto {
        AuthGuards.requireAdmin(request)
        return noteService.withdraw(id)
    }

    @OperationLog(module = "博客随笔", action = "归档随笔")
    @Operation(summary = "归档随笔", description = "任意状态 → 已归档；公开列表不再可见")
    @PostMapping("/{id}/archive")
    fun archive(
        @Parameter(description = "随笔 ID", required = true) @PathVariable id: String,
        request: HttpServletRequest,
    ): NoteAdminDto {
        AuthGuards.requireAdmin(request)
        return noteService.archive(id)
    }

    @OperationLog(module = "博客随笔", action = "删除随笔")
    @Operation(summary = "删除随笔", description = "软删除；公开列表与管理列表均不再可见")
    @DeleteMapping("/{id}")
    fun delete(
        @Parameter(description = "随笔 ID", required = true) @PathVariable id: String,
        request: HttpServletRequest,
    ): MessageDto {
        AuthGuards.requireAdmin(request)
        noteService.delete(id)
        return MessageDto("随笔已删除")
    }
}
