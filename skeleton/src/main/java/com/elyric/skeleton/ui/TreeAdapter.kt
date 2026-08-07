package com.elyric.skeleton.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.elyric.skeleton.R
import com.elyric.skeleton.page.HostType
import com.elyric.skeleton.page.PageType
import com.elyric.skeleton.router.DemoRouter
import com.google.android.material.card.MaterialCardView

/** 文件树适配器：平铺 + 缩进，支持文件夹展开/收起。 */
class TreeAdapter(
    private val context: Context,
    private val onFileClick: (TreeNode) -> Unit
) : RecyclerView.Adapter<TreeAdapter.ViewHolder>() {

    private val visibleNodes = mutableListOf<TreeNode>()
    private val density = context.resources.displayMetrics.density

    init {
        // 初始加载根节点直接子节点，全部收起
        DemoRouter.getRoots().forEach {
            visibleNodes.add(TreeNode(it, depth = 0, isExpanded = false))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.skeleton_item_tree_node, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(visibleNodes[position])
    }

    override fun getItemCount() = visibleNodes.size

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val card: MaterialCardView = view.findViewById(R.id.card)
        private val spacer: View = view.findViewById(R.id.indent_spacer)
        private val tvArrow: TextView = view.findViewById(R.id.tv_arrow)
        private val tvIcon: TextView = view.findViewById(R.id.tv_icon)
        private val tvTitle: TextView = view.findViewById(R.id.tv_title)
        private val tvDesc: TextView = view.findViewById(R.id.tv_description)

        fun bind(node: TreeNode) {
            // 文件不做深度缩进
            if (node.pageNode.type == PageType.FOLDER){
                spacer.layoutParams = spacer.layoutParams.apply {
                    width = (node.depth * 16 * density).toInt()
                }
            }
            tvDesc.text = node.pageNode.description
            tvDesc.visibility =
                if (node.pageNode.description.isEmpty()) View.GONE else View.VISIBLE

            when (node.pageNode.type) {
                PageType.FOLDER -> bindFolder(node)
                PageType.FILE -> bindFile(node)
            }
        }

        private fun bindFolder(node: TreeNode) {
            tvArrow.text = if (node.isExpanded) "▼" else "▶"
            tvIcon.text = "📁"
            tvTitle.text = node.pageNode.title
            tvTitle.setTextColor(color(R.color.demo_folder))
            card.setCardBackgroundColor(color(R.color.demo_transparent))
            card.setOnClickListener { toggleFolder(bindingAdapterPosition) }
        }

        private fun bindFile(node: TreeNode) {
            tvArrow.text = ""
            val isActivity = node.pageNode.hostType == HostType.ACTIVITY
            tvIcon.text = if (isActivity) "A" else "F"
            tvTitle.text = node.pageNode.title
            tvTitle.setTextColor(
                color(if (isActivity) R.color.demo_activity_text else R.color.demo_fragment_text)
            )
            card.setCardBackgroundColor(
                color(if (isActivity) R.color.demo_activity_bg else R.color.demo_fragment_bg)
            )
            card.setOnClickListener { onFileClick(node) }
        }

        private fun color(resId: Int) = ContextCompat.getColor(context, resId)
    }

    private fun toggleFolder(position: Int) {
        if (position == RecyclerView.NO_POSITION) return
        val node = visibleNodes[position]
        if (node.pageNode.type != PageType.FOLDER) return

        if (node.isExpanded) collapse(position) else expand(position, node)
        node.isExpanded = !node.isExpanded
        notifyItemChanged(position)
    }

    private fun expand(position: Int, node: TreeNode) {
        val children = DemoRouter.getChildren(node.pageNode.path)
            .map { TreeNode(it, depth = node.depth + 1, isExpanded = false) }
        if (children.isEmpty()) return
        visibleNodes.addAll(position + 1, children)
        notifyItemRangeInserted(position + 1, children.size)
    }

    private fun collapse(position: Int) {
        val count = countDescendants(position)
        if (count == 0) return
        repeat(count) { visibleNodes.removeAt(position + 1) }
        notifyItemRangeRemoved(position + 1, count)
    }

    /** 统计 position 之后深度更大的连续节点数（即所有可见后代）。 */
    private fun countDescendants(position: Int): Int {
        val depth = visibleNodes[position].depth
        var count = 0
        for (i in (position + 1) until visibleNodes.size) {
            if (visibleNodes[i].depth > depth) count++ else break
        }
        return count
    }
}
