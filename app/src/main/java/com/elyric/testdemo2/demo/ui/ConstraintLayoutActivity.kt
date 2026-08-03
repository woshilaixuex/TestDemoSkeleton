package com.elyric.testdemo2.demo.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import com.elyric.skeleton.annotation.DemoPage
import com.elyric.skeleton.page.BaseActivityPage
import com.elyric.testdemo2.R

@DemoPage(
    path = "/app/ui/constraint",
    title = "约束布局",
    description = "约束布局测试页示例"
)
class ConstraintLayoutActivity : BaseActivityPage(path = "/app/ui/constraint") {
    private val shortText = "tips：短文本"
    private val longText = buildString { repeat(30) { append("tips 很长的一行，把下方绿色区域挤到几乎没有空间。\n") } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_constraint_demo)
        val tips = findViewById<TextView>(R.id.tips)
        tips.text = shortText
        findViewById<Button>(R.id.btn_toggle).setOnClickListener {
            // 撑高 → 挤裁绿块；再点 → 收短，看绿块能不能弹回
            tips.text = if (tips.text == shortText) longText else shortText
        }
    }
}
