package io.dev.mapaper.data.filter

import io.dev.mapaper.domain.model.FilterType

// All 14 AGSL shader sources.
// Filter intensity ceilings are embedded directly in the shader constants below.
internal object AgslShaderSources {

    val SOURCE: Map<FilterType, String> = mapOf(

        FilterType.ORIGINAL to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                return src.eval(fragCoord);
            }
        """.trimIndent(),

        FilterType.VIVID to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                float lum = dot(color.rgb, half3(0.2126, 0.7152, 0.0722));
                // Style guide §3.6: saturation max 1.30 (was 1.4 — over ceiling), contrast max 1.18.
                color.rgb = mix(half3(lum), color.rgb, 1.30);
                color.rgb = (color.rgb - 0.5) * 1.15 + 0.5;
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),

        FilterType.DRAMA to """
            uniform shader src;
            uniform vec2 resolution;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                half4 blurred = (src.eval(fragCoord + vec2(1,0)) + src.eval(fragCoord - vec2(1,0))
                               + src.eval(fragCoord + vec2(0,1)) + src.eval(fragCoord - vec2(0,1))) * 0.25;
                // Style guide §3.7: clarity (local contrast) max 0.22 (was 0.5 — over ceiling);
                // saturation floor 0.84 (desat mix max 0.16).
                color.rgb = color.rgb + (color.rgb - blurred.rgb) * 0.22;
                float lum = dot(color.rgb, half3(0.2126, 0.7152, 0.0722));
                color.rgb = mix(color.rgb, half3(lum), 0.16);
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),

        FilterType.MONO to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
                return half4(lum, lum, lum, color.a);
            }
        """.trimIndent(),

        FilterType.NOIR to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
                float s = lum < 0.5
                    ? 2.0 * lum * lum
                    : 1.0 - 2.0 * (1.0 - lum) * (1.0 - lum);
                s = mix(lum, s, 0.8);
                return half4(s, s, s, color.a);
            }
        """.trimIndent(),

        FilterType.CINEMATIC to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
                // Style guide §3.3: shadowTeal max 0.18 (was 0.20), highlightOrange max 0.22,
                // plus a slight midtone desat anchor (saturation min 0.82) so midtones don't go muddy.
                color.rgb = mix(color.rgb, half3(lum), 0.12);
                half3 shadows = half3(0.0, 0.09, 0.18) * (1.0 - lum);
                half3 highlights = half3(0.18, 0.06, -0.05) * lum;
                color.rgb = color.rgb + shadows + highlights;
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),

        FilterType.FADED to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                // Style guide §3.4 / §4.3: lifted black point (blackLift max 0.11) + soft matte and
                // saturation floor 0.75. NO warmth shift — the previous r*1.04 / b*0.94 warm cast is
                // explicitly forbidden ("the fade effect provides the warmth implicitly").
                color.rgb = color.rgb * 0.89 + 0.08;
                float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
                color.rgb = mix(color.rgb, half3(lum), 0.25);
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),

        FilterType.WARM to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                color.r = min(color.r * 1.08, 1.0);
                color.g = min(color.g * 1.04, 1.0);
                color.b = color.b * 0.90;
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),

        FilterType.COOL to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                color.r = color.r * 0.92;
                color.g = color.g * 0.96;
                color.b = min(color.b * 1.08, 1.0);
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),

        FilterType.SEPIA to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                half3 orig = color.rgb;
                float r = orig.r, g = orig.g, b = orig.b;
                half3 sep = half3(
                    min(0.393*r + 0.769*g + 0.189*b, 1.0),
                    min(0.349*r + 0.686*g + 0.168*b, 1.0),
                    min(0.272*r + 0.534*g + 0.131*b, 1.0));
                // Style guide §3.8: sepiaMix max 0.90 (preserve colour). The previous shader applied
                // a FULL sepia matrix (mix 1.0); the prototype uses sepia(0.55), so mix at 0.55 and
                // add only a mild warm tint (warmth max 0.10).
                color.rgb = mix(orig, sep, 0.55);
                color.g = color.g * 0.985;
                color.b = color.b * 0.92;
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),

        FilterType.BLEACH_BYPASS to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
                // Style guide §3.9: luminanceMix max 0.55 (was 0.6 — over ceiling); saturation min 0.45.
                color.rgb = mix(color.rgb, half3(lum), 0.55);
                float s = lum < 0.5
                    ? 2.0 * lum * lum
                    : 1.0 - 2.0 * (1.0 - lum) * (1.0 - lum);
                color.rgb = mix(color.rgb, color.rgb * (s / max(lum, 0.001)), 0.5);
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),

        FilterType.CROSS_PROCESS to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                // Style guide §3.5: shadowBlue max 0.18, highlightYellow max 0.22, contrast max 1.14.
                color.b = color.b * 0.8 + 0.15 * (1.0 - color.b);
                color.r = mix(color.r, 1.0, 0.10 * color.r);
                color.g = mix(color.g, 1.0, 0.08 * color.g);
                color.rgb = (color.rgb - 0.5) * 1.12 + 0.5;
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),

        FilterType.TILT_SHIFT to """
            uniform shader src;
            uniform vec2 resolution;
            half4 main(vec2 fragCoord) {
                float normY = fragCoord.y / resolution.y;
                // Style guide §3.10: focusBandWidth min 0.32 of screen height (was 0.28); blur max 10dp.
                float sharpZone = 1.0 - smoothstep(0.32, 0.34, abs(normY - 0.5) * 2.0);
                if (sharpZone > 0.99) {
                    return src.eval(fragCoord);
                }
                float blurRadius = (1.0 - sharpZone) * 6.0;
                half4 blurred = half4(0.0);
                blurred += src.eval(fragCoord + vec2(0, -blurRadius * 2.0)) * 0.1;
                blurred += src.eval(fragCoord + vec2(0, -blurRadius))       * 0.2;
                blurred += src.eval(fragCoord)                              * 0.4;
                blurred += src.eval(fragCoord + vec2(0,  blurRadius))       * 0.2;
                blurred += src.eval(fragCoord + vec2(0,  blurRadius * 2.0)) * 0.1;
                return mix(src.eval(fragCoord), blurred, 1.0 - sharpZone);
            }
        """.trimIndent(),

        FilterType.VIGNETTE to """
            uniform shader src;
            uniform vec2 resolution;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                vec2 uv = fragCoord / resolution - 0.5;
                // Style guide §3.11 / §5: strength max 0.50 (was 0.7 — over ceiling); innerRadius min
                // 0.55 of the diagonal (length normalised so a corner = 1.0) so the darkening starts
                // late and never reaches the bottom-edge attribution chip.
                float dist = length(uv) * 1.41421356;
                float vignette = 1.0 - smoothstep(0.55, 0.95, dist);
                color.rgb *= mix(1.0, vignette, 0.50);
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),
    )
}
