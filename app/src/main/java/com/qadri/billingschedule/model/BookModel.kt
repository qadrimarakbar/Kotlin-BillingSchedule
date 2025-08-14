package com.qadri.billingschedule.model

data class BookModel(
    var bookId: String = "",
    val uid: String = "",
    val title: String = "",

    val incomingPaymentTotalAmount: Double = 0.0,
    val incomingPaymentTotalClient: Int = 0,
    val overdueInvoiceTotalAmount: Double = 0.0,
    val overdueInvoiceTotalClient: Int = 0,
    val totalClients: Int = 0,
    val totalProducts: Int = 0,

    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val deletedAt: Long = 0L
)