package com.example.mybank.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName // <--- IMPORT THIS
@Keep
@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey
    @SerializedName("id")          val id: String,

    @SerializedName("accountName") val accountName: String,
    @SerializedName("balance")     val balance: Double,
    @SerializedName("currency")    val currency: String,
    @SerializedName("isFrozen")    val isFrozen: Boolean = false
)