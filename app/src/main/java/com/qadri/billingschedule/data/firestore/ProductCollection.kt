package com.qadri.billingschedule.data.firestore

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.qadri.billingschedule.model.ProductModel

class ProductCollection {
    private val db = FirebaseFirestore.getInstance().collection("products")

    fun createProduct(
        product: ProductModel,
        onSuccess: (ProductModel) -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        db.add(product)
            .addOnSuccessListener { documentRef ->
                val result = product.copy(productId = documentRef.id)
                Log.d("Firestore", "✅ product created with ID: ${documentRef.id}")
                onSuccess(result)
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Failed to create product", e)
                onFailure(e)
            }
    }

    fun getProductsByBookId(
        bookId: String,
        onSuccess: (List<ProductModel>) -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        db.whereEqualTo("bookId", bookId)
            .whereEqualTo("deletedAt", 0L)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val clients = querySnapshot.map { document ->
                    val data = document.toObject(ProductModel::class.java)
                    data.copy(productId = document.id)
                }
                Log.d("Firestore", "✅ Retrieved ${clients.size} product")
                onSuccess(clients)
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Failed to get product", e)
                onFailure(e)
            }
    }

    fun updateProduct(productId: String, product: ProductModel, onSuccess: (ProductModel) -> Unit, onFailure: (Exception) -> Unit) {
        db.document(productId)
            .set(product)
            .addOnSuccessListener {
                Log.d("Firestore", "✅ Update product")
                onSuccess(product)
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "❌ Failed to update product", e)
                onFailure(e)
            }
    }

    fun addOrUpdateProduct(
        productId: String?,
        product: ProductModel,
        onSuccess: (ProductModel) -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        if (productId == null) {
            createProduct(product, onSuccess, onFailure)
        } else {
            updateProduct(productId, product, onSuccess, onFailure)
        }
    }
}