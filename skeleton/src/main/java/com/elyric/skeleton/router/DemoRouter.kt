package com.elyric.skeleton.router

import android.util.Log
import com.elyric.skeleton.page.PageNode
import com.elyric.skeleton.page.PageType

/** 路由管理器：全局单例路由表。 */
object DemoRouter {

    val routersMap: MutableMap<String, PageNode> = mutableMapOf()

    fun addRouter(node: PageNode) {
        if (routersMap.containsKey(node.path)) {
            Log.w("DemoRouter", "Duplicate path, overwriting: ${node.path}")
        }
        routersMap[node.path] = node
    }

    fun getRouter(path: String): PageNode? = routersMap[path]

    fun removeRouter(path: String): PageNode? = routersMap.remove(path)

    /** 根节点的直接子节点。 */
    fun getRoots(): List<PageNode> = getChildren("/")

    /**
     * 获取指定路径的直接子节点（深度 + 1），文件夹排在文件前面。
     *
     * 例如 parentPath = "/app/"，返回 "/app/ui/" 与 "/app/button"，
     * 但不返回 "/app/ui/dialog"（深度超过 1）。
     */
    fun getChildren(parentPath: String): List<PageNode> {
        return routersMap.values
            .filter { isDirectChild(parentPath, it.path) }
            .sortedWith(
                compareBy(
                    { if (it.type == PageType.FOLDER) 0 else 1 },
                    { it.path }
                )
            )
    }

    private fun isDirectChild(parentPath: String, childPath: String): Boolean {
        if (childPath == parentPath) return false
        if (!childPath.startsWith(parentPath)) return false

        val remaining = childPath.removePrefix(parentPath)
        return when {
            // 子文件夹：剩余部分只有一段且末尾带 /，如 "ui/"
            remaining.endsWith("/") -> !remaining.dropLast(1).contains("/")
            // 子文件：剩余部分不含 /，如 "button"
            else -> !remaining.contains("/")
        }
    }

    fun forRange(action: (String, PageNode) -> Unit) {
        routersMap.forEach { (path, node) -> action(path, node) }
    }
}
