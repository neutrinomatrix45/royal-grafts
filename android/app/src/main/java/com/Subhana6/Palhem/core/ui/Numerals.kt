package com.Subhana6.Palhem.core.ui

private val NUMERALS = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X")

fun roman(value: Int): String =
    if (value in 1..NUMERALS.size) NUMERALS[value - 1] else value.toString()

fun clockLabel(seconds: Int): String {
    val safe = if (seconds < 0) 0 else seconds
    val minutes = safe / 60
    val rest = safe % 60
    val restLabel = if (rest < 10) "0$rest" else rest.toString()
    return "$minutes:$restLabel"
}
