package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.ChooseOnePerCategoryContinuation
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.ChooseOnePerCategoryEffect
import kotlin.reflect.KClass

/**
 * Executor for [ChooseOnePerCategoryEffect] — "…chooses a permanent they control of each permanent
 * type…" (Liliana, Dreadhorde General's −9; the same step backs Cataclysm and Divine Reckoning).
 *
 * A pure *choosing* step: it collects one pick per category from each controller represented in the
 * source collection and publishes them all to `storeAs`. Nothing moves zones — the caller composes
 * `exclude(pool, kept)` plus a move step to decide what happens to the rest, which is what lets the
 * same choice drive "sacrifices the rest" (Liliana) and "returns the rest to their hands"
 * (Consuming Tide).
 *
 * Two rules drive the structure:
 *
 * - **One choice per category, not one restricted selection.** The oracle wording is a sequence of
 *   picks, which is what allows a single permanent to be the pick for several categories — an
 *   artifact creature spared as both the artifact and the creature. A one-shot selection with
 *   `SelectionRestriction.OnePerCardType` would let it claim only one of its types.
 * - **All choices before anything happens (CR 101.4).** Choosers are asked in APNAP order, each
 *   knowing the picks made before them, and the collection is published only once the last pick is
 *   in. The in-progress tally rides on [ChooseOnePerCategoryContinuation] across the pauses.
 *
 * A category the chooser controls nothing of is skipped and a category with a single candidate
 * resolves itself, so a board with one permanent per type asks nothing at all.
 *
 * With `distinctPicks` (Release) a permanent answers one category only and the chooser must keep as
 * many picks as possible: each prompt offers just the candidates that leave a maximum matching of
 * the remaining categories onto the chooser's unpicked permanents ([allowedDistinct]). A category
 * with any candidate is always coverable by some maximum matching (swap the neighbour's edge), so a
 * category is never skipped while it has an unpicked candidate.
 */
class ChooseOnePerCategoryExecutor(
    private val predicateEvaluator: PredicateEvaluator,
    private val decisionHandler: DecisionHandler = DecisionHandler()
) : EffectExecutor<ChooseOnePerCategoryEffect> {

    override val effectType: KClass<ChooseOnePerCategoryEffect> = ChooseOnePerCategoryEffect::class

    override fun execute(
        state: GameState,
        effect: ChooseOnePerCategoryEffect,
        context: EffectContext
    ): EffectResult {
        val collections = context.pipeline.storedCollections
        val pool = collections[effect.from]
            ?: return EffectResult.error(
                state, "No collection named '${effect.from}' in storedCollections"
            )

        return collectPicks(
            state = state,
            effect = effect,
            storedCollections = collections,
            pendingPlayers = effect.chooser?.let { listOfNotNull(TargetResolutionUtils.resolvePlayerRef(it, context, state)) }
                ?: choosersInApnapOrder(state, pool),
            startCategory = 0,
            picks = emptyList(),
            sourceId = context.sourceId,
            objectReferences = context.objectReferences
        )
    }

    /**
     * Walk [pendingPlayers] (the first resuming at [startCategory], the rest from the top), asking
     * for one pick per satisfiable category. Pauses on the first category that needs a real
     * decision; once every pick is in, publishes them under `effect.storeAs`.
     *
     * Shared with `SacrificeAndPayContinuationResumer` so a resumed pick re-enters the same loop.
     */
    fun collectPicks(
        state: GameState,
        effect: ChooseOnePerCategoryEffect,
        storedCollections: Map<String, List<EntityId>>,
        pendingPlayers: List<EntityId>,
        startCategory: Int,
        picks: List<EntityId>,
        sourceId: EntityId?,
        objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment()
    ): EffectResult {
        val pool = storedCollections[effect.from].orEmpty()
        val accumulated = picks.toMutableList()

        for ((offset, playerId) in pendingPlayers.withIndex()) {
            val firstCategory = if (offset == 0) startCategory else 0
            for (categoryIndex in firstCategory until effect.categories.size) {
                val candidates = if (effect.distinctPicks && effect.optional) {
                    // Nobody has to maximise picks they may decline.
                    candidatesFor(state, pool, playerId, effect, categoryIndex, sourceId).filter { it !in accumulated }
                } else if (effect.distinctPicks) {
                    allowedDistinct(state, pool, playerId, effect, categoryIndex, accumulated, sourceId)
                } else {
                    candidatesFor(state, pool, playerId, effect, categoryIndex, sourceId)
                }
                if (candidates.isEmpty()) continue
                // Every candidate is already being kept for an earlier category — the pick is
                // forced, so don't ask.
                if (candidates.all { it in accumulated }) continue

                if (candidates.size == 1 && !effect.optional) {
                    accumulated += candidates
                    continue
                }

                return pauseForChoice(
                    state = state,
                    effect = effect,
                    storedCollections = storedCollections,
                    playerId = playerId,
                    candidates = candidates,
                    categoryIndex = categoryIndex,
                    pendingPlayers = pendingPlayers.drop(offset),
                    picks = accumulated,
                    sourceId = sourceId,
                    objectReferences = objectReferences
                )
            }
        }

        return EffectResult.success(state)
            .copy(updatedCollections = mapOf(effect.storeAs to accumulated.distinct()))
    }

    /**
     * The distinct controllers of [pool] in APNAP order (CR 101.4). Deriving the choosers from the
     * collection rather than a `Player` parameter keeps the scoping where it belongs — in the
     * `gather` that built the pool — so the same step serves "each player", "each opponent" and a
     * single target player.
     */
    private fun choosersInApnapOrder(state: GameState, pool: List<EntityId>): List<EntityId> {
        val controllers = pool.mapNotNull { controllerOf(state, it) }.toHashSet()
        return state.apnapOrder.filter { it in controllers }
    }

    /**
     * The members of [pool] that [playerId] controls and that match the category at
     * [categoryIndex]. The category filters are controller-agnostic (`Artifact`, `Creature`, …) —
     * the control scoping comes from the pool split, so each chooser only ever sees their own
     * permanents.
     */
    private fun candidatesFor(
        state: GameState,
        pool: List<EntityId>,
        playerId: EntityId,
        effect: ChooseOnePerCategoryEffect,
        categoryIndex: Int,
        sourceId: EntityId?
    ): List<EntityId> {
        val category = effect.categories[categoryIndex]
        val projected = state.projectedState
        val predicateContext = PredicateContext(controllerId = playerId, sourceId = sourceId)
        return pool.filter { id ->
            (effect.chooser != null || controllerOf(state, id) == playerId) &&
                predicateEvaluator.matches(state, projected, id, category, predicateContext)
        }
    }

    /**
     * The candidates for the category at [categoryIndex] under `distinctPicks`: [playerId]'s unpicked
     * members of the category whose choice still leaves the largest reachable number of distinct
     * picks for this and every later category. Empty when the category has no unpicked candidate.
     */
    private fun allowedDistinct(
        state: GameState,
        pool: List<EntityId>,
        playerId: EntityId,
        effect: ChooseOnePerCategoryEffect,
        categoryIndex: Int,
        picked: List<EntityId>,
        sourceId: EntityId?
    ): List<EntityId> {
        val taken = picked.toHashSet()
        val remaining = (categoryIndex until effect.categories.size).map { index ->
            candidatesFor(state, pool, playerId, effect, index, sourceId).filter { it !in taken }
        }
        val here = remaining.first()
        if (here.size <= 1) return here
        val best = maxDistinctPicks(remaining)
        val later = remaining.drop(1)
        return here.filter { candidate ->
            1 + maxDistinctPicks(later.map { options -> options.filter { it != candidate } }) == best
        }
    }

    /**
     * The size of a maximum matching of categories (each a list of its candidates) onto distinct
     * permanents — Kuhn's augmenting paths; the boards are a handful of permanents by five
     * categories, so the cubic bound never matters.
     */
    private fun maxDistinctPicks(categories: List<List<EntityId>>): Int {
        val owner = HashMap<EntityId, Int>()
        fun augment(category: Int, seen: MutableSet<EntityId>): Boolean {
            for (candidate in categories[category]) {
                if (!seen.add(candidate)) continue
                val holder = owner[candidate]
                if (holder == null || augment(holder, seen)) {
                    owner[candidate] = category
                    return true
                }
            }
            return false
        }
        return categories.indices.count { augment(it, HashSet()) }
    }

    /** Projected control first, so control-changing effects decide who chooses. */
    private fun controllerOf(state: GameState, entityId: EntityId): EntityId? =
        state.projectedState.getController(entityId)
            ?: state.getEntity(entityId)?.get<ControllerComponent>()?.playerId
            ?: state.getEntity(entityId)?.get<CardComponent>()?.ownerId

    private fun pauseForChoice(
        state: GameState,
        effect: ChooseOnePerCategoryEffect,
        storedCollections: Map<String, List<EntityId>>,
        playerId: EntityId,
        candidates: List<EntityId>,
        categoryIndex: Int,
        pendingPlayers: List<EntityId>,
        picks: List<EntityId>,
        sourceId: EntityId?,
        objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment()
    ): EffectResult {
        val sourceName = sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }
        val category = effect.categories[categoryIndex]

        val continuation = ChooseOnePerCategoryContinuation(
            effect = effect,
            sourceId = sourceId,
            sourceName = sourceName,
            storedCollections = storedCollections,
            pendingPlayers = pendingPlayers,
            categoryIndex = categoryIndex,
            picks = picks,
            objectReferences = objectReferences
        )

        val decisionResult = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = playerId,
            sourceId = sourceId,
            sourceName = sourceName,
            prompt = (if (effect.optional) "Choose up to one " else "Choose ${category.indefiniteArticle} ") +
                "${category.description} to ${effect.purpose.verb}",
            options = candidates,
            minSelections = if (effect.optional) 0 else 1,
            maxSelections = 1,
            ordered = false,
            phase = DecisionPhase.RESOLUTION,
            // Revealed library cards need the card picker, permanents use the battlefield.
            useTargetingUI = candidates.all { it in state.getBattlefield() },
            answer = continuation
        )

        return EffectResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }
}
