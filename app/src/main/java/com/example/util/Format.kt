package com.example.classproject.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun formatPrice(value: Double): String =
    String.format(Locale.US, "%,.0f", value).replace(',', ' ') + " FCFA"

// Date au même format que celle renvoyée par le serveur : 2026-12-03T13:40:00Z[UTC]
fun nowForServer(): String {
    val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z[UTC]'", Locale.US)
    f.timeZone = TimeZone.getTimeZone("UTC")
    return f.format(Date())
}

fun displayDate(raw: String): String = raw.replace("Z[UTC]", "").replace('T', ' ')