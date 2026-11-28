package com.learn.imajireborn.utils

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.learn.imajireborn.R
import com.learn.imajireborn.models.Step

class StepPagerAdapter(
    private val steps: List<Step>
) : RecyclerView.Adapter<StepPagerAdapter.StepViewHolder>() {

    inner class StepViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.stepImage)
        val desc: TextView = view.findViewById(R.id.stepDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StepViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_step, parent, false)
        return StepViewHolder(view)
    }

    override fun onBindViewHolder(holder: StepViewHolder, position: Int) {
        val step = steps[position]
        Glide.with(holder.itemView.context)
            .load(step.imageUrl)
            .into(holder.image)
        holder.desc.text = "Langkah ${step.stepNumber}: ${step.description}"
    }

    override fun getItemCount(): Int = steps.size
}
