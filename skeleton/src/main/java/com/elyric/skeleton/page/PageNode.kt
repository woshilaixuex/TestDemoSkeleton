package com.elyric.skeleton.page

/** 路由表中的一个节点。KSP 处理器根据 @DemoPage 生成。 */
data class PageNode(
    val path: String,
    val title: String,
    val description: String,
    val type: PageType,
    val hostType: HostType,
    val clazz: Class<*>?        // FOLDER 时为 null
)
