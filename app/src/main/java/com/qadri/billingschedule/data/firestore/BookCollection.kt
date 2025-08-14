package com.qadri.billingschedule.data.firestore

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.qadri.billingschedule.model.BookModel

class BookCollection {

    private val db = FirebaseFirestore.getInstance().collection("books")

    fun createBookIfNotExists(
        uid: String,
        title: String,
        onSuccess: (BookModel) -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        // Cari apakah ada dokumen dengan uid tertentu
        db.whereEqualTo("uid", uid)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {

                    // Tidak ada dokumen dengan uid ini → buat data baru
                    createBook(
                        uid,
                        title,
                        onSuccess = onSuccess,
                        onFailure = onFailure
                    )

                } else {

                    val resultList = querySnapshot.map { document ->
                        val data = document.toObject(BookModel::class.java)
                        data.copy(bookId = document.id)
                    }

                    Log.d("Firestore", "📚 Buku dengan uid $uid sudah ada, tidak dibuat ulang")
                    onSuccess(resultList[0])
                }
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Gagal cek buku", e)
                onFailure(e)
            }
    }

    fun createBook(
        uid: String,
        title: String,
        onSuccess: (BookModel) -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {

        val newBook = BookModel(
            uid = uid,
            title = title,
            createdAt = System.currentTimeMillis()
        )

        db.add(newBook)
            .addOnSuccessListener {documentRef ->
                newBook.bookId = documentRef.id
                Log.d("Firestore", "✅ Book created with ID: $documentRef")
                onSuccess(newBook)
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Gagal membuat buku", e)
                onFailure(e)
            }

    }

    fun getBookById(
        bookId: String,
        onSuccess: (BookModel) -> Unit,
        onFailure: (Exception) -> Unit = {}
    ) {
        Log.d("Firestore", "get book id: $bookId")

        db.document(bookId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {

                    val book = document.toObject(BookModel::class.java)?.copy(bookId = document.id)
                    if (book != null) {
                        onSuccess(book)
                    } else {
                        onSuccess(BookModel())
                    }

                } else {
                    Log.e("Firestore", "Document not found")
                    onFailure(Exception("Document not found"))
                }
            }
            .addOnFailureListener { exception ->
                Log.e("Firestore", "failed: ", exception)
                onFailure(exception)
            }
    }

    fun getBookByUid(
        uid: String,
        onSuccess: (List<BookModel>) -> Unit,
        onFailure: (Exception) -> Unit = {}
    ) {
        db.whereEqualTo("uid", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING).get()
            .addOnSuccessListener { querySnapshot ->
                val resultList = querySnapshot.map { document ->
                    val data = document.toObject(BookModel::class.java)
                    data.copy(bookId = document.id)
                }

                Log.d("Firestore", "get book by uid ${resultList.size}")
                onSuccess(resultList)
            }
            .addOnFailureListener { exception ->
                Log.d("Firestore", "failed book by uid: ", exception)
                onFailure(exception)
            }
    }

    fun deleteBook(
        bookId: String,
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        db.document(bookId)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }

    fun updateBook(
        book: BookModel,
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {

        Log.d("Firestore", "$book")

        if (book.bookId.isBlank() || book.title.isBlank()) {
            Log.d("Firestore", "✅ book empty")
            onFailure(IllegalArgumentException("book empty"))
            return
        }

        val updateData = mapOf(
            "title" to book.title
        )

        db.document(book.bookId)
            .update(updateData)
            .addOnSuccessListener {
                Log.d("Firestore", "✅ updated")
                onSuccess()
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Error updating", e)
                onFailure(e)
            }
    }
}