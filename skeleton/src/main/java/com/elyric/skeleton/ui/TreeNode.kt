package com.elyric.skeleton.ui

import com.elyric.skeleton.page.PageNode

/** 文件树 UI 的行数据模型。 */
data class TreeNode(
    val pageNode: PageNode,
    val depth: Int,             // 缩进层级，每级 16dp
    var isExpanded: Boolean     // 仅文件夹有效
)
