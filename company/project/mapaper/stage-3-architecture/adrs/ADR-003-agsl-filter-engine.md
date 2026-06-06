# ADR-003 — AGSL Filter Engine

| Field       | Value                                                               |
| :---------- | :------------------------------------------------------------------ |
| **ID**      | ADR-003                                                             |
| **Status**  | Accepted — Stage 3 · CEO Gate Approved · Technology Decision Locked |
| **Authors** | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta                        |
| **Date**    | 2026-06-05                                                          |
| **Project** | MAPAPER (`io.dev.mapaper`)                                          |

## Context

MAPAPER requires 14 real-time photography-style filters applied to the live 3D Mapbox render (PRD
R4). Filters must apply within 100 ms of user tap, render at ≥ 45 FPS during switch animation, and
be captured correctly by `PixelCopy.request()` when the user saves a wallpaper. The filter must
apply to the full hardware-composited `MapboxMap` composable — not a UI overlay — so that the
PixelCopy capture includes the filter effect in the saved bitmap.

The CDO Filter Style Guide (v1.1, Stage 2-approved) defines binding intensity ceilings for each
filter. The implementation must not exceed those ceilings. Any deviation requires CDO written
approval before Stage 6.

The minimum SDK is API 33 (Android 13), which is also the exact API level at which AGSL
(`RuntimeShader` + `RenderEffect`) became available as a stable public API. This alignment is
architecturally significant: no additional API floor is introduced by this technology choice.

## Decision

Use **Android GPU Shading Language (AGSL) `RuntimeShader`** compiled at application init-time,
applied to the `MapboxMap` composable container via
`Modifier.graphicsLayer { renderEffect = RenderEffect.createShaderEffect(shader) }`.

All 14 `RuntimeShader` instances are compiled once on `Dispatchers.Default` during `Application.onCreate()`
and stored in a `Map<FilterId, RuntimeShader>`. The hot path (user tap → filter applied) requires
only a call to `RenderEffect.createShaderEffect(cachedShader)` and a Compose recomposition — well
within the 100 ms requirement.

## Rationale

| Alternative                   | Assessment                                                                                                                                                | Verdict     |
| :---------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------- | :---------- |
| **AGSL RuntimeShader**        | Stable API 33+; GPU-executed; full composable capture via PixelCopy; directly integrates with Compose `Modifier.graphicsLayer`                            | ✅ Chosen   |
| RenderScript                  | Deprecated at API 31 (removed in future releases); CPU-based fallback path; cannot apply to hardware-accelerated Compose layers                           | ❌ Rejected |
| OpenGL ES custom shaders      | Too low-level; requires `GLSurfaceView` which conflicts with Compose `MapboxMap`; complex lifecycle management; no Compose integration                    | ❌ Rejected |
| `ColorMatrix` / `ColorFilter` | Limited to linear color transforms; cannot implement non-linear effects (Tilt-Shift blur, Vignette radial, S-curve Noir); insufficient for 14-filter spec | ❌ Rejected |
| Bitmap post-processing (CPU)  | Cannot meet 100 ms apply requirement on-thread; blocks UI; cannot capture via PixelCopy in the same way                                                   | ❌ Rejected |

AGSL is the correct choice because: (1) it is the designed-for-Compose GPU shader path on Android
13+; (2) it integrates cleanly with `Modifier.graphicsLayer`; (3) `PixelCopy` captures the full
hardware-accelerated layer stack including the `RenderEffect`, which was confirmed by the Stage 2
prototype (PRD CTO-05 validation); (4) the API 33 floor matches the app's existing `minSdk = 33`
— zero additional constraint.

## Alternatives Considered

See Rationale table above. The key rejection criteria are:

- **RenderScript:** removed from the platform API. Cannot be used on a `minSdk = 33` target without
  compatibility library complexity. Does not integrate with hardware-accelerated Compose layers.
- **OpenGL ES:** `GLSurfaceView` and Compose `MapboxMap` cannot be composited in the standard Compose
  rendering pipeline. Would require a custom render thread and SurfaceTexture plumbing that adds
  significant complexity and fragility.
- **ColorMatrix:** The Cinematic, Faded, Noir, Bleach Bypass, Tilt-Shift, and Vignette filters
  require non-linear operations that `ColorMatrix` cannot express.

## Consequences

### Positive

- 100 ms tap-to-apply requirement is easily satisfied by the compile-at-init cache strategy.
- GPU execution means filter application has negligible CPU overhead during the user interaction.
- `PixelCopy` correctly captures the filtered composite — the save-wallpaper flow works without
  any special-casing.
- Compile-once strategy means first-tap of any filter after app launch is as fast as subsequent taps.
- Fallback strategy (try-catch on `RuntimeShader()` constructor) is simple and robust.
- Exactly aligned with `minSdk = 33` — no API level raised.

### Negative / Trade-offs

- AGSL is only available on API 33+. This is a non-issue given `minSdk = 33`, but means no backport
  to older Android versions is possible if the minSdk is ever lowered.
- Shader compilation at init adds ~50–200 ms to `Application.onCreate()` on first cold start (varies
  by device GPU). Android Lead must benchmark on the lowest-spec target device (mid-range API 33
  handset) and ensure cold-start budget of ≤ 2.5 s is preserved (PRD §6).
- Tilt-Shift iterative blur shader is the most GPU-intensive filter. On very low-end GPU devices,
  sustained ≥ 45 FPS during filter switch cannot be guaranteed. Fallback to a simpler blur
  approximation (fewer samples) may be needed — Android Lead to evaluate at Stage 5.

## Implementation Notes

### Shader Compilation Strategy

```kotlin
// In MAPAPERApplication.onCreate() — via Hilt @Singleton FilterShaderCache
class FilterShaderCache @Inject constructor() {
    val shaders: Map<FilterId, RuntimeShader> by lazy {
        FilterId.entries.associateWith { id ->
            try {
                RuntimeShader(AGSL_SOURCE[id]!!)
            } catch (e: Exception) {
                RuntimeShader(AGSL_SOURCE[FilterId.ORIGINAL]!!) // identity fallback
            }
        }
    }
}
```

Compilation is triggered lazily on first access from a background coroutine in `ViewModel.init {}`:

```kotlin
viewModelScope.launch(Dispatchers.Default) {
    filterShaderCache.shaders // forces compilation off UI thread
}
```

### Applying a Filter in Compose

```kotlin
val shader = filterShaderCache.shaders[selectedFilter]
    ?: filterShaderCache.shaders[FilterId.ORIGINAL]!!

Box(
    modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
            renderEffect = if (selectedFilter == FilterId.ORIGINAL) null
                           else RenderEffect.createShaderEffect(shader)
        }
) {
    MapboxMap(...)
}
```

`Original` applies `null` `renderEffect` (identity, zero overhead).

### AGSL Shader Implementations (14 Filters)

All shaders receive the composable's texture via the `src` uniform. Resolution is provided via a
`vec2 resolution` uniform set before `RenderEffect` application. Intensity values are CDO-ceiling
compliant.

**1. Original (identity)**

```glsl
uniform shader src;
half4 main(vec2 fragCoord) {
    return src.eval(fragCoord);
}
```

**2. Vivid (saturation = 1.4, CDO ceiling)**

```glsl
uniform shader src;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    float lum = dot(color.rgb, half3(0.2126, 0.7152, 0.0722));
    color.rgb = mix(half3(lum), color.rgb, 1.4);
    return clamp(color, 0.0, 1.0);
}
```

**3. Drama (clarity + mild desaturation)**

```glsl
uniform shader src;
uniform vec2 resolution;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    // Unsharp mask for clarity: sample neighbours and enhance local contrast
    half4 blurred = (src.eval(fragCoord + vec2(1,0)) + src.eval(fragCoord - vec2(1,0))
                   + src.eval(fragCoord + vec2(0,1)) + src.eval(fragCoord - vec2(0,1))) * 0.25;
    color.rgb = color.rgb + (color.rgb - blurred.rgb) * 0.5; // clarity boost
    // Mild desaturation
    float lum = dot(color.rgb, half3(0.2126, 0.7152, 0.0722));
    color.rgb = mix(color.rgb, half3(lum), 0.15);
    return clamp(color, 0.0, 1.0);
}
```

**4. Mono (luminance conversion)**

```glsl
uniform shader src;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
    return half4(lum, lum, lum, color.a);
}
```

**5. Noir (high-contrast mono with S-curve)**

```glsl
uniform shader src;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
    // S-curve: crush shadows, lift highlights
    float s = lum < 0.5
        ? 2.0 * lum * lum
        : 1.0 - 2.0 * (1.0 - lum) * (1.0 - lum);
    s = mix(lum, s, 0.8); // blend 80% S-curve, 20% linear
    return half4(s, s, s, color.a);
}
```

**6. Cinematic (orange-teal split-toning)**

```glsl
uniform shader src;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
    // Shadow lift toward teal
    half3 shadows = half3(0.0, 0.10, 0.20) * (1.0 - lum);
    // Highlight push toward amber/orange
    half3 highlights = half3(0.15, 0.05, -0.05) * lum;
    color.rgb = color.rgb + shadows + highlights;
    return clamp(color, 0.0, 1.0);
}
```

**7. Faded (lifted blacks + mild desaturation + warm tint)**

```glsl
uniform shader src;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    // Lift blacks
    color.rgb = color.rgb * 0.90 + 0.05;
    // Mild desaturation
    float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
    color.rgb = mix(color.rgb, half3(lum), 0.15);
    // Warm tint
    color.r = min(color.r * 1.04, 1.0);
    color.b = color.b * 0.94;
    return clamp(color, 0.0, 1.0);
}
```

**8. Warm (amber temperature shift)**

```glsl
uniform shader src;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    color.r = min(color.r * 1.08, 1.0);
    color.g = min(color.g * 1.04, 1.0);
    color.b = color.b * 0.90;
    return clamp(color, 0.0, 1.0);
}
```

**9. Cool (blue temperature shift)**

```glsl
uniform shader src;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    color.r = color.r * 0.92;
    color.g = color.g * 0.96;
    color.b = min(color.b * 1.08, 1.0);
    return clamp(color, 0.0, 1.0);
}
```

**10. Sepia**

```glsl
uniform shader src;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    float r = color.r, g = color.g, b = color.b;
    color.r = min(0.393*r + 0.769*g + 0.189*b, 1.0);
    color.g = min(0.349*r + 0.686*g + 0.168*b, 1.0);
    color.b = min(0.272*r + 0.534*g + 0.131*b, 1.0);
    return half4(color.rgb, color.a);
}
```

**11. Bleach Bypass (desaturated high-contrast)**

```glsl
uniform shader src;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    float lum = 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
    // Desaturate 60%
    color.rgb = mix(color.rgb, half3(lum), 0.6);
    // High-contrast S-curve
    float s = lum < 0.5
        ? 2.0 * lum * lum
        : 1.0 - 2.0 * (1.0 - lum) * (1.0 - lum);
    color.rgb = mix(color.rgb, color.rgb * (s / max(lum, 0.001)), 0.5);
    return clamp(color, 0.0, 1.0);
}
```

**12. Cross-Process (blue shadows + yellow highlights)**

```glsl
uniform shader src;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    // Blue shadows
    color.b = color.b * 0.8 + 0.15 * (1.0 - color.b);
    // Yellow highlights (push red + green in bright areas)
    color.r = mix(color.r, 1.0, 0.10 * color.r);
    color.g = mix(color.g, 1.0, 0.08 * color.g);
    return clamp(color, 0.0, 1.0);
}
```

**13. Tilt-Shift (miniature blur — top/bottom)**

```glsl
uniform shader src;
uniform vec2 resolution;
half4 main(vec2 fragCoord) {
    float normY = fragCoord.y / resolution.y;
    // Sharp zone: middle 40% (0.30 to 0.70)
    float sharpZone = 1.0 - smoothstep(0.28, 0.30, abs(normY - 0.5) * 2.0);
    if (sharpZone > 0.99) {
        return src.eval(fragCoord);
    }
    // Iterative blur (5-tap approximation, radius scales with distance from sharp zone)
    float blurRadius = (1.0 - sharpZone) * 6.0;
    half4 blurred = half4(0.0);
    blurred += src.eval(fragCoord + vec2(0, -blurRadius * 2.0)) * 0.1;
    blurred += src.eval(fragCoord + vec2(0, -blurRadius))       * 0.2;
    blurred += src.eval(fragCoord)                              * 0.4;
    blurred += src.eval(fragCoord + vec2(0,  blurRadius))       * 0.2;
    blurred += src.eval(fragCoord + vec2(0,  blurRadius * 2.0)) * 0.1;
    return mix(src.eval(fragCoord), blurred, 1.0 - sharpZone);
}
```

**14. Vignette (radial darkening frame)**

```glsl
uniform shader src;
uniform vec2 resolution;
half4 main(vec2 fragCoord) {
    half4 color = src.eval(fragCoord);
    vec2 uv = fragCoord / resolution - 0.5;
    float vignette = 1.0 - smoothstep(0.4, 0.9, length(uv));
    color.rgb *= mix(1.0, vignette, 0.7);
    return clamp(color, 0.0, 1.0);
}
```

### Resolution Uniform

For shaders that require `resolution` (Drama, Tilt-Shift, Vignette), set the uniform before
creating the `RenderEffect`:

```kotlin
shader.setFloatUniform("resolution", floatArrayOf(viewWidth.toFloat(), viewHeight.toFloat()))
val effect = RenderEffect.createShaderEffect(shader)
```

### Fallback Path

```kotlin
fun loadShader(source: String, fallbackSource: String): RuntimeShader {
    return try {
        RuntimeShader(source)
    } catch (e: Exception) {
        Log.w("FilterShaderCache", "Shader compile failed, using identity fallback", e)
        RuntimeShader(fallbackSource) // always the Original identity shader
    }
}
```

## Immutability Note

This ADR is locked on CEO gate approval at Stage 3. Any change to the decisions herein after CEO
approval requires a new ADR and a full Stage 3 re-entry (Technology Decision Lock — pipeline rule
§9 Rule 5).
