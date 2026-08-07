package com.elyric.testdemo2.demo.base.core.activity

import android.content.Intent
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.elyric.skeleton.annotation.DemoPage

@DemoPage(
    path = "/base/core/activity/lifecycle",
    title = "生命周期探索",
    description = "ActivityA 跳转 ActivityB（不透明铺满/透明两种状态），对比生命周期回调时序"
)
class ActivityA : LifecycleLoggingActivity(path = "/base/core/activity/lifecycle", logTag = "A") {

    override fun onBuildHeader(container: LinearLayout) {
        val padding = (16 * resources.displayMetrics.density).toInt()
        container.setPadding(padding, padding, padding, padding)

        container.addView(TextView(this).apply {
            text = "ActivityA\n启动 ActivityB，观察下方共享日志的回调时序"
            gravity = Gravity.START
        })

        container.addView(Button(this).apply {
            text = "不透明铺满启动 B（A 会 onStop）"
            setOnClickListener { startActivity(Intent(this@ActivityA, ActivityBOpaque::class.java)) }
        })

        container.addView(Button(this).apply {
            text = "透明对话框式启动 B（A 不会 onStop）"
            setOnClickListener { startActivity(Intent(this@ActivityA, ActivityBTranslucent::class.java)) }
        })

        container.addView(Button(this).apply {
            text = "清空日志"
            setOnClickListener { LifecycleLogger.clear() }
        })
    }
}
