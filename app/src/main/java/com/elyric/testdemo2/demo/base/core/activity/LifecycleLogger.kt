package com.elyric.testdemo2.demo.base.core.activity

import android.util.Log
import java.text.SimpleDateFormat
import java.util.Locale

/** 进程内共享的生命周期日志存储，供 ActivityA / ActivityB 共同订阅展示。 */
object LifecycleLogger {

    private const val TAG = "LifecycleDemo"
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    private val entries = mutableListOf<String>()
    private val listeners = mutableSetOf<(List<String>) -> Unit>()

    fun log(tag: String, event: String) {
        val entry = "[${timeFormat.format(System.currentTimeMillis())}] $tag.$event"
        entries.add(entry)
        Log.d(TAG, entry)
        listeners.forEach { it(entries) }
    }

    fun addListener(listener: (List<String>) -> Unit) {
        listeners.add(listener)
        listener(entries)
    }

    fun removeListener(listener: (List<String>) -> Unit) {
        listeners.remove(listener)
    }

    fun clear() {
        entries.clear()
        listeners.forEach { it(entries) }
    }
}
