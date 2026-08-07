package com.elyric.testdemo2.demo.base.core.activity

import android.os.Bundle
import android.widget.LinearLayout
import com.elyric.skeleton.page.BaseActivityPage

/**
 * 统一记录生命周期回调并展示共享日志列表的基类。
 * 子类只需通过 [onBuildHeader] 往顶部区域塞自己的控件。
 */
abstract class LifecycleLoggingActivity(
    path: String,
    private val logTag: String
) : BaseActivityPage(path) {

    private lateinit var logView: LifecycleLogView
    private val logListener: (List<String>) -> Unit = { logView.render(it) }

    protected abstract fun onBuildHeader(container: LinearLayout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        log("onCreate")

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        onBuildHeader(header)

        logView = LifecycleLogView(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(header, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            addView(logView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        }
        setContentView(root)

        LifecycleLogger.addListener(logListener)
    }

    override fun onStart() {
        super.onStart()
        log("onStart")
    }

    override fun onResume() {
        super.onResume()
        log("onResume")
    }

    override fun onPause() {
        log("onPause")
        super.onPause()
    }

    override fun onStop() {
        log("onStop")
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        log("onRestart")
    }

    override fun onDestroy() {
        log("onDestroy")
        LifecycleLogger.removeListener(logListener)
        super.onDestroy()
    }

    private fun log(event: String) = LifecycleLogger.log(logTag, event)
}
