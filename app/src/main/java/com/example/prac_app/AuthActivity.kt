package com.example.prac_app
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class AuthActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        val viewPager = findViewById<ViewPager2>(R.id.viewPager)

        // 1. تشغيل الـ Adapter
        val adapter = AuthPagerAdapter(this)
        viewPager.adapter = adapter

        // 2. ربط الـ Tabs مع الصفحات وتسميتها
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            when (position) {
                0 -> tab.text = "Login"
                1 -> tab.text = "Sign Up"
            }
        }.attach()
    }

    // ده كلاس داخلي وظيفته يبدل بين الصفحات
    inner class AuthPagerAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 2 // عندنا صفحتين بس

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> LoginFragment() // الصفحة الأولى
                1 -> SignupFragment() // الصفحة الثانية
                else -> LoginFragment()
            }
        }
    }
}