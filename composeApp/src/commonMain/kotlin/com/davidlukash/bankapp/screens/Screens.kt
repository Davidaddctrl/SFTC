package com.davidlukash.bankapp.screens

import com.davidlukash.bankapp.screens.calendar.CalendarScreen

object Screens {
    val cardsScreen: CardsScreen = CardsScreen()
    val calendarScreen: CalendarScreen = CalendarScreen()
    val transactionsScreen: TransactionsScreen = TransactionsScreen()
    val syncScreen: SyncScreen = SyncScreen()
    val moreScreen: MoreScreen = MoreScreen()
    val settingsScreen: SettingsScreen = SettingsScreen()
    val recurringScreen: RecurringScreen = RecurringScreen()
    val licenseScreen: LicenseScreen = LicenseScreen()
    val screens = listOf(
        cardsScreen,
        calendarScreen,
        transactionsScreen,
        syncScreen,
        moreScreen,
        settingsScreen,
        recurringScreen,
        licenseScreen,
    )
}