package com.elyric.skeleton.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.elyric.skeleton.R

/** 承载 Fragment 类型测试页的容器 Activity。 */
class PageHostActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.skeleton_activity_page_host)

        val className = intent.getStringExtra(EXTRA_FRAGMENT_CLASS)
        if (className == null) {
            Log.e(TAG, "Missing fragment class name")
            finish()
            return
        }

        supportActionBar?.title = intent.getStringExtra(EXTRA_TITLE) ?: ""

        if (savedInstanceState == null) {
            loadFragment(className, intent.getBundleExtra(EXTRA_BUNDLE))
        }
    }

    private fun loadFragment(className: String, bundle: Bundle?) {
        try {
            val fragment = Class.forName(className)
                .getDeclaredConstructor()
                .newInstance() as Fragment
            fragment.arguments = bundle
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load fragment: $className", e)
            Toast.makeText(this, "页面加载失败", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    companion object {
        private const val TAG = "PageHostActivity"
        private const val EXTRA_FRAGMENT_CLASS = "extra_fragment_class"
        private const val EXTRA_TITLE = "extra_title"
        private const val EXTRA_BUNDLE = "extra_bundle"

        fun newIntent(
            context: Context,
            fragmentClassName: String,
            title: String,
            bundle: Bundle? = null
        ): Intent = Intent(context, PageHostActivity::class.java).apply {
            putExtra(EXTRA_FRAGMENT_CLASS, fragmentClassName)
            putExtra(EXTRA_TITLE, title)
            bundle?.let { putExtra(EXTRA_BUNDLE, it) }
        }
    }
}
