package com.example.studentexam44858

import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DishViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val ivDishIcon: ImageView = itemView.findViewById(R.id.ivDishIcon)
    val tvDishName: TextView = itemView.findViewById(R.id.tvDishName)
    val tvDishDescription: TextView = itemView.findViewById(R.id.tvDishDescription)
    val tvDishPrice: TextView = itemView.findViewById(R.id.tvDishPrice)
    val btnAddToCart: Button = itemView.findViewById(R.id.btnAddToCart)
}
