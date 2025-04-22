package com.davidlukash.bankapp.migrated.ui

import kotlinx.serialization.Serializable

sealed class Screen {
    @Serializable
    object AccountsScreen : Screen()
}