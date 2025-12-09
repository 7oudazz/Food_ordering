package com.example.prac_app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        val tvName = view.findViewById<TextView>(R.id.tvUserName)
        val tvEmail = view.findViewById<TextView>(R.id.tvUserEmail)
        val tvPhone = view.findViewById<TextView>(R.id.tvUserPhone)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)
        val imgProfile = view.findViewById<android.widget.ImageView>(R.id.imgProfileAvatar)

        // تعريف زرار الأدمن
        val btnAdmin = view.findViewById<Button>(R.id.btnAdminPanel)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        val userId = auth.currentUser?.uid

        if (userId != null) {
            db.collection("users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        tvName.text = document.getString("name")
                        tvPhone.text = document.getString("phone")
                        val email = document.getString("email")
                        tvEmail.text = email

                        val imageUrl = document.getString("imageUrl")
                        if (!imageUrl.isNullOrEmpty()) {
                            Glide.with(this).load(imageUrl).into(imgProfile)
                        }

                        // 🔴 هنا الشرط السري للأدمن 🔴
                        // غير الإيميل ده لإيميلك الحقيقي اللي بتسجل بيه
                        if (email == "amrrashedbob@gmail.com") {
                            btnAdmin.visibility = View.VISIBLE // أظهر الزرار

                            // لما يدوس عليه يروح لصفحة الأدمن
                            btnAdmin.setOnClickListener {
                                parentFragmentManager.beginTransaction()
                                    .replace(R.id.fragmentContainer, AdminFragment())
                                    .addToBackStack(null)
                                    .commit()
                            }
                        }
                    }
                }
        }

        btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(activity, AuthActivity::class.java)
            startActivity(intent)
            activity?.finish()
        }

        return view
    }
}