package com.qadri.billingschedule.utils

import java.text.DecimalFormat

fun formatNumberSimple(value: Int): String {
    return when {
        value >= 1_000_000 -> "${value / 1_000_000}M"  // Jutaan
        value >= 1_000 -> "${value / 1_000}k"         // Ribuan
        else -> value.toString()                      // Angka kecil tidak berubah
    }
}

fun formatCurrency(amount: Double): String {
    val formatter = DecimalFormat("#,###.##") // 🔥 Format ribuan tanpa simbol mata uang
    return formatter.format(amount)
}