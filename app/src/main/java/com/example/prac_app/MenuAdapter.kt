package com.example.prac_app // ⚠️ تأكد من الباكيج

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MenuAdapter(private val foodList: ArrayList<FoodItem>) : RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_menu, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val currentItem = foodList[position]

        holder.tvName.text = currentItem.name
        holder.tvPrice.text = currentItem.price
        holder.imgFood.setImageResource(currentItem.imageResId)

        // كود الإضافة للسلة
        holder.btnAdd.setOnClickListener {
            addToCart(currentItem, holder.itemView)
        }
    }

    override fun getItemCount(): Int {
        return foodList.size
    }

    private fun addToCart(food: FoodItem, view: View) {
        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        val userId = auth.currentUser?.uid

        if (userId != null) {
            val cartItem = hashMapOf(
                "name" to food.name,
                "price" to food.price,
                "imageResId" to food.imageResId
            )

            db.collection("users").document(userId).collection("cart").add(cartItem)
                .addOnSuccessListener {
                    Toast.makeText(view.context, "تمت الإضافة للسلة 🛒", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(view.context, "سجل دخول الأول!", Toast.LENGTH_SHORT).show()
        }
    }

    class MenuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvMenuName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvMenuPrice)
        val imgFood: ImageView = itemView.findViewById(R.id.imgMenuItem)
        val btnAdd: Button = itemView.findViewById(R.id.btnAddFromMenu)
    }
}