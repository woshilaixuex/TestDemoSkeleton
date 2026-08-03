package com.elyric.skeleton.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elyric.skeleton.R
import com.elyric.skeleton.router.DemoNavigator
import com.elyric.skeleton.router.DemoRouter

/** 框架首页：以文件树形式展示所有已注册的路由。 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.skeleton_activity_main)
        supportActionBar?.title = "Demo Explorer"

        val recyclerView = findViewById<RecyclerView>(R.id.recycler_view)
        val empty = findViewById<TextView>(R.id.tv_empty)

        if (DemoRouter.getRoots().isEmpty()) {
            recyclerView.visibility = View.GONE
            empty.visibility = View.VISIBLE
            return
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = TreeAdapter(this) { treeNode ->
            DemoNavigator.navigate(this, treeNode.pageNode.path)
        }
    }
}
