package com.example.messexpensetracker.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val meal: String,
    val dish: String,
    val price: Int,
    val timestamp: Long
)