package com.example.prac_app // ⚠️ تأكد من اسم الباكيج

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class AdminAdapter(
    private val foodList: ArrayList<FoodItem>,
    private val onEditClick: (FoodItem) -> Unit
) : RecyclerView.Adapter<AdminAdapter.AdminViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_food, parent, false)
        return AdminViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminViewHolder, position: Int) {
        val currentItem = foodList[position]

        holder.tvName.text = currentItem.name
        holder.tvPrice.text = currentItem.price
        holder.imgFood.setImageResource(currentItem.imageResId)

        // 🔴 زرار الحذف
        holder.btnDelete.setOnClickListener {
            val db = FirebaseFirestore.getInstance()

            if (currentItem.docId.isNotEmpty()) {
                db.collection("foods").document(currentItem.docId)
                    .delete()
                    .addOnSuccessListener {
                        foodList.removeAt(position)
                        notifyDataSetChanged() // تحديث القائمة
                        Toast.makeText(holder.itemView.context, "تم الحذف 🗑️", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        // 🔵 زرار التعديل
        holder.btnEdit.setOnClickListener {
            onEditClick(currentItem)
        }
    }

    override fun getItemCount(): Int {
        return foodList.size
    }

    class AdminViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvAdminFoodName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvAdminFoodPrice)
        val imgFood: ImageView = itemView.findViewById(R.id.imgAdminFood)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDeleteFood)
        val btnEdit: ImageView = itemView.findViewById(R.id.btnEditFood)
    }
}