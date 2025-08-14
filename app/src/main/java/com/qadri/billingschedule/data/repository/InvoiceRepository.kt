package com.qadri.billingschedule.data.repository


import com.qadri.billingschedule.model.ListItemInvoiceModel
import kotlinx.coroutines.delay

class InvoiceRepository {
    suspend fun fetchInvoices(): List<ListItemInvoiceModel> {
        delay(2000) // Simulasi delay API call
        return listOf(
            ListItemInvoiceModel(1, "INV#20250101-1", "Bpk. Qadri Mar Akbar", "Rp.125.000", "01/02/25", "Overdue"),
            ListItemInvoiceModel(2, "INV#20250101-2", "Syakir Taqy", "Rp.925.000", "01/02/25", "Overdue"),
            ListItemInvoiceModel(3, "INV#20250101-3", "Ibu. Siti Rose", "Rp.5.225.000", "01/02/25", "Overdue"),
            ListItemInvoiceModel(4, "INV#20250101-4", "Akhdan Hafsyah", "Rp.75.000", "01/02/25", "Paid"),
        )
    }
}