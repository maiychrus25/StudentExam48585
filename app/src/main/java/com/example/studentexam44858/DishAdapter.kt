package com.example.studentexam44858

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

// Câu 3b: Adapter gắn danh sách Món ăn lên giao diện thẻ item_dish.xml.
class DishAdapter(
    private val onAddToCart: (Dish) -> Unit
) : ListAdapter<Dish, DishViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DishViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dish, parent, false)
        return DishViewHolder(view)
    }

    override fun onBindViewHolder(holder: DishViewHolder, position: Int) {
        val item = getItem(position)
        val context = holder.itemView.context
        holder.ivDishIcon.setImageResource(item.imageResId)
        holder.tvDishName.text = item.name
        holder.tvDishDescription.text = item.description
        val formattedPrice = DishValidator.formatPriceVnd(item.price)
        holder.tvDishPrice.text = context.getString(R.string.price_display_format, formattedPrice)

        holder.btnAddToCart.setOnClickListener {
            val clickedPos = holder.bindingAdapterPosition
            if (clickedPos != RecyclerView.NO_POSITION) {
                onAddToCart(getItem(clickedPos))
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Dish>() {
            override fun areItemsTheSame(oldItem: Dish, newItem: Dish): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Dish, newItem: Dish): Boolean =
                oldItem == newItem
        }
    }
}
