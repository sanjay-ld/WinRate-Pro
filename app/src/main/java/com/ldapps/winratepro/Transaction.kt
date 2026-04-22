package com.ldapps.winratepro

data class Transaction(
    val id: Long,
    val type: String,       // "WIN" or "LOSS"
    val amount: Double,
    val note: String,
    val timestamp: Long
)

data class MonthData(
    val monthKey: String,       // "2024-04"
    val monthName: String,      // "April 2024"
    val totalProfit: Double,
    val totalLoss: Double,
    val entryCount: Int
)