package com.scx.backend.blog.note

import com.scx.backend.blog.note.dto.NotePublicListResponseDto
import com.scx.backend.blog.note.dto.PublicNoteQueryDto
import com.scx.backend.common.decorator.Public
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * @description 博客公开随笔控制器（匿名可访问，经网关白名单放行）
 *
 * 仅返回已发布且未删除的随笔；草稿/归档/已删除不在列表中。
 */
@Tag(name = "博客公开-随笔", description = "公开随笔列表（无需登录）")
@Public
@RestController
@RequestMapping("/blog/notes", produces = [MediaType.APPLICATION_JSON_VALUE])
class BlogNotePublicController(
    private val noteService: BlogNoteService,
) {

    @Operation(summary = "公开随笔列表", description = "仅已发布随笔；发布时间倒序（未发布回退创建时间）")
    @GetMapping
    fun list(dto: PublicNoteQueryDto): NotePublicListResponseDto = noteService.publicList(dto)
}
