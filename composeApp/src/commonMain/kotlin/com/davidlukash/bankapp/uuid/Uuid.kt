package com.davidlukash.bankapp.uuid

import kotlin.random.Random

@ConsistentCopyVisibility
data class Uuid private constructor(private val value: String) {

    companion object {
        private val hexChars = "0123456789abcdef"

        fun random(): Uuid {
            val uuidString = "${generateRandomHex(8)}-${generateRandomHex(4)}-${generateRandomHex(4)}-${generateRandomHex(4)}-${generateRandomHex(12)}"
            return Uuid(uuidString)
        }

        private fun generateRandomHex(length: Int): String {
            return (1..length).joinToString("") {
                hexChars[Random.nextInt(hexChars.length)].toString()
            }
        }

        fun fromString(uuidString: String): Uuid {
            return Uuid(uuidString)
        }
    }

    override fun toString(): String {
        return value
    }
}