package com.elyric.testdemo2.demo.ui

import android.os.Bundle
import android.view.Gravity
import android.widget.TextView
import com.elyric.skeleton.annotation.DemoPage
import com.elyric.skeleton.page.BaseActivityPage

@DemoPage(
    path = "/app/ui/sample",
    title = "示例页面",
    description = "Activity 宿主的测试页示例"
)
class SampleActivity : BaseActivityPage(path = "/app/ui/sample") {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply {
            text = "Hello from SampleActivity\npath = $path"
            gravity = Gravity.CENTER
            textSize = 18f
        }
        setContentView(tv)
    }
}
