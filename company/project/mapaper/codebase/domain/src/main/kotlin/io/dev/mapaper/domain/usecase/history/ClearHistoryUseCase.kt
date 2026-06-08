package io.dev.mapaper.domain.usecase.history

import io.dev.mapaper.domain.repository.HistoryRepository
import javax.inject.Inject

class ClearHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
) {
    suspend operator fun invoke() = historyRepository.clearHistory()
}
