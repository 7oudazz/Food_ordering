package com.example.prac_app // ⚠️ تأكد إن ده اسم الباكيج بتاعك

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth

class LoginFragment : Fragment() {

    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_login, container, false)

        auth = FirebaseAuth.getInstance()

        val etEmail = view.findViewById<EditText>(R.id.etLoginEmail)
        val etPassword = view.findViewById<EditText>(R.id.etLoginPassword)
        val btnLogin = view.findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {

            // 🎵 1. تشغيل الصوت (يكمل حتى لو الصفحة قفلت)
            try {
                // استخدمنا applicationContext عشان الصوت يبقى مربوط بالتطبيق كله مش بالصفحة دي بس
                // تأكد إن اسم الملف عندك هو login_sound في فولدر raw
                val mediaPlayer = MediaPlayer.create(requireActivity().applicationContext, R.raw.login_sound)
                mediaPlayer.start()

                // لما الصوت يخلص خالص، ينظف الذاكرة لوحده
                mediaPlayer.setOnCompletionListener { mp ->
                    mp.release()
                }
            } catch (e: Exception) {
                e.printStackTrace() // لو حصل خطأ في الصوت (مثلاً الملف مش موجود) التطبيق ميفصلش
            }

            // 🔐 2. كود تسجيل الدخول (Firebase) الطبيعي
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(context, "تم تسجيل الدخول 🔓", Toast.LENGTH_SHORT).show()

                            // الانتقال للشاشة الرئيسية
                            val intent = Intent(activity, MainActivity::class.java)
                            startActivity(intent)

                            // قفل شاشة الدخول (وهنا الصوت هيكمل عادي بسبب التعديل اللي فوق)
                            activity?.finish()
                        } else {
                            Toast.makeText(context, "خطأ: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            } else {
                Toast.makeText(context, "من فضلك اكتب البيانات كاملة", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}