package com.example.financetracker

import android.app.Application
import com.example.financetracker.data.FinanceDatabase
import com.example.financetracker.data.FinanceRepository

class FinanceTrackerApplication : Application() {
    lateinit var financeRepository: FinanceRepository

    override fun onCreate() {
        super.onCreate()
        val database = FinanceDatabase.getDatabase(this)
        financeRepository = FinanceRepository(database.categoryDao(), database.transactionDao())
    }
}
