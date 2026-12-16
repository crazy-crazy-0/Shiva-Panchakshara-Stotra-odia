package com.shivapanchakshara.odia.ui

private const val ODIA_DIGITS = "୦୧୨୩୪୫୬୭୮୯"

/** 12 -> "୧୨". Everything the user sees is in Odia numerals. */
fun Int.inOdia(): String = buildString {
    for (ch in this@inOdia.toString()) {
        if (ch in '0'..'9') append(ODIA_DIGITS[ch - '0']) else append(ch)
    }
}

/** 581747 ms -> "୦୯:୪୧" */
fun Long.asOdiaClock(): String {
    val totalSeconds = (this / 1000).coerceAtLeast(0)
    val minutes = (totalSeconds / 60).toInt()
    val seconds = (totalSeconds % 60).toInt()
    return minutes.inOdia().padStart(2, '୦') + ":" + seconds.inOdia().padStart(2, '୦')
}
