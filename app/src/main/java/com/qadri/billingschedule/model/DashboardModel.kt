package com.qadri.billingschedule.model

data class DashboardModel(
    val uid: String = "",
    val incomingPaymentTotalAmount: Double = 0.0,
    val incomingPaymentTotalClient: Int = 0,
    val overdueInvoiceTotalAmount: Double = 0.0,
    val overdueInvoiceTotalClient: Int = 0,
    val totalClients: Int = 0,
    val totalProducts: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)