package com.davidlukash.bankapp.migrated.ui

import kotlinx.serialization.Serializable


sealed class Screen() {
    @Serializable
    object HomeScreen

    @Serializable
    object TransactionsScreen

    @Serializable
    object CalendarScreen

    @Serializable
    object CategoriesScreen
}