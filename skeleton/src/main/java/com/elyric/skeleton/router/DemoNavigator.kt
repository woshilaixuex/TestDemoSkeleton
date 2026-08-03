package com.elyric.skeleton.router

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import com.elyric.skeleton.page.HostType
import com.elyric.skeleton.page.PageType
import com.elyric.skeleton.ui.PageHostActivity

/** 导航器：根据路由路径启动对应的 Activity 或 Fragment 宿主。 */
object DemoNavigator {

    /**
     * 导航到指定路径。
     * @param path   路由路径，如 "/app/ui/button"
     * @param bundle 可选参数，传递给目标页面
     */
    fun navigate(context: Context, path: String, bundle: Bundle? = null) {
        val node = DemoRouter.getRouter(path)
        if (node == null) {
            Log.w("DemoNavigator", "Route not found: $path")
            return
        }

        if (node.type == PageType.FOLDER) {
            Log.w("DemoNavigator", "Cannot navigate to folder node: $path")
            return
        }

        val clazz = node.clazz ?: run {
            Log.e("DemoNavigator", "FILE node has null clazz: $path")
            return
        }

        when (node.hostType) {
            HostType.ACTIVITY -> {
                val intent = Intent(context, clazz).apply {
                    bundle?.let { putExtras(it) }
                }
                context.startActivity(intent)
            }

            HostType.FRAGMENT -> {
                val intent = PageHostActivity.newIntent(
                    context = context,
                    fragmentClassName = clazz.name,
                    title = node.title,
                    bundle = bundle
                )
                context.startActivity(intent)
            }
        }
    }
}
