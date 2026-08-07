package com.elyric.testdemo2.demo.base.core.activity

import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * 不注册 @DemoPage，仅由 ActivityA 通过 Intent 启动。
 *
 * “是否透明/铺满全屏”决定 A 会不会走 onStop，而这个判断系统在启动 B 之前
 * 就依据 manifest 里静态声明的 theme 算好了，onCreate 里动态 setTheme 来不及生效，
 * 所以拆成两个 manifest 里各自声明主题的子类，而不是同一个类运行时切换。
 */
abstract class ActivityBBase(private val translucent: Boolean) :
    LifecycleLoggingActivity(path = "/base/core/activity/lifecycle/b", logTag = "B") {

    override fun onBuildHeader(container: LinearLayout) {
        LifecycleLogger.log("B", "mode=${if (translucent) "translucent" else "opaque"}")

        val padding = (16 * resources.displayMetrics.density).toInt()
        container.setPadding(padding, padding, padding, padding)

        container.addView(TextView(this).apply {
            text = if (translucent) "ActivityB —— 透明/Dialog 风格（A 不会 onStop）"
            else "ActivityB —— 不透明铺满全屏（A 会 onStop）"
        })

        container.addView(Button(this).apply {
            text = "返回"
            setOnClickListener { finish() }
        })
    }
}

class ActivityBOpaque : ActivityBBase(translucent = false)

class ActivityBTranslucent : ActivityBBase(translucent = true)
