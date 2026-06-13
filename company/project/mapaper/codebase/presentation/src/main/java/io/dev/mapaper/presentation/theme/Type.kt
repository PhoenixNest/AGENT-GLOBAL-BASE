package io.dev.mapaper.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.dev.mapaper.presentation.R

/**
 * Google Sans — bundled static TTFs provided by the client.
 * Replaces the previous Google Fonts API (GMS downloadable) approach.
 * Weights: Normal (400), Medium (500), Bold (700) with matching italic variants.
 * SemiBold (600) requests resolve to Bold (700) — nearest registered weight.
 */
val GoogleSans = FontFamily(
    Font(resId = R.font.google_sans_regular, weight = FontWeight.Normal),
    Font(resId = R.font.google_sans_italic, weight = FontWeight.Normal, style = FontStyle.Italic),
    Font(resId = R.font.google_sans_medium, weight = FontWeight.Medium),
    Font(resId = R.font.google_sans_medium_italic, weight = FontWeight.Medium, style = FontStyle.Italic),
    Font(resId = R.font.google_sans_bold, weight = FontWeight.Bold),
    Font(resId = R.font.google_sans_bold_italic, weight = FontWeight.Bold, style = FontStyle.Italic),
)

/**
 * Bonheur Royale — landmark nameplate display serif.
 * Bundled as a font asset (offline-first). Latin subset only (~50 KB APK impact).
 * Non-Latin landmark names degrade to Google Sans.
 */
val BonheurRoyale = FontFamily(
    Font(resId = R.font.bonheur_royale_regular, weight = FontWeight.Normal),
)

/** Roboto Mono — coordinates, attribution chip, and app-version label. System monospace fallback. */
val RobotoMono = FontFamily.Monospace

/** Cartographic Luxe v2.0 typography scale. */
val MapaperTypography = Typography(
    displayLarge = TextStyle(           // Landmark nameplate (Bonheur Royale)
        fontFamily = BonheurRoyale,
        fontWeight = FontWeight.Normal,
        fontSize = 44.sp,
        lineHeight = 52.sp,
    ),
    displayMedium = TextStyle(          // Bottom-sheet titles (Bonheur Royale, 28px)
        fontFamily = BonheurRoyale,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 34.sp,
    ),
    headlineMedium = TextStyle(         // Panel header / landmark name in list
        fontFamily = GoogleSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(            // Section headers ("FEATURED", "BY COUNTRY")
        fontFamily = GoogleSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.8.sp,
    ),
    bodyLarge = TextStyle(              // BottomSheet body content
        fontFamily = GoogleSans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(             // City / country subtitle in lists
        fontFamily = GoogleSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(            // Filter chip labels, action labels
        fontFamily = GoogleSans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(             // Coordinates, attribution chip, version (Roboto Mono)
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
)
