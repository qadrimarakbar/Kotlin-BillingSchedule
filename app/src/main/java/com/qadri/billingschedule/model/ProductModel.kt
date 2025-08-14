package com.qadri.billingschedule.model

data class ProductModel(
    var productId: String = "",
    val bookId: String = "",
    var name: String = "",
    val price: Double = 0.0,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deletedAt: Long = 0L
)