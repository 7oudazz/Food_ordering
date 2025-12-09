package com.example.prac_app // ⚠️ تأكد من اسم الباكيج

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore

class AdminFragment : Fragment() {

    private lateinit var rvAdmin: RecyclerView
    private lateinit var btnAdd: ExtendedFloatingActionButton
    private lateinit var foodList: ArrayList<FoodItem>
    private lateinit var adapter: AdminAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin, container, false)

        rvAdmin = view.findViewById(R.id.rvAdminFood)
        btnAdd = view.findViewById(R.id.btnAddNewFood)

        rvAdmin.layoutManager = LinearLayoutManager(context)
        foodList = arrayListOf()

        // 🟢 تشغيل الجرسون مع برمجة زرار التعديل
        adapter = AdminAdapter(foodList) { selectedItem ->

            // 1. نجهز الصفحة والبيانات
            val fragment = AddFoodFragment()
            val bundle = Bundle()

            bundle.putString("docId", selectedItem.docId) // رقم الملف (أهم حاجة)
            bundle.putString("name", selectedItem.name)
            bundle.putString("price", selectedItem.price)
            bundle.putInt("imageResId", selectedItem.imageResId)

            fragment.arguments = bundle // نبعت البيانات مع الصفحة

            // 2. نفتح الصفحة
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit()
        }
        rvAdmin.adapter = adapter

        // تحميل البيانات
        loadFoodList()

        // زرار إضافة جديد (بيفتح الصفحة فاضية)
        btnAdd.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, AddFoodFragment())
                .addToBackStack(null)
                .commit()
        }

        return view
    }

    private fun loadFoodList() {
        val db = FirebaseFirestore.getInstance()

        db.collection("foods").get()
            .addOnSuccessListener { result ->
                foodList.clear()
                for (document in result) {
                    val name = document.getString("name") ?: ""
                    val price = document.getString("price") ?: "0.0"
                    val imageResId = document.getLong("imageResId")?.toInt() ?: R.drawable.ic_launcher_background

                    val item = FoodItem(name, price, imageResId)
                    item.docId = document.id

                    foodList.add(item)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(context, "فشل تحميل البيانات", Toast.LENGTH_SHORT).show()
            }
    }
}