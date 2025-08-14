package com.qadri.billingschedule.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qadri.billingschedule.data.firestore.BookCollection
import com.qadri.billingschedule.model.BookModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookDetailViewModel : ViewModel() {

    private val _book = MutableStateFlow<BookModel?>(null)
    val book: StateFlow<BookModel?> = _book

    init {
        // fetchBookById()
    }

    fun fetchBookById(
        bookId: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                delay(500)
                BookCollection().getBookById(bookId, onSuccess = { resultBook ->
                    Log.d("BookDetailViewModel", "Fetching $resultBook")
                    _book.value = resultBook
                })

            } catch (e: Exception) {
                Log.e("BookDetailViewModel", "Error fetching data", e)
            } finally {
                onComplete() // Panggil callback saat selesai
            }
        }
    }
}
