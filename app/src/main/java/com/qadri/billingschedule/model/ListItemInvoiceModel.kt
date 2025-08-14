package com.qadri.billingschedule.model

data class ListItemInvoiceModel(
    val id: Int,
    val invoiceNumber: String,
    val customerName: String,
    val amount: String,
    val dueDate: String,
    val status: String
)