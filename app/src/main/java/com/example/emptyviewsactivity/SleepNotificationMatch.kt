package com.example.emptyviewsactivity

internal fun matchesSleepNotification(
    keyword: String,
    vararg fields: CharSequence?,
): Boolean = keyword.isNotBlank() && fields.any { it?.contains(keyword) == true }
