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

class BookViewModel : ViewModel() {

    private val _list = MutableStateFlow<List<BookModel>>(emptyList())
    val books: StateFlow<List<BookModel>> = _list

    fun fetchBookByUid(
        uid: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                delay(500)
                BookCollection().getBookByUid(uid, onSuccess = { resultData ->
                    Log.d("BookViewModel", "Fetching data $resultData")
                    _list.value = resultData
                })
            } catch (e: Exception) {
                Log.e("BookViewModel", "Error fetching data", e)
            } finally {
                onComplete() // Panggil callback saat selesai
            }
        }
    }
}
