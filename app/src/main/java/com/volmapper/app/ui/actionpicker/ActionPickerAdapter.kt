package com.volmapper.app.ui.actionpicker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.volmapper.app.R
import com.volmapper.app.actions.ActionType

class ActionPickerAdapter(
    private val items: List<ActionItem>,
    private val currentAction: ActionType,
    private val onSelect: (ActionType) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private companion object {
        const val VIEW_HEADER = 0
        const val VIEW_ENTRY = 1
    }

    override fun getItemViewType(position: Int): Int =
        if (items[position] is ActionItem.Header) VIEW_HEADER else VIEW_ENTRY

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_HEADER) {
            HeaderVH(inflater.inflate(R.layout.item_action_header, parent, false))
        } else {
            EntryVH(inflater.inflate(R.layout.item_action, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is ActionItem.Header -> (holder as HeaderVH).bind(item)
            is ActionItem.Entry -> (holder as EntryVH).bind(item)
        }
    }

    inner class HeaderVH(view: View) : RecyclerView.ViewHolder(view) {
        private val tvHeader: TextView = view.findViewById(R.id.tvActionHeader)
        fun bind(item: ActionItem.Header) {
            tvHeader.text = item.title
        }
    }

    inner class EntryVH(view: View) : RecyclerView.ViewHolder(view) {
        private val ivIcon: ImageView = view.findViewById(R.id.ivActionIcon)
        private val tvName: TextView = view.findViewById(R.id.tvActionName)
        private val tvDesc: TextView = view.findViewById(R.id.tvActionDesc)
        private val ivCheck: ImageView = view.findViewById(R.id.ivActionCheck)

        fun bind(item: ActionItem.Entry) {
            val context = itemView.context
            val type = item.actionType
            tvName.text = type.displayName
            tvDesc.text = type.description
            ivIcon.setImageDrawable(context.getDrawableByName(type.iconName))
            ivCheck.visibility = if (type == currentAction) View.VISIBLE else View.GONE
            itemView.setOnClickListener { onSelect(type) }
        }
    }
}

// Extension pulled out to be usable here without import cycle
private fun android.content.Context.getDrawableByName(name: String): android.graphics.drawable.Drawable? {
    val id = resources.getIdentifier(name, "drawable", packageName)
    return if (id != 0) androidx.core.content.ContextCompat.getDrawable(this, id) else null
}
