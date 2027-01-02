package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppScreen
import com.example.game.BoxingEngine
import com.example.game.BoxingViewModel
import com.example.ui.components.RateFeedbackDialog
import com.example.ui.screens.BoxingGameScreen
import com.example.ui.screens.GymSkillsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.StageSelectScreen
import com.example.ui.theme.HundredKillTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BoxingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            HundredKillTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val haptic = LocalHapticFeedback.current
                var showResultFeedback by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    viewModel.haptics.collect { kind ->
                        if (!viewModel.uiState.value.progress.graphicsSettings.hapticsEnabled) return@collect
                        when (kind) {
                            BoxingEngine.HapticKind.LIGHT_HIT,
                            BoxingEngine.HapticKind.SLIP -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            BoxingEngine.HapticKind.HEAVY_HIT,
                            BoxingEngine.HapticKind.KO,
                            BoxingEngine.HapticKind.PARRY,
                            BoxingEngine.HapticKind.DAMAGE -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                }

                AnimatedContent(
                    targetState = uiState.screen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                    },
                    label = "boxingScreenTransition",
                ) { screen ->
                    when (screen) {
                        AppScreen.HOME -> HomeScreen(
                            progress = uiState.progress,
                            onFightNow = viewModel::startNextAvailableStage,
                            onOpenStages = viewModel::openStages,
                            onOpenGym = viewModel::openGym,
                            onToggleSound = viewModel::toggleSound,
                            onSelectGraphicsPreset = viewModel::setGraphicsQuality,
                            onUpdateGraphicsSettings = viewModel::updateGraphicsSettings,
                            onRated = viewModel::markAppRated,
                            onFeedbackSent = viewModel::recordFeedbackRating,
                            onConfirmExit = { finish() },
                        )

                        AppScreen.STAGES -> StageSelectScreen(
                            progress = uiState.progress,
                            onSelectStage = viewModel::startStage,
                            onBack = viewModel::returnHome,
                        )

                        AppScreen.GYM -> GymSkillsScreen(
                            progress = uiState.progress,
                            onUpgradeStrength = viewModel::upgradeStrength,
                            onSelectSkill = viewModel::selectSkill,
                            onBack = viewModel::returnHome,
                        )

                        AppScreen.FIGHTING -> BoxingGameScreen(
                            engine = viewModel.engine,
                            hud = uiState.hud,
                            soundEnabled = uiState.progress.soundEnabled,
                            onSyncHud = viewModel::syncHud,
                            onTogglePause = viewModel::togglePause,
                            onToggleSound = viewModel::toggleSound,
                            onPunch = viewModel::punch,
                            onSlip = viewModel::slip,
                            onGuardChanged = viewModel::setGuard,
                            onActivateLifeShield = viewModel::activateLifeShield,
                            onMoveDirChanged = viewModel::setMoveDir,
                            onSelectSkill = viewModel::selectSkill,
                            onDismissPrecaution = viewModel::dismissPrecaution,
                            onRestart = { viewModel.startStage(viewModel.engine.currentStage.stageNumber) },
                            onExitHome = viewModel::returnHome,
                            graphicsSettings = uiState.progress.graphicsSettings,
                            onSelectGraphicsPreset = viewModel::setGraphicsQuality,
                            onUpdateGraphicsSettings = viewModel::updateGraphicsSettings,
                            progress = uiState.progress,
                            onOpenStages = viewModel::openStages,
                            onOpenGym = viewModel::openGym,
                            onRated = viewModel::markAppRated,
                            onFeedbackSent = viewModel::recordFeedbackRating,
                            onConfirmExit = { finish() },
                        )

                        AppScreen.RESULT -> {
                            val result = uiState.lastResult
                            if (result != null) {
                                ResultScreen(
                                    result = result,
                                    currentCoins = uiState.progress.coins,
                                    currentStrengthPercent = uiState.progress.strengthPercent,
                                    onUpgradeStrength = viewModel::upgradeStrength,
                                    onNextStage = { viewModel.startStage(result.stage.stageNumber + 1) },
                                    onRetry = { viewModel.startStage(result.stage.stageNumber) },
                                    onOpenStages = viewModel::openStages,
                                    onHome = viewModel::returnHome,
                                    hasRatedApp = uiState.progress.hasRatedApp,
                                    onOpenFeedback = { showResultFeedback = true },
                                )
                            } else {
                                HomeScreen(
                                    progress = uiState.progress,
                                    onFightNow = viewModel::startNextAvailableStage,
                                    onOpenStages = viewModel::openStages,
                                    onOpenGym = viewModel::openGym,
                                    onToggleSound = viewModel::toggleSound,
                                    onSelectGraphicsPreset = viewModel::setGraphicsQuality,
                                    onUpdateGraphicsSettings = viewModel::updateGraphicsSettings,
                                    onRated = viewModel::markAppRated,
                                    onFeedbackSent = viewModel::recordFeedbackRating,
                                    onConfirmExit = { finish() },
                                )
                            }
                        }
                    }
                }

                if (showResultFeedback) {
                    RateFeedbackDialog(
                        progress = uiState.progress,
                        onRated = viewModel::markAppRated,
                        onFeedbackSent = viewModel::recordFeedbackRating,
                        onDismiss = { showResultFeedback = false },
                    )
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (viewModel.uiState.value.screen == AppScreen.FIGHTING) {
            viewModel.setPaused(true)
        }
    }
}
