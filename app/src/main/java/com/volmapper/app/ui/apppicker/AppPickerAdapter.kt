package com.volmapper.app.ui.apppicker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.volmapper.app.R
import com.volmapper.app.models.AppInfo

class AppPickerAdapter(
    private var apps: List<AppInfo>,
    private val onSelect: (AppInfo) -> Unit
) : RecyclerView.Adapter<AppPickerAdapter.AppVH>() {

    private var filtered: List<AppInfo> = apps

    fun filter(query: String) {
        filtered = if (query.isBlank()) apps
        else apps.filter { it.appName.contains(query, ignoreCase = true) }
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = filtered.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppVH =
        AppVH(LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false))

    override fun onBindViewHolder(holder: AppVH, position: Int) =
        holder.bind(filtered[position])

    inner class AppVH(view: View) : RecyclerView.ViewHolder(view) {
        private val ivIcon: ImageView = view.findViewById(R.id.ivAppIcon)
        private val tvName: TextView = view.findViewById(R.id.tvAppName)
        private val tvPkg: TextView = view.findViewById(R.id.tvAppPackage)

        fun bind(app: AppInfo) {
            ivIcon.setImageDrawable(app.icon)
            tvName.text = app.appName
            tvPkg.text = app.packageName
            itemView.setOnClickListener { onSelect(app) }
        }
    }
}
