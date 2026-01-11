package com.example.mybank.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mybank.data.model.Account
import com.example.mybank.data.model.BankTransaction
import com.example.mybank.data.repository.BankRepository
import com.example.mybank.utils.NotificationHelper
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay // <--- MAKE SURE THIS IS IMPORTED
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BankViewModel(
    private val repository: BankRepository,
    application: Application
) : AndroidViewModel(application) {

    // --- StateFlows ---
    private val _accounts = MutableStateFlow<List<Account>>(emptyList())
    val accounts = _accounts.asStateFlow()

    private val _transactions = MutableStateFlow<List<BankTransaction>>(emptyList())
    val transactions = _transactions.asStateFlow()

    private val _loginState = MutableStateFlow<Boolean?>(null)
    val loginState = _loginState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    // --- Helper ---
    fun isLoggedIn(): Boolean {
        return repository.isLoggedIn()
    }

    // --- Actions ---

    fun performLogin(email: String, pass: String) {
        viewModelScope.launch {
            val success = repository.login(email, pass)
            _loginState.value = success

            if (success) {
                refresh()
                // Send FCM Token for Server Push Notifications
                FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    viewModelScope.launch { repository.sendFcmToken(token) }
                }
                NotificationHelper.showNotification(getApplication(), "Connexion Réussie", "Bienvenue sur MyBank.")
            }
        }
    }

    fun logoutUser() {
        repository.logoutUser()
        _loginState.value = null
        _accounts.value = emptyList()
        _transactions.value = emptyList()
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _accounts.value = repository.getAccounts()
            _transactions.value = repository.getTransactions()
            _isRefreshing.value = false
        }
    }

    // --- UPDATED SEND MONEY WITH DELAY ---
    fun sendMoney(fromId: String, toId: String, amount: Double) {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                // 1. SEND IMMEDIATELY
                // We do NOT wait here. We fire the request and let the server handle the timing.
                repository.sendMoney(fromId, toId, amount)


            } catch (e: Exception) {
                e.printStackTrace()
                NotificationHelper.showNotification(getApplication(), "Erreur", "Echec de connexion au serveur.")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun toggleFreeze(account: Account) {
        viewModelScope.launch {
            val newStatus = !account.isFrozen
            repository.updateAccountStatus(account.id, newStatus)

            val currentList = _accounts.value.toMutableList()
            val index = currentList.indexOfFirst { it.id == account.id }
            if (index != -1) {
                currentList[index] = account.copy(isFrozen = newStatus)
                _accounts.value = currentList
            }

            val statusText = if (newStatus) "GELÉ" else "DÉBLOQUÉ"
            NotificationHelper.showNotification(
                getApplication(),
                "Sécurité",
                "Le compte ${account.accountName} a été $statusText."
            )
        }
    }

    fun performSignUp(email: String, pass: String) {
        viewModelScope.launch {
            val success = repository.signUp(email, pass)
            _loginState.value = success
            if (success) refresh()
        }
    }

    // Google Login Placeholder
    fun handleGoogleLogin(token: String) {
        viewModelScope.launch {
            val success = repository.firebaseAuthWithGoogle(token)
            _loginState.value = success
            if (success) refresh()
        }
    }
}