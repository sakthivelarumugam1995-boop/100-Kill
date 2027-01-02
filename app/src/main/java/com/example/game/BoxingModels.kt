package com.example.game

enum class AppScreen {
    HOME,
    STAGES,
    GYM,
    FIGHTING,
    RESULT,
}

enum class SkillCategory(val label: String) {
    ALL("ALL"),
    BOXING("BOXING"),
    STRIKING("MUAY THAI / KICK"),
    MARTIAL_ARTS("MARTIAL ARTS"),
    GRAPPLING("GRAPPLING"),
    DEFENSE("GUARD & COUNTER"),
}

enum class StrikeArchetype {
    PUNCH,
    HOOK,
    UPPERCUT,
    KICK,
    SPIN_KICK,
    FLYING_KNEE,
    ELBOW,
    SLAM,
    HEADBUTT,
    PALM_THRUST,
    SUPERMAN_PUNCH,
    ONE_INCH_PUNCH,
}

data class FightingSkill(
    val id: Int,
    val name: String,
    val style: String,
    val category: SkillCategory,
    val archetype: StrikeArchetype,
    val finisherLabel: String,
    val bonusSummary: String,
    val accentColorArgb: Long,
    val speedBonusPct: Float = 0f,
    val damageBonusPct: Float = 0f,
    val reachBonus: Float = 0f,
    val bonusMaxHp: Int = 0,
    val blockBonusPct: Float = 0f,
    val slipCdBonusPct: Float = 0f,
    val parryBonusSec: Float = 0f,
    val comboWindowBonusSec: Float = 0f,
    val footworkBonusPct: Float = 0f,
    val healBonusPct: Float = 0f,
    val stunBonusSec: Float = 0f,
    val breaksGuard: Boolean = false,
)

object SkillCatalog {
    const val KING_OF_BOXING_TITLE = "KING OF BOXING"
    const val STAGE_100_COIN_REWARD = 10_000

    val skills = listOf(
        // === BOXING ===
        FightingSkill(
            id = 0,
            name = "Viper Jab",
            style = "Boxing",
            category = SkillCategory.BOXING,
            archetype = StrikeArchetype.PUNCH,
            finisherLabel = "VIPER K.O.!!",
            bonusSummary = "Lightning punch speed & rapid recovery",
            accentColorArgb = 0xFF00E5FFL,
            speedBonusPct = 0.16f,
            footworkBonusPct = 0.08f,
        ),
        FightingSkill(
            id = 1,
            name = "Sky Uppercut",
            style = "Boxing",
            category = SkillCategory.BOXING,
            archetype = StrikeArchetype.UPPERCUT,
            finisherLabel = "UPPERCUT K.O.!!",
            bonusSummary = "Explosive rising chin finisher (+18% dmg)",
            accentColorArgb = 0xFFFFB800L,
            damageBonusPct = 0.18f,
        ),
        FightingSkill(
            id = 2,
            name = "Liver Hook",
            style = "Boxing",
            category = SkillCategory.BOXING,
            archetype = StrikeArchetype.HOOK,
            finisherLabel = "LIVER HOOK K.O.!",
            bonusSummary = "Crushing hook with longer opponent stagger",
            accentColorArgb = 0xFFFF2A54L,
            damageBonusPct = 0.15f,
            stunBonusSec = 0.25f,
        ),
        FightingSkill(
            id = 3,
            name = "Dempsey Roll",
            style = "Peek-a-Boo Boxing",
            category = SkillCategory.BOXING,
            archetype = StrikeArchetype.HOOK,
            finisherLabel = "DEMPSEY K.O.!!",
            bonusSummary = "Weaving flow · wider combo window & slip boost",
            accentColorArgb = 0xFF00E676L,
            comboWindowBonusSec = 0.55f,
            slipCdBonusPct = 0.14f,
        ),

        // === MUAY THAI & KICKBOXING ===
        FightingSkill(
            id = 4,
            name = "Flying Knee",
            style = "Muay Thai",
            category = SkillCategory.STRIKING,
            archetype = StrikeArchetype.FLYING_KNEE,
            finisherLabel = "FLYING KNEE K.O.!",
            bonusSummary = "Airborne knee lunge with extended reach",
            accentColorArgb = 0xFFFF6D2AL,
            reachBonus = 22f,
            damageBonusPct = 0.16f,
        ),
        FightingSkill(
            id = 5,
            name = "Razor Elbow",
            style = "Muay Thai",
            category = SkillCategory.STRIKING,
            archetype = StrikeArchetype.ELBOW,
            finisherLabel = "RAZOR ELBOW K.O.!",
            bonusSummary = "Guard-shattering slash at close range",
            accentColorArgb = 0xFFFF2A54L,
            breaksGuard = true,
            damageBonusPct = 0.14f,
        ),
        FightingSkill(
            id = 6,
            name = "Roundhouse Kick",
            style = "Kickboxing",
            category = SkillCategory.STRIKING,
            archetype = StrikeArchetype.KICK,
            finisherLabel = "ROUNDHOUSE K.O.!",
            bonusSummary = "High sweeping arc kick (+26 reach)",
            accentColorArgb = 0xFF00E5FFL,
            reachBonus = 26f,
            damageBonusPct = 0.12f,
        ),
        FightingSkill(
            id = 7,
            name = "Tornado Kick",
            style = "Taekwondo",
            category = SkillCategory.STRIKING,
            archetype = StrikeArchetype.SPIN_KICK,
            finisherLabel = "TORNADO K.O.!!",
            bonusSummary = "360° spinning aerial finisher (+30 reach)",
            accentColorArgb = 0xFFB366FFL,
            reachBonus = 30f,
            speedBonusPct = 0.08f,
        ),
        FightingSkill(
            id = 8,
            name = "Whip Kick",
            style = "Savate",
            category = SkillCategory.STRIKING,
            archetype = StrikeArchetype.KICK,
            finisherLabel = "SAVATE WHIP K.O.!",
            bonusSummary = "Precision long-range foot snap & quick feet",
            accentColorArgb = 0xFF4FC3F7L,
            reachBonus = 28f,
            footworkBonusPct = 0.16f,
        ),
        FightingSkill(
            id = 9,
            name = "Skull Headbutt",
            style = "Lethwei",
            category = SkillCategory.STRIKING,
            archetype = StrikeArchetype.HEADBUTT,
            finisherLabel = "LETHWEI CRUSH!!",
            bonusSummary = "Brutal 9-limb strike that smashes guard",
            accentColorArgb = 0xFFFF1744L,
            breaksGuard = true,
            bonusMaxHp = 18,
            damageBonusPct = 0.18f,
        ),

        // === MARTIAL ARTS ===
        FightingSkill(
            id = 10,
            name = "Dragon Punch",
            style = "Karate",
            category = SkillCategory.MARTIAL_ARTS,
            archetype = StrikeArchetype.UPPERCUT,
            finisherLabel = "DRAGON K.O.!!",
            bonusSummary = "Focused straight burst (+22% punch power)",
            accentColorArgb = 0xFFFFD700L,
            damageBonusPct = 0.22f,
            speedBonusPct = 0.06f,
        ),
        FightingSkill(
            id = 11,
            name = "One-Inch Punch",
            style = "Kung Fu",
            category = SkillCategory.MARTIAL_ARTS,
            archetype = StrikeArchetype.ONE_INCH_PUNCH,
            finisherLabel = "SHOCKWAVE K.O.!",
            bonusSummary = "Concentric blast wave & massive knockback",
            accentColorArgb = 0xFF00E5FFL,
            damageBonusPct = 0.20f,
            breaksGuard = true,
        ),
        FightingSkill(
            id = 12,
            name = "Chain Punches",
            style = "Wing Chun",
            category = SkillCategory.MARTIAL_ARTS,
            archetype = StrikeArchetype.PUNCH,
            finisherLabel = "CHAIN BLITZ K.O.!",
            bonusSummary = "Blistering rapid-fire flurry (+20% speed)",
            accentColorArgb = 0xFFFFE066L,
            speedBonusPct = 0.20f,
            comboWindowBonusSec = 0.40f,
        ),
        FightingSkill(
            id = 13,
            name = "Ginga Spin Kick",
            style = "Capoeira",
            category = SkillCategory.MARTIAL_ARTS,
            archetype = StrikeArchetype.SPIN_KICK,
            finisherLabel = "CAPOEIRA K.O.!!",
            bonusSummary = "Acrobatic flow · fastest slip & agile dance",
            accentColorArgb = 0xFF00E676L,
            slipCdBonusPct = 0.24f,
            footworkBonusPct = 0.18f,
            reachBonus = 20f,
        ),
        FightingSkill(
            id = 14,
            name = "Panther Strike",
            style = "Silat",
            category = SkillCategory.MARTIAL_ARTS,
            archetype = StrikeArchetype.ELBOW,
            finisherLabel = "PANTHER K.O.!!",
            bonusSummary = "Sweeping counter strike · fast speed & stagger",
            accentColorArgb = 0xFFCE93D8L,
            speedBonusPct = 0.10f,
            stunBonusSec = 0.22f,
        ),
        FightingSkill(
            id = 15,
            name = "Superman Punch",
            style = "MMA",
            category = SkillCategory.MARTIAL_ARTS,
            archetype = StrikeArchetype.SUPERMAN_PUNCH,
            finisherLabel = "SUPERMAN K.O.!!",
            bonusSummary = "Explosive flying leap strike (+32 reach)",
            accentColorArgb = 0xFFFFB800L,
            reachBonus = 32f,
            damageBonusPct = 0.16f,
        ),

        // === GRAPPLING & THROWS ===
        FightingSkill(
            id = 16,
            name = "Hip Throw",
            style = "Judo",
            category = SkillCategory.GRAPPLING,
            archetype = StrikeArchetype.SLAM,
            finisherLabel = "IPPON SLAM K.O.!",
            bonusSummary = "Crashing canvas throw & strong counter stun",
            accentColorArgb = 0xFF80D8FFL,
            stunBonusSec = 0.45f,
            breaksGuard = true,
        ),
        FightingSkill(
            id = 17,
            name = "Power Slam",
            style = "Wrestling",
            category = SkillCategory.GRAPPLING,
            archetype = StrikeArchetype.SLAM,
            finisherLabel = "POWER SLAM K.O.!",
            bonusSummary = "Ring-shaking takedown (+24 Max HP & guard)",
            accentColorArgb = 0xFFFF5252L,
            bonusMaxHp = 24,
            breaksGuard = true,
        ),
        FightingSkill(
            id = 18,
            name = "Armbar Snap",
            style = "Brazilian Jiu-Jitsu",
            category = SkillCategory.GRAPPLING,
            archetype = StrikeArchetype.SLAM,
            finisherLabel = "SUBMISSION K.O.!",
            bonusSummary = "Locks foe down · huge parry stun",
            accentColorArgb = 0xFF69F0AEL,
            stunBonusSec = 0.55f,
            parryBonusSec = 0.18f,
        ),
        FightingSkill(
            id = 19,
            name = "Thunder Suplex",
            style = "Sambo",
            category = SkillCategory.GRAPPLING,
            archetype = StrikeArchetype.SLAM,
            finisherLabel = "SUPLEX K.O.!!",
            bonusSummary = "Heavy combat slam with boosted block armor",
            accentColorArgb = 0xFFFFAB40L,
            bonusMaxHp = 20,
            blockBonusPct = 0.08f,
            damageBonusPct = 0.12f,
        ),
        FightingSkill(
            id = 20,
            name = "Palm Thrust",
            style = "Sumo",
            category = SkillCategory.GRAPPLING,
            archetype = StrikeArchetype.PALM_THRUST,
            finisherLabel = "TSUPPARI K.O.!!",
            bonusSummary = "Titan push breaks guard (+32 Max HP)",
            accentColorArgb = 0xFFFFD54FL,
            bonusMaxHp = 32,
            breaksGuard = true,
        ),

        // === GUARD & COUNTER ===
        FightingSkill(
            id = 21,
            name = "Blitz Counter",
            style = "Krav Maga",
            category = SkillCategory.DEFENSE,
            archetype = StrikeArchetype.ELBOW,
            finisherLabel = "BLITZ K.O.!!",
            bonusSummary = "Anti-telegraph counter & fast parry snap",
            accentColorArgb = 0xFFFF5252L,
            parryBonusSec = 0.25f,
            breaksGuard = true,
            speedBonusPct = 0.10f,
        ),
        FightingSkill(
            id = 22,
            name = "Steel Guard",
            style = "Iron Chin",
            category = SkillCategory.DEFENSE,
            archetype = StrikeArchetype.PALM_THRUST,
            finisherLabel = "IRON FIST K.O.!",
            bonusSummary = "Fortress defense · +28 HP & +12% block",
            accentColorArgb = 0xFF00E5FFL,
            bonusMaxHp = 28,
            blockBonusPct = 0.12f,
        ),
        FightingSkill(
            id = 23,
            name = "Phantom Counter",
            style = "Shadow Boxing",
            category = SkillCategory.DEFENSE,
            archetype = StrikeArchetype.SUPERMAN_PUNCH,
            finisherLabel = "PHANTOM K.O.!!",
            bonusSummary = "Widest parry window & fastest slip dodge",
            accentColorArgb = 0xFFB388FFL,
            parryBonusSec = 0.30f,
            slipCdBonusPct = 0.28f,
            stunBonusSec = 0.30f,
        ),
    )

    fun byId(skillId: Int): FightingSkill {
        return skills.firstOrNull { it.id == skillId } ?: skills.first()
    }

    fun skillForStage(stageNumber: Int): FightingSkill {
        return skills[(stageNumber - 1).coerceAtLeast(0) % skills.size]
    }

    fun skillLevelForStage(stageNumber: Int): Int {
        return ((stageNumber - 1).coerceAtLeast(0) / skills.size) + 1
    }

    fun levelOf(skillId: Int, totalSkillsEarned: Int): Int {
        if (totalSkillsEarned <= skillId) return 1
        return ((totalSkillsEarned - 1 - skillId) / skills.size) + 2
    }
}

enum class FighterTier(
    val title: String,
    val animalName: String,
    val instinctName: String,
    val primaryColorArgb: Long,
    val accentColorArgb: Long,
    val trunkColorArgb: Long,
) {
    ROOKIE("ROOKIE", "WOLF", "LUNGE STALKER", 0xFFFF5A5FL, 0xFFFFB800L, 0xFF3A1219L),
    CONTENDER("CONTENDER", "BULL", "HORN CHARGE", 0xFFFF6D2AL, 0xFFFFD166L, 0xFF381A0AL),
    IRON_JAW("IRON JAW", "TIGER", "AIR POUNCE", 0xFFB366FFL, 0xFF00E5FFL, 0xFF211038L),
    APEX_TITAN("APEX TITAN", "GORILLA", "CHEST SLAM", 0xFFFF2A54L, 0xFFFFB800L, 0xFF2E0814L),
    CYBER_CHAMP("CHAMPION", "LION", "ROAR RUSH", 0xFFFFB800L, 0xFFFF2A54L, 0xFF2B2005L),
    KING_KONG("KING KONG", "KING KONG", "TITAN SMASH", 0xFFFF2A54L, 0xFFFFD700L, 0xFF1A060BL),
}

data class StageConfig(
    val stageNumber: Int,
    val opponentName: String,
    val tier: FighterTier,
    val strengthPercent: Int,
    val strengthMultiplier: Float,
    val strengthIncreasePercent: Int = 100,
    val maxHp: Int,
    val hitDamage: Int,
    val windupSeconds: Float,
    val attackIntervalSeconds: Float,
    val guardChance: Float,
    val comboLengthMax: Int,
    val hasStage80Boost: Boolean = false,
    val coinReward: Int = 1000,
    val skillRewardCount: Int = 1,
    val showBeastPrecaution: Boolean = true,
)

object StageCatalog {
    const val TOTAL_STAGES = 100
    const val PLAYER_BASE_HP = 100
    const val PLAYER_BASE_PUNCH_DAMAGE = 34
    const val BEAST_MODE_HP_THRESHOLD = 0.30f
    const val PRECAUTION_MAX_STAGE = 40

    private val wolfNames = listOf(
        "GRAY FANG", "NIGHT WOLF", "TIMBER HOWL", "PACK STALKER", "FROST WOLF",
        "BLOOD SNOUT", "SHADOW WOLF", "SILVER CLAW", "MOON RUNNER", "STORM FANG",
        "ASH HOWLER", "DIRE LUPUS", "STEEL SNARL", "GHOST HOUND", "FERAL FANG",
        "IRON WOLF", "RED WOLF", "LONE HOWL", "DUSK FANG", "FENRIR ALPHA",
    )
    private val bullNames = listOf(
        "IRON HORN", "CHARGING BULL", "MATADOR BANE", "BRONZE HOOF", "STAMPEDE",
        "RED FURY", "GORING HORN", "STONE BULL", "BATTERING HORN", "RING CHARGER",
        "OBSIDIAN BULL", "THUNDER HOOF", "CRIMSON GORE", "HEAVY HORN", "WILD TORO",
        "TUSK BREAKER", "RAGE BULL", "TITAN HORN", "WAR BULL", "MINOTAUR KING",
    )
    private val tigerNames = listOf(
        "STRIPE CLAW", "BENGAL FURY", "JUNGLE FANG", "RAZOR POUNCE", "AMBER STRIPE",
        "SILENT STALK", "SIBERIAN REX", "JADE TIGER", "SHADOW STRIPE", "APEX PROWL",
        "GOLDEN CLAW", "CRIMSON FANG", "SABER LEAP", "MIDNIGHT CAT", "STORM STRIPE",
        "FIERCE BENGAL", "IRON TIGER", "BLAZE POUNCE", "ROYAL STRIPE", "SABER EMPEROR",
    )
    private val gorillaNames = listOf(
        "SILVERBACK", "KNUCKLE APE", "CHEST POUND", "IRON APE", "JUNGLE BRUTE",
        "KONG CRUSHER", "STONE FIST", "PRIMAL RAGE", "HEAVY KONG", "MOUNTAIN APE",
        "EARTH SHAKER", "THUNDER FIST", "SHADOW KONG", "TITAN APE", "BOULDER SLAM",
        "CRIMSON BACK", "FERAL KONG", "STEEL GORILLA", "WAR SILVERBACK", "PRIMAL TITAN",
    )
    private val lionNames = listOf(
        "GOLDEN MANE", "SUN LION", "PRIDE FANG", "ROYAL ROAR", "CRIMSON MANE",
        "SAVANNA KING", "SOLAR CLAW", "GOLD SOVEREIGN", "AMBER MONARCH", "FURY MANE",
    )
    private val kingKongNames = listOf(
        "KONG RISING", "SKULL MONARCH", "TITAN APE", "IRON KONG", "THUNDER KONG",
        "SHADOW KONG", "CRIMSON KONG", "WAR KONG", "EMPEROR KONG", "KING KONG",
    )

    fun strengthIncreasePercentForStage(stageNumber: Int): Int {
        return when (stageNumber.coerceIn(1, TOTAL_STAGES)) {
            in 1..30 -> 100
            in 31..60 -> 200
            in 61..90 -> 300
            else -> 500
        }
    }

    fun getStage(stageNumber: Int, playerStrengthPercent: Int = 100): StageConfig {
        val clamped = stageNumber.coerceIn(1, TOTAL_STAGES)
        val safePlayerStr = playerStrengthPercent.coerceAtLeast(100)
        val hasStage80Boost = clamped >= 80
        val increasePercent = strengthIncreasePercentForStage(clamped)
        // Opponent total strength = player strength + tier increase (+100% / +200% / +300% / +500% of player)
        val relativeMultiplier = 1f + (increasePercent / 100f)
        val strengthPercent = (safePlayerStr * relativeMultiplier).toInt()
        val strengthMultiplier = strengthPercent / 100f

        val tier = when (clamped) {
            in 1..20 -> FighterTier.ROOKIE
            in 21..40 -> FighterTier.CONTENDER
            in 41..60 -> FighterTier.IRON_JAW
            in 61..80 -> FighterTier.APEX_TITAN
            in 81..90 -> FighterTier.CYBER_CHAMP
            else -> FighterTier.KING_KONG
        }

        val name = when (tier) {
            FighterTier.ROOKIE -> wolfNames[(clamped - 1).coerceIn(0, wolfNames.lastIndex)]
            FighterTier.CONTENDER -> bullNames[(clamped - 21).coerceIn(0, bullNames.lastIndex)]
            FighterTier.IRON_JAW -> tigerNames[(clamped - 41).coerceIn(0, tigerNames.lastIndex)]
            FighterTier.APEX_TITAN -> gorillaNames[(clamped - 61).coerceIn(0, gorillaNames.lastIndex)]
            FighterTier.CYBER_CHAMP -> lionNames[(clamped - 81).coerceIn(0, lionNames.lastIndex)]
            FighterTier.KING_KONG -> kingKongNames[(clamped - 91).coerceIn(0, kingKongNames.lastIndex)]
        }

        val maxHp = (PLAYER_BASE_HP * strengthMultiplier).toInt().coerceAtLeast(200)
        val playerScale = safePlayerStr / 100f
        val tierBaseDmg = when (clamped) {
            in 1..30 -> 12f + ((clamped - 1) / 29f) * 2.5f
            in 31..60 -> 16f + ((clamped - 31) / 29f) * 3.0f
            in 61..90 -> 21f + ((clamped - 61) / 29f) * 3.5f
            else -> 28f + ((clamped - 91) / 9f) * 4.5f
        }
        val hitDamage = (tierBaseDmg * playerScale).toInt().coerceAtLeast(12)

        // Stage 100 grants grand 10,000 coins reward! Stages 80..99 grant +50% (1,500 coins).
        val coinReward = when {
            clamped == TOTAL_STAGES -> SkillCatalog.STAGE_100_COIN_REWARD
            hasStage80Boost -> 1500
            else -> 1000
        }
        val skillRewardCount = if (hasStage80Boost && clamped % 2 == 0) 2 else 1

        val progress = (clamped - 1) / 99f
        val windupSeconds = (0.72f - progress * 0.28f).coerceIn(0.42f, 0.72f)
        val attackIntervalSeconds = (2.15f - progress * 0.92f).coerceIn(1.18f, 2.15f)
        val guardChance = (0.14f + progress * 0.28f).coerceIn(0.14f, 0.42f)
        val comboLengthMax = when {
            clamped >= 91 -> 3
            clamped >= 70 -> 3
            clamped >= 30 -> 2
            else -> 1
        }

        return StageConfig(
            stageNumber = clamped,
            opponentName = name,
            tier = tier,
            strengthPercent = strengthPercent,
            strengthMultiplier = strengthMultiplier,
            strengthIncreasePercent = increasePercent,
            maxHp = maxHp,
            hitDamage = hitDamage,
            windupSeconds = windupSeconds,
            attackIntervalSeconds = attackIntervalSeconds,
            guardChance = guardChance,
            comboLengthMax = comboLengthMax,
            hasStage80Boost = hasStage80Boost,
            coinReward = coinReward,
            skillRewardCount = skillRewardCount,
            showBeastPrecaution = clamped <= PRECAUTION_MAX_STAGE,
        )
    }
}

enum class PunchType(val label: String, val isFinisher: Boolean) {
    JAB("JAB", false),
    CROSS("CROSS", false),
    UPPERCUT("K.O.!!", true),
}

enum class BoxerPose {
    IDLE,
    MOVE,
    WINDUP,
    PUNCH_LEFT,
    PUNCH_RIGHT,
    UPPERCUT,
    HOOK,
    KICK,
    SPIN_KICK,
    FLYING_KNEE,
    ELBOW,
    SLAM,
    HEADBUTT,
    PALM_THRUST,
    BEAST_BITE,
    BLOCK,
    SLIP,
    HIT,
    STUNNED,
    KNOCKED_OUT,
    VICTORY,
    INTRO,
}

data class BoxerRuntime(
    var x: Float = 0f,
    var vx: Float = 0f,
    var facingRight: Boolean = true,
    var hp: Int = 100,
    var maxHp: Int = 100,
    var pose: BoxerPose = BoxerPose.IDLE,
    var poseTimer: Float = 0f,
    var poseDuration: Float = 0.25f,
    var hitFlash: Float = 0f,
    var staggerOffset: Float = 0f,
    var knockDownProgress: Float = 0f,
    var slipCooldown: Float = 0f,
    var guardHold: Boolean = false,
    var guardActiveTime: Float = 0f,
    var bobPhase: Float = 0f,
    var jumpY: Float = 0f,
    var crouchAmount: Float = 0f,
    var instinctActive: Boolean = false,
    var squashX: Float = 1f,
    var squashY: Float = 1f,
    var spinAngle: Float = 0f,
    var beastMode: Boolean = false,
    var biteJawsTimer: Float = 0f,
    var lifeShieldTimer: Float = 0f,
)

class BoxerGhost(
    val x: Float,
    val jumpY: Float,
    val pose: BoxerPose,
    val facingRight: Boolean,
    val colorArgb: Long,
    var life: Float,
    val maxLife: Float,
    val scale: Float = 1.02f,
)

class BoxingParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val colorArgb: Long,
    val hasGravity: Boolean = true,
    val isConfetti: Boolean = false,
    var rotation: Float = 0f,
    val rotSpeed: Float = 0f,
)

class RingShockwave(
    val x: Float,
    val y: Float,
    var radius: Float,
    val maxRadius: Float,
    var life: Float,
    val maxLife: Float,
    val colorArgb: Long,
    val strokeWidth: Float = 4f,
)

class RingPopup(
    val text: String,
    var x: Float,
    var y: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val colorArgb: Long,
    val scale: Float = 1f,
)

data class RoundResult(
    val victory: Boolean,
    val stage: StageConfig,
    val elapsedSeconds: Float,
    val playerHpRemaining: Int,
    val koByThreeHitCombo: Boolean,
    val parriesLanded: Int,
    val isFlawless: Boolean,
    val isChampionClear: Boolean,
    val lostByTimeout: Boolean = false,
    val coinsEarned: Int = 0,
    val skillsEarnedCount: Int = 1,
    val skillUnlocked: FightingSkill? = null,
    val skillLevelAfter: Int = 0,
    val rewardBoostApplied: Boolean = false,
    val titleAwarded: String? = null,
    val finishingSkillName: String = "",
)

data class BoxingHudSnapshot(
    val stageNumber: Int = 1,
    val opponentName: String = "",
    val opponentTier: FighterTier = FighterTier.ROOKIE,
    val opponentStrengthPercent: Int = 200,
    val playerStrengthPercent: Int = 100,
    val playerHp: Int = 100,
    val playerMaxHp: Int = 100,
    val opponentHp: Int = 200,
    val opponentMaxHp: Int = 200,
    val consecutiveHits: Int = 0,
    val consecutiveTimerFraction: Float = 0f,
    val slipReadyFraction: Float = 1f,
    val isGuarding: Boolean = false,
    val isOpponentStunned: Boolean = false,
    val isOpponentTelegraphing: Boolean = false,
    val elapsedSeconds: Float = 0f,
    val timeRemainingSeconds: Float = 100f,
    val paused: Boolean = false,
    val roundBanner: String = "",
    val isStage80BoostActive: Boolean = false,
    val equippedSkill: FightingSkill = SkillCatalog.skills.first(),
    val isKingOfBoxing: Boolean = false,
    val isOpponentBeastMode: Boolean = false,
    val awaitingPrecaution: Boolean = false,
    val isIntroActive: Boolean = false,
    val lifeShieldTimeRemaining: Float = 0f,
    val lifeShieldHpCost: Int = 0,
    val canActivateLifeShield: Boolean = false,
)

enum class RenderMode(
    val label: String,
    val description: String,
) {
    MODE_2D("2D", "Classic flat broadcast · Max FPS & battery efficiency"),
    MODE_3D("3D", "Dynamic 3D perspective camera, depth walls & floor reflections"),
}

enum class GraphicsQuality(
    val label: String,
    val resolutionTag: String,
    val description: String,
    val defaultSpotlights: Boolean,
    val defaultCrowdAnimation: Boolean,
    val defaultParticles: Boolean,
    val defaultScreenShake: Boolean,
    val defaultReflections3D: Boolean,
    val particleScale: Float,
    val bitmapSampleSize: Int,
    val dustMoteCount: Int,
) {
    LOW("LOW", "540p", "540p Fast · Max FPS & battery saver", false, false, false, false, false, 0f, 4, 0),
    BALANCED("720p", "720p HD", "720p HD · Smooth 60 FPS & clean FX", true, false, true, true, false, 0.72f, 2, 12),
    HIGH("1080p", "1080p FHD", "1080p Full HD · Sharp textures, lights & reflections", true, true, true, true, true, 1.0f, 1, 24),
    ULTRA("1080p+", "1080p Ultra", "1080p Ultra · Cinema beams, depth bokeh & max FX", true, true, true, true, true, 1.35f, 1, 34),
}

data class GraphicsSettings(
    val quality: GraphicsQuality = GraphicsQuality.HIGH,
    val renderMode: RenderMode = RenderMode.MODE_3D,
    val spotlightsAndGlow: Boolean = true,
    val animatedCrowd: Boolean = true,
    val particlesAndSparks: Boolean = true,
    val screenShakeAndFlash: Boolean = true,
    val floorReflections3D: Boolean = true,
    val highContrastMode: Boolean = false,
    val reduceMotion: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val showPerformanceMonitor: Boolean = false,
) {
    val particleScale: Float
        get() = when {
            !particlesAndSparks -> 0f
            reduceMotion -> quality.particleScale.coerceAtMost(0.55f)
            else -> quality.particleScale.coerceAtLeast(0.5f)
        }
    val is3DEnabled: Boolean get() = renderMode == RenderMode.MODE_3D && !reduceMotion
    val effectiveShakeAndFlash: Boolean get() = screenShakeAndFlash && !reduceMotion

    companion object {
        fun fromPreset(
            quality: GraphicsQuality,
            renderMode: RenderMode = RenderMode.MODE_3D,
        ): GraphicsSettings = GraphicsSettings(
            quality = quality,
            renderMode = renderMode,
            spotlightsAndGlow = quality.defaultSpotlights,
            animatedCrowd = quality.defaultCrowdAnimation,
            particlesAndSparks = quality.defaultParticles,
            screenShakeAndFlash = quality.defaultScreenShake,
            floorReflections3D = quality.defaultReflections3D,
        )
    }
}

data class SavedProgress(
    val highestUnlockedStage: Int = 1,
    val clearedStagesCount: Int = 0,
    val totalKos: Int = 0,
    val flawlessKos: Int = 0,
    val coins: Int = 0,
    val strengthPercent: Int = 100,
    val totalSkillsEarned: Int = 0,
    val selectedSkillId: Int = 0,
    val soundEnabled: Boolean = true,
    val hasRatedApp: Boolean = false,
    val lastFeedbackRating: Int = 0,
    val graphicsSettings: GraphicsSettings = GraphicsSettings(),
) {
    val canUpgradeStrength: Boolean get() = coins >= 500
    val hasStage80PowerBoost: Boolean get() = clearedStagesCount >= 80
    val isKingOfBoxing: Boolean get() = clearedStagesCount >= StageCatalog.TOTAL_STAGES
    val playerTitle: String get() = if (isKingOfBoxing) SkillCatalog.KING_OF_BOXING_TITLE else "CHALLENGER"
    val equippedSkill: FightingSkill get() = SkillCatalog.byId(selectedSkillId)
    val effectiveStrengthPercent: Int get() = if (hasStage80PowerBoost) (strengthPercent * 1.30f).toInt() else strengthPercent
}
