package com.example.messexpensetracker.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "budget_prefs")

class BudgetDataStore(private val context: Context) {

    companion object {
        val BUDGET = intPreferencesKey("budget")
        val REMAINING = intPreferencesKey("remaining")
    }

    val budgetFlow: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[BUDGET] ?: 5000
        }

    val remainingFlow: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[REMAINING] ?: 5000
        }

    suspend fun saveBudget(budget: Int) {
        context.dataStore.edit { preferences ->
            preferences[BUDGET] = budget
            preferences[REMAINING] = budget
        }
    }

    suspend fun updateRemaining(value: Int) {
        context.dataStore.edit { preferences ->
            preferences[REMAINING] = value
        }
    }
}