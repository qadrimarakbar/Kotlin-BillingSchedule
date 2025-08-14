package com.qadri.billingschedule.utils

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.qadri.billingschedule.data.firestore.UserCollection
import com.qadri.billingschedule.data.session.UserSession

fun actionAfterLogoutGoogle(
    context: Context,
    googleSignInClient: GoogleSignInClient,
    firebaseAuth: FirebaseAuth,
    onSuccess: () -> Unit = {},
    onFailure: (Exception) -> Unit = {}
) {
    val userCollection = UserCollection()
    val userSession = UserSession(context)
    val userAuth = userSession.getUserSession()
    val userAuthUid = userAuth["uid"].toString()
    val userAuthTokenFcm = userAuth["tokenFcm"].toString()

    // 1. remove fcm after logout
    userCollection.removeFcmToken(
        userAuthUid,
        userAuthTokenFcm,
        onSuccess = {
            // 2. logout firebase gmail auth
            firebaseAuthSignOut(googleSignInClient, firebaseAuth) {
                userSession.clearUserSession()
                onSuccess()
            }
        },
        onFailure = { e ->
            // force logout
            firebaseAuthSignOut(googleSignInClient, firebaseAuth) {
                userSession.clearUserSession()
                onFailure(e)
            }
        }
    )
}