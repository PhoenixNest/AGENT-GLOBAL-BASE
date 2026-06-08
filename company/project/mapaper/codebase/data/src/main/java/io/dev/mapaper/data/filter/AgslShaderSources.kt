package io.dev.mapaper.data.filter

import io.dev.mapaper.domain.model.FilterType

// All 14 AGSL shader sources — verbatim from ADR-003 §Implementation Notes.
// CDO intensity ceilings are embedded in the shader constants. Do not modify without CDO approval.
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
                color.rgb = mix(half3(lum), color.rgb, 1.4);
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
                color.rgb = color.rgb + (color.rgb - blurred.rgb) * 0.5;
                float lum = dot(color.rgb, half3(0.2126, 0.7152, 0.0722));
                color.rgb = mix(color.rgb, half3(lum), 0.15);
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
                half3 shadows = half3(0.0, 0.10, 0.20) * (1.0 - lum);
                half3 highlights = half3(0.15, 0.05, -0.05) * lum;
                color.rgb = color.rgb + shadows + highlights;
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),

        FilterType.FADED to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                color.rgb = color.rgb * 0.90 + 0.05;
                float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
                color.rgb = mix(color.rgb, half3(lum), 0.15);
                color.r = min(color.r * 1.04, 1.0);
                color.b = color.b * 0.94;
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
                float r = color.r, g = color.g, b = color.b;
                color.r = min(0.393*r + 0.769*g + 0.189*b, 1.0);
                color.g = min(0.349*r + 0.686*g + 0.168*b, 1.0);
                color.b = min(0.272*r + 0.534*g + 0.131*b, 1.0);
                return half4(color.rgb, color.a);
            }
        """.trimIndent(),

        FilterType.BLEACH_BYPASS to """
            uniform shader src;
            half4 main(vec2 fragCoord) {
                half4 color = src.eval(fragCoord);
                float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
                color.rgb = mix(color.rgb, half3(lum), 0.6);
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
                color.b = color.b * 0.8 + 0.15 * (1.0 - color.b);
                color.r = mix(color.r, 1.0, 0.10 * color.r);
                color.g = mix(color.g, 1.0, 0.08 * color.g);
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),

        FilterType.TILT_SHIFT to """
            uniform shader src;
            uniform vec2 resolution;
            half4 main(vec2 fragCoord) {
                float normY = fragCoord.y / resolution.y;
                float sharpZone = 1.0 - smoothstep(0.28, 0.30, abs(normY - 0.5) * 2.0);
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
                float vignette = 1.0 - smoothstep(0.4, 0.9, length(uv));
                color.rgb *= mix(1.0, vignette, 0.7);
                return clamp(color, 0.0, 1.0);
            }
        """.trimIndent(),
    )
}
