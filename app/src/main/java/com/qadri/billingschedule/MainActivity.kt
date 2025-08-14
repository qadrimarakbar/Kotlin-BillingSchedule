package com.qadri.billingschedule

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.google.firebase.auth.FirebaseAuth
import com.qadri.billingschedule.ui.theme.MyAppTheme
import com.qadri.billingschedule.ui.theme.StatusBar
import com.google.firebase.FirebaseApp
import com.google.android.gms.auth.api.signin.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.qadri.billingschedule.ui.screen.MainScreen
import com.qadri.billingschedule.utils.LocaleManager

class MainActivity : ComponentActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var firebaseAuth: FirebaseAuth

    override fun attachBaseContext(newBase: Context) {
        val langCode = LocaleManager.getSavedLanguage(newBase)
        val context = LocaleManager.setLocale(newBase, langCode)
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Notif permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }

        // Google Sign-In
        FirebaseApp.initializeApp(this)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
        firebaseAuth = FirebaseAuth.getInstance()

        setContent {
            MyAppTheme(dynamicColor = false) {
                StatusBar(MaterialTheme.colorScheme.background)
                MainScreen(
                    googleSignInClient = googleSignInClient,
                    firebaseAuth = firebaseAuth,
                    context = this
                )
            }
        }
    }
}