package com.elyric.skeleton.page

import androidx.fragment.app.Fragment

/** Fragment 类型测试页的基类。 */
open class BaseFragmentPage(
    override val path: String
) : Fragment(), BasePage
