package io.dev.mapaper.domain.usecase.history

import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
) {
    operator fun invoke(): Flow<List<HistoryEntry>> = historyRepository.getHistory()
}
