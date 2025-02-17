package com.davidlukash.bankapp.screens

import com.davidlukash.bankapp.Screen

object Screens {
    val cardsScreen: CardsScreen = CardsScreen()
    val calendarScreen: CalendarScreen = CalendarScreen()
    val transactionsScreen: TransactionsScreen = TransactionsScreen()
    val syncScreen: SyncScreen = SyncScreen()
    val screens = listOf(
        cardsScreen,
        calendarScreen,
        transactionsScreen,
        syncScreen
    )
}