package com.learn.imajireborn.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.learn.imajireborn.R
import com.learn.imajireborn.models.TemplateGambar
import com.squareup.picasso.Picasso

class TemplateAdapter(
    private val templateList: List<TemplateGambar>,
    private val onClick: (TemplateGambar) -> Unit // Tambahkan parameter onClick
) : RecyclerView.Adapter<TemplateAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val templateImage: ImageView = view.findViewById(R.id.templateImage)
        val templateName: TextView = view.findViewById(R.id.templateName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_template, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val template = templateList[position]

        // Set nama template
        holder.templateName.text = template.nama_template

        // Load gambar dari URL Supabase
        if (!template.file_template.isNullOrEmpty()) {
            Picasso.get()
                .load(template.file_template)
                .placeholder(R.drawable.ic_template) // Placeholder sementara loading
                .error(R.drawable.ic_error) // Gambar default jika gagal load
                .into(holder.templateImage)
        } else {
            holder.templateImage.setImageResource(R.drawable.ic_error)
        }

        // Handle klik item
        holder.itemView.setOnClickListener { onClick(template) }
    }

    override fun getItemCount() = templateList.size
}
