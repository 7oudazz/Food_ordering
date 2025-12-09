package com.example.prac_app // ⚠️ تأكد من الباكيج

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class AllFoodFragment : Fragment() {

    private lateinit var rvAllFood: RecyclerView
    private lateinit var adapter: MenuAdapter
    private lateinit var foodList: ArrayList<FoodItem>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_all_food, container, false)

        rvAllFood = view.findViewById(R.id.rvAllFood)
        rvAllFood.layoutManager = LinearLayoutManager(context) // قائمة رأسية

        foodList = arrayListOf()
        adapter = MenuAdapter(foodList)
        rvAllFood.adapter = adapter

        loadAllFood()

        return view
    }

    private fun loadAllFood() {
        val db = FirebaseFirestore.getInstance()
        db.collection("foods").get()
            .addOnSuccessListener { result ->
                foodList.clear()
                for (document in result) {
                    val name = document.getString("name") ?: ""
                    val price = document.getString("price") ?: "0.0"
                    val imageResId = document.getLong("imageResId")?.toInt() ?: R.drawable.ic_launcher_background

                    foodList.add(FoodItem(name, price, imageResId))
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(context, "فشل التحميل", Toast.LENGTH_SHORT).show()
            }
    }
}