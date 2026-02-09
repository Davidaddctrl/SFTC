package com.davidlukash.bankapp.legacy.ui.input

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

    val dotCount = correctedInput.count { it == '.' }
    if (dotCount > 1) return Pair(lastText.toDouble(), lastText)

    if (dotCount == 0) {
        correctedInput += "."
    }

    if (correctedInput.startsWith(".")) {
        correctedInput = "0$correctedInput"
    }

    if (correctedInput.endsWith(".")) {
        correctedInput += "00"
    }

    val parts = correctedInput.split('.')
    val integerPart = parts.getOrNull(0).orEmpty()
    val decimalPart = parts.getOrNull(1).orEmpty()

    var validDecimalPart = decimalPart.take(2)
    if (validDecimalPart.length == 1) {
        validDecimalPart += "0"
    }

    val finalValue = if (validDecimalPart.isNotEmpty()) {
        "$integerPart.$validDecimalPart"
    } else {
        integerPart
    }

    return Pair(finalValue.toDouble(), finalValue)
}