package io.dev.mapaper.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import io.dev.mapaper.presentation.R

/**
 * Google Fonts downloadable provider — fetches Google Sans Flex and Roboto Mono via GMS
 * on first launch. Falls back to system sans-serif if GMS is unavailable (P3-RISK-01).
 */
val GoogleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

/**
 * Google Sans Flex — variable weight (300–700) for all UI chrome, panels, and body copy.
 * System sans-serif is the fallback when GMS is absent.
 */
val GoogleSansFlex = FontFamily(
    Font(googleFont = GoogleFont("Google Sans Flex"), fontProvider = GoogleFontProvider),
    Font(
        googleFont = GoogleFont("Google Sans Flex"),
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Medium,
    ),
    Font(
        googleFont = GoogleFont("Google Sans Flex"),
        fontProvider = GoogleFontProvider,
        weight = FontWeight.SemiBold,
    ),
    Font(
        googleFont = GoogleFont("Google Sans Flex"),
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Bold,
    ),
)

/** Roboto Mono — coordinates, attribution chip, and app-version label (IDS v1.1 §2.2). */
val RobotoMono = FontFamily(
    Font(googleFont = GoogleFont("Roboto Mono"), fontProvider = GoogleFontProvider),
)

/**
 * Bonheur Royale — landmark nameplate display serif (IDS v1.1 §2.2).
 * Bundled as a font asset (offline-first, ADR-004). Latin subset only (~50 KB APK impact, CDO-approved).
 * Non-Latin landmark names degrade to Google Sans Flex — documented in P3-RISK-02.
 */
val BonheurRoyale = FontFamily(
    Font(googleFont = GoogleFont("Bonheur Royale"), fontProvider = GoogleFontProvider),
    Font(resId = R.font.bonheur_royale_regular, weight = FontWeight.Normal),
)

/** Cartographic Luxe v2.0 typography scale (IDS v1.1 §2.2). */
val MapaperTypography = Typography(
    displayLarge = TextStyle(           // Landmark nameplate (Bonheur Royale)
        fontFamily = BonheurRoyale,
        fontWeight = FontWeight.Normal,
        fontSize = 44.sp,
        lineHeight = 52.sp,
    ),
    displayMedium = TextStyle(          // Bottom-sheet titles (Bonheur Royale, IDS .sheet-title 28px)
        fontFamily = BonheurRoyale,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 34.sp,
    ),
    headlineMedium = TextStyle(         // Panel header / landmark name in list
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(            // Section headers ("FEATURED", "BY COUNTRY")
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.8.sp,
    ),
    bodyLarge = TextStyle(              // BottomSheet body content
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(             // City / country subtitle in lists
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(            // Filter chip labels, action labels
        fontFamily = GoogleSansFlex,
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
