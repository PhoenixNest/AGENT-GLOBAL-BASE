package io.dev.mapaper.data.filter

import android.graphics.RuntimeShader
import io.dev.mapaper.domain.model.FilterType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterShaderCache @Inject constructor() {

    // Compiled on first access. Warm-up is triggered from FilterViewModel.init{}
    // on Dispatchers.Default so the hot path (filter-chip tap) is zero overhead.
    val shaders: Map<FilterType, RuntimeShader> by lazy {
        FilterType.entries.associateWith { filterType ->
            try {
                RuntimeShader(AgslShaderSources.SOURCE[filterType]!!)
            } catch (e: Exception) {
                // Identity fallback — never crash
                RuntimeShader(AgslShaderSources.SOURCE[FilterType.ORIGINAL]!!)
            }
        }
    }
}
