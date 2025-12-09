package com.example.prac_app // ⚠️ تأكد إن ده اسم الباكيج بتاعك

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// لاحظ إننا بنستخدم ArrayList عشان نعرف نحذف منها
class CartAdapter(private val cartList: ArrayList<FoodItem>) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val currentItem = cartList[position]

        // 1. عرض البيانات (الاسم، السعر، الصورة)
        holder.tvName.text = currentItem.name
        holder.tvPrice.text = currentItem.price

        // عرض الصورة باستخدام الـ ID اللي جاي من الداتابيز
        holder.imgCartItem.setImageResource(currentItem.imageResId)

        // 2. برمجة زرار الحذف (btnDelete)
        holder.btnDelete.setOnClickListener {
            val auth = FirebaseAuth.getInstance()
            val db = FirebaseFirestore.getInstance()
            val userId = auth.currentUser?.uid

            // نتأكد إن عندنا User ID وإن الطلب ليه ID عشان نمسحه
            if (userId != null && currentItem.docId.isNotEmpty()) {
                db.collection("users").document(userId).collection("cart")
                    .document(currentItem.docId) // بنحدد الملف اللي عايز يتمسح
                    .delete()
                    .addOnSuccessListener {
                        // لو المسح نجح في الفايربيس، نمسحه من الشاشة فوراً
                        cartList.removeAt(position)
                        notifyDataSetChanged() // تحديث القائمة عشان العنصر يختفي
                        Toast.makeText(holder.itemView.context, "تم الحذف بنجاح 🗑️", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    override fun getItemCount(): Int {
        return cartList.size
    }

    // هنا بنعرف العناصر من ملف XML (item_cart)
    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvCartName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvCartPrice)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete) // زرار الحذف
        val imgCartItem: ImageView = itemView.findViewById(R.id.imgCartItem) // الصورة
    }
}