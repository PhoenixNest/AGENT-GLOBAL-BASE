package io.dev.mapaper.data.filter

import android.graphics.RuntimeShader
import io.dev.mapaper.domain.model.FilterType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterShaderCache @Inject constructor() {

    // Compiled on first access from a background coroutine in ViewModel.init{}
    // (ADR-003 §Shader Compilation Strategy — compile-once, hot path is zero overhead)
    val shaders: Map<FilterType, RuntimeShader> by lazy {
        FilterType.entries.associateWith { filterType ->
            try {
                RuntimeShader(AgslShaderSources.SOURCE[filterType]!!)
            } catch (e: Exception) {
                // Identity fallback — never crash (ADR-003 §Fallback Path)
                RuntimeShader(AgslShaderSources.SOURCE[FilterType.ORIGINAL]!!)
            }
        }
    }
}
