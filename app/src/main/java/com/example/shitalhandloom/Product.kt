package com.example.shitalhandloom

// fetching firestore data in a  class object
data class Product(
    val id: String = "",
    val title: String = "",
    val price: String = "",
    val imageUrl: String = "",
    val description:String = "",
    val keywords:String = ""
)
