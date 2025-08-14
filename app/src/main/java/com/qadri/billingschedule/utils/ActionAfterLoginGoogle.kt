package com.qadri.billingschedule.utils

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.messaging.FirebaseMessaging
import com.qadri.billingschedule.data.firestore.BookCollection
import com.qadri.billingschedule.data.firestore.UserCollection
import com.qadri.billingschedule.data.session.BookSession
import com.qadri.billingschedule.data.session.UserSession
import com.qadri.billingschedule.model.BookModel
import com.qadri.billingschedule.model.UserModel

fun actionAfterLoginGoogle(
    context: Context,
    thisAuth: FirebaseUser,
    onSuccess: (defaultBook: BookModel) -> Unit = {},
    onFailure: (Exception) -> Unit = {},
) {
    val userCollection = UserCollection()
    val bookCollection = BookCollection()

    val userSession = UserSession(context)
    val bookSession = BookSession(context)

    Log.d("actionAfterLoginGoogle", "actionAfterLoginGoogle")

    // 1. wait FCM
    FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
        if (task.isSuccessful)
        {
            // token FCM
            val tokenFcm = task.result
            val userData = UserModel(
                uid = thisAuth.uid,
                name = (thisAuth.displayName ?: "Unknown"),
                email = (thisAuth.email ?: "No Email"),
                photoUrl = (thisAuth.photoUrl?.toString() ?: ""),
                createdAt = System.currentTimeMillis(),
            )

            // 2. save user to firestore
            userCollection.setUser(
                userData = userData,
                tokenFcm = tokenFcm,
                onSuccess = {

                    // 3. save user session
                    userSession.setUserSession(userData, tokenFcm)

                    // 4. create default book if not exist
                    bookCollection.createBookIfNotExists(
                        thisAuth.uid,
                        "My Dashboard",
                        onSuccess = { book ->
                            onSuccess(book)
                        },
                        onFailure = {
                            onFailure(Exception("Failed createBookIfNotExists"))
                        }
                    )
                },
                onFailure = { e ->
                    onFailure(e)
                }
            )
        }
        else
        {
            onFailure(Exception("Failed task.exception"))
        }
    }
}