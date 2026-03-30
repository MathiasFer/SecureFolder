package com.example.securefolder.ui.main
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.securefolder.R
import com.example.securefolder.data.model.AppInfo
import android.view.animation.ScaleAnimation
import android.view.animation.OvershootInterpolator
class AppAdapter(
    private val apps: List<AppInfo>,
    private val onClick: (AppInfo) -> Unit
) : RecyclerView.Adapter<AppAdapter.AppViewHolder>() {

    inner class AppViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.imgIcon)
        val check: ImageView = view.findViewById(R.id.imgCheck)
        val name: TextView = view.findViewById(R.id.txtName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app, parent, false)
        return AppViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        val app = apps[position]

        holder.name.text = app.name
        holder.icon.setImageDrawable(app.icon)

        // ✔️ Mostrar check si está seleccionado
        holder.check.visibility = if (app.isSelected) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener {
            onClick(app)
        }

        holder.itemView.setOnLongClickListener {
            app.isSelected = !app.isSelected
            notifyItemChanged(position)
            true
        }
    }

    override fun getItemCount() = apps.size
}