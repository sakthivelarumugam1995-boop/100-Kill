package com.example.game

import com.example.audio.SoundEngine
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class BoxingEngine(
    private val sound: SoundEngine,
    private val onHaptic: (HapticKind) -> Unit,
    private val onRoundFinished: (RoundResult) -> Unit,
) {
    enum class HapticKind { LIGHT_HIT, HEAVY_HIT, KO, PARRY, SLIP, DAMAGE }

    companion object {
        const val WORLD_W = 420f
        const val WORLD_H = 720f
        const val RING_LEFT = 42f
        const val RING_RIGHT = 378f
        const val FLOOR_Y = 478f
        const val PUNCH_REACH = 122f
        const val PLAYER_MOVE_SPEED = 245f
        const val CONSECUTIVE_WINDOW_SEC = 2.4f
        const val SLIP_COOLDOWN_SEC = 1.05f
        const val PARRY_WINDOW_SEC = 0.25f
        const val ROUND_DURATION_SECONDS = 100f // 100-second round limit
        const val INTRO_DURATION_SECONDS = 2.6f
        const val LIFE_SHIELD_DURATION_SEC = 30f
        const val LIFE_SHIELD_HP_COST_PCT = 0.20f

        const val COLOR_CRIMSON = 0xFFFF2A54L
        const val COLOR_CYAN = 0xFF00E5FFL
        const val COLOR_AMBER = 0xFFFFB800L
        const val COLOR_EMERALD = 0xFF00E676L
        const val COLOR_WHITE = 0xFFF3F6FCL
    }

    val player = BoxerRuntime(facingRight = true)
    val opponent = BoxerRuntime(facingRight = false)
    val particles = mutableListOf<BoxingParticle>()
    val shockwaves = mutableListOf<RingShockwave>()
    val popups = mutableListOf<RingPopup>()
    val ghosts = mutableListOf<BoxerGhost>()

    var currentStage: StageConfig = StageCatalog.getStage(1)
        private set

    var playerStrengthPercent: Int = 100
        private set
    private var totalSkillsEarned: Int = 0
    var equippedSkill: FightingSkill = SkillCatalog.skills.first()
        private set
    var isKingOfBoxing: Boolean = false
        private set

    private var ghostSpawnTimer = 0f

    var consecutiveHits: Int = 0
        private set
    var consecutiveTimer: Float = 0f
        private set
    var elapsedSeconds: Float = 0f
        private set
    var timeRemainingSeconds: Float = ROUND_DURATION_SECONDS
        private set
    var paused: Boolean = false
        private set
    var finished: Boolean = false
        private set
    var awaitingPrecaution: Boolean = false
        private set
    var introTimer: Float = 0f
        private set
    val isIntroActive: Boolean get() = introTimer > 0f
    private var introBellRung = false
    private var introShakeFired = false
    private var victoryConfettiTimer = 0f

    var shakeMagnitude: Float = 0f
        private set
    var ropeVibration: Float = 0f
        private set
    var flashAlpha: Float = 0f
        private set
    var flashColorArgb: Long = COLOR_CYAN
        private set
    var spotlightFlash: Float = 0f
        private set
    var globalTime: Float = 0f
        private set
    var roundBanner: String = ""
        private set

    // Input flags from UI controls / gestures
    var moveDir: Float = 0f // -1 left, 0 idle, +1 right

    private var bannerTimer = 0f
    private var hitstopTimer = 0f
    private var punchBufferTimer = 0f
    private var playerActionCooldown = 0f

    // Opponent AI state
    private var oppAttackTimer = 1.4f
    private var oppWindupTimer = 0f
    private var oppWindupDuration = 0.65f
    private var oppComboRemaining = 0
    private var oppStunTimer = 0f
    private var oppGuardTimer = 0f
    private var parriesLanded = 0
    private var koByThreeHit = false
    private var hitTakenCount = 0
    private var warned30s = false
    private var warned10s = false

    fun startStage(
        stageNumber: Int,
        strengthPercent: Int = 100,
        skillsEarned: Int = 0,
        selectedSkillId: Int = 0,
        kingOfBoxing: Boolean = false,
    ) {
        playerStrengthPercent = strengthPercent.coerceAtLeast(100)
        currentStage = StageCatalog.getStage(stageNumber, playerStrengthPercent)
        totalSkillsEarned = skillsEarned.coerceAtLeast(0)
        equippedSkill = SkillCatalog.byId(selectedSkillId)
        isKingOfBoxing = kingOfBoxing
        consecutiveHits = 0
        consecutiveTimer = 0f
        elapsedSeconds = 0f
        timeRemainingSeconds = ROUND_DURATION_SECONDS
        warned30s = false
        warned10s = false
        paused = false
        finished = false
        shakeMagnitude = 0f
        ropeVibration = 0f
        flashAlpha = 0f
        spotlightFlash = 0.65f
        hitstopTimer = 0f
        punchBufferTimer = 0f
        playerActionCooldown = 0f
        ghostSpawnTimer = 0f
        moveDir = 0f
        parriesLanded = 0
        koByThreeHit = false
        hitTakenCount = 0

        particles.clear()
        shockwaves.clear()
        popups.clear()
        ghosts.clear()

        val masteryBonusHp = (totalSkillsEarned / 4) * 4
        val computedPlayerMaxHp = ((StageCatalog.PLAYER_BASE_HP * (playerStrengthPercent / 100f)).toInt() + equippedSkill.bonusMaxHp + masteryBonusHp).coerceAtLeast(100)

        player.x = RING_LEFT + 24f
        player.vx = 0f
        player.facingRight = true
        player.hp = computedPlayerMaxHp
        player.maxHp = computedPlayerMaxHp
        player.pose = BoxerPose.INTRO
        player.poseTimer = 0f
        player.poseDuration = 0.25f
        player.hitFlash = 0f
        player.staggerOffset = 0f
        player.knockDownProgress = 0f
        player.slipCooldown = 0f
        player.guardHold = false
        player.guardActiveTime = 0f
        player.bobPhase = 0f
        player.jumpY = 0f
        player.crouchAmount = 0f
        player.squashX = 1f
        player.squashY = 1f
        player.spinAngle = 0f
        player.lifeShieldTimer = 0f

        opponent.x = RING_RIGHT - 24f
        opponent.vx = 0f
        opponent.facingRight = false
        opponent.hp = currentStage.maxHp
        opponent.maxHp = currentStage.maxHp
        opponent.pose = BoxerPose.INTRO
        opponent.poseTimer = 0f
        opponent.poseDuration = 0.25f
        opponent.hitFlash = 0f
        opponent.staggerOffset = 0f
        opponent.knockDownProgress = 0f
        opponent.bobPhase = 1.6f
        opponent.jumpY = 0f
        opponent.crouchAmount = 0f
        opponent.instinctActive = false
        opponent.squashX = 1f
        opponent.squashY = 1f
        opponent.spinAngle = 0f
        opponent.beastMode = false
        opponent.biteJawsTimer = 0f

        oppAttackTimer = 1.25f
        oppWindupTimer = 0f
        oppWindupDuration = currentStage.windupSeconds
        oppComboRemaining = 0
        oppStunTimer = 0f
        oppGuardTimer = 0f

        introBellRung = false
        introShakeFired = false
        victoryConfettiTimer = 0f
        awaitingPrecaution = currentStage.showBeastPrecaution
        introTimer = INTRO_DURATION_SECONDS
        roundBanner = "STAGE ${currentStage.stageNumber} · ${currentStage.opponentName}"
        bannerTimer = 1.6f
        if (!awaitingPrecaution) {
            spotlightFlash = 0.75f
        }
    }

    fun dismissPrecaution() {
        if (!awaitingPrecaution) return
        awaitingPrecaution = false
        introTimer = INTRO_DURATION_SECONDS
        introBellRung = false
        introShakeFired = false
        spotlightFlash = 0.8f
        roundBanner = "STAGE ${currentStage.stageNumber} · ${currentStage.opponentName}"
        bannerTimer = 1.4f
    }

    fun equipSkill(skillId: Int) {
        val nextSkill = SkillCatalog.byId(skillId)
        val hpRatio = if (player.maxHp > 0) player.hp.toFloat() / player.maxHp else 1f
        equippedSkill = nextSkill
        val masteryBonusHp = (totalSkillsEarned / 4) * 4
        val newMax = ((StageCatalog.PLAYER_BASE_HP * (playerStrengthPercent / 100f)).toInt() + equippedSkill.bonusMaxHp + masteryBonusHp).coerceAtLeast(100)
        player.maxHp = newMax
        player.hp = (newMax * hpRatio).toInt().coerceIn(1, newMax)
        shockwaves.add(RingShockwave(player.x, FLOOR_Y - 108f, 10f, 78f, 0.32f, 0.32f, equippedSkill.accentColorArgb, 3.8f))
        addPopup("${equippedSkill.name.uppercase()}!", player.x, FLOOR_Y - 186f, equippedSkill.accentColorArgb, 0.98f)
        sound.playSkillSelect()
    }

    fun togglePause() {
        if (!finished) paused = !paused
    }

    fun setPaused(value: Boolean) {
        if (!finished) paused = value
    }

    fun setGuardHeld(held: Boolean) {
        if (held && !player.guardHold) {
            player.guardActiveTime = 0f
        }
        player.guardHold = held
    }

    fun activateLifeShield() {
        if (paused || finished || awaitingPrecaution || isIntroActive) return
        if (!opponent.beastMode || player.lifeShieldTimer > 0f) return
        if (player.pose == BoxerPose.KNOCKED_OUT) return

        val cost = (player.maxHp * LIFE_SHIELD_HP_COST_PCT).toInt().coerceAtLeast(1)
        if (player.hp <= cost) {
            addPopup("NEED >${cost} HP!", player.x, FLOOR_Y - 196f, COLOR_CRIMSON, 0.95f)
            return
        }

        player.hp = (player.hp - cost).coerceAtLeast(1)
        player.lifeShieldTimer = LIFE_SHIELD_DURATION_SEC
        roundBanner = "LIFE SHIELD · 30s IMMUNE!"
        bannerTimer = 1.9f
        flashColorArgb = COLOR_EMERALD
        flashAlpha = 0.28f
        shakeMagnitude = maxOf(shakeMagnitude, 6f)
        shockwaves.add(RingShockwave(player.x, FLOOR_Y - 102f, 14f, 118f, 0.48f, 0.48f, COLOR_EMERALD, 5.5f))
        shockwaves.add(RingShockwave(player.x, FLOOR_Y - 102f, 10f, 88f, 0.36f, 0.36f, COLOR_CYAN, 3.8f))
        spawnDust(player.x, FLOOR_Y - 40f, COLOR_EMERALD, 14)
        addPopup("LIFE SHIELD -${cost} HP", player.x, FLOOR_Y - 202f, COLOR_EMERALD, 1.15f)
        sound.playLifeShield()
        onHaptic(HapticKind.PARRY)
    }

    fun triggerSlip() {
        if (paused || finished || awaitingPrecaution || isIntroActive) return
        if (player.slipCooldown > 0f) return
        if (player.pose == BoxerPose.KNOCKED_OUT) return

        val slipCdMult = (1f - equippedSkill.slipCdBonusPct - (totalSkillsEarned / 12) * 0.03f).coerceAtLeast(0.45f)
        player.slipCooldown = SLIP_COOLDOWN_SEC * slipCdMult
        player.pose = BoxerPose.SLIP
        player.poseTimer = 0.34f
        player.poseDuration = 0.34f
        player.vx = -205f
        player.squashX = 1.12f
        player.squashY = 0.90f
        playerActionCooldown = 0.14f
        spawnGhost(player, equippedSkill.accentColorArgb)
        sound.playSlip()
        onHaptic(HapticKind.SLIP)
        spawnDust(player.x, FLOOR_Y, equippedSkill.accentColorArgb, 7)
    }

    fun triggerPunch() {
        if (paused || finished || awaitingPrecaution || isIntroActive) return
        if (player.pose == BoxerPose.KNOCKED_OUT) return
        if (playerActionCooldown > 0f) {
            // Buffer snappy combo presses so 1-2-3 chains feel effortless!
            punchBufferTimer = 0.22f
            return
        }
        executePlayerPunch()
    }

    private fun executePlayerPunch() {
        val skill = equippedSkill
        val nextStep = consecutiveHits + 1
        val punchType = when {
            nextStep >= 3 -> PunchType.UPPERCUT
            nextStep == 2 -> PunchType.CROSS
            else -> PunchType.JAB
        }

        // Lunge slightly toward opponent for crisp martial arts feel
        val dist = abs(opponent.x - player.x)
        val lungeStep = when (skill.archetype) {
            StrikeArchetype.SUPERMAN_PUNCH, StrikeArchetype.FLYING_KNEE -> 46f
            StrikeArchetype.SPIN_KICK, StrikeArchetype.KICK -> 36f
            else -> 28f
        }
        if (dist > 74f && dist < 195f) {
            player.x = (player.x + lungeStep).coerceAtMost(opponent.x - 60f)
        }

        player.facingRight = opponent.x >= player.x
        player.pose = if (punchType.isFinisher) {
            when (skill.archetype) {
                StrikeArchetype.PUNCH -> BoxerPose.UPPERCUT
                StrikeArchetype.HOOK -> BoxerPose.HOOK
                StrikeArchetype.UPPERCUT -> BoxerPose.UPPERCUT
                StrikeArchetype.KICK -> BoxerPose.KICK
                StrikeArchetype.SPIN_KICK -> BoxerPose.SPIN_KICK
                StrikeArchetype.FLYING_KNEE -> BoxerPose.FLYING_KNEE
                StrikeArchetype.ELBOW -> BoxerPose.ELBOW
                StrikeArchetype.SLAM -> BoxerPose.SLAM
                StrikeArchetype.HEADBUTT -> BoxerPose.HEADBUTT
                StrikeArchetype.PALM_THRUST, StrikeArchetype.ONE_INCH_PUNCH -> BoxerPose.PALM_THRUST
                StrikeArchetype.SUPERMAN_PUNCH -> BoxerPose.FLYING_KNEE
            }
        } else {
            when (skill.archetype) {
                StrikeArchetype.KICK, StrikeArchetype.SPIN_KICK -> if (punchType == PunchType.CROSS) BoxerPose.KICK else BoxerPose.PUNCH_LEFT
                StrikeArchetype.ELBOW -> if (punchType == PunchType.CROSS) BoxerPose.ELBOW else BoxerPose.PUNCH_LEFT
                StrikeArchetype.HOOK -> if (punchType == PunchType.CROSS) BoxerPose.HOOK else BoxerPose.PUNCH_LEFT
                StrikeArchetype.PALM_THRUST, StrikeArchetype.ONE_INCH_PUNCH -> if (punchType == PunchType.CROSS) BoxerPose.PALM_THRUST else BoxerPose.PUNCH_LEFT
                else -> if (punchType == PunchType.CROSS) BoxerPose.PUNCH_RIGHT else BoxerPose.PUNCH_LEFT
            }
        }

        // Dynamic aerial arcs & squash-stretch juice
        if (punchType.isFinisher) {
            when (skill.archetype) {
                StrikeArchetype.FLYING_KNEE, StrikeArchetype.SUPERMAN_PUNCH -> {
                    player.jumpY = 44f
                    spawnGhost(player, skill.accentColorArgb)
                }
                StrikeArchetype.SPIN_KICK -> {
                    player.jumpY = 34f
                    player.spinAngle = 360f
                    spawnGhost(player, skill.accentColorArgb)
                }
                StrikeArchetype.KICK -> player.jumpY = 12f
                else -> {}
            }
            player.squashX = 1.18f
            player.squashY = 0.88f
        } else {
            player.squashX = 1.10f
            player.squashY = 0.94f
        }

        val speedMult = (1f - skill.speedBonusPct - (totalSkillsEarned / 10) * 0.02f).coerceAtLeast(0.58f)
        player.poseDuration = if (punchType.isFinisher) 0.46f else 0.25f * speedMult
        player.poseTimer = player.poseDuration
        playerActionCooldown = if (punchType.isFinisher) 0.34f else 0.17f * speedMult

        val effectiveReach = PUNCH_REACH + skill.reachBonus
        val finalDist = abs(opponent.x - player.x)
        val impactX = (player.x + opponent.x) * 0.5f + 16f
        val impactY = FLOOR_Y - if (punchType.isFinisher) 136f else 118f

        if (finalDist > effectiveReach) {
            sound.playWhiff()
            addPopup("TOO FAR", player.x + 22f, FLOOR_Y - 150f, COLOR_WHITE, 0.85f)
            return
        }

        // Guard-breaking skills shatter opponent blocks!
        val oppCanBlock = !skill.breaksGuard && oppGuardTimer > 0f && oppStunTimer <= 0f && consecutiveHits == 0 && opponent.pose != BoxerPose.WINDUP
        if (oppCanBlock) {
            opponent.hitFlash = 0.45f
            opponent.staggerOffset = 10f
            shakeMagnitude = maxOf(shakeMagnitude, 4f)
            ropeVibration = maxOf(ropeVibration, 0.35f)
            sound.playBlock()
            spawnBurst(impactX, impactY, COLOR_WHITE, 6, 150f)
            addPopup("GUARDED", opponent.x, FLOOR_Y - 166f, COLOR_WHITE, 0.9f)
            return
        }
        if (skill.breaksGuard && oppGuardTimer > 0f) {
            oppGuardTimer = 0f
            addPopup("GUARD BREAK!", opponent.x, FLOOR_Y - 208f, skill.accentColorArgb, 1.05f)
        }

        // Clean hit lands!
        val comboBonus = skill.comboWindowBonusSec + (totalSkillsEarned / 8) * 0.10f
        consecutiveHits = (consecutiveHits + 1).coerceAtMost(3)
        consecutiveTimer = CONSECUTIVE_WINDOW_SEC + comboBonus

        if (opponent.pose == BoxerPose.WINDUP && oppWindupTimer > 0.08f) {
            oppWindupTimer = 0f
            oppComboRemaining = 0
            addPopup("COUNTER!", opponent.x, FLOOR_Y - 196f, COLOR_CYAN, 1.0f)
        }

        val hitColor = skill.accentColorArgb

        val hit1Dmg = (opponent.maxHp * 0.05f).toInt().coerceAtLeast(1)
        val hit2Dmg = (opponent.maxHp * 0.05f).toInt().coerceAtLeast(1)
        val totalComboDmg = (opponent.maxHp * 0.20f).toInt().coerceAtLeast(hit1Dmg + hit2Dmg + 1)
        val hit3Dmg = (totalComboDmg - hit1Dmg - hit2Dmg).coerceAtLeast(1)

        if (consecutiveHits >= 3) {
            // === 3RD CONSECUTIVE KNOCK: FINISHES 3-HIT COMBO FOR 20% OF OPPONENT'S MAX HP ===
            opponent.hp = (opponent.hp - hit3Dmg).coerceAtLeast(0)
            consecutiveHits = 0
            consecutiveTimer = 0f

            opponent.hitFlash = 1f
            opponent.staggerOffset = if (skill.archetype == StrikeArchetype.ONE_INCH_PUNCH || skill.archetype == StrikeArchetype.PALM_THRUST) 54f else 36f
            opponent.x = (opponent.x + if (skill.archetype == StrikeArchetype.PALM_THRUST) 32f else 22f).coerceAtMost(RING_RIGHT - 28f)
            opponent.squashX = 0.84f
            opponent.squashY = 1.18f
            oppGuardTimer = 0f

            hitstopTimer = if (opponent.hp <= 0) 0.18f else 0.095f
            shakeMagnitude = if (opponent.hp <= 0) 24f else 15f
            ropeVibration = if (opponent.hp <= 0) 1.0f else 0.78f
            flashColorArgb = hitColor
            flashAlpha = if (opponent.hp <= 0) 0.56f else 0.30f
            spotlightFlash = if (opponent.hp <= 0) 1.0f else 0.65f

            shockwaves.add(RingShockwave(impactX, impactY, 16f, 195f, 0.52f, 0.52f, hitColor, 7.5f))
            shockwaves.add(RingShockwave(impactX, impactY, 10f, 140f, 0.40f, 0.40f, COLOR_AMBER, 5f))
            if (skill.archetype == StrikeArchetype.ONE_INCH_PUNCH || skill.archetype == StrikeArchetype.SLAM) {
                shockwaves.add(RingShockwave(opponent.x, FLOOR_Y, 14f, 165f, 0.44f, 0.44f, COLOR_WHITE, 4.5f))
            }
            spawnBurst(impactX, impactY, hitColor, if (opponent.hp <= 0) 30 else 22, 300f)
            spawnBurst(impactX, impactY, COLOR_AMBER, if (opponent.hp <= 0) 18 else 12, 240f)

            when (skill.archetype) {
                StrikeArchetype.KICK, StrikeArchetype.SPIN_KICK, StrikeArchetype.FLYING_KNEE -> sound.playKick()
                StrikeArchetype.SLAM, StrikeArchetype.HEADBUTT, StrikeArchetype.PALM_THRUST -> sound.playSlam()
                else -> if (opponent.hp <= 0) sound.playUppercutKo() else sound.playCross()
            }

            if (opponent.hp <= 0) {
                koByThreeHit = true
                opponent.pose = BoxerPose.KNOCKED_OUT
                opponent.poseTimer = 2.2f
                oppStunTimer = 0f
                player.pose = BoxerPose.VICTORY
                spawnConfetti(impactX, impactY - 40f, if (currentStage.stageNumber == StageCatalog.TOTAL_STAGES) 58 else 26)
                addPopup(skill.finisherLabel, opponent.x, FLOOR_Y - 190f, hitColor, 1.55f)
                onHaptic(HapticKind.KO)
                finishRound(victory = true)
            } else {
                opponent.pose = BoxerPose.HIT
                opponent.poseTimer = 0.48f
                oppStunTimer = maxOf(oppStunTimer, 0.35f + skill.stunBonusSec * 0.4f)
                oppAttackTimer = maxOf(oppAttackTimer, 1.05f + skill.stunBonusSec * 0.4f)
                addPopup("-20% HP! (-$totalComboDmg)", opponent.x, FLOOR_Y - 192f, hitColor, 1.38f)
                checkAndActivateBeastMode()
                onHaptic(HapticKind.HEAVY_HIT)
            }
            return
        }

        // Hit 1 (5% HP) or Hit 2 (5% HP) leading up to 3-hit combo (-20% total HP)
        val dmg = if (punchType == PunchType.CROSS) hit2Dmg else hit1Dmg
        opponent.hp = (opponent.hp - dmg).coerceAtLeast(0)
        checkAndActivateBeastMode()
        opponent.pose = BoxerPose.HIT
        opponent.poseTimer = 0.34f
        opponent.hitFlash = 1f
        opponent.squashX = 0.88f
        opponent.squashY = 1.12f
        opponent.staggerOffset = if (punchType == PunchType.CROSS) 24f else 15f
        opponent.x = (opponent.x + if (skill.archetype == StrikeArchetype.PALM_THRUST) 24f else 14f).coerceAtMost(RING_RIGHT - 28f)
        oppAttackTimer = maxOf(oppAttackTimer, 0.58f + skill.stunBonusSec * 0.5f)

        val isCross = punchType == PunchType.CROSS
        hitstopTimer = if (isCross) 0.055f else 0.032f
        shakeMagnitude = maxOf(shakeMagnitude, if (isCross) 9.5f else 5.5f)
        ropeVibration = maxOf(ropeVibration, if (isCross) 0.55f else 0.25f)
        shockwaves.add(
            RingShockwave(
                impactX,
                impactY,
                10f,
                if (isCross) 102f else 68f,
                0.28f,
                0.28f,
                if (isCross) hitColor else COLOR_CYAN,
                if (isCross) 5.5f else 3.2f,
            )
        )
        spawnBurst(impactX, impactY, if (isCross) hitColor else COLOR_CYAN, if (isCross) 16 else 10, 230f)
        addPopup(
            text = "${consecutiveHits}/3 -$dmg",
            x = opponent.x,
            y = FLOOR_Y - 170f,
            colorArgb = if (isCross) hitColor else COLOR_CYAN,
            scale = if (isCross) 1.2f else 1.05f,
        )

        if (isCross) {
            when (skill.archetype) {
                StrikeArchetype.KICK, StrikeArchetype.SPIN_KICK, StrikeArchetype.FLYING_KNEE -> sound.playKick()
                StrikeArchetype.SLAM, StrikeArchetype.PALM_THRUST -> sound.playSlam()
                else -> sound.playCross()
            }
            onHaptic(HapticKind.HEAVY_HIT)
        } else {
            sound.playJab()
            onHaptic(HapticKind.LIGHT_HIT)
        }

        if (opponent.hp <= 0) {
            opponent.pose = BoxerPose.KNOCKED_OUT
            player.pose = BoxerPose.VICTORY
            spawnConfetti(impactX, impactY - 40f, if (currentStage.stageNumber == StageCatalog.TOTAL_STAGES) 58 else 26)
            sound.playUppercutKo()
            onHaptic(HapticKind.KO)
            finishRound(victory = true)
        }
    }

    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        globalTime += dt

        ropeVibration = (ropeVibration - dt * 2.4f).coerceAtLeast(0f)
        flashAlpha = (flashAlpha - dt * 2.1f).coerceAtLeast(0f)
        spotlightFlash = (spotlightFlash - dt * 1.4f).coerceAtLeast(0f)
        shakeMagnitude = (shakeMagnitude - dt * 40f).coerceAtLeast(0f)

        updateParticles(dt)
        updateShockwaves(dt)
        updatePopups(dt)
        updateGhosts(dt)

        if (paused || awaitingPrecaution) return

        // Smooth squash-and-stretch recovery
        player.squashX += (1f - player.squashX) * (dt * 12f).coerceAtMost(1f)
        player.squashY += (1f - player.squashY) * (dt * 12f).coerceAtMost(1f)
        opponent.squashX += (1f - opponent.squashX) * (dt * 12f).coerceAtMost(1f)
        opponent.squashY += (1f - opponent.squashY) * (dt * 12f).coerceAtMost(1f)

        if (player.spinAngle > 0f) {
            player.spinAngle = (player.spinAngle - dt * 980f).coerceAtLeast(0f)
        }

        if (finished) {
            if (opponent.pose == BoxerPose.KNOCKED_OUT) {
                opponent.knockDownProgress = (opponent.knockDownProgress + dt * 2.6f).coerceAtMost(1f)
                opponent.x = (opponent.x + dt * 62f * (1f - opponent.knockDownProgress)).coerceAtMost(RING_RIGHT - 34f)
            }
            if (player.pose == BoxerPose.KNOCKED_OUT) {
                player.knockDownProgress = (player.knockDownProgress + dt * 2.6f).coerceAtMost(1f)
                player.x = (player.x - dt * 62f * (1f - player.knockDownProgress)).coerceAtLeast(RING_LEFT + 34f)
            }
            // Winner celebration bob & rhythmic bounce + confetti bursts
            val winner = if (player.pose == BoxerPose.VICTORY) player else opponent
            winner.bobPhase += dt * 7.8f
            val targetWinnerX = if (player.pose == BoxerPose.VICTORY) 172f else 248f
            winner.x += (targetWinnerX - winner.x) * (dt * 2.5f).coerceAtMost(1f)
            winner.jumpY = (sin(winner.bobPhase).coerceAtLeast(0f)) * 9f
            victoryConfettiTimer -= dt
            if (victoryConfettiTimer <= 0f) {
                victoryConfettiTimer = 0.42f
                if (player.pose == BoxerPose.VICTORY) {
                    spawnConfetti(player.x, FLOOR_Y - 190f, if (currentStage.stageNumber == StageCatalog.TOTAL_STAGES) 16 else 10)
                } else {
                    shockwaves.add(RingShockwave(opponent.x, FLOOR_Y - 122f, 12f, 94f, 0.42f, 0.42f, COLOR_CRIMSON, 4.0f))
                }
            }
            return
        }

        if (introTimer > 0f) {
            stepIntro(dt)
            return
        }

        if (hitstopTimer > 0f) {
            hitstopTimer = (hitstopTimer - dt).coerceAtLeast(0f)
            return
        }

        elapsedSeconds += dt
        timeRemainingSeconds = (ROUND_DURATION_SECONDS - elapsedSeconds).coerceAtLeast(0f)

        if (!warned30s && timeRemainingSeconds <= 30f && timeRemainingSeconds > 10f) {
            warned30s = true
            roundBanner = "30 SECONDS LEFT!"
            bannerTimer = 1.8f
        } else if (!warned10s && timeRemainingSeconds <= 10f && timeRemainingSeconds > 0f) {
            warned10s = true
            roundBanner = "FINAL 10 SECONDS!"
            bannerTimer = 2.0f
            sound.playBell()
        }

        if (timeRemainingSeconds <= 0f) {
            player.pose = BoxerPose.KNOCKED_OUT
            opponent.pose = BoxerPose.VICTORY
            shakeMagnitude = 12f
            flashColorArgb = COLOR_CRIMSON
            flashAlpha = 0.45f
            addPopup("TIME'S UP!", BoxingEngine.WORLD_W * 0.5f, FLOOR_Y - 190f, COLOR_CRIMSON, 1.45f)
            sound.playBell()
            onHaptic(HapticKind.DAMAGE)
            finishRound(victory = false, timeout = true)
            return
        }

        if (bannerTimer > 0f) {
            bannerTimer = (bannerTimer - dt).coerceAtLeast(0f)
            if (bannerTimer == 0f) roundBanner = ""
        }

        if (consecutiveHits > 0) {
            consecutiveTimer -= dt
            if (consecutiveTimer <= 0f) {
                consecutiveHits = 0
                consecutiveTimer = 0f
            }
        }

        updatePlayer(dt)
        updateOpponent(dt)
    }

    private fun stepIntro(dt: Float) {
        introTimer = (introTimer - dt).coerceAtLeast(0f)
        val elapsedIntro = INTRO_DURATION_SECONDS - introTimer
        player.bobPhase += dt * 8.5f
        opponent.bobPhase += dt * 7.5f
        player.pose = BoxerPose.INTRO
        opponent.pose = BoxerPose.INTRO

        val startLeft = RING_LEFT + 24f
        val startRight = RING_RIGHT - 24f
        val endLeft = 148f
        val endRight = 272f

        when {
            elapsedIntro < 1.15f -> {
                // Phase 1: Walk smoothly from opposite corners toward center ring
                val p = (elapsedIntro / 1.15f).coerceIn(0f, 1f)
                val eased = 1f - (1f - p) * (1f - p)
                player.x = startLeft + (endLeft - startLeft) * eased
                opponent.x = startRight + (endRight - startRight) * eased
                player.jumpY = 0f
                opponent.jumpY = 0f
                roundBanner = "STAGE ${currentStage.stageNumber} · ${currentStage.opponentName}"
            }
            elapsedIntro < 2.15f -> {
                // Phase 2: Signature shadowboxing & boss taunt showdown!
                player.x = endLeft
                opponent.x = endRight
                player.jumpY = kotlin.math.abs(sin(elapsedIntro * 10f)) * 7f
                opponent.jumpY = kotlin.math.abs(sin(elapsedIntro * 7.2f)) * 5f
                if (!introShakeFired) {
                    introShakeFired = true
                    shakeMagnitude = maxOf(shakeMagnitude, 7f)
                    ropeVibration = maxOf(ropeVibration, 0.45f)
                    shockwaves.add(RingShockwave(opponent.x, FLOOR_Y - 122f, 10f, 88f, 0.42f, 0.42f, currentStage.tier.primaryColorArgb, 4.2f))
                    shockwaves.add(RingShockwave(player.x, FLOOR_Y - 118f, 10f, 76f, 0.36f, 0.36f, equippedSkill.accentColorArgb, 3.6f))
                    spawnDust(player.x, FLOOR_Y, equippedSkill.accentColorArgb, 8)
                    spawnDust(opponent.x, FLOOR_Y, currentStage.tier.primaryColorArgb, 10)
                    sound.playBeastRoar()
                }
                roundBanner = "GET READY!"
            }
            else -> {
                // Phase 3: Bell rings — FIGHT!
                player.x = endLeft
                opponent.x = endRight
                player.jumpY = 0f
                opponent.jumpY = 0f
                if (!introBellRung) {
                    introBellRung = true
                    spotlightFlash = 0.85f
                    flashColorArgb = COLOR_AMBER
                    flashAlpha = 0.24f
                    shockwaves.add(RingShockwave(WORLD_W * 0.5f, FLOOR_Y - 118f, 12f, 150f, 0.45f, 0.45f, COLOR_AMBER, 5f))
                    sound.playBell()
                }
                roundBanner = "FIGHT!"
            }
        }

        if (introTimer <= 0f) {
            player.pose = if (player.guardHold) BoxerPose.BLOCK else BoxerPose.IDLE
            opponent.pose = BoxerPose.IDLE
            player.jumpY = 0f
            opponent.jumpY = 0f
            roundBanner = "FIGHT!"
            bannerTimer = 0.85f
        }
    }

    private fun updatePlayer(dt: Float) {
        player.bobPhase += dt * 5.6f
        player.jumpY = (player.jumpY - dt * 165f).coerceAtLeast(0f)
        if (player.slipCooldown > 0f) player.slipCooldown = (player.slipCooldown - dt).coerceAtLeast(0f)
        if (player.lifeShieldTimer > 0f) {
            val prev = player.lifeShieldTimer
            player.lifeShieldTimer = (player.lifeShieldTimer - dt).coerceAtLeast(0f)
            if (prev > 0f && player.lifeShieldTimer == 0f) {
                addPopup("SHIELD ENDED", player.x, FLOOR_Y - 190f, COLOR_WHITE, 0.92f)
            }
        }
        if (player.hitFlash > 0f) player.hitFlash = (player.hitFlash - dt * 5f).coerceAtLeast(0f)
        if (player.staggerOffset != 0f) player.staggerOffset *= (1f - dt * 10f).coerceAtLeast(0f)
        if (playerActionCooldown > 0f) playerActionCooldown = (playerActionCooldown - dt).coerceAtLeast(0f)
        if (punchBufferTimer > 0f) {
            punchBufferTimer = (punchBufferTimer - dt).coerceAtLeast(0f)
            if (playerActionCooldown <= 0f) {
                punchBufferTimer = 0f
                executePlayerPunch()
            }
        }

        // Emit motion-blur ghost trails during dynamic slip/aerial moves
        if (player.pose == BoxerPose.SLIP || player.jumpY > 8f) {
            ghostSpawnTimer -= dt
            if (ghostSpawnTimer <= 0f) {
                ghostSpawnTimer = 0.045f
                spawnGhost(player, equippedSkill.accentColorArgb)
            }
        }

        if (player.poseTimer > 0f) {
            player.poseTimer = (player.poseTimer - dt).coerceAtLeast(0f)
            if (player.poseTimer == 0f && player.pose != BoxerPose.KNOCKED_OUT && player.pose != BoxerPose.VICTORY) {
                player.pose = if (player.guardHold) BoxerPose.BLOCK else BoxerPose.IDLE
            }
        } else if (player.guardHold) {
            player.pose = BoxerPose.BLOCK
            player.guardActiveTime += dt
        } else {
            player.pose = if (abs(moveDir) > 0.1f) BoxerPose.MOVE else BoxerPose.IDLE
        }

        if (player.pose == BoxerPose.SLIP) {
            player.x += player.vx * dt
            player.vx *= (1f - dt * 6f).coerceAtLeast(0f)
        } else if (player.pose != BoxerPose.BLOCK && player.pose != BoxerPose.HIT) {
            val footworkMult = 1f + equippedSkill.footworkBonusPct + (totalSkillsEarned / 10) * 0.03f
            player.x += moveDir * PLAYER_MOVE_SPEED * footworkMult * dt
        }

        val minX = RING_LEFT + 34f
        val maxX = (opponent.x - 56f).coerceAtLeast(minX)
        player.x = player.x.coerceIn(minX, maxX)
    }

    private fun updateOpponent(dt: Float) {
        val tier = currentStage.tier
        opponent.bobPhase += dt * when (tier) {
            FighterTier.ROOKIE -> 7.6f      // Wolf: nervous rapid breathing & agile weave
            FighterTier.CONTENDER -> 4.2f   // Bull: heavy grounded stance
            FighterTier.IRON_JAW -> 5.8f    // Tiger: sleek predatory prowl
            FighterTier.APEX_TITAN -> 3.4f  // Gorilla: massive hulking sway
            FighterTier.CYBER_CHAMP -> 5.0f // Lion: regal commanding stride
            FighterTier.KING_KONG -> 3.0f   // King Kong: earth-shaking colossal stomp
        }
        if (opponent.hitFlash > 0f) opponent.hitFlash = (opponent.hitFlash - dt * 5f).coerceAtLeast(0f)
        if (opponent.staggerOffset != 0f) opponent.staggerOffset *= (1f - dt * 9f).coerceAtLeast(0f)
        if (opponent.biteJawsTimer > 0f) opponent.biteJawsTimer = (opponent.biteJawsTimer - dt).coerceAtLeast(0f)

        // Emit menacing crimson sparks continuously while in Beast Mode!
        if (opponent.beastMode && Random.nextFloat() < dt * 7f) {
            spawnDust(opponent.x, FLOOR_Y - 120f, COLOR_CRIMSON, 1)
        }

        // Smoothly settle jump/crouch back toward natural stance
        opponent.jumpY = (opponent.jumpY - dt * 190f).coerceAtLeast(0f)
        opponent.crouchAmount *= (1f - dt * 8f).coerceAtLeast(0f)

        if (oppGuardTimer > 0f) oppGuardTimer = (oppGuardTimer - dt).coerceAtLeast(0f)

        // Stunned after Parry or Counter Slip
        if (oppStunTimer > 0f) {
            oppStunTimer = (oppStunTimer - dt).coerceAtLeast(0f)
            opponent.pose = BoxerPose.STUNNED
            opponent.instinctActive = false
            if (oppStunTimer == 0f) opponent.pose = BoxerPose.IDLE
            return
        }

        if (opponent.poseTimer > 0f) {
            opponent.poseTimer = (opponent.poseTimer - dt).coerceAtLeast(0f)
            if (opponent.poseTimer == 0f && opponent.pose != BoxerPose.WINDUP && opponent.pose != BoxerPose.KNOCKED_OUT) {
                opponent.pose = BoxerPose.IDLE
                opponent.instinctActive = false
            }
        }

        // Handle active windup telegraph with animal-specific body language!
        if (oppWindupTimer > 0f) {
            val prevWindup = oppWindupTimer
            oppWindupTimer -= dt
            opponent.pose = BoxerPose.WINDUP
            opponent.instinctActive = true

            when (tier) {
                FighterTier.ROOKIE -> {
                    // Wolf: low crouch coil preparing a lunging snap
                    opponent.crouchAmount = 14f
                    if (prevWindup > oppWindupDuration * 0.55f && oppWindupTimer <= oppWindupDuration * 0.55f) {
                        addPopup("LUNGE!", opponent.x, FLOOR_Y - 196f, COLOR_AMBER, 0.92f)
                        spawnDust(opponent.x, FLOOR_Y, COLOR_WHITE, 4)
                    }
                }
                FighterTier.CONTENDER -> {
                    // Bull: head down pawing dust aggressively before horn charge!
                    opponent.crouchAmount = 22f
                    if (Random.nextFloat() < dt * 10f) {
                        spawnDust(opponent.x + 18f, FLOOR_Y, tier.primaryColorArgb, 2)
                    }
                    if (prevWindup > oppWindupDuration * 0.85f && oppWindupTimer <= oppWindupDuration * 0.85f) {
                        addPopup("CHARGE!", opponent.x, FLOOR_Y - 198f, tier.primaryColorArgb, 1.0f)
                    }
                }
                FighterTier.IRON_JAW -> {
                    // Tiger: deep coiled crouch before airborne pounce!
                    opponent.crouchAmount = 26f
                    if (prevWindup > oppWindupDuration * 0.6f && oppWindupTimer <= oppWindupDuration * 0.6f) {
                        addPopup("POUNCE!", opponent.x, FLOOR_Y - 196f, COLOR_CYAN, 1.0f)
                    }
                }
                FighterTier.APEX_TITAN -> {
                    // Gorilla: rhythmic chest-pound sending tremors through the canvas!
                    opponent.crouchAmount = 8f
                    if (prevWindup > oppWindupDuration * 0.68f && oppWindupTimer <= oppWindupDuration * 0.68f) {
                        addPopup("CHEST POUND!", opponent.x, FLOOR_Y - 210f, COLOR_CRIMSON, 1.05f)
                        ropeVibration = maxOf(ropeVibration, 0.45f)
                        shakeMagnitude = maxOf(shakeMagnitude, 4f)
                        shockwaves.add(RingShockwave(opponent.x, FLOOR_Y - 106f, 10f, 68f, 0.28f, 0.28f, COLOR_CRIMSON, 3.5f))
                    }
                }
                FighterTier.CYBER_CHAMP -> {
                    // Lion: commanding golden roar shockwave before triple rush!
                    if (prevWindup > oppWindupDuration * 0.82f && oppWindupTimer <= oppWindupDuration * 0.82f) {
                        addPopup("ROAR!!", opponent.x, FLOOR_Y - 214f, COLOR_AMBER, 1.18f)
                        ropeVibration = maxOf(ropeVibration, 0.6f)
                        shakeMagnitude = maxOf(shakeMagnitude, 6f)
                        shockwaves.add(RingShockwave(opponent.x - 16f, FLOOR_Y - 144f, 12f, 128f, 0.36f, 0.36f, COLOR_AMBER, 4.5f))
                    }
                }
                FighterTier.KING_KONG -> {
                    // King Kong: seismic double chest-pound + roar quake!
                    opponent.crouchAmount = 10f
                    if (prevWindup > oppWindupDuration * 0.72f && oppWindupTimer <= oppWindupDuration * 0.72f) {
                        addPopup("KONG ROAR!!", opponent.x, FLOOR_Y - 228f, COLOR_AMBER, 1.32f)
                        ropeVibration = 0.9f
                        shakeMagnitude = maxOf(shakeMagnitude, 8f)
                        shockwaves.add(RingShockwave(opponent.x, FLOOR_Y - 120f, 16f, 155f, 0.42f, 0.42f, COLOR_CRIMSON, 5.5f))
                        shockwaves.add(RingShockwave(opponent.x, FLOOR_Y, 12f, 140f, 0.38f, 0.38f, COLOR_AMBER, 4f))
                    }
                }
            }

            if (oppWindupTimer <= 0f) {
                executeOpponentStrike()
            }
            return
        }

        // Don't move actively while stunned in hit-react
        if (opponent.pose == BoxerPose.HIT) return

        // Animal-distinct neutral ring movement!
        val dist = abs(opponent.x - player.x)
        val desiredDist = when (tier) {
            FighterTier.ROOKIE -> 118f     // Wolf stalks mid-range before darting in
            FighterTier.CONTENDER -> 96f   // Bull crowds aggressively forward
            FighterTier.IRON_JAW -> 132f   // Tiger stalks at leap range
            FighterTier.APEX_TITAN -> 104f // Gorilla marches heavily center-ring
            FighterTier.CYBER_CHAMP -> 110f
            FighterTier.KING_KONG -> 108f  // King Kong commands the center of the ring
        }

        val beastBoost = if (opponent.beastMode) 1.24f else 1f
        val speedScale = (1f + currentStage.stageNumber * 0.0045f) * beastBoost
        when {
            tier == FighterTier.ROOKIE -> {
                // Wolf weaves back and forth swiftly like a pack predator
                val weave = sin(globalTime * 4.2f) * 58f
                val approach = if (dist > desiredDist) 142f * speedScale else if (dist < 82f) -85f else 0f
                opponent.x -= (approach + weave * 0.45f) * dt
                opponent.pose = BoxerPose.MOVE
            }
            tier == FighterTier.CONTENDER -> {
                // Bull marches relentlessly head-on
                if (dist > desiredDist) {
                    opponent.x -= 124f * speedScale * dt
                    opponent.pose = BoxerPose.MOVE
                } else {
                    opponent.pose = if (oppGuardTimer > 0f) BoxerPose.BLOCK else BoxerPose.IDLE
                }
            }
            tier == FighterTier.IRON_JAW -> {
                // Tiger prowls low & smooth
                opponent.crouchAmount = if (dist > desiredDist) 9f else 5f
                if (dist > desiredDist + 10f) {
                    opponent.x -= 148f * speedScale * dt
                    opponent.pose = BoxerPose.MOVE
                } else {
                    opponent.x -= sin(globalTime * 2.8f) * 32f * dt
                    opponent.pose = BoxerPose.IDLE
                }
            }
            tier == FighterTier.APEX_TITAN -> {
                // Gorilla lumbers in heavy rhythmic bursts
                val stomp = if (sin(globalTime * 3.2f) > 0.25f) 115f else 42f
                if (dist > desiredDist + 6f) {
                    opponent.x -= stomp * speedScale * dt
                    opponent.pose = BoxerPose.MOVE
                } else {
                    opponent.pose = if (oppGuardTimer > 0f) BoxerPose.BLOCK else BoxerPose.IDLE
                }
            }
            tier == FighterTier.CYBER_CHAMP -> {
                // Lion glides with regal pacing bursts
                val burst = if (dist > desiredDist) 156f else sin(globalTime * 3.5f) * 40f
                opponent.x -= burst * speedScale * dt
                opponent.pose = if (dist > desiredDist) BoxerPose.MOVE else BoxerPose.IDLE
            }
            tier == FighterTier.KING_KONG -> {
                // King Kong stomps heavily forward shaking the ropes!
                val stomp = if (sin(globalTime * 2.8f) > 0.1f) 138f else 54f
                if (dist > desiredDist + 4f) {
                    opponent.x -= stomp * speedScale * dt
                    opponent.pose = BoxerPose.MOVE
                    if (Random.nextFloat() < dt * 2.2f) {
                        ropeVibration = maxOf(ropeVibration, 0.28f)
                    }
                } else {
                    opponent.pose = if (oppGuardTimer > 0f) BoxerPose.BLOCK else BoxerPose.IDLE
                }
            }
        }

        val minOppX = (player.x + 56f).coerceAtMost(RING_RIGHT - 34f)
        opponent.x = opponent.x.coerceIn(minOppX, RING_RIGHT - 34f)

        // Count down to next animal attack
        val maxTriggerDist = when (tier) {
            FighterTier.IRON_JAW -> PUNCH_REACH + 52f // Tiger can pounce from farther away!
            FighterTier.CONTENDER -> PUNCH_REACH + 44f // Bull can charge from farther away!
            else -> PUNCH_REACH + 26f
        }
        oppAttackTimer -= dt
        if (oppAttackTimer <= 0f && abs(opponent.x - player.x) <= maxTriggerDist) {
            if (Random.nextFloat() < currentStage.guardChance && consecutiveHits == 0 && oppGuardTimer <= 0f) {
                oppGuardTimer = 1.15f
                opponent.pose = BoxerPose.BLOCK
                oppAttackTimer = 1.2f
            } else {
                oppWindupDuration = currentStage.windupSeconds
                oppWindupTimer = oppWindupDuration
                oppComboRemaining = if (currentStage.comboLengthMax > 1 && Random.nextFloat() < 0.35f) {
                    currentStage.comboLengthMax - 1
                } else {
                    0
                }
                opponent.pose = BoxerPose.WINDUP
            }
        }
    }

    private fun checkAndActivateBeastMode() {
        if (opponent.beastMode || opponent.hp <= 0 || opponent.maxHp <= 0) return
        val hpRatio = opponent.hp.toFloat() / opponent.maxHp.toFloat()
        if (hpRatio < StageCatalog.BEAST_MODE_HP_THRESHOLD) {
            opponent.beastMode = true
            roundBanner = "BEAST MODE · FANGS OUT!"
            bannerTimer = 2.0f
            shakeMagnitude = maxOf(shakeMagnitude, 14f)
            ropeVibration = 1.0f
            flashColorArgb = COLOR_CRIMSON
            flashAlpha = 0.45f
            shockwaves.add(RingShockwave(opponent.x, FLOOR_Y - 122f, 16f, 165f, 0.48f, 0.48f, COLOR_CRIMSON, 6f))
            shockwaves.add(RingShockwave(opponent.x, FLOOR_Y - 122f, 10f, 120f, 0.36f, 0.36f, COLOR_AMBER, 4f))
            spawnBurst(opponent.x, FLOOR_Y - 122f, COLOR_CRIMSON, 20, 260f)
            addPopup("BEAST MODE!!", opponent.x, FLOOR_Y - 216f, COLOR_CRIMSON, 1.42f)
            sound.playBeastRoar()
            onHaptic(HapticKind.HEAVY_HIT)
            // Immediately gear up a ferocious beast bite attack!
            oppAttackTimer = minOf(oppAttackTimer, 0.55f)
        }
    }

    private fun executeOpponentStrike() {
        val tier = currentStage.tier
        val isBeastBite = opponent.beastMode
        opponent.pose = if (isBeastBite) {
            BoxerPose.BEAST_BITE
        } else {
            when (tier) {
                FighterTier.APEX_TITAN, FighterTier.KING_KONG -> BoxerPose.UPPERCUT
                else -> if (Random.nextBoolean()) BoxerPose.PUNCH_LEFT else BoxerPose.PUNCH_RIGHT
            }
        }
        opponent.poseTimer = if (isBeastBite) 0.40f else 0.30f
        if (isBeastBite) {
            opponent.biteJawsTimer = 0.46f
            opponent.x = (opponent.x - 58f).coerceAtLeast(player.x + 50f)
            opponent.jumpY = 26f
            opponent.squashX = 1.18f
            opponent.squashY = 0.88f
            ropeVibration = maxOf(ropeVibration, 0.82f)
            spawnGhost(opponent, COLOR_CRIMSON)
        }

        // Animal instinct physical lunge/pounce/charge execution!
        when (tier) {
            FighterTier.ROOKIE -> {
                // Wolf rapid dart-lunge forward
                opponent.x = (opponent.x - 36f).coerceAtLeast(player.x + 56f)
                opponent.jumpY = 14f
            }
            FighterTier.CONTENDER -> {
                // Bull thunderous horn charge across the ring!
                opponent.x = (opponent.x - 56f).coerceAtLeast(player.x + 54f)
                ropeVibration = maxOf(ropeVibration, 0.55f)
                spawnDust(opponent.x + 24f, FLOOR_Y, tier.primaryColorArgb, 9)
            }
            FighterTier.IRON_JAW -> {
                // Tiger explosive airborne pounce!
                opponent.x = (opponent.x - 64f).coerceAtLeast(player.x + 54f)
                opponent.jumpY = 48f
                spawnDust(opponent.x + 26f, FLOOR_Y, COLOR_CYAN, 7)
            }
            FighterTier.APEX_TITAN -> {
                // Gorilla ground-slam smash!
                opponent.x = (opponent.x - 28f).coerceAtLeast(player.x + 56f)
                shakeMagnitude = maxOf(shakeMagnitude, 9f)
                ropeVibration = maxOf(ropeVibration, 0.65f)
                shockwaves.add(RingShockwave(opponent.x - 18f, FLOOR_Y, 10f, 82f, 0.32f, 0.32f, COLOR_CRIMSON, 4f))
            }
            FighterTier.CYBER_CHAMP -> {
                // Lion royal leaping strike!
                opponent.x = (opponent.x - 48f).coerceAtLeast(player.x + 54f)
                opponent.jumpY = 30f
                spawnDust(opponent.x + 20f, FLOOR_Y, COLOR_AMBER, 8)
            }
            FighterTier.KING_KONG -> {
                // King Kong colossal leaping Titan Smash!
                opponent.x = (opponent.x - 54f).coerceAtLeast(player.x + 54f)
                opponent.jumpY = 38f
                shakeMagnitude = maxOf(shakeMagnitude, 15f)
                ropeVibration = 1.0f
                shockwaves.add(RingShockwave(opponent.x - 22f, FLOOR_Y, 16f, 138f, 0.44f, 0.44f, COLOR_AMBER, 5.5f))
                spawnDust(opponent.x + 20f, FLOOR_Y, COLOR_AMBER, 12)
            }
        }

        val dist = abs(opponent.x - player.x)
        val impactX = (player.x + opponent.x) * 0.5f - 10f
        val impactY = FLOOR_Y - 118f

        if (player.pose == BoxerPose.SLIP) {
            // Player cleanly slipped the punch! Open up opponent for a huge KO window!
            oppStunTimer = 1.25f
            opponent.pose = BoxerPose.STUNNED
            opponent.staggerOffset = -12f
            sound.playSlip()
            addPopup("DODGE! COUNTER!", player.x, FLOOR_Y - 178f, COLOR_EMERALD, 1.1f)
            oppAttackTimer = 1.35f
            return
        }

        if (dist > PUNCH_REACH + 16f) {
            sound.playWhiff()
            oppAttackTimer = currentStage.attackIntervalSeconds * 0.65f
            return
        }

        // Life Shield completely prevents Beast Bite damage and keeps the player's combo streak!
        if (isBeastBite && player.lifeShieldTimer > 0f) {
            hitstopTimer = 0.055f
            shakeMagnitude = maxOf(shakeMagnitude, 6.5f)
            ropeVibration = maxOf(ropeVibration, 0.4f)
            flashColorArgb = COLOR_EMERALD
            flashAlpha = 0.22f
            shockwaves.add(RingShockwave(impactX, impactY, 12f, 110f, 0.36f, 0.36f, COLOR_EMERALD, 5f))
            spawnBurst(impactX, impactY, COLOR_EMERALD, 16, 220f)
            spawnBurst(impactX, impactY, COLOR_CYAN, 8, 170f)
            addPopup("BITE BLOCKED!", player.x, FLOOR_Y - 188f, COLOR_EMERALD, 1.24f)
            sound.playShieldDeflect()
            onHaptic(HapticKind.PARRY)
            scheduleNextOpponentBeat()
            return
        }

        if (player.guardHold) {
            val parryWindow = PARRY_WINDOW_SEC + equippedSkill.parryBonusSec
            if (player.guardActiveTime <= parryWindow) {
                parriesLanded++
                val stunBonus = equippedSkill.stunBonusSec + (totalSkillsEarned / 10) * 0.10f
                oppStunTimer = 1.85f + stunBonus
                oppComboRemaining = 0
                opponent.pose = BoxerPose.STUNNED
                opponent.staggerOffset = 22f
                hitstopTimer = 0.08f
                shakeMagnitude = 11f
                flashColorArgb = COLOR_CYAN
                flashAlpha = 0.28f
                shockwaves.add(RingShockwave(impactX, impactY, 10f, 125f, 0.35f, 0.35f, COLOR_CYAN, 5f))
                spawnBurst(impactX, impactY, COLOR_CYAN, 18, 240f)
                addPopup("PARRY! HIT 3x (-20%)!", player.x + 24f, FLOOR_Y - 178f, COLOR_CYAN, 1.2f)
                sound.playParry()
                onHaptic(HapticKind.PARRY)
                oppAttackTimer = 1.6f
            } else {
                val reductionPct = (0.78f + equippedSkill.blockBonusPct).coerceAtMost(0.94f)
                val chipDmg = (currentStage.hitDamage * (1f - reductionPct)).toInt().coerceAtLeast(1)
                player.hp = (player.hp - chipDmg).coerceAtLeast(1)
                player.staggerOffset = -10f
                shakeMagnitude = 5f
                sound.playBlock()
                spawnBurst(impactX, impactY, COLOR_WHITE, 7, 130f)
                addPopup("BLOCK -$chipDmg", player.x, FLOOR_Y - 160f, COLOR_WHITE, 0.9f)
                scheduleNextOpponentBeat()
            }
            return
        }

        // Player hit unblocked! Resets the 3-consecutive-punch streak!
        hitTakenCount++
        consecutiveHits = 0
        consecutiveTimer = 0f

        val biteMultiplier = if (opponent.beastMode) 1.45f else 1f
        val dmg = (currentStage.hitDamage * biteMultiplier).toInt().coerceAtLeast(1)
        player.hp = (player.hp - dmg).coerceAtLeast(0)
        player.pose = BoxerPose.HIT
        player.poseTimer = 0.34f
        player.hitFlash = 1f
        player.staggerOffset = -20f
        player.x = (player.x - 16f).coerceAtLeast(RING_LEFT + 34f)
        playerActionCooldown = 0.22f

        hitstopTimer = if (opponent.beastMode) 0.085f else 0.065f
        shakeMagnitude = if (opponent.beastMode) 19f else 15f
        ropeVibration = if (opponent.beastMode) 0.9f else 0.7f
        flashColorArgb = COLOR_CRIMSON
        flashAlpha = if (opponent.beastMode) 0.50f else 0.42f
        spawnBurst(impactX, impactY, COLOR_CRIMSON, if (opponent.beastMode) 24 else 18, 270f)
        shockwaves.add(RingShockwave(impactX, impactY, 8f, if (opponent.beastMode) 128f else 96f, 0.32f, 0.32f, COLOR_CRIMSON, 5.5f))
        addPopup(
            text = if (opponent.beastMode) "BEAST BITE -$dmg!" else "-$dmg",
            x = player.x,
            y = FLOOR_Y - 174f,
            colorArgb = COLOR_CRIMSON,
            scale = if (opponent.beastMode) 1.42f else 1.3f,
        )
        if (opponent.beastMode) {
            sound.playBite()
        } else {
            sound.playPlayerHit()
        }
        onHaptic(HapticKind.DAMAGE)

        if (player.hp <= 0) {
            player.pose = BoxerPose.KNOCKED_OUT
            opponent.pose = BoxerPose.VICTORY
            sound.playUppercutKo()
            onHaptic(HapticKind.KO)
            finishRound(victory = false)
            return
        }

        scheduleNextOpponentBeat()
    }

    private fun scheduleNextOpponentBeat() {
        if (oppComboRemaining > 0) {
            oppComboRemaining--
            oppWindupDuration = (currentStage.windupSeconds * 0.85f).coerceAtLeast(0.38f)
            oppWindupTimer = oppWindupDuration
            oppAttackTimer = 0.65f
        } else {
            oppAttackTimer = currentStage.attackIntervalSeconds * (0.85f + Random.nextFloat() * 0.3f)
        }
    }

    private fun finishRound(victory: Boolean, timeout: Boolean = false) {
        if (finished) return
        finished = true
        moveDir = 0f
        player.guardHold = false
        val isStage100Clear = victory && currentStage.stageNumber == StageCatalog.TOTAL_STAGES
        if (isStage100Clear) {
            isKingOfBoxing = true
            sound.playVictoryFanfare()
        }
        roundBanner = if (victory) {
            if (isStage100Clear) "WINNER · KING OF BOXING!" else "WINNER · YOU!"
        } else {
            "WINNER · ${currentStage.opponentName}!"
        }
        victoryConfettiTimer = 0.28f
        spotlightFlash = 0.9f
        val unlockedSkill = if (victory) SkillCatalog.skillForStage(totalSkillsEarned + 1) else null
        val skillLv = if (victory) SkillCatalog.skillLevelForStage(totalSkillsEarned + 1) else 0
        onRoundFinished(
            RoundResult(
                victory = victory,
                stage = currentStage,
                elapsedSeconds = elapsedSeconds,
                playerHpRemaining = player.hp,
                koByThreeHitCombo = koByThreeHit,
                parriesLanded = parriesLanded,
                isFlawless = victory && hitTakenCount == 0,
                isChampionClear = isStage100Clear,
                lostByTimeout = timeout,
                coinsEarned = if (victory) currentStage.coinReward else 0,
                skillsEarnedCount = if (victory) currentStage.skillRewardCount else 0,
                skillUnlocked = unlockedSkill,
                skillLevelAfter = skillLv,
                rewardBoostApplied = currentStage.hasStage80Boost,
                titleAwarded = if (isStage100Clear) SkillCatalog.KING_OF_BOXING_TITLE else null,
                finishingSkillName = if (victory) equippedSkill.name else "",
            )
        )
    }

    private val confettiColors = longArrayOf(COLOR_AMBER, COLOR_CYAN, COLOR_CRIMSON, COLOR_EMERALD, COLOR_WHITE, 0xFFFFD700L)

    private fun spawnBurst(x: Float, y: Float, colorArgb: Long, count: Int, maxSpeed: Float) {
        if (particles.size > 140) return
        val allowed = count.coerceAtMost(150 - particles.size)
        for (i in 0 until allowed) {
            val a = Random.nextFloat() * 2f * Math.PI.toFloat()
            val spd = (0.35f + Random.nextFloat() * 0.65f) * maxSpeed
            val life = 0.28f + Random.nextFloat() * 0.36f
            particles.add(
                BoxingParticle(
                    x = x,
                    y = y,
                    vx = cos(a) * spd,
                    vy = sin(a) * spd - 60f,
                    life = life,
                    maxLife = life,
                    size = 3f + Random.nextFloat() * 4.5f,
                    colorArgb = if (i % 4 == 0) COLOR_WHITE else colorArgb,
                )
            )
        }
    }

    private fun spawnDust(x: Float, y: Float, colorArgb: Long, count: Int) {
        if (particles.size > 140) return
        val allowed = count.coerceAtMost(150 - particles.size)
        for (i in 0 until allowed) {
            particles.add(
                BoxingParticle(
                    x = x + (Random.nextFloat() - 0.5f) * 28f,
                    y = y - 4f,
                    vx = (Random.nextFloat() - 0.5f) * 110f,
                    vy = -25f - Random.nextFloat() * 55f,
                    life = 0.28f,
                    maxLife = 0.28f,
                    size = 4f,
                    colorArgb = colorArgb,
                    hasGravity = false,
                )
            )
        }
    }

    private fun addPopup(text: String, x: Float, y: Float, colorArgb: Long, scale: Float) {
        if (popups.size >= 10) popups.removeAt(0)
        popups.add(RingPopup(text, x, y, -54f, 0.78f, 0.78f, colorArgb, scale))
    }

    private fun spawnConfetti(x: Float, y: Float, count: Int) {
        val allowed = count.coerceAtMost(160 - particles.size).coerceAtLeast(0)
        for (i in 0 until allowed) {
            val angle = -Math.PI.toFloat() * 0.5f + (Random.nextFloat() - 0.5f) * 2.1f
            val speed = 130f + Random.nextFloat() * 270f
            val life = 1.15f + Random.nextFloat() * 1.1f
            particles.add(
                BoxingParticle(
                    x = x + (Random.nextFloat() - 0.5f) * 40f,
                    y = y + (Random.nextFloat() - 0.5f) * 20f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 60f,
                    life = life,
                    maxLife = life,
                    size = 5f + Random.nextFloat() * 4.5f,
                    colorArgb = confettiColors[i % confettiColors.size],
                    hasGravity = true,
                    isConfetti = true,
                    rotation = Random.nextFloat() * 360f,
                    rotSpeed = (Random.nextFloat() - 0.5f) * 480f,
                )
            )
        }
    }

    private fun spawnGhost(boxer: BoxerRuntime, colorArgb: Long) {
        if (ghosts.size >= 8) ghosts.removeAt(0)
        ghosts.add(
            BoxerGhost(
                x = boxer.x,
                jumpY = boxer.jumpY,
                pose = boxer.pose,
                facingRight = boxer.facingRight,
                colorArgb = colorArgb,
                life = 0.22f,
                maxLife = 0.22f,
                scale = 1.02f,
            )
        )
    }

    private fun updateParticles(dt: Float) {
        val damping = (1f - dt * 1.4f).coerceAtLeast(0f)
        for (i in particles.lastIndex downTo 0) {
            val p = particles[i]
            p.x += p.vx * dt
            p.y += p.vy * dt
            if (p.hasGravity) p.vy += (if (p.isConfetti) 290f else 520f) * dt
            if (p.isConfetti) {
                p.vx *= damping
                p.rotation += p.rotSpeed * dt
            }
            p.life -= dt
            if (p.life <= 0f) particles.removeAt(i)
        }
    }

    private fun updateGhosts(dt: Float) {
        for (i in ghosts.lastIndex downTo 0) {
            val g = ghosts[i]
            g.life -= dt
            if (g.life <= 0f) ghosts.removeAt(i)
        }
    }

    private fun updateShockwaves(dt: Float) {
        for (i in shockwaves.lastIndex downTo 0) {
            val s = shockwaves[i]
            s.life -= dt
            val prog = 1f - (s.life / s.maxLife).coerceIn(0f, 1f)
            val inv = 1f - prog
            s.radius = s.maxRadius * (1f - inv * inv)
            if (s.life <= 0f) shockwaves.removeAt(i)
        }
    }

    private fun updatePopups(dt: Float) {
        val damping = (1f - dt * 2.8f).coerceAtLeast(0f)
        for (i in popups.lastIndex downTo 0) {
            val t = popups[i]
            t.y += t.vy * dt
            t.vy *= damping
            t.life -= dt
            if (t.life <= 0f) popups.removeAt(i)
        }
    }

    fun buildHudSnapshot(): BoxingHudSnapshot {
        val comboMax = CONSECUTIVE_WINDOW_SEC + equippedSkill.comboWindowBonusSec + (totalSkillsEarned / 8) * 0.10f
        val slipCdMax = (SLIP_COOLDOWN_SEC * (1f - equippedSkill.slipCdBonusPct - (totalSkillsEarned / 12) * 0.03f)).coerceAtLeast(0.45f)
        val shieldCost = (player.maxHp * LIFE_SHIELD_HP_COST_PCT).toInt().coerceAtLeast(1)
        return BoxingHudSnapshot(
            stageNumber = currentStage.stageNumber,
            opponentName = currentStage.opponentName,
            opponentTier = currentStage.tier,
            opponentStrengthPercent = currentStage.strengthPercent,
            playerStrengthPercent = playerStrengthPercent,
            playerHp = player.hp,
            playerMaxHp = player.maxHp,
            opponentHp = opponent.hp,
            opponentMaxHp = opponent.maxHp,
            consecutiveHits = consecutiveHits,
            consecutiveTimerFraction = if (consecutiveHits > 0) (consecutiveTimer / comboMax).coerceIn(0f, 1f) else 0f,
            slipReadyFraction = (1f - player.slipCooldown / slipCdMax).coerceIn(0f, 1f),
            isGuarding = player.guardHold,
            isOpponentStunned = oppStunTimer > 0f,
            isOpponentTelegraphing = oppWindupTimer > 0f,
            elapsedSeconds = elapsedSeconds,
            timeRemainingSeconds = timeRemainingSeconds,
            paused = paused,
            roundBanner = roundBanner,
            isStage80BoostActive = currentStage.hasStage80Boost,
            equippedSkill = equippedSkill,
            isKingOfBoxing = isKingOfBoxing,
            isOpponentBeastMode = opponent.beastMode,
            awaitingPrecaution = awaitingPrecaution,
            isIntroActive = isIntroActive,
            lifeShieldTimeRemaining = player.lifeShieldTimer,
            lifeShieldHpCost = shieldCost,
            canActivateLifeShield = opponent.beastMode && player.lifeShieldTimer <= 0f && player.hp > shieldCost && !finished && !paused && !awaitingPrecaution && !isIntroActive,
        )
    }
}
