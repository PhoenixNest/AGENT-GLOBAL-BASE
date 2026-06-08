package io.dev.mapaper.domain.usecase.history

import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.domain.repository.HistoryRepository
import javax.inject.Inject

class AddHistoryEntryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
) {
    suspend operator fun invoke(entry: HistoryEntry) = historyRepository.addEntry(entry)
}
