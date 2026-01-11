package com.example.mybank.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.mybank.data.model.Account
import com.example.mybank.data.model.BankTransaction

@Database(entities = [Account::class, BankTransaction::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bankDao(): BankDao
}