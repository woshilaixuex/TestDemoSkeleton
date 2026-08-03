package com.elyric.testdemo2

import android.app.Application
import com.elyric.skeleton.generated.DemoRouteRegistry

class DemoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // KSP 在编译期生成，运行时一次性注册所有 @DemoPage 路由
        DemoRouteRegistry.init()
    }
}
