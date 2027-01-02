package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.GamePreferencesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BoxingUiState(
    val screen: AppScreen = AppScreen.HOME,
    val progress: SavedProgress = SavedProgress(),
    val hud: BoxingHudSnapshot = BoxingHudSnapshot(),
    val lastResult: RoundResult? = null,
)

class BoxingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GamePreferencesRepository(application.applicationContext)
    val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(BoxingUiState())
    val uiState: StateFlow<BoxingUiState> = _uiState.asStateFlow()

    private val _haptics = MutableSharedFlow<BoxingEngine.HapticKind>(extraBufferCapacity = 8)
    val haptics: SharedFlow<BoxingEngine.HapticKind> = _haptics.asSharedFlow()

    val engine = BoxingEngine(
        sound = soundEngine,
        onHaptic = { _haptics.tryEmit(it) },
        onRoundFinished = { result -> handleRoundFinished(result) },
    )

    init {
        viewModelScope.launch {
            repository.progressFlow.collect { saved ->
                soundEngine.enabled = saved.soundEnabled
                _uiState.update { it.copy(progress = saved) }
            }
        }
    }

    fun startStage(stageNumber: Int) {
        val progress = _uiState.value.progress
        engine.startStage(
            stageNumber = stageNumber.coerceIn(1, StageCatalog.TOTAL_STAGES),
            strengthPercent = progress.effectiveStrengthPercent,
            skillsEarned = progress.totalSkillsEarned,
            selectedSkillId = progress.selectedSkillId,
            kingOfBoxing = progress.isKingOfBoxing,
        )
        _uiState.update {
            it.copy(
                screen = AppScreen.FIGHTING,
                hud = engine.buildHudSnapshot(),
                lastResult = null,
            )
        }
    }

    fun selectSkill(skillId: Int) {
        val clampedId = SkillCatalog.byId(skillId).id
        _uiState.update { it.copy(progress = it.progress.copy(selectedSkillId = clampedId)) }
        if (_uiState.value.screen == AppScreen.FIGHTING) {
            engine.equipSkill(clampedId)
            syncHud()
        } else {
            soundEngine.playSkillSelect()
        }
        viewModelScope.launch { repository.setSelectedSkill(clampedId) }
    }

    fun startNextAvailableStage() {
        startStage(_uiState.value.progress.highestUnlockedStage)
    }

    fun openStages() {
        _uiState.update { it.copy(screen = AppScreen.STAGES) }
    }

    fun openGym() {
        _uiState.update { it.copy(screen = AppScreen.GYM) }
    }

    fun upgradeStrength() {
        viewModelScope.launch {
            val ok = repository.exchangeCoinsForStrength()
            if (ok) {
                soundEngine.playParry()
            }
        }
    }

    fun returnHome() {
        engine.setPaused(false)
        _uiState.update { it.copy(screen = AppScreen.HOME) }
    }

    fun toggleSound() {
        val next = !_uiState.value.progress.soundEnabled
        soundEngine.enabled = next
        _uiState.update { it.copy(progress = it.progress.copy(soundEnabled = next)) }
        viewModelScope.launch { repository.setSoundEnabled(next) }
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        val currentMode = _uiState.value.progress.graphicsSettings.renderMode
        updateGraphicsSettings(GraphicsSettings.fromPreset(quality, currentMode))
    }

    fun setRenderMode(renderMode: RenderMode) {
        val current = _uiState.value.progress.graphicsSettings
        updateGraphicsSettings(current.copy(renderMode = renderMode))
    }

    fun updateGraphicsSettings(settings: GraphicsSettings) {
        _uiState.update { it.copy(progress = it.progress.copy(graphicsSettings = settings)) }
        viewModelScope.launch { repository.setGraphicsSettings(settings) }
    }

    fun markAppRated(rating: Int) {
        val clamped = rating.coerceIn(1, 5)
        _uiState.update {
            it.copy(progress = it.progress.copy(hasRatedApp = true, lastFeedbackRating = clamped))
        }
        viewModelScope.launch { repository.markAppRated(clamped) }
    }

    fun recordFeedbackRating(rating: Int) {
        val clamped = rating.coerceIn(1, 5)
        _uiState.update {
            it.copy(progress = it.progress.copy(lastFeedbackRating = clamped))
        }
        viewModelScope.launch { repository.recordFeedbackRating(clamped) }
    }

    fun syncHud() {
        val next = engine.buildHudSnapshot()
        if (next != _uiState.value.hud) {
            _uiState.update { it.copy(hud = next) }
        }
    }

    fun togglePause() {
        engine.togglePause()
        syncHud()
    }

    fun setPaused(paused: Boolean) {
        engine.setPaused(paused)
        syncHud()
    }

    fun dismissPrecaution() {
        engine.dismissPrecaution()
        syncHud()
    }

    fun punch() {
        engine.triggerPunch()
        syncHud()
    }

    fun slip() {
        engine.triggerSlip()
        syncHud()
    }

    fun setGuard(held: Boolean) {
        engine.setGuardHeld(held)
        syncHud()
    }

    fun activateLifeShield() {
        engine.activateLifeShield()
        syncHud()
    }

    fun setMoveDir(dir: Float) {
        engine.moveDir = dir.coerceIn(-1f, 1f)
    }

    private fun handleRoundFinished(result: RoundResult) {
        viewModelScope.launch {
            repository.recordRound(result)
            delay(if (result.victory) 2200L else 1900L)
            _uiState.update {
                it.copy(
                    screen = AppScreen.RESULT,
                    lastResult = result,
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}

fun formatFightTime(seconds: Float): String {
    val safe = seconds.coerceAtLeast(0f)
    val mins = (safe / 60f).toInt()
    val secs = (safe % 60f).toInt()
    val tenths = ((safe * 10f).toInt() % 10)
    return "%02d:%02d.%d".format(mins, secs, tenths)
}
