package com.elyric.skeleton.annotation

import com.elyric.skeleton.page.PageType

/**
 * 标记一个 Demo 页面（文件夹或测试页）。
 *
 * 路径规则：
 * - 文件夹路径末尾带 `/`，如 `/app/`、`/app/ui/`
 * - 文件路径末尾不带 `/`，如 `/app/ui/button`
 * - 根路径为 `/`
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class DemoPage(
    val path: String,
    val title: String,
    val description: String = "",
    val type: PageType = PageType.FILE
)
