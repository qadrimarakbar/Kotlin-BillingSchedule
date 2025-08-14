package com.qadri.billingschedule.ui.screen

import android.content.Context
import android.content.res.Configuration
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.qadri.billingschedule.NavApp
import com.qadri.billingschedule.R
import com.qadri.billingschedule.model.BookModel
import com.qadri.billingschedule.ui.theme.PrimaryContainer
import com.qadri.billingschedule.utils.actionAfterLoginGoogle
import com.qadri.billingschedule.utils.actionAfterLogoutGoogle
import com.qadri.billingschedule.utils.firebaseAuthWithGoogle
import com.qadri.billingschedule.viewmodel.BookSessionViewModel
import java.util.Locale

@Composable
fun MainScreen(
    googleSignInClient: GoogleSignInClient,
    firebaseAuth: FirebaseAuth,
    context: Context,
    bookSessionViewModel: BookSessionViewModel = viewModel()
) {
    var userAuth by remember { mutableStateOf(firebaseAuth.currentUser) }  // get user already login
    val bookSession by bookSessionViewModel.book.collectAsState()

    DisposableEffect(firebaseAuth) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            userAuth = auth.currentUser
        }
        firebaseAuth.addAuthStateListener(listener)

        onDispose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    val clearBookSession = {
        bookSessionViewModel.clearBookSession()
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)

        try
        {
            val account = task.getResult(ApiException::class.java)
            firebaseAuthWithGoogle(account.idToken!!, firebaseAuth) { thisAuth ->
                if (thisAuth != null)
                {
                    // success google auth?
                    actionAfterLoginGoogle(context, thisAuth, onSuccess = { defaultBook ->

                        bookSessionViewModel.setBookSession(defaultBook) // set current book
                        userAuth = thisAuth // Update state ui login success

                    }, onFailure = { e ->
                        Log.d("actionAfterLoginGoogle", "$e")
                    })
                }
                else
                {
                    Log.e("Auth", "Google sign-in failed")
                }
            }
        }
        catch (e: ApiException)
        {
            Log.e("Auth", "Google sign-in failed", e)
        }
    }

    Log.d("LocaleDebug", "Current language: " + LocalContext.current.resources.configuration.locales[0].language)
    Log.d("LocaleDebug", "label_select ${stringResource(R.string.label_select)}")

    if (!userAuth?.uid.isNullOrEmpty() && bookSession.bookId != "")
    {
        NavApp(
            context,
            onLogout = {
                actionAfterLogoutGoogle(context, googleSignInClient, firebaseAuth, onSuccess = {
                    clearBookSession()
                    userAuth = null
                }, onFailure = { e ->
                    Log.d("Auth", "Failed actionAfterLogoutGoogle: ", e)
                })
            }
        )

    }
    else
    {
        Log.d("Auth", "User belum login")

        Button(
            onClick = { launcher.launch(googleSignInClient.signInIntent) },
            modifier = Modifier.background(PrimaryContainer)
        ) {
            Text(text = "Login with Google", color = Color.White)
        }
    }

}
