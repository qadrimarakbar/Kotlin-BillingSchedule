package com.qadri.billingschedule.utils

import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider

fun firebaseAuthWithGoogle(
    idToken: String,
    firebaseAuth: FirebaseAuth,
    onSuccess: (FirebaseUser?) -> Unit
) {
    val credential = GoogleAuthProvider.getCredential(idToken, null)
    firebaseAuth.signInWithCredential(credential)
        .addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = firebaseAuth.currentUser
                if (user != null) {

                    onSuccess(user)

                } else {
                    Log.e("Auth", "Sign-in failed user null")
                    onSuccess(null)
                }
            } else {
                Log.e("Auth", "Sign-in failed", task.exception)
                onSuccess(null)
            }
        }
}

fun firebaseAuthSignOut(googleSignInClient: GoogleSignInClient, firebaseAuth: FirebaseAuth, onSignOut: () -> Unit) {
    googleSignInClient.signOut().addOnCompleteListener {
        firebaseAuth.signOut()
        Log.d("Auth", "User signed out")
        onSignOut()
    }
}