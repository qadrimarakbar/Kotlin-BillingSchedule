package com.qadri.billingschedule.data.firestore

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.qadri.billingschedule.model.ClientModel

class ClientCollection {
    private val db = FirebaseFirestore.getInstance().collection("clients")

    fun createClient(
        client: ClientModel,
        onSuccess: (ClientModel) -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        db.add(client)
            .addOnSuccessListener { documentRef ->
                val newClient = client.copy(clientId = documentRef.id)
                Log.d("Firestore", "✅ Client created with ID: ${documentRef.id}")
                onSuccess(newClient)
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Failed to create client", e)
                onFailure(e)
            }
    }

    fun getClientsByBookId(
        bookId: String,
        onSuccess: (List<ClientModel>) -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        db.whereEqualTo("bookId", bookId)
            .whereEqualTo("deletedAt", 0L)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val clients = querySnapshot.map { document ->
                    val data = document.toObject(ClientModel::class.java)
                    data.copy(clientId = document.id)
                }
                Log.d("Firestore", "✅ Retrieved ${clients.size} clients")
                onSuccess(clients)
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Failed to get clients", e)
                onFailure(e)
            }
    }

    fun updateClient(clientId: String, client: ClientModel, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val db = FirebaseFirestore.getInstance()
        db.collection("clients").document(clientId)
            .set(client)
            .addOnSuccessListener {
                Log.d("Firestore", "✅ Update clients")
                onSuccess()
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Failed to update client", e)
                onFailure(e)
            }
    }

    fun deleteClient(
        clientId: String,
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        db.document(clientId)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }
} 