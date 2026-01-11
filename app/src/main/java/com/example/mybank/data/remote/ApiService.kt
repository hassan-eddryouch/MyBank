package com.example.mybank.data.remote

import androidx.annotation.Keep
import com.example.mybank.data.model.Account
import com.example.mybank.data.model.BankTransaction // <--- لاحظ: هنا كنعيطو للكلاس الصحيحة
import com.example.mybank.data.model.TokenRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

@Keep
interface ApiService {
    @GET("accounts")
    suspend fun getAccounts(): List<Account>

    // Optional: If your MockAPI has transactions
    @GET("transactions")
    suspend fun getTransactions(): List<BankTransaction>

    // --- NEW: Send Transaction ---
    @POST("transactions")
    suspend fun sendTransaction(@Body transaction: BankTransaction): BankTransaction

    @POST("notifications/token")
    suspend fun uploadToken(@Body request: TokenRequest)
}