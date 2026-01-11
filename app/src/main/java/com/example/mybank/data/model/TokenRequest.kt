package com.example.mybank.data.model

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
@Keep
data class TokenRequest(
    @SerializedName("fcmToken") val fcmToken: String
)