package com.pocketdev.clipboard_manager.util

import com.pocketdev.clipboard_manager.model.AppLanguage
import java.text.DateFormat
import java.util.Date
import java.util.Locale

object DateTimeHelper {

    fun formatDateTime(epochMillis: Long, language: AppLanguage): String {
        val locale = when (language) {
            AppLanguage.ENGLISH -> Locale.ENGLISH
            AppLanguage.URDU -> Locale("ur")
            AppLanguage.HINDI -> Locale("hi", "IN")
            AppLanguage.CHINESE -> Locale.SIMPLIFIED_CHINESE
        }
        val formatter = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
        return formatter.format(Date(epochMillis))
    }
}
