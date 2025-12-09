package com.example.prac_app // ⚠️ تأكد من اسم الباكيج

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore

class AddFoodFragment : Fragment() {

    private lateinit var imgPreview: ImageView
    private var docIdToEdit: String? = null // متغير عشان نعرف احنا بنعدل ولا بنضيف

    // قائمة الصور
    private val imagesList = arrayListOf(
        R.drawable.burger_ph,
        R.drawable.pizzapp_ph,
        R.drawable.hotdog_ph,
        R.drawable.chicen_ph,
        R.drawable.pastaw_ph
    )

    private var currentImageIndex = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_food, container, false)

        // ✅ التصحيح هنا: حددنا النوع بين القوسين < >
        imgPreview = view.findViewById<ImageView>(R.id.imgFoodPreview)
        val etName = view.findViewById<EditText>(R.id.etFoodName)
        val etPrice = view.findViewById<EditText>(R.id.etFoodPrice)
        val btnSave = view.findViewById<Button>(R.id.btnSaveFood)
        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)

        // 1. فحص: هل جايلنا بيانات نعدلها؟
        val args = arguments
        if (args != null) {
            docIdToEdit = args.getString("docId")
            val oldName = args.getString("name")
            val oldPrice = args.getString("price")
            val oldImage = args.getInt("imageResId")

            // دلوقتي setText هتشتغل لأننا عرفناه إنه EditText
            etName.setText(oldName)
            etPrice.setText(oldPrice?.replace("$", "")?.trim())

            if (imagesList.contains(oldImage)) {
                currentImageIndex = imagesList.indexOf(oldImage)
                imgPreview.setImageResource(imagesList[currentImageIndex])
            }

            tvTitle.text = "Edit Item ✏️"
            btnSave.text = "Update Changes"
        }

        // 2. تغيير الصورة
        imgPreview.setOnClickListener {
            currentImageIndex++
            if (currentImageIndex >= imagesList.size) {
                currentImageIndex = 0
            }
            imgPreview.setImageResource(imagesList[currentImageIndex])
        }

        // 3. زرار الحفظ
        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val priceStr = etPrice.text.toString().trim()

            if (name.isNotEmpty() && priceStr.isNotEmpty()) {

                if (docIdToEdit == null) {
                    saveToFirestore(name, "$priceStr $", imagesList[currentImageIndex])
                } else {
                    updateFoodInFirestore(docIdToEdit!!, name, "$priceStr $", imagesList[currentImageIndex])
                }

            } else {
                Toast.makeText(context, "اكتب البيانات كاملة!", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun saveToFirestore(name: String, price: String, imageResId: Int) {
        val db = FirebaseFirestore.getInstance()
        val foodMap = hashMapOf(
            "name" to name,
            "price" to price,
            "imageResId" to imageResId
        )

        db.collection("foods").add(foodMap)
            .addOnSuccessListener {
                Toast.makeText(context, "تمت الإضافة! ✅", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            }
    }

    private fun updateFoodInFirestore(docId: String, name: String, price: String, imageResId: Int) {
        val db = FirebaseFirestore.getInstance()

        val updates = hashMapOf<String, Any>(
            "name" to name,
            "price" to price,
            "imageResId" to imageResId
        )

        db.collection("foods").document(docId).update(updates)
            .addOnSuccessListener {
                Toast.makeText(context, "تم التعديل بنجاح! 🔄", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            }
            .addOnFailureListener {
                Toast.makeText(context, "فشل التعديل", Toast.LENGTH_SHORT).show()
            }
    }
}