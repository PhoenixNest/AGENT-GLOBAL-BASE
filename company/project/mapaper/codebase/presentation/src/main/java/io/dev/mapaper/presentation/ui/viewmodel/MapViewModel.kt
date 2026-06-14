package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.domain.model.HistoryEntryType
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.usecase.filter.GetActiveFilterUseCase
import io.dev.mapaper.domain.usecase.history.AddHistoryEntryUseCase
import io.dev.mapaper.domain.usecase.landmark.GetLandmarkByIdUseCase
import io.dev.mapaper.domain.usecase.landmark.GetRandomLandmarkUseCase
import io.dev.mapaper.domain.usecase.lightpreset.ScheduleLightPresetPollingUseCase
import io.dev.mapaper.domain.repository.SettingsRepository
import io.dev.mapaper.domain.usecase.settings.IsTutorialSeenUseCase
import io.dev.mapaper.domain.usecase.settings.SetTutorialSeenUseCase
import io.dev.mapaper.presentation.ui.state.MapUiState
import io.dev.mapaper.presentation.ui.state.TutorialUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Orchestrates map canvas state: landmark, filter, light preset, chrome visibility, wallpaper save. */
@HiltViewModel
class MapViewModel @Inject constructor(
    private val getRandomLandmarkUseCase: GetRandomLandmarkUseCase,
    private val getLandmarkByIdUseCase: GetLandmarkByIdUseCase,
    private val getActiveFilterUseCase: GetActiveFilterUseCase,
    private val scheduleLightPresetPollingUseCase: ScheduleLightPresetPollingUseCase,
    private val addHistoryEntryUseCase: AddHistoryEntryUseCase,
    private val settingsRepository: SettingsRepository,
    private val isTutorialSeenUseCase: IsTutorialSeenUseCase,
    private val setTutorialSeenUseCase: SetTutorialSeenUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private val _tutorialState = MutableStateFlow(TutorialUiState())
    val tutorialState: StateFlow<TutorialUiState> = _tutorialState.asStateFlow()

    // 5-second auto-hide job; cancelled and restarted on each showChrome() call.
    private var hideJob: Job? = null

    // Auto-hide state machine — mirrors the prototype's state.isTouching / state.openSheet /
    // state.autoHideEnabled. The 5s countdown is suspended while a finger is on the screen or a
    // sheet is open, and never runs at all when the user has turned Auto-Hide Controls off.
    private var isTouching = false
    private var isSheetOpen = false
    private var autoHideEnabled = true

    init {
        collectActiveFilter()
        collectLightPreset()
        scheduleTutorialAutoShow()
    }

    private fun collectActiveFilter() {
        viewModelScope.launch {
            getActiveFilterUseCase().collect { filter ->
                _uiState.update { it.copy(selectedFilter = filter) }
            }
        }
    }

    /**
     * Switches between time-based polling and the manual preset according to the
     * autoLightPreset setting (Auto Light Preset toggle).
     * Uses flatMapLatest so a settings change immediately cancels the previous subscription.
     */
    private fun collectLightPreset() {
        viewModelScope.launch {
            settingsRepository.isAutoLightPresetEnabled()
                .flatMapLatest { auto ->
                    if (auto) scheduleLightPresetPollingUseCase()
                    else settingsRepository.getManualLightPreset()
                }
                .collect { preset ->
                    _uiState.update { it.copy(lightPreset = preset) }
                }
        }
    }

    fun navigateToLandmark(landmark: Landmark) {
        _uiState.update { it.copy(currentLandmark = landmark, isLoading = false) }
        viewModelScope.launch {
            // Remember this landmark so the next cold start reopens it here.
            settingsRepository.setLastLandmarkId(landmark.id)
            addHistoryEntryUseCase(
                HistoryEntry(
                    landmarkId = landmark.id,
                    filterIndex = _uiState.value.selectedFilter.ordinal,
                    timestamp = System.currentTimeMillis(),
                    entryType = HistoryEntryType.VIEW,
                    lightPreset = _uiState.value.lightPreset,
                )
            )
        }
    }

    fun randomLandmark() {
        viewModelScope.launch {
            val landmark = getRandomLandmarkUseCase()
            if (landmark != null) navigateToLandmark(landmark)
        }
    }

    /**
     * Resolves which landmark to show when the map first opens. An explicit [initialId] (the
     * landmark the user picked during onboarding) always wins. Otherwise the last landmark the
     * user viewed is restored from storage so a cold start reopens where they left off. If
     * neither is available, a random landmark is shown so the map is never an empty world view.
     */
    fun loadInitialLandmark(initialId: String?) {
        viewModelScope.launch {
            if (initialId != null) {
                getLandmarkByIdUseCase(initialId)?.let {
                    navigateToLandmark(it)
                    return@launch
                }
            }
            val storedId = settingsRepository.getLastLandmarkId().first()
            val restored = storedId?.let { getLandmarkByIdUseCase(it) }
            if (restored != null) {
                // Reopening at the last position is not a new "view", so it is not recorded in history.
                _uiState.update { it.copy(currentLandmark = restored, isLoading = false) }
            } else {
                getRandomLandmarkUseCase()?.let { navigateToLandmark(it) }
            }
        }
    }

    /**
     * Reveals the chrome and (re)starts the 5-second auto-hide countdown — the parity of the
     * prototype's canvas-tap handler (setRevealed(true) + scheduleAutoHide()).
     */
    fun showChrome() {
        _uiState.update { it.copy(isChromeVisible = true) }
        scheduleAutoHide()
    }

    /**
     * Starts the 5-second auto-hide countdown (prototype scheduleAutoHide()). It is a no-op while
     * Auto-Hide is off, while a finger is on the screen, or while a sheet is open; when it fires it
     * re-checks those guards before hiding so a touch/sheet that began mid-countdown still wins.
     */
    private fun scheduleAutoHide() {
        hideJob?.cancel()
        if (!autoHideEnabled || isTouching || isSheetOpen) return
        hideJob = viewModelScope.launch {
            delay(5_000L)
            if (autoHideEnabled && !isTouching && !isSheetOpen) {
                _uiState.update { it.copy(isChromeVisible = false) }
            }
        }
    }

    /** Immediately hides chrome — called before wallpaper capture. */
    fun hideChrome() {
        hideJob?.cancel()
        _uiState.update { it.copy(isChromeVisible = false) }
    }

    fun toggleChrome() {
        if (_uiState.value.isChromeVisible) hideChrome() else showChrome()
    }

    /**
     * A finger/pointer touched the screen (prototype touchstart/mousedown → isTouching = true):
     * suspend the countdown so map gestures — pan, rotate, pinch — never hide the controls mid-use.
     */
    fun onInteractionStart() {
        isTouching = true
        hideJob?.cancel()
    }

    /**
     * The finger/pointer left the screen (prototype touchend/touchcancel/mouseup → isTouching =
     * false): resume the 5s countdown when chrome is up and no sheet is open.
     */
    fun onInteractionEnd() {
        isTouching = false
        if (_uiState.value.isChromeVisible && !isSheetOpen) scheduleAutoHide()
    }

    /**
     * Tracks whether any panel/sheet is open (prototype openSheet/closeSheet). While one is open the
     * countdown is suspended and the chrome is forced visible; closing it resumes the countdown.
     */
    fun onSheetOpenChanged(open: Boolean) {
        isSheetOpen = open
        if (open) {
            hideJob?.cancel()
            _uiState.update { it.copy(isChromeVisible = true) }
        } else {
            scheduleAutoHide()
        }
    }

    /**
     * Reflects the Settings ▸ Auto-Hide Controls toggle (prototype autohide-toggle handler): when
     * turned off, cancel any pending hide and keep the chrome shown by default; when turned on,
     * start the countdown immediately.
     */
    fun setAutoHideEnabled(enabled: Boolean) {
        autoHideEnabled = enabled
        if (!enabled) {
            hideJob?.cancel()
            _uiState.update { it.copy(isChromeVisible = true) }
        } else {
            scheduleAutoHide()
        }
    }

    /** Begins the wallpaper save + set flow. */
    fun startSave() {
        _uiState.update { it.copy(isSaving = true) }
    }

    fun cancelSave() {
        _uiState.update { it.copy(isSaving = false) }
    }

    /** Shows tutorial 600ms after map ready if never dismissed before (first launch). */
    private fun scheduleTutorialAutoShow() {
        viewModelScope.launch {
            val alreadySeen = isTutorialSeenUseCase().first()
            if (!alreadySeen) {
                delay(600L)
                _tutorialState.update { it.copy(isVisible = true) }
            }
        }
    }

    fun dismissTutorial() {
        _tutorialState.update { it.copy(isVisible = false) }
        viewModelScope.launch { setTutorialSeenUseCase(true) }
    }

    fun nextTutorialStep() {
        _tutorialState.update { it.copy(currentStep = (it.currentStep + 1).coerceAtMost(2)) }
    }

    fun previousTutorialStep() {
        _tutorialState.update { it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(0)) }
    }

    /** Resets step to 0 and re-shows tutorial — wired to Settings ▶ Replay Tutorial. */
    fun replayTutorial() {
        _tutorialState.update { it.copy(isVisible = true, currentStep = 0) }
    }

    fun onMapReady() {
        _uiState.update { it.copy(isLoading = false) }
    }

    /**
     * Re-reads the current light preset immediately when the app returns to the foreground.
     * Satisfies PRD R1 AC#7 — without this the polling loop can be up to 60 s away from its
     * next tick on resume, leaving the preset stale until the next scheduled emission.
     */
    fun onResumed() {
        viewModelScope.launch {
            val auto = settingsRepository.isAutoLightPresetEnabled().first()
            val preset = if (auto) {
                scheduleLightPresetPollingUseCase().first()
            } else {
                settingsRepository.getManualLightPreset().first()
            }
            _uiState.update { it.copy(lightPreset = preset) }
        }
    }
}
