package com.shivapanchakshara.odia.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Odia glyphs carry a lot of vertical detail (matras above and below the baseline),
 * so line heights here are deliberately generous.
 */
val StotramTypography = Typography().let { base ->
    base.copy(
        headlineLarge = base.headlineLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            lineHeight = 48.sp,
        ),
        titleLarge = base.titleLarge.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 34.sp,
        ),
        titleMedium = base.titleMedium.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 28.sp,
        ),
        bodyLarge = TextStyle(
            fontSize = 20.sp,
            lineHeight = 34.sp,
            letterSpacing = 0.sp,
        ),
        bodyMedium = TextStyle(
            fontSize = 16.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp,
        ),
        labelLarge = base.labelLarge.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.sp,
        ),
        labelMedium = base.labelMedium.copy(
            fontSize = 14.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.sp,
        ),
    )
}
