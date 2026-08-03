package com.elyric.skeleton.page

/** 节点类型：文件夹（组织节点）或文件（测试页）。 */
enum class PageType {
    FOLDER,
    FILE
}

/** 文件页的宿主类型。 */
enum class HostType {
    ACTIVITY,
    FRAGMENT
}
