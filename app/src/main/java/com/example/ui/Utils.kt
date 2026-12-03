package com.example.ui

fun normalizeArabicText(text: String): String {
    val regex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06DC\\u06DF-\\u06E8\\u06EA-\\u06ED\\u0640]")
    return text.replace(regex, "").replace('ٱ', 'ا').replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').trim()
}

fun convertNumberToArabic(number: Int): String {
    val arabicDigits = arrayOf("٠", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩")
    return number.toString().map { char ->
        if (char.isDigit()) arabicDigits[char.digitToInt()] else char
    }.joinToString("")
}
