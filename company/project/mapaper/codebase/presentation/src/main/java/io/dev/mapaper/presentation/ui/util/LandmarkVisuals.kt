package io.dev.mapaper.presentation.ui.util

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Shared landmark presentation helpers used across the map overlay and the panel/detail/history
 * sheets, so country naming and the missing-image fallback are consistent everywhere.
 *
 * - [countryDisplayName] resolves a raw ISO-3 / mixed country token to a full display name
 *   (MTR-03: nameplate + lists must show "United States", not the raw "USA"/"BRA" code).
 * - [landmarkGradient] produces a deterministic colour gradient swatch for landmarks whose
 *   line-art image has not been generated yet (MTR-14: replaces the flat grey box, matching the
 *   prototype's `background:${lm.grad}` fallback).
 */

/** Full country display name for a raw country token (ISO-3 code or name). */
fun countryDisplayName(country: String): String = when (country.trim().uppercase()) {
    "DEU", "GERMANY" -> "Germany"
    "FRA", "FRANCE" -> "France"
    "JPN", "JAPAN" -> "Japan"
    "USA", "UNITED STATES" -> "United States"
    "CAN", "CANADA" -> "Canada"
    "MEX", "MEXICO" -> "Mexico"
    "ITA", "ITALY" -> "Italy"
    "GBR", "UNITED KINGDOM", "UK" -> "United Kingdom"
    "ESP", "SPAIN" -> "Spain"
    "NLD", "NETHERLANDS" -> "Netherlands"
    "FIN", "FINLAND" -> "Finland"
    "CHE", "SWITZERLAND" -> "Switzerland"
    "AUT", "AUSTRIA" -> "Austria"
    "SWE", "SWEDEN" -> "Sweden"
    "NOR", "NORWAY" -> "Norway"
    "DNK", "DENMARK" -> "Denmark"
    "BEL", "BELGIUM" -> "Belgium"
    "PRT", "PORTUGAL" -> "Portugal"
    "GRC", "GREECE" -> "Greece"
    "POL", "POLAND" -> "Poland"
    "CZE", "CZECHIA", "CZECH REPUBLIC" -> "Czechia"
    "IRL", "IRELAND" -> "Ireland"
    "HUN", "HUNGARY" -> "Hungary"
    "HKG", "HONG KONG" -> "Hong Kong"
    "MAC", "MACAU" -> "Macau"
    "TWN", "TAIWAN" -> "Taiwan"
    "KOR", "SOUTH KOREA" -> "South Korea"
    "IND", "INDIA" -> "India"
    "THA", "THAILAND" -> "Thailand"
    "IDN", "INDONESIA" -> "Indonesia"
    "MYS", "MALAYSIA" -> "Malaysia"
    "SGP", "SINGAPORE" -> "Singapore"
    "TUR", "TURKEY" -> "Turkey"
    "ARE", "UAE", "UNITED ARAB EMIRATES" -> "United Arab Emirates"
    "ISR", "ISRAEL" -> "Israel"
    "AUS", "AUSTRALIA" -> "Australia"
    "NZL", "NEW ZEALAND" -> "New Zealand"
    "BRA", "BRAZIL" -> "Brazil"
    "ARG", "ARGENTINA" -> "Argentina"
    "PER", "PERU" -> "Peru"
    "CHL", "CHILE" -> "Chile"
    "EGY", "EGYPT" -> "Egypt"
    "ZAF", "SOUTH AFRICA" -> "South Africa"
    "MAR", "MOROCCO" -> "Morocco"
    "KEN", "KENYA" -> "Kenya"
    "QAT", "QATAR" -> "Qatar"
    else -> country
}

/** Regional-indicator flag emoji for a raw country token. */
fun countryFlagEmoji(country: String): String = when (country.trim().uppercase()) {
    "DEU", "GERMANY" -> "🇩🇪"
    "FRA", "FRANCE" -> "🇫🇷"
    "JPN", "JAPAN" -> "🇯🇵"
    "USA", "UNITED STATES" -> "🇺🇸"
    "CAN", "CANADA" -> "🇨🇦"
    "MEX", "MEXICO" -> "🇲🇽"
    "ITA", "ITALY" -> "🇮🇹"
    "GBR", "UNITED KINGDOM", "UK" -> "🇬🇧"
    "ESP", "SPAIN" -> "🇪🇸"
    "NLD", "NETHERLANDS" -> "🇳🇱"
    "FIN", "FINLAND" -> "🇫🇮"
    "CHE", "SWITZERLAND" -> "🇨🇭"
    "AUT", "AUSTRIA" -> "🇦🇹"
    "SWE", "SWEDEN" -> "🇸🇪"
    "NOR", "NORWAY" -> "🇳🇴"
    "DNK", "DENMARK" -> "🇩🇰"
    "BEL", "BELGIUM" -> "🇧🇪"
    "PRT", "PORTUGAL" -> "🇵🇹"
    "GRC", "GREECE" -> "🇬🇷"
    "POL", "POLAND" -> "🇵🇱"
    "CZE", "CZECHIA", "CZECH REPUBLIC" -> "🇨🇿"
    "IRL", "IRELAND" -> "🇮🇪"
    "HUN", "HUNGARY" -> "🇭🇺"
    "HKG", "HONG KONG" -> "🇭🇰"
    "MAC", "MACAU" -> "🇲🇴"
    "TWN", "TAIWAN" -> "🇹🇼"
    "KOR", "SOUTH KOREA" -> "🇰🇷"
    "IND", "INDIA" -> "🇮🇳"
    "THA", "THAILAND" -> "🇹🇭"
    "IDN", "INDONESIA" -> "🇮🇩"
    "MYS", "MALAYSIA" -> "🇲🇾"
    "SGP", "SINGAPORE" -> "🇸🇬"
    "TUR", "TURKEY" -> "🇹🇷"
    "ARE", "UAE", "UNITED ARAB EMIRATES" -> "🇦🇪"
    "ISR", "ISRAEL" -> "🇮🇱"
    "AUS", "AUSTRALIA" -> "🇦🇺"
    "NZL", "NEW ZEALAND" -> "🇳🇿"
    "BRA", "BRAZIL" -> "🇧🇷"
    "ARG", "ARGENTINA" -> "🇦🇷"
    "PER", "PERU" -> "🇵🇪"
    "CHL", "CHILE" -> "🇨🇱"
    "EGY", "EGYPT" -> "🇪🇬"
    "ZAF", "SOUTH AFRICA" -> "🇿🇦"
    "MAR", "MOROCCO" -> "🇲🇦"
    "KEN", "KENYA" -> "🇰🇪"
    "QAT", "QATAR" -> "🇶🇦"
    else -> "🏳️"
}

/**
 * Deterministic two-stop dark gradient for a landmark, seeded by its id, used as the swatch /
 * hero fallback when no generated line-art image exists yet (MTR-14).
 */
fun landmarkGradient(seed: String): Brush {
    val hue = (seed.hashCode().toUInt() % 360u).toInt().toFloat()
    val top = Color.hsl(hue, 0.32f, 0.30f)
    val bottom = Color.hsl((hue + 38f) % 360f, 0.42f, 0.16f)
    return Brush.linearGradient(colors = listOf(top, bottom))
}

/** Visitors / passengers metadata value (millions), matching the prototype's "3.5M visitors/yr". */
fun formatMillions(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
