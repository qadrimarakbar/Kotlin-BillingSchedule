package com.qadri.billingschedule.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qadri.billingschedule.data.firestore.ClientCollection
import com.qadri.billingschedule.model.ClientModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ClientViewModel : ViewModel() {

    private val _clients = MutableStateFlow<List<ClientModel>>(emptyList())
    val clients: StateFlow<List<ClientModel>> = _clients

    fun fetchClientsByBookId(
        bookId: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                delay(500)
                ClientCollection().getClientsByBookId(bookId, onSuccess = { resultData ->
                    Log.d("ClientViewModel", "Fetching clients $resultData")
                    _clients.value = resultData
                })
            } catch (e: Exception) {
                Log.e("ClientViewModel", "Error fetching clients", e)
            } finally {
                onComplete() // Call the callback when done
            }
        }
    }
}