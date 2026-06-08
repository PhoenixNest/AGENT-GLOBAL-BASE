package io.dev.mapaper.domain.usecase.landmark

import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.repository.LandmarkRepository
import javax.inject.Inject

// No @ViewModelScoped here — :domain has zero Android imports.
// Scope binding (@Binds @ViewModelScoped) is declared in DataModule.kt in :data.
// The sliding window state (N=60) makes this inherently ViewModel-scoped. (ADR-002 §2)
class GetRandomLandmarkUseCase @Inject constructor(
    private val repository: LandmarkRepository,
) {
    private val window = mutableListOf<String>()

    suspend operator fun invoke(): Landmark? {
        val all = repository.getAllSync()
        if (all.isEmpty()) return null
        val candidates = if (window.size < all.size) all.filter { it.id !in window } else all
        val pick = candidates.random()
        window.add(pick.id)
        if (window.size > 60) window.removeAt(0)
        return pick
    }
}
