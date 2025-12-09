package com.example.prac_app // ⚠️ تأكد من الباكيج

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SignupFragment : Fragment() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore // 1. تعريف الداتابيز

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_signup, container, false)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance() // 2. تشغيل الداتابيز

        val etName = view.findViewById<EditText>(R.id.etSignupName)
        val etPhone = view.findViewById<EditText>(R.id.etSignupPhone)
        val etEmail = view.findViewById<EditText>(R.id.etSignupEmail)
        val etPassword = view.findViewById<EditText>(R.id.etSignupPassword)
        val btnSignup = view.findViewById<Button>(R.id.btnSignup)

        btnSignup.setOnClickListener {
            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (name.isNotEmpty() && phone.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {

                // 1. إنشاء الحساب (Authentication)
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val userId = auth.currentUser?.uid // هات رقم المستخدم

                            // 2. تجهيز البيانات عشان نبعتها للداتابيز
                            val userMap = hashMapOf(
                                "userId" to userId,
                                "name" to name,
                                "phone" to phone,
                                "email" to email
                            )

                            // 3. حفظ البيانات في Firestore
                            if (userId != null) {
                                db.collection("users").document(userId).set(userMap)
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "تم التسجيل وحفظ البيانات بنجاح! 🎉", Toast.LENGTH_LONG).show()
                                        // هنا ممكن تنقله للصفحة الرئيسية
                                    }
                                    .addOnFailureListener { e ->
                                        Toast.makeText(context, "الحساب اتعمل بس البيانات متسجلتش: ${e.message}", Toast.LENGTH_LONG).show()
                                    }
                            }
                        } else {
                            Toast.makeText(context, "خطأ: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            } else {
                Toast.makeText(context, "املأ كل البيانات يا هندسة", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}