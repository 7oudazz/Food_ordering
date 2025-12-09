package com.example.prac_app

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeFragment : Fragment() {

    private lateinit var rvPopular: RecyclerView
    private lateinit var adapter: FoodAdapter
    private lateinit var foodList: ArrayList<FoodItem>

    // متغيرات الـ Auto Scroll
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnable: Runnable

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        val tvGreeting = view.findViewById<TextView>(R.id.tvGreeting)
        rvPopular = view.findViewById(R.id.rvPopularFood)
        val imgProfileSmall = view.findViewById<ImageView>(R.id.imgProfileSmall)

        // 1. إعدادات الـ RecyclerView
        rvPopular.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        // 🔍 كود مراقبة شريط البحث
        val etSearch = view.findViewById<android.widget.EditText>(R.id.etSearch)

        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // كل ما تكتب حرف، ننادي على الفلتر
                filterMenu(s.toString())
            }

            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        //جزء ال see all
        val tvSeeAll = view.findViewById<TextView>(R.id.tvSeeAll)
        tvSeeAll.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, AllFoodFragment())
                .addToBackStack(null)
                .commit()
        }
        // 🔥 إضافة "المغناطيس" (عشان الأكلة تقف في النص بالظبط)
        val snapHelper = LinearSnapHelper()
        snapHelper.attachToRecyclerView(rvPopular)

        // 2. تحميل البيانات
        loadUserData(tvGreeting, imgProfileSmall)

        // 3. قائمة الأكل (بالصور الحقيقية بتاعتك)
        foodList = arrayListOf(
            FoodItem("Cheese Burger", "8.79 $", R.drawable.burger_ph), // تأكد من أسماء صورك
            FoodItem("Pepperoni Pizza", "9.76 $", R.drawable.pizzapp_ph),
            FoodItem("Hot Dog", "5.50 $", R.drawable.hotdog_ph),
            FoodItem("Chicken Crispy", "12.00 $", R.drawable.chicen_ph),
            FoodItem("Pasta White Sauce", "7.00 $", R.drawable.pastaw_ph)
        )

        adapter = FoodAdapter(foodList)
        rvPopular.adapter = adapter

        // 🔥 تشغيل الحركة الأوتوماتيكية
        startAutoScroll()

        return view
    }

    // دالة التحرك التلقائي
    private fun startAutoScroll() {
        runnable = object : Runnable {
            override fun run() {
                // هات رقم العنصر الحالي اللي ظاهر
                val layoutManager = rvPopular.layoutManager as LinearLayoutManager
                val currentPosition = layoutManager.findFirstVisibleItemPosition()

                // حدد العنصر اللي عليه الدور
                var nextPosition = currentPosition + 1

                // لو وصلنا لآخر القائمة، ارجع للأول (رقم 0)
                if (nextPosition >= adapter.itemCount) {
                    nextPosition = 0
                }

                // حرك القائمة بنعومة
                rvPopular.smoothScrollToPosition(nextPosition)

                // كرر العملية دي كمان 3 ثواني (3000 ملي ثانية)
                handler.postDelayed(this, 3000)
            }
        }
        // ابدأ أول مرة بعد 3 ثواني
        handler.postDelayed(runnable, 3000)
    }

    // دالة تحميل بيانات المستخدم (القديمة)
    private fun loadUserData(tvGreeting: TextView, imgProfileSmall: ImageView) {
        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        val userId = auth.currentUser?.uid

        if (userId != null) {
            db.collection("users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val name = document.getString("name")
                        tvGreeting.text = "Hi $name 👋"

                        val imageUrl = document.getString("imageUrl")
                        if (!imageUrl.isNullOrEmpty()) {
                            Glide.with(this).load(imageUrl).into(imgProfileSmall)
                        }
                    }
                }
        }
    }

    // ⚠️ مهم جداً: نوقف الحركة لما نخرج من الصفحة عشان التطبيق ميهنجش
    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(runnable)
    }

    // 🔍 دالة الفلتر
    private fun filterMenu(text: String) {
        val filteredList = ArrayList<FoodItem>()

        for (item in foodList) {
            // لو الاسم فيه الحروف اللي كتبناها
            if (item.name.lowercase().contains(text.lowercase())) {
                filteredList.add(item)
            }
        }

        // نحدث القائمة بالأكل اللي لقيناه
        adapter.filterList(filteredList)
    }
}