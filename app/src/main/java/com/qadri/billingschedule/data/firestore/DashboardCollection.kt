package com.qadri.billingschedule.data.firestore

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.qadri.billingschedule.model.DashboardModel

class DashboardCollection
{
    private val db = FirebaseFirestore.getInstance().collection("dashboard")

    fun getOrCreateDashboard(
        uid: String,
        onSuccess: (DashboardModel) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        val docRef = db.document(uid)

        docRef.get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists())
                {
                    val dashboard = snapshot.toObject(DashboardModel::class.java)
                    if (dashboard != null) {
                        onSuccess(dashboard)
                    } else {
                        onSuccess(DashboardModel())
                    }
                }
                else
                {
                    // Doc is empty
                    createDashboard(DashboardModel(uid = uid), onSuccess = onSuccess, onError = onError)
                }
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Gagal mengambil dashboard", e)
                onError(e)
            }
    }

    fun createDashboard(
        dataDashboard: DashboardModel,
        onSuccess: (DashboardModel) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        db.document(dataDashboard.uid)
            .set(dataDashboard)
            .addOnSuccessListener {
                Log.d("Firestore", "✅ dashboard dibuat")
                onSuccess(dataDashboard)
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Gagal membuat dashboard", e)
                onError(e)
            }
    }

}