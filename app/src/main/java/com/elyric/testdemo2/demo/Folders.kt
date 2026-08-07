package com.elyric.testdemo2.demo

import com.elyric.skeleton.annotation.DemoPage
import com.elyric.skeleton.page.PageType

/** 组织节点（文件夹），无 UI，仅用于在文件树中分组。 */
@DemoPage(path = "/base/", title = "Base", description = "基础示例", type = PageType.FOLDER)
class BaseFolder
@DemoPage(path = "/base/core/", title = "Core", description = "核心组件(四大核心组件)", type = PageType.FOLDER)
class CoreFolder
@DemoPage(path = "/base/core/activity/", title = "Activity", description = "Activity", type = PageType.FOLDER)
class ActivityFolder

@DemoPage(path = "/app/", title = "App", description = "应用示例", type = PageType.FOLDER)
class AppFolder

@DemoPage(path = "/app/permissions/", title = "权限", description = "权限相关示例", type = PageType.FOLDER)
class PermissionsFolder

@DemoPage(path = "/app/ui/", title = "UI", description = "界面组件示例", type = PageType.FOLDER)
class UiFolder
