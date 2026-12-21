package com.wingedsheep.ai.engine.evaluation

import com.wingedsheep.ai.engine.AiProfile
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.training.ApprenticeArtifactLoader
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path

/**
 * The five-feature fallback evaluator's coefficients.
 *
 * Phase 9 will add a raw-feature evaluator; keeping this vector loadable makes the existing
 * evaluator a safe fallback and gives the arena a resource-backed A/B seam in the meantime.
 */
@Serializable
data class EvaluationWeights(
    val life: Double = 1.0,
    val boardPresence: Double = 1.5,
    val cardAdvantage: Double = 1.0,
    val threatAssessment: Double = 1.2,
    val tempo: Double = 0.6,
    /**
     * What an empty hand is worth, in the same units as [CardAdvantage]'s curve.
     *
     * A constant rather than a coefficient, and the one place the hand curve is not concave.
     * Marginal value runs 1st card **4.0**, 2nd 1.5, 3rd 1.5, 4th 0.8 — every card after the first
     * is worth less than the one before it, and then the first breaks the pattern by a factor of
     * nearly three. That spike is measurable as wrong play: it makes holding the last card beat
     * casting a spell that would put a 2/2 on the board, which is `sequencing-02` (never plays the
     * last land) and `noncreature-02` (declines a Disenchant that gains 3.6 against a 4.0 charge,
     * missing by 0.40).
     *
     * `-3.0` is the historical value and the default, because [AiProfile.LEGACY_V0] is the frozen
     * reference every published number is quoted against. A vector that sets this to `-1.0` makes
     * the curve concave everywhere — the first card still leads at 2.0 — without touching a single
     * board-side constant, which is the distinction between fixing the guess that is wrong and
     * inflating a second guess until the two cancel.
     */
    val topdeckPenalty: Double = -3.0,
) {
    fun toEvaluator(
        intents: IntentCatalog = IntentCatalog.NONE,
        landDropIsNotCardLoss: Boolean = false,
        sequenceLandsByUsableMana: Boolean = false,
        discountedRaceClock: Boolean = false,
        creatureValuation: CreatureValuation = CreatureValuation.LEGACY,
        priceLandsInHandAsMana: Boolean = false,
        evasionAfterAttacking: Boolean = false,
        pendingLandDropIsMana: Boolean = false,
        surplusAwareLands: Boolean = false,
        libraryClock: Boolean = false,
        surplusLandsReadTheHand: Boolean = false,
        oneShotManaIsMana: Boolean = false,
        payoffsReadTheirFuel: Boolean = false,
        finishersEndTheGame: Boolean = false,
        marksBeforeTheSweep: Boolean = false,
        suspendedCardsAreComing: Boolean = false,
        exiledPermanentsComeBack: Boolean = false,
        extraTurnsAreTurns: Boolean = false,
    ): BoardEvaluator = CompositeBoardEvaluator(
        listOfNotNull(
            life to LifeDifferential,
            boardPresence to BoardPresence.Bound(
                intents, sequenceLandsByUsableMana, creatureValuation, pendingLandDropIsMana, surplusAwareLands,
            ),
            cardAdvantage to CardAdvantage.Bound(
                topdeckPenalty, landDropIsNotCardLoss, priceLandsInHandAsMana, surplusAwareLands,
                surplusLandsReadTheHand = surplusLandsReadTheHand, intents = intents,
            ),
            threatAssessment to BoardFeature { state, projected, playerId ->
                ThreatAssessment.score(
                    state, projected, playerId, discountedRaceClock, evasionAfterAttacking,
                    creatureValuation.expiringStatsNeedAFight,
                )
            },
            tempo to Tempo,
            // In life units, so on [life]'s weight: an empty library is a near-loss like 0 life.
            if (libraryClock) life to LibraryClock.Bound(intents) else null,
            // In land drops, so on [tempo]'s weight: a Treasure is a share of the next land.
            if (oneShotManaIsMana) tempo to OneShotMana(intents) else null,
            // In board-value units, so on [boardPresence]'s weight: an engine is part of the board.
            if (payoffsReadTheirFuel) boardPresence to SynergyPresence(intents) else null,
            // In life units, so on [life]'s weight: a connecting strike is the game.
            if (finishersEndTheGame) life to FinisherStrike(intents) else null,
            // In board-value units, so on [boardPresence]'s weight: a marked creature is mostly gone.
            if (marksBeforeTheSweep) boardPresence to MarkedForRemoval(intents) else null,
            // In board-value units, so on [boardPresence]'s weight: a suspended card is on its way there.
            if (suspendedCardsAreComing) boardPresence to SuspendedCards(intents) else null,
            // In board-value units, so on [boardPresence]'s weight: it was there, and will be again.
            if (exiledPermanentsComeBack) boardPresence to DueBack(intents) else null,
            // In life units, so on [life]'s weight: a turn is a draw, a land and a swing.
            if (extraTurnsAreTurns) life to TurnsToCome else null,
        )
    )

    companion object {
        /** Compiled fallback: resource loading can never make the production AI unavailable. */
        val DEFAULT = EvaluationWeights()
        val BLIND = EvaluationWeights(0.0, 0.0, 0.0, 0.0, 0.0)
    }
}

/**
 * Resource-backed evaluation vectors, keyed by the stable id carried by [AiProfile].
 *
 * A bad tuning artifact deliberately fails closed to [EvaluationWeights.DEFAULT]. Evaluation
 * tuning is an optimization, not a reason for a game server to fail during startup.
 */
object EvalWeights {
    const val DEFAULT_ID = "default"
    private const val RESOURCE = "ai/eval-weights.json"
    private const val RAW_RESOURCE = "ai/raw-eval-weights.json"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
    }

    private val resourceWeights: Map<String, EvaluationWeights> by lazy {
        runCatching {
            val text = EvalWeights::class.java.classLoader
                .getResourceAsStream(RESOURCE)
                ?.bufferedReader()
                ?.use { it.readText() }
                ?: return@runCatching emptyMap()
            decodeOrEmpty(text)
        }.getOrDefault(emptyMap())
    }

    private val rawResourceWeights: Map<String, RawEvaluationWeights> by lazy {
        runCatching {
            val text = EvalWeights::class.java.classLoader
                .getResourceAsStream(RAW_RESOURCE)
                ?.bufferedReader()
                ?.use { it.readText() }
                ?: return@runCatching emptyMap()
            decodeRawOrEmpty(text)
        }.getOrDefault(emptyMap())
    }

    /** Optional offline-installed artifacts, loaded once and shared. No artifact is required. */
    private val apprenticeWeights: Map<String, RawEvaluationWeights> by lazy {
        val directory = System.getProperty("argentum.ai.apprentice.dir")?.takeIf { it.isNotBlank() }
            ?: return@lazy emptyMap()
        listOf("shared-apprentice", "ecl-apprentice", "ecl-overlay").mapNotNull { id ->
            val path = Path.of(directory, "$id.json")
            if (!Files.isRegularFile(path)) return@mapNotNull null
            val expectedSet = if (id.startsWith("ecl-")) "ECL" else null
            ApprenticeArtifactLoader.decodeOrNull(Files.readString(path), expectedSet)?.let { artifact ->
                id to artifact.toEvaluationWeights(applyOverlay = id == "ecl-overlay")
            }
        }.toMap()
    }

    fun resolve(id: String): EvaluationWeights =
        resourceWeights[id]?.takeIf(::isFinite) ?: EvaluationWeights.DEFAULT

    /**
     * [landDropIsNotCardLoss], [sequenceLandsByUsableMana], [discountedRaceClock],
     * [creatureValuation], [priceLandsInHandAsMana], [evasionAfterAttacking], [pendingLandDropIsMana],
     * [surplusAwareLands] and [surplusLandsReadTheHand] reach only the composite fallback: the raw
     * Phase 9 vectors price `myHandSize` linearly, so a land drop already costs them one fitted
     * coefficient with no cliff to step off, and changing what any of them count would silently
     * invalidate the fit.
     */
    fun resolveEvaluator(
        id: String,
        intents: IntentCatalog,
        landDropIsNotCardLoss: Boolean = false,
        sequenceLandsByUsableMana: Boolean = false,
        discountedRaceClock: Boolean = false,
        creatureValuation: CreatureValuation = CreatureValuation.LEGACY,
        priceLandsInHandAsMana: Boolean = false,
        evasionAfterAttacking: Boolean = false,
        pendingLandDropIsMana: Boolean = false,
        surplusAwareLands: Boolean = false,
        libraryClock: Boolean = false,
        surplusLandsReadTheHand: Boolean = false,
        oneShotManaIsMana: Boolean = false,
        payoffsReadTheirFuel: Boolean = false,
        finishersEndTheGame: Boolean = false,
        marksBeforeTheSweep: Boolean = false,
        suspendedCardsAreComing: Boolean = false,
        exiledPermanentsComeBack: Boolean = false,
        extraTurnsAreTurns: Boolean = false,
    ): BoardEvaluator =
        apprenticeWeights[id]?.takeIf(RawEvaluationWeights::isValid)?.toEvaluator(intents)
            ?: rawResourceWeights[id]?.takeIf(RawEvaluationWeights::isValid)?.toEvaluator(intents)
            ?: resolve(id).toEvaluator(
                intents, landDropIsNotCardLoss, sequenceLandsByUsableMana, discountedRaceClock,
                creatureValuation, priceLandsInHandAsMana, evasionAfterAttacking, pendingLandDropIsMana,
                surplusAwareLands, libraryClock, surplusLandsReadTheHand, oneShotManaIsMana,
                payoffsReadTheirFuel, finishersEndTheGame, marksBeforeTheSweep,
                suspendedCardsAreComing, exiledPermanentsComeBack, extraTurnsAreTurns,
            )

    /** Whether [id] selects a complete, finite raw vector rather than the composite fallback. */
    fun isRawProfile(id: String): Boolean = apprenticeWeights[id]?.isValid() == true || rawResourceWeights[id]?.isValid() == true

    fun winProbabilityScale(id: String): Double =
        (apprenticeWeights[id] ?: rawResourceWeights[id])?.takeIf(RawEvaluationWeights::isValid)?.winProbabilityScale
            ?: com.wingedsheep.ai.engine.rollout.WinProbability.SCALE

    /** Stable ids available to tooling such as the arena agent registry. */
    val ids: Set<String> get() = resourceWeights.keys + rawResourceWeights.keys + apprenticeWeights.keys

    internal fun decode(text: String): Map<String, EvaluationWeights> =
        json.decodeFromString<Map<String, EvaluationWeights>>(text)

    internal fun decodeOrEmpty(text: String): Map<String, EvaluationWeights> =
        runCatching { decode(text) }.getOrDefault(emptyMap())

    internal fun decodeRaw(text: String): Map<String, RawEvaluationWeights> =
        json.decodeFromString<Map<String, RawEvaluationWeights>>(text)

    internal fun decodeRawOrEmpty(text: String): Map<String, RawEvaluationWeights> =
        runCatching { decodeRaw(text) }.getOrDefault(emptyMap())

    private fun isFinite(weights: EvaluationWeights): Boolean =
        weights.life.isFinite() &&
            weights.boardPresence.isFinite() &&
            weights.cardAdvantage.isFinite() &&
            weights.threatAssessment.isFinite() &&
            weights.tempo.isFinite()
}
