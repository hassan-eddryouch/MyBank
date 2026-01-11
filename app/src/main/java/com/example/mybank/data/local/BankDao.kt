package com.example.mybank.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.mybank.data.model.Account
import com.example.mybank.data.model.BankTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BankDao {
    @Query("SELECT * FROM accounts")
    fun getAccounts(): Flow<List<Account>>

    // --- NEW: Helper to find name by ID ---
    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: String): Account?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(accounts: List<Account>)

    @Query("DELETE FROM accounts")
    suspend fun clearAccounts()

    @Query("SELECT * FROM transactions")
    fun getTransactions(): Flow<List<BankTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<BankTransaction>)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("SELECT * FROM accounts")
    suspend fun getAccountsOneShot(): List<Account>

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    suspend fun getTransactionsOneShot(): List<BankTransaction>

    @Transaction
    suspend fun updateAccounts(accounts: List<Account>) {
        clearAccounts()
        insertAccounts(accounts)
    }
}