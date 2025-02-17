package com.davidlukash.bankapp

import androidx.collection.IntIntPair

fun moneyField(text: String, lastText: String): Pair<Double, String> {
    var input = text
    if (input.isBlank()) {
        input = "0.00"
    }
    if (!input.contains(".")) {
        input = input.dropLast(2) + "." + input.takeLast(2)
    }

    if (lastText.startsWith("0")) {
        input = input.replace("0", "")
    }
    var correctedInput = input.filter { it.isDigit() || it == '.' }

    // Ensure there's only one dot
    val dotCount = correctedInput.count { it == '.' }
    if (dotCount > 1) return Pair(lastText.toDouble(), lastText) // Ignore invalid input with multiple dots

    if (dotCount == 0) {
        correctedInput += "."
    }

    // Add a `0` if the dot is the first character
    if (correctedInput.startsWith(".")) {
        correctedInput = "0$correctedInput"
    }

    // Add a `0` if the dot is the last character
    if (correctedInput.endsWith(".")) {
        correctedInput += "00"
    }

    // Split into integer and decimal parts
    val parts = correctedInput.split('.')
    val integerPart = parts.getOrNull(0).orEmpty()
    val decimalPart = parts.getOrNull(1).orEmpty()

    // Ensure decimal part has at most 2 digits
    var validDecimalPart = decimalPart.take(2)
    if (validDecimalPart.length == 1) {
        validDecimalPart += "0"
    }

    // Combine integer and decimal parts
    val finalValue = if (validDecimalPart.isNotEmpty()) {
        "$integerPart.$validDecimalPart"
    } else {
        integerPart
    }

    return Pair(finalValue.toDouble(), finalValue)
}