package com.first.shubhagyamofflineresumebuilder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EducationAdapter(private val list: List<Education>) :
    RecyclerView.Adapter<EducationAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDegree: TextView = itemView.findViewById(R.id.tvDegree)
        val tvCollege: TextView = itemView.findViewById(R.id.tvCollege)
        val tvYear: TextView = itemView.findViewById(R.id.tvYear)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_education, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val edu = list[position]
        holder.tvDegree.text = edu.degree
        holder.tvCollege.text = edu.college
        holder.tvYear.text = edu.year
    }

    override fun getItemCount(): Int = list.size
}
