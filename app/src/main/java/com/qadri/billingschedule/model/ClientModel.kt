package com.qadri.billingschedule.model

data class ClientModel(
    var clientId: String = "",
    val bookId: String = "",
    var name: String = "",
    val phone: String = "",
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deletedAt: Long = 0L
) 