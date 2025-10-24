package com.example.kotlinapp.utils

object DateUtils {
    fun formatDateForDisplay(dateString: String): String {
        return try {
            val parts = dateString.split(" - ")
            if (parts.size == 2) {
                val datePart = parts[0] // dd:mm:yyyy
                val timePart = parts[1] // HH:mm
                "$datePart\n$timePart"
            } else {
                dateString
            }
        } catch (e: Exception) {
            dateString
        }
    }
}
