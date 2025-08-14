package com.qadri.billingschedule.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qadri.billingschedule.data.firestore.BookCollection
import com.qadri.billingschedule.data.session.BookSession
import com.qadri.billingschedule.model.BookModel
import com.qadri.billingschedule.utils.formatCurrency
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookSessionViewModel(application: Application) : AndroidViewModel(application) {

    @SuppressLint("StaticFieldLeak")
    private val context = application.applicationContext
    private val session = BookSession(context)

    // State
    private val _book = MutableStateFlow(BookModel())
    val book: StateFlow<BookModel> = _book

    private val _incomingPaymentTotalAmountCurrency = MutableStateFlow("0")
    val incomingPaymentTotalAmountCurrency: StateFlow<String> = _incomingPaymentTotalAmountCurrency

    private val _overdueInvoiceTotalAmountCurrency = MutableStateFlow("0")
    val overdueInvoiceTotalAmountCurrency: StateFlow<String> = _overdueInvoiceTotalAmountCurrency

    init {
        loadBookSession()
    }

    fun loadBookSession() {
        val book = session.getBookSession()
        _book.value = book
        _incomingPaymentTotalAmountCurrency.value = formatCurrency(book.incomingPaymentTotalAmount)
        _overdueInvoiceTotalAmountCurrency.value = formatCurrency(book.overdueInvoiceTotalAmount)
        Log.d("sessionBook", "loadBookSession $book")
    }

    fun setBookSession(book: BookModel) {
        Log.d("sessionBook", "setBookSession: $book")
        session.setBookSession(book) {
            loadBookSession()
        }
    }

    fun freshBookSession(bookId: String, onComplete: () -> Unit = {}) {
        Log.d("sessionBook", "freshBookSession: ${bookId}")
        viewModelScope.launch {
            try {
                BookCollection().getBookById(bookId, onSuccess = { resultBook ->
                    setBookSession(resultBook)
                    onComplete()
                })
            } catch (e: Exception) {
                Log.e("sessionBook", "Error fetching data", e)
            }
        }
    }

    fun clearBookSession() {
        session.clearBookSession()
        _book.value = BookModel()
    }
}
