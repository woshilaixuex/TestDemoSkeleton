package com.elyric.testdemo2.demo

import com.elyric.skeleton.annotation.DemoPage
import com.elyric.skeleton.page.PageType

/** 组织节点（文件夹），无 UI，仅用于在文件树中分组。 */

@DemoPage(path = "/app/", title = "App", description = "应用示例", type = PageType.FOLDER)
class AppFolder

@DemoPage(path = "/app/permissions/", title = "权限", description = "权限相关示例", type = PageType.FOLDER)
class PermissionsFolder

@DemoPage(path = "/app/ui/", title = "UI", description = "界面组件示例", type = PageType.FOLDER)
class UiFolder
