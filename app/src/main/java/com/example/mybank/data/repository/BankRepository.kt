package com.example.mybank.data.repository

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.example.mybank.data.local.AppDatabase
import com.example.mybank.data.model.Account
import com.example.mybank.data.model.BankTransaction
import com.example.mybank.data.model.TokenRequest
import com.example.mybank.data.remote.ApiService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BankRepository(
    private val db: AppDatabase,
    private val api: ApiService,
    private val context: Context
) {
    private val auth = FirebaseAuth.getInstance()

    // --- 1. SIGN UP ---
    suspend fun signUp(email: String, pass: String): Boolean {
        return try {
            auth.createUserWithEmailAndPassword(email, pass).await()
            handlePostLogin()
        } catch (e: Exception) {
            Log.e("BankRepo", "Sign Up Failed", e)
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Sign Up Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
            false
        }
    }

    // --- 2. LOGIN ---
    suspend fun login(email: String, pass: String): Boolean {
        return try {
            auth.signInWithEmailAndPassword(email, pass).await()
            handlePostLogin()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- 3. GOOGLE ---
    suspend fun firebaseAuthWithGoogle(googleIdToken: String): Boolean {
        return try {
            val credential = GoogleAuthProvider.getCredential(googleIdToken, null)
            auth.signInWithCredential(credential).await()
            handlePostLogin()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private suspend fun handlePostLogin(): Boolean {
        val user = auth.currentUser ?: return false
        return try {
            val tokenResult = user.getIdToken(true).await()
            val realToken = tokenResult.token
            if (realToken != null) {
                saveToken(realToken)
                try {
                    // Initialize data silently
                    refreshData()
                } catch (e: Exception) {
                    Log.e("BankRepo", "Server Init failed", e)
                }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun saveToken(token: String) {
        val prefs = context.getSharedPreferences("mybank_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("auth_token", token).commit()
    }

    fun isLoggedIn(): Boolean = getToken() != null

    fun logoutUser() {
        val prefs = context.getSharedPreferences("mybank_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        auth.signOut()
    }

    fun getToken(): String? {
        val prefs = context.getSharedPreferences("mybank_prefs", Context.MODE_PRIVATE)
        return prefs.getString("auth_token", null)
    }

    // --- DATA HANDLING ---

    suspend fun refreshData() {
        withContext(Dispatchers.IO) {
            try {
                val remoteAccounts = api.getAccounts()
                db.bankDao().updateAccounts(remoteAccounts)

                val remoteTransactions = api.getTransactions()
                db.bankDao().clearTransactions()
                db.bankDao().insertTransactions(remoteTransactions)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun sendMoney(fromId: String, toId: String, amount: Double) {
        withContext(Dispatchers.IO) {
            val fromAccount = db.bankDao().getAccountById(fromId)
            val toAccount = db.bankDao().getAccountById(toId)
            val fromName = fromAccount?.accountName ?: "Account"
            val toName = toAccount?.accountName ?: "Account"
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            val debitTx = BankTransaction("", fromId, -amount, today, "DEBIT", "TRF:$fromName->$toName")
            val creditTx = BankTransaction("", toId, amount, today, "CREDIT", "TRF-HIDDEN:$fromName->$toName")

            try {
                api.sendTransaction(debitTx)
                api.sendTransaction(creditTx)
                // Refresh to ensure we get the updated balance from server
                refreshData()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun updateAccountStatus(accountId: String, isFrozen: Boolean) {
        withContext(Dispatchers.IO) {
            val account = db.bankDao().getAccountById(accountId)
            if (account != null) {
                val updated = account.copy(isFrozen = isFrozen)
                db.bankDao().insertAccounts(listOf(updated))
            }
        }
    }

    suspend fun sendFcmToken(token: String) {
        withContext(Dispatchers.IO) {
            try {
                api.uploadToken(TokenRequest(token))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // --- FIX: MISSING FUNCTIONS ADDED HERE ---

    // The ViewModel calls these directly to get the list for the UI state
    suspend fun getAccounts(): List<Account> {
        return try {
            // We fetch from API to get the freshest data
            val data = api.getAccounts()
            // We also update local DB to keep it in sync
            db.bankDao().updateAccounts(data)
            data
        } catch (e: Exception) {
            // Fallback to local DB if offline
            Log.e("MyBankNetwork", "CRASH in getAccounts: ${e.message}", e)
            db.bankDao().getAccountsOneShot() ?: emptyList()
        }
    }

    suspend fun getTransactions(): List<BankTransaction> {
        return try {
            val data = api.getTransactions()
            db.bankDao().clearTransactions()
            db.bankDao().insertTransactions(data)
            data
        } catch (e: Exception) {
            db.bankDao().getTransactionsOneShot() ?: emptyList()
        }
    }
}