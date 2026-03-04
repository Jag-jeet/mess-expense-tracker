package com.example.messexpensetracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import com.example.messexpensetracker.model.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    // Insert new expense
    @Insert
    suspend fun insertExpense(expense: Expense)

    // Get all expenses (latest first)
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    // Delete a single expense
    @Delete
    suspend fun deleteExpense(expense: Expense)

    // Delete all expenses
    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}