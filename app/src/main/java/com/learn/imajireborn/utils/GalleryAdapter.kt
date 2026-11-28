package com.learn.imajireborn.utils

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.learn.imajireborn.R
import com.learn.imajireborn.models.LatihanResult
import java.text.SimpleDateFormat
import java.util.*

class GalleryAdapter(private val dataList: MutableList<LatihanResult>) :
    RecyclerView.Adapter<GalleryAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val image: ImageView = itemView.findViewById(R.id.imageViewGalleryItem)
        val tvTemplateStep: TextView = itemView.findViewById(R.id.tvTemplateStep)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvScore: TextView = itemView.findViewById(R.id.tvScore)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gallery, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = dataList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = dataList[position]

        // Load image
        Glide.with(holder.itemView.context)
            .load(item.image_url)
            .placeholder(R.drawable.bg_image_placeholder)
            .into(holder.image)

        // Template + Step
        holder.tvTemplateStep.text =
            "${item.template_name.replaceFirstChar { it.uppercaseChar() }} - Step ${item.step}"

        // Format tanggal
        val formattedDate = try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale("id"))
            val date = inputFormat.parse(item.created_at)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            item.created_at.substringBefore("T")
        }
        holder.tvDate.text = formattedDate

        // Score jadi persen
        holder.tvScore.text = "Kemiripan: %.1f%%".format(item.score * 100)
    }
    // ✅ Perbaikan di sini
    fun updateData(newList: MutableList<LatihanResult>) {
        dataList.clear()
        dataList.addAll(newList)
        notifyDataSetChanged()
    }
}
