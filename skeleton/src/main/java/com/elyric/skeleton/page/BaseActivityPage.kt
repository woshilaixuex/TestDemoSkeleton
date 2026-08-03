package com.elyric.skeleton.page

import androidx.appcompat.app.AppCompatActivity

/** Activity 类型测试页的基类。 */
open class BaseActivityPage(
    override val path: String
) : AppCompatActivity(), BasePage
