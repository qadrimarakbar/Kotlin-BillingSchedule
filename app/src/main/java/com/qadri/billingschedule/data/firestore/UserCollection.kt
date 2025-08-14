package com.qadri.billingschedule.data.firestore

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.qadri.billingschedule.model.UserModel

class UserCollection {

    private val db = FirebaseFirestore.getInstance()

    fun setUser(
        userData: UserModel,
        tokenFcm: String,
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        if (userData.uid.isEmpty()) {
            onFailure(IllegalArgumentException("userData must contain a 'uid' field"))
            return
        }

        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(userData.uid)
            .set(userData)
            .addOnSuccessListener {
                Log.d("Firestore", "✅ User data saved")

                addFcmToken(userData.uid, tokenFcm, onSuccess = {
                    onSuccess()
                }, onFailure = { e ->
                    onFailure(e)
                })

            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Error saving user data", e)
                onFailure(e)
            }
    }

    fun addFcmToken(
        userId: String,
        newToken: String,
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)

        userRef.update("tokenFcm", FieldValue.arrayUnion(newToken))
            .addOnSuccessListener {
                Log.d("Firestore", "✅ Token berhasil ditambahkan")
                onSuccess()
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Gagal menambahkan token", e)
                onFailure(e)
            }
    }

    fun getUser(
        userId: String,
        onSuccess: (Map<String, Any>?) -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        db.collection("users").document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    Log.d("Firestore", "✅ User data: ${document.data}")
                    onSuccess(document.data)
                } else {
                    Log.d("Firestore", "❗ No such document")
                    onSuccess(null)
                }
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Error getting user", e)
                onFailure(e)
            }
    }

    fun updateUser(
        updates: Map<String, Any>,
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {

        val userId = updates["uid"] as? String
        if (userId == null) {
            onFailure(IllegalArgumentException("userData must contain a 'uid' field"))
            return
        }

        db.collection("users").document(userId)
            .update(updates)
            .addOnSuccessListener {
                Log.d("Firestore", "✅ User updated")
                onSuccess()
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Error updating user", e)
                onFailure(e)
            }
    }

    fun removeFcmToken(userId: String, tokenToRemove: String, onSuccess: () -> Unit = {}, onFailure: (Exception) -> Unit = {}) {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)

        Log.d("Firestore", "Hapus Token userId: $userId")
        Log.d("Firestore", "Hapus Token tokenToRemove: $tokenToRemove")

        userRef.update("tokenFcm", FieldValue.arrayRemove(tokenToRemove))
            .addOnSuccessListener {
                Log.d("Firestore", "✅ Token berhasil dihapus")
                onSuccess()
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Gagal menghapus token", e)
                onFailure(e)
            }
    }
}
