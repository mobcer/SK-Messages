package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val DisplayFontFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))

val BodyFontFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))

val MonoFontFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))

val VazirmatnFontFamily = FontFamily(Font(R.font.vazirmatn, FontWeight.Normal))

fun typographyFor(isFarsi: Boolean): Typography {
  val display = if (isFarsi) VazirmatnFontFamily else DisplayFontFamily
  val body = if (isFarsi) VazirmatnFontFamily else BodyFontFamily
  return Typography(
    headlineMedium =
      TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 34.sp,
      ),
    headlineSmall =
      TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = if (isFarsi) 0.sp else 0.1.sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        letterSpacing = if (isFarsi) 0.sp else 0.1.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 24.sp,
        letterSpacing = if (isFarsi) 0.sp else 0.15.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        letterSpacing = if (isFarsi) 0.sp else 0.15.sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = if (isFarsi) 0.sp else 0.2.sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
      ),
    labelSmall =
      TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
      ),
  )
}

val Typography = typographyFor(isFarsi = false)
