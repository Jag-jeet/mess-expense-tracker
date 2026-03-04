package com.example.messexpensetracker.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.messexpensetracker.model.Expense

@Database(
    entities = [Expense::class],
    version = 1
)
abstract class ExpenseDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao
}