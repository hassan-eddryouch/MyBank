package com.example.mybank

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.mybank.data.local.AppDatabase
import com.example.mybank.data.remote.ApiService
import com.example.mybank.data.repository.BankRepository
import com.example.mybank.ui.screens.*
import com.example.mybank.ui.theme.MyBankTheme
import com.example.mybank.ui.viewmodel.BankViewModel
import com.example.mybank.utils.NotificationHelper
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {

    private var viewModel: BankViewModel? = null
    private var initError: String? = null

    // 1. Permission Launcher: Handles the user's choice (Allow/Deny)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("MyBank", "Notification Permission GRANTED")
        } else {
            Log.w("MyBank", "Notification Permission DENIED")
            Toast.makeText(this, "Notifications won't work without permission", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            // 2. Setup Notification Channel (Must happen before showing any notification)
            NotificationHelper.createNotificationChannel(applicationContext)

            // 3. Ask for Permission (Android 13+)
            askNotificationPermission()

            // 4. Log FCM Token (Optional, for debugging)
            FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("MyBank", "Fetching FCM registration token failed", task.exception)
                    return@OnCompleteListener
                }
                val token = task.result
                Log.d("MyBank", "FCM Token: $token")
            })

            // --- DATABASE & NETWORK SETUP ---
            val db = Room.databaseBuilder(
                applicationContext,
                AppDatabase::class.java,
                "mybank-database"
            )
                .fallbackToDestructiveMigration()
                .build()

            val prefs = getSharedPreferences("mybank_prefs", MODE_PRIVATE)

            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val request = chain.request()
                    val token = prefs.getString("auth_token", null)
                    val newRequest = if (token != null) {
                        request.newBuilder().header("Authorization", "Bearer $token").build()
                    } else {
                        request
                    }
                    chain.proceed(newRequest)
                }
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl("https://hayden-previctorious-nondialectically.ngrok-free.dev/api/v1/")

                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            val apiService = retrofit.create(ApiService::class.java)
            val repository = BankRepository(db, apiService, applicationContext)

            // 5. Initialize ViewModel with Application Context
            viewModel = BankViewModel(repository, application)

            if (savedInstanceState == null) {
                viewModel?.logoutUser()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            initError = e.localizedMessage ?: "Unknown Initialization Error"
        }

        setContent {
            MyBankTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (initError != null) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Text("CRASH: $initError", color = Color.Red)
                        }
                    } else if (viewModel != null) {
                        AppNavigation(viewModel!!)
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Loading...")
                        }
                    }
                }
            }
        }
    }

    // Helper to check and request permission
    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                // Already granted
            } else {
                // Request it
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
fun AppNavigation(viewModel: BankViewModel) {
    val navController = rememberNavController()
    val startDest = if (viewModel.isLoggedIn()) "dashboard" else "login"

    NavHost(navController = navController, startDestination = startDest) {

        composable("login") {
            LoginScreen(viewModel = viewModel) {
                navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
            }
        }

        composable("dashboard") {
            DashboardScreen(
                viewModel = viewModel,
                onLogout = { navController.navigate("login") { popUpTo("dashboard") { inclusive = true } } },
                onAccountClick = { accountId -> navController.navigate("details/$accountId") }
            )
        }

        composable("details/{accountId}") { backStackEntry ->
            val accountId = backStackEntry.arguments?.getString("accountId") ?: return@composable
            AccountDetailScreen(
                accountId = accountId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigateToSend = { navController.navigate("send/$accountId") },
                onNavigateToDeposit = { navController.navigate("deposit/$accountId") }
            )
        }

        composable("send/{accountId}") { backStackEntry ->
            val accountId = backStackEntry.arguments?.getString("accountId") ?: return@composable
            SendMoneyScreen(
                fromAccountId = accountId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("deposit/{accountId}") { backStackEntry ->
            val accountId = backStackEntry.arguments?.getString("accountId") ?: return@composable
            DepositMoneyScreen(
                toAccountId = accountId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}