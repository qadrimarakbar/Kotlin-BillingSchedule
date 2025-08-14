package com.qadri.billingschedule.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import com.qadri.billingschedule.data.firestore.DashboardCollection
import com.qadri.billingschedule.data.session.UserSession
import com.qadri.billingschedule.model.BookModel
import com.qadri.billingschedule.model.DashboardModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    @SuppressLint("StaticFieldLeak")
    private val context = application.applicationContext
    private val session = UserSession(context)
    private val collection = DashboardCollection()

    // State
    private val _data = MutableStateFlow(DashboardModel())
    val data: StateFlow<DashboardModel> = _data

    init {
        loadDashboard()
    }

    fun loadDashboard()
    {
        val uid = session.getUserSession()["uid"].toString()
        collection.getOrCreateDashboard(
            uid = uid,
            onSuccess = { result ->
                Log.d("dashboardData", "load result: $result")
                _data.value = result
            },
            onError = {

            }
        )
    }

    fun setDashboard(data: DashboardModel) {
    }

    fun clearDashboard() {
        _data.value = DashboardModel()
    }
}
