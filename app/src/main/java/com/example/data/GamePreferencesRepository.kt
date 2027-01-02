package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.GraphicsQuality
import com.example.game.GraphicsSettings
import com.example.game.RenderMode
import com.example.game.RoundResult
import com.example.game.SavedProgress
import com.example.game.StageCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.boxingDataStore: DataStore<Preferences> by preferencesDataStore(name = "hundred_kill_boxing_prefs")

class GamePreferencesRepository(private val context: Context) {

    companion object {
        const val STAGE_CLEAR_COINS = 1000
        const val STRENGTH_UPGRADE_COST = 500
        const val STRENGTH_UPGRADE_STEP_PERCENT = 5
    }

    private object Keys {
        val HIGHEST_UNLOCKED_STAGE = intPreferencesKey("highest_unlocked_stage")
        val CLEARED_STAGES_COUNT = intPreferencesKey("cleared_stages_count")
        val TOTAL_KOS = intPreferencesKey("total_kos")
        val FLAWLESS_KOS = intPreferencesKey("flawless_kos")
        val COINS = intPreferencesKey("coins")
        val STRENGTH_PERCENT = intPreferencesKey("strength_percent")
        val TOTAL_SKILLS_EARNED = intPreferencesKey("total_skills_earned")
        val SELECTED_SKILL_ID = intPreferencesKey("selected_skill_id")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val GFX_SPOTLIGHTS = booleanPreferencesKey("gfx_spotlights")
        val GFX_CROWD_ANIM = booleanPreferencesKey("gfx_crowd_anim")
        val GFX_PARTICLES = booleanPreferencesKey("gfx_particles")
        val GFX_SCREEN_SHAKE = booleanPreferencesKey("gfx_screen_shake")
        val RENDER_MODE = stringPreferencesKey("render_mode")
        val GFX_REFLECTIONS_3D = booleanPreferencesKey("gfx_reflections_3d")
        val A11Y_HIGH_CONTRAST = booleanPreferencesKey("a11y_high_contrast")
        val A11Y_REDUCE_MOTION = booleanPreferencesKey("a11y_reduce_motion")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SHOW_PERF_MONITOR = booleanPreferencesKey("show_perf_monitor")
        val HAS_RATED_APP = booleanPreferencesKey("has_rated_app")
        val LAST_FEEDBACK_RATING = intPreferencesKey("last_feedback_rating")
    }

    val progressFlow: Flow<SavedProgress> = context.boxingDataStore.data.map { prefs ->
        val qualityName = prefs[Keys.GRAPHICS_QUALITY] ?: GraphicsQuality.HIGH.name
        val quality = GraphicsQuality.entries.firstOrNull { it.name == qualityName } ?: GraphicsQuality.HIGH
        val modeName = prefs[Keys.RENDER_MODE] ?: RenderMode.MODE_3D.name
        val renderMode = RenderMode.entries.firstOrNull { it.name == modeName } ?: RenderMode.MODE_3D
        val graphicsSettings = GraphicsSettings(
            quality = quality,
            renderMode = renderMode,
            spotlightsAndGlow = prefs[Keys.GFX_SPOTLIGHTS] ?: quality.defaultSpotlights,
            animatedCrowd = prefs[Keys.GFX_CROWD_ANIM] ?: quality.defaultCrowdAnimation,
            particlesAndSparks = prefs[Keys.GFX_PARTICLES] ?: quality.defaultParticles,
            screenShakeAndFlash = prefs[Keys.GFX_SCREEN_SHAKE] ?: quality.defaultScreenShake,
            floorReflections3D = prefs[Keys.GFX_REFLECTIONS_3D] ?: quality.defaultReflections3D,
            highContrastMode = prefs[Keys.A11Y_HIGH_CONTRAST] ?: false,
            reduceMotion = prefs[Keys.A11Y_REDUCE_MOTION] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            showPerformanceMonitor = prefs[Keys.SHOW_PERF_MONITOR] ?: false,
        )
        SavedProgress(
            highestUnlockedStage = (prefs[Keys.HIGHEST_UNLOCKED_STAGE] ?: 1).coerceIn(1, StageCatalog.TOTAL_STAGES),
            clearedStagesCount = (prefs[Keys.CLEARED_STAGES_COUNT] ?: 0).coerceIn(0, StageCatalog.TOTAL_STAGES),
            totalKos = prefs[Keys.TOTAL_KOS] ?: 0,
            flawlessKos = prefs[Keys.FLAWLESS_KOS] ?: 0,
            coins = (prefs[Keys.COINS] ?: 0).coerceAtLeast(0),
            strengthPercent = (prefs[Keys.STRENGTH_PERCENT] ?: 100).coerceAtLeast(100),
            totalSkillsEarned = (prefs[Keys.TOTAL_SKILLS_EARNED] ?: 0).coerceAtLeast(0),
            selectedSkillId = (prefs[Keys.SELECTED_SKILL_ID] ?: 0).coerceAtLeast(0),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hasRatedApp = prefs[Keys.HAS_RATED_APP] ?: false,
            lastFeedbackRating = (prefs[Keys.LAST_FEEDBACK_RATING] ?: 0).coerceIn(0, 5),
            graphicsSettings = graphicsSettings,
        )
    }

    suspend fun setSelectedSkill(skillId: Int) {
        context.boxingDataStore.edit { it[Keys.SELECTED_SKILL_ID] = skillId.coerceAtLeast(0) }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.boxingDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun markAppRated(rating: Int) {
        context.boxingDataStore.edit { prefs ->
            prefs[Keys.HAS_RATED_APP] = true
            prefs[Keys.LAST_FEEDBACK_RATING] = rating.coerceIn(1, 5)
        }
    }

    suspend fun recordFeedbackRating(rating: Int) {
        context.boxingDataStore.edit { prefs ->
            prefs[Keys.LAST_FEEDBACK_RATING] = rating.coerceIn(1, 5)
        }
    }

    suspend fun setGraphicsSettings(settings: GraphicsSettings) {
        context.boxingDataStore.edit { prefs ->
            prefs[Keys.GRAPHICS_QUALITY] = settings.quality.name
            prefs[Keys.RENDER_MODE] = settings.renderMode.name
            prefs[Keys.GFX_SPOTLIGHTS] = settings.spotlightsAndGlow
            prefs[Keys.GFX_CROWD_ANIM] = settings.animatedCrowd
            prefs[Keys.GFX_PARTICLES] = settings.particlesAndSparks
            prefs[Keys.GFX_SCREEN_SHAKE] = settings.screenShakeAndFlash
            prefs[Keys.GFX_REFLECTIONS_3D] = settings.floorReflections3D
            prefs[Keys.A11Y_HIGH_CONTRAST] = settings.highContrastMode
            prefs[Keys.A11Y_REDUCE_MOTION] = settings.reduceMotion
            prefs[Keys.HAPTICS_ENABLED] = settings.hapticsEnabled
            prefs[Keys.SHOW_PERF_MONITOR] = settings.showPerformanceMonitor
        }
    }

    suspend fun recordRound(result: RoundResult) {
        if (!result.victory) return
        context.boxingDataStore.edit { prefs ->
            val currentUnlocked = prefs[Keys.HIGHEST_UNLOCKED_STAGE] ?: 1
            val currentCleared = prefs[Keys.CLEARED_STAGES_COUNT] ?: 0
            val nextUnlock = (result.stage.stageNumber + 1).coerceAtMost(StageCatalog.TOTAL_STAGES)
            if (nextUnlock > currentUnlocked) {
                prefs[Keys.HIGHEST_UNLOCKED_STAGE] = nextUnlock
            }
            if (result.stage.stageNumber > currentCleared) {
                prefs[Keys.CLEARED_STAGES_COUNT] = result.stage.stageNumber
            }
            prefs[Keys.TOTAL_KOS] = (prefs[Keys.TOTAL_KOS] ?: 0) + 1
            if (result.isFlawless) {
                prefs[Keys.FLAWLESS_KOS] = (prefs[Keys.FLAWLESS_KOS] ?: 0) + 1
            }
            // Award stage coins (+50% on stages 80..100) and fighting skill rewards
            prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 0) + result.coinsEarned.coerceAtLeast(STAGE_CLEAR_COINS)
            prefs[Keys.TOTAL_SKILLS_EARNED] = (prefs[Keys.TOTAL_SKILLS_EARNED] ?: 0) + result.skillsEarnedCount.coerceAtLeast(1)
        }
    }

    suspend fun exchangeCoinsForStrength(): Boolean {
        var succeeded = false
        context.boxingDataStore.edit { prefs ->
            val coins = prefs[Keys.COINS] ?: 0
            if (coins >= STRENGTH_UPGRADE_COST) {
                prefs[Keys.COINS] = coins - STRENGTH_UPGRADE_COST
                prefs[Keys.STRENGTH_PERCENT] = (prefs[Keys.STRENGTH_PERCENT] ?: 100) + STRENGTH_UPGRADE_STEP_PERCENT
                succeeded = true
            }
        }
        return succeeded
    }
}
