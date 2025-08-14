package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qadri.billingschedule.data.repository.InvoiceRepository
import com.qadri.billingschedule.model.ListItemInvoiceModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class InvoiceViewModel : ViewModel() {
    private val repository = InvoiceRepository() // Inisialisasi repository

    private val _invoiceList = MutableStateFlow<List<ListItemInvoiceModel>>(emptyList())
    val invoiceList: StateFlow<List<ListItemInvoiceModel>> = _invoiceList

    init {
        fetchInvoices()
    }

    fun fetchInvoices(
        selectedFilter: String = "",
        searchQuery: String = "",
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                Log.d("InvoiceViewModel", "Fetching invoices: $selectedFilter & $searchQuery")
                _invoiceList.value = repository.fetchInvoices()
                Log.d("InvoiceViewModel", "Fetched data: ${_invoiceList.value.count()}")
            } catch (e: Exception) {
                Log.e("InvoiceViewModel", "Error fetching data", e)
            } finally {
                onComplete() // Panggil callback saat selesai
            }
        }
    }
}
