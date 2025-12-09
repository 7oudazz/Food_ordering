package com.example.prac_app // ⚠️ تأكد إن ده اسم الباكيج بتاعك

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CartFragment : Fragment() {

    private lateinit var rvCart: RecyclerView
    private lateinit var tvTotal: TextView
    private lateinit var btnCheckout: Button
    private lateinit var cartList: ArrayList<FoodItem>
    private lateinit var adapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_cart, container, false)

        rvCart = view.findViewById(R.id.rvCart)
        tvTotal = view.findViewById(R.id.tvTotalPrice)
        btnCheckout = view.findViewById(R.id.btnCheckout)

        rvCart.layoutManager = LinearLayoutManager(context)
        cartList = arrayListOf()
        adapter = CartAdapter(cartList)
        rvCart.adapter = adapter

        loadCartItems()

        btnCheckout.setOnClickListener {
            if (cartList.isNotEmpty()) {
                placeOrder()
            } else {
                Toast.makeText(context, "السلة فاضية أصلاً! 😂", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun loadCartItems() {
        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        val userId = auth.currentUser?.uid

        if (userId != null) {
            db.collection("users").document(userId).collection("cart")
                .get()
                .addOnSuccessListener { result ->
                    cartList.clear()
                    var totalPrice = 0.0

                    for (document in result) {
                        val name = document.getString("name") ?: ""
                        val price = document.getString("price") ?: "0.0"
                        val imageResId = document.getLong("imageResId")?.toInt() ?: R.drawable.ic_launcher_background

                        val item = FoodItem(name, price, imageResId)
                        item.docId = document.id

                        cartList.add(item)

                        val priceValue = price.replace("$", "").trim().toDoubleOrNull() ?: 0.0
                        totalPrice += priceValue
                    }

                    adapter.notifyDataSetChanged()
                    tvTotal.text = String.format("%.2f $", totalPrice)
                }
        }
    }

    private fun placeOrder() {
        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        val userId = auth.currentUser?.uid

        if (userId != null) {
            db.collection("users").document(userId).collection("cart")
                .get()
                .addOnSuccessListener { documents ->
                    val batch = db.batch()

                    for (document in documents) {
                        batch.delete(document.reference)
                    }

                    batch.commit()
                        .addOnSuccessListener {
                            cartList.clear()
                            adapter.notifyDataSetChanged()
                            tvTotal.text = "0.00 $"

                            // 🔔 إظهار الإشعار هنا
                            showNotification()

                            Toast.makeText(context, "تم الطلب بنجاح! 🚀", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "حصل مشكلة", Toast.LENGTH_SHORT).show()
                        }
                }
        }
    }

    // 🔔 دالة صناعة الإشعار (زي الواتساب)
    private fun showNotification() {
        val context = requireContext()
        val channelId = "order_channel"
        val notificationId = 1

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 1. إنشاء قناة الإشعارات (لأندرويد 8 وما فوق)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Order Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        // 2. تجهيز الإشعار
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_cart) // أيقونة الإشعار (لازم تكون موجودة)
            .setContentTitle("Order & Eat 🍔") // عنوان الإشعار
            .setContentText("تم استلام طلبك بنجاح! الأكل في الطريق إليك 🛵") // نص الإشعار
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true) // الإشعار يختفي لما تدوس عليه

        // 3. عرض الإشعار
        notificationManager.notify(notificationId, builder.build())
    }
}