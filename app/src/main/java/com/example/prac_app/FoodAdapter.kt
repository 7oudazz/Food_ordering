package com.example.prac_app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// 👇 لاحظ: خليناها var عشان نقدر نغيرها لما نعمل بحث
class FoodAdapter(private var foodList: ArrayList<FoodItem>) : RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_food, parent, false)
        return FoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val currentItem = foodList[position]

        holder.tvName.text = currentItem.name
        holder.tvPrice.text = currentItem.price
        holder.imgFood.setImageResource(currentItem.imageResId)
    }

    override fun getItemCount(): Int {
        return foodList.size
    }

    // 👇 دي الدالة الجديدة اللي بتفلتر
    fun filterList(filteredList: ArrayList<FoodItem>) {
        foodList = filteredList
        notifyDataSetChanged()
    }

    class FoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvFoodName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvFoodPrice)
        val imgFood: ImageView = itemView.findViewById(R.id.imgFood)
    }
}