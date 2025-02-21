package com.davidlukash.bankapp.database

import com.davidlukash.bankapp.BankCard
import com.davidlukash.bankapp.database.entry.Entry
import kotlinx.serialization.Serializable

@Serializable
data class JSONDatabase(val entries: List<Entry>,
                        val cards: List<BankCard>,
                        val categories: List<Category> = listOf(),
                        val selectedCategories: List<SelectedCategory> = listOf())