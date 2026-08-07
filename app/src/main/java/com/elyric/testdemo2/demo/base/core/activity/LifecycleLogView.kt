package com.elyric.testdemo2.demo.base.core.activity

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.ListView

/** 只负责把 [LifecycleLogger] 的快照渲染成滚动列表，并自动滚到底部。 */
class LifecycleLogView(context: Context) : ListView(context) {

    private val adapter = ArrayAdapter<String>(context, android.R.layout.simple_list_item_1)

    init {
        setAdapter(adapter)
    }

    fun render(entries: List<String>) {
        adapter.setNotifyOnChange(false)
        adapter.clear()
        adapter.addAll(entries)
        adapter.notifyDataSetChanged()
        post { setSelection(adapter.count - 1) }
    }
}
