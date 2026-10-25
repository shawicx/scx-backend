-- ============================================================
-- SCX Backend 博客域表（随笔）
-- 归属 blog-service，版本段 300+（V1 属 rbac/file，V2-V6 属 common-audit，
-- V100-V199 属 notification，V200+ 属 ai；单库多服务版本号不可冲突）
-- ============================================================
-- 设计要点：
--  * 主键/外键均为 TEXT（ULID），与全库一致；
--  * "authorId" 为跨服务逻辑引用（users 表），沿用 blog_posts 先例建
--    DDL 外键（CASCADE 删除），不建 JPA 关联；
--  * 无标题/slug，仅正文（TEXT），公开可见由 (status=1 已发布,
--    "deletedAt" IS NULL) 判定，索引按该判定组织。

-- 随笔（短内容记录，草稿/发布/归档三态 + 软删除）
CREATE TABLE blog_notes (
    id TEXT NOT NULL,
    content TEXT NOT NULL,
    "authorId" TEXT,
    status SMALLINT NOT NULL DEFAULT 0,
    "publishedAt" TIMESTAMP(6),
    "createdAt" TIMESTAMP(6) NOT NULL,
    "updatedAt" TIMESTAMP(6) NOT NULL,
    "deletedAt" TIMESTAMP(6),
    CONSTRAINT blog_notes_pkey PRIMARY KEY (id),
    CONSTRAINT blog_notes_author_fk FOREIGN KEY ("authorId")
        REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE
);
CREATE INDEX idx_blog_notes_public_listing ON blog_notes (status, "publishedAt");
