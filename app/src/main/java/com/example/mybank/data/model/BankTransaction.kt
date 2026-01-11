package com.example.mybank.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
@Keep
@Entity(tableName = "transactions")
data class BankTransaction(
    @PrimaryKey
    @SerializedName("id")          val id: String,

    @SerializedName("accountId")   val accountId: String,
    @SerializedName("amount")      val amount: Double,
    @SerializedName("date")        val date: String,
    @SerializedName("type")        val type: String,
    @SerializedName("description") val description: String
)