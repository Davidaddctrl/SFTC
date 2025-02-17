package com.davidlukash.bankapp

import com.davidlukash.bankapp.database.Database


expect fun getDatabase(): Database

expect suspend fun startServer()

expect suspend fun stopServer()

expect fun getAddressText(): String

expect fun format(number: Double): String

expect fun formatMoney(money: Double): String