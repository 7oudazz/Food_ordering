package com.example.prac_app // ⚠️ اتأكد إن ده اسم الباكيج بتاعك

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. أول ما التطبيق يفتح، حمل صفحة البيت (Home) علطول
        loadFragment(HomeFragment())

        // 2. تعريف شريط التنقل
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)

        // 3. لما نضغط على أي زرار في الشريط
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_cart -> {
                    loadFragment(CartFragment())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    // دالة مساعدة وظيفتها تبدل الصفحات
    private fun loadFragment(fragment: Fragment) {
        val transaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.fragmentContainer, fragment)
        transaction.commit()
    }
}