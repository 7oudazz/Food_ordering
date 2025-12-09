package com.example.prac_app

data class FoodItem(
    val name: String,
    val price: String,
    val imageResId: Int,
    var docId: String = "" // 👈 دي الخانة الجديدة للحذف
)