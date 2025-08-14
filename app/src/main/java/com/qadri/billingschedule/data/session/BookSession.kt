package com.qadri.billingschedule.data.session

import android.content.Context
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.qadri.billingschedule.model.BookModel

class BookSession(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "secure_book_session",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun setBookSession(book: BookModel, onSuccess: () -> Unit = {}) {
        val success = prefs.edit()
            .putString("bookId", book.bookId)
            .putString("uid", book.uid)
            .putString("title", book.title)
            .putString("incomingPaymentTotalAmount", book.incomingPaymentTotalAmount.toString())
            .putString("incomingPaymentTotalClient", book.incomingPaymentTotalClient.toString())
            .putString("overdueInvoiceTotalAmount", book.overdueInvoiceTotalAmount.toString())
            .putString("overdueInvoiceTotalClient", book.overdueInvoiceTotalClient.toString())
            .putString("totalClients", book.totalClients.toString())
            .putString("totalProducts", book.totalProducts.toString())
            .putString("createdAt", book.createdAt.toString())
            .putString("updatedAt", book.updatedAt.toString())
            .putString("deletedAt", book.deletedAt.toString())
            .commit()

        if (success) {
            onSuccess()
        } else {
            Log.e("Session", "❌ Gagal menyimpan Book Session")
        }
    }

    fun getBookSession(): BookModel {
        return BookModel(
            bookId = prefs.getString("bookId", "") ?: "",
            uid = prefs.getString("uid", "") ?: "",
            title = prefs.getString("title", "") ?: "",
            incomingPaymentTotalAmount = prefs.getString("incomingPaymentTotalAmount", "")?.toDoubleOrNull() ?: 0.0,
            incomingPaymentTotalClient = prefs.getString("incomingPaymentTotalClient", "")?.toIntOrNull() ?: 0,
            overdueInvoiceTotalAmount = prefs.getString("overdueInvoiceTotalAmount", "")?.toDoubleOrNull() ?: 0.0,
            overdueInvoiceTotalClient = prefs.getString("overdueInvoiceTotalClient", "")?.toIntOrNull() ?: 0,
            totalClients = prefs.getString("totalClients", "")?.toIntOrNull() ?: 0,
            totalProducts = prefs.getString("totalProducts", "")?.toIntOrNull() ?: 0,
            createdAt = prefs.getString("createdAt", "")?.toLongOrNull() ?: 0L,
            updatedAt = prefs.getString("updatedAt", "")?.toLongOrNull() ?: 0L,
            deletedAt = prefs.getString("deletedAt", "")?.toLongOrNull() ?: 0L
        )
    }


    fun clearBookSession() {
        prefs.edit().clear().apply()
    }
}
