package com.elyric.testdemo2.demo.permissions

import com.elyric.skeleton.annotation.DemoPage
import com.elyric.skeleton.page.BaseFragmentPage

@DemoPage(
    path = "/app/permissions/request",
    title = "权限申请",
    description = "运行时权限申请示例（Fragment 宿主）"
)
class PermissionsFragment : BaseFragmentPage(path = "/app/permissions/request")
