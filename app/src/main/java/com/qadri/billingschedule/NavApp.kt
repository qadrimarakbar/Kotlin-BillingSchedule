package com.qadri.billingschedule

import android.content.Context
import android.util.Log
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.qadri.billingschedule.data.firestore.UserCollection
import com.qadri.billingschedule.data.session.UserSession
import com.qadri.billingschedule.ui.screen.AddScheduleScreen
import com.qadri.billingschedule.ui.screen.BookScreen
import com.qadri.billingschedule.ui.screen.IncomingPaymentScreen
import com.qadri.billingschedule.ui.screen.InvoiceDetailScreen
import com.qadri.billingschedule.ui.screen.TabViewScreen
import com.qadri.billingschedule.utils.firebaseAuthSignOut
import com.qadri.billingschedule.viewmodel.BookSessionViewModel

@Composable
fun NavApp(
    context: Context,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "dashboard",
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { 300 },
                animationSpec = tween(400, easing = FastOutSlowInEasing)
            )
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -300 },
                animationSpec = tween(400, easing = FastOutSlowInEasing)
            )
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -300 },
                animationSpec = tween(200, easing = FastOutSlowInEasing)
            )
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { 800 },
                animationSpec = tween(450, easing = FastOutSlowInEasing)
            ) // + fadeOut(animationSpec = tween(300))
        }
    ) {

        composable("dashboard") {
            TabViewScreen(
                context = context,
                navController = navController,
                onClickLogout = {
                    onLogout()
                }
            )
        }

        composable("books") {
            BookScreen(context, navController)
        }

        composable("add_schedule") {
            AddScheduleScreen(context = context, navController = navController)
        }

        // --------- tes:

        composable("invoice/detail/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: "Unknown"
            InvoiceDetailScreen(navController, id)
        }

        composable("incoming/payment/{book_id}") { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("book_id") ?: "Unknown"
            IncomingPaymentScreen(navController, bookId)
        }

        composable("setting/{item}") { backStackEntry ->
            val item = backStackEntry.arguments?.getString("item") ?: "Unknown"
            IncomingPaymentScreen(navController, item)
        }
    }
}