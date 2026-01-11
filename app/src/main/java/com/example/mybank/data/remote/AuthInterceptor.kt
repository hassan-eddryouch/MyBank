package com.example.mybank.data.remote

import com.example.mybank.data.repository.BankRepository
import okhttp3.Interceptor
import okhttp3.Response

// This class automatically adds the "Authorization: Bearer <TOKEN>" header
class AuthInterceptor(private val repository: BankRepository) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = repository.getToken()

        // If we have a token, attach it. If not, send request as is.
        val newRequest = if (token != null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(newRequest)
    }
}