package com.wingedsheep.engine.mechanics.sba.permanent

import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.LegendDuplicates
import com.wingedsheep.engine.core.LegendRuleContinuation
import com.wingedsheep.engine.event.LookBackGrants
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.sba.SbaOrder
import com.wingedsheep.engine.mechanics.sba.StateBasedActionCheck
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LegendRuleDoesNotApplyTo
import com.wingedsheep.sdk.scripting.StaticAbility

/**
 * 704.5j - Legend rule: If a player controls two or more legendary permanents
 * with the same name, that player chooses one and puts the rest into graveyard.
 *
 * With several sets of duplicates, each player chooses for all of theirs in APNAP order (CR 101.4),
 * and then all the rest leave together (CR 704.3).
 */
class LegendRuleCheck(
    private val decisionHandler: DecisionHandler,
    private val cardRegistry: CardRegistry,
    private val predicateEvaluator: PredicateEvaluator
) : StateBasedActionCheck {
    override val name = "704.5j Legend Rule"
    override val order = SbaOrder.LEGEND_RULE

    /**
     * The filters of every [LegendRuleDoesNotApplyTo] static that applies to [playerId]'s
     * [permanents] (the permanents that player controls). Collected once per player so the per-legendary
     * exemption test doesn't re-scan the battlefield. Two sources:
     *  - printed statics on those permanents (Spider-Verse: "The 'legend rule' doesn't apply to
     *    Spiders you control");
     *  - durational grants in [GameState.grantedStaticAbilities] anchored to the player or to one of
     *    those permanents — the one-shot, turn-scoped form (Hall of Echoes: "The 'legend rule'
     *    doesn't apply to permanents you control this turn" = a player-anchored
     *    `GrantStaticAbility(LegendRuleDoesNotApplyTo(Permanent), Controller, EndOfTurn)`, which
     *    outlives the permanent that created it and expires in the cleanup step).
     *
     * Either form may sit behind a [ConditionalStaticAbility]; it counts only while its condition
     * holds now (Brothers Yamazaki: "If there are exactly two permanents named Brothers Yamazaki on
     * the battlefield, the 'legend rule' doesn't apply to them" — a third copy switches the
     * exemption off and the rule sees all three).
     */
    private fun collectExemptionFilters(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        permanents: List<EntityId>
    ): List<GameObjectFilter> {
        val filters = mutableListOf<GameObjectFilter>()
        for (permId in permanents) {
            // A face-down permanent has none of its card's abilities (CR 708.2), nor does one that
            // has lost all abilities: a face-down Spider-Verse exempts nothing.
            if (projected.hasLostAllAbilities(permId)) continue
            val cardDef = state.functioningCardDefinition(permId, cardRegistry) ?: continue
            val added = state.getEntity(permId)?.get<CardComponent>()?.copyStaticAbilities.orEmpty()
            for (ability in (cardDef.script.staticAbilities + added).withTextChangesOf(state, permId)) {
                activeExemption(state, ability, permId, playerId)?.let { filters.add(it.filter) }
            }
        }
        if (projected.liveStaticGrants.isNotEmpty()) {
            val holders = permanents.toSet() + playerId
            for (grant in projected.liveStaticGrants) {
                if (grant.entityId !in holders) continue
                activeExemption(state, grant.ability, grant.sourceId ?: grant.entityId, playerId)
                    ?.let { filters.add(it.filter) }
            }
        }
        return filters
    }

    /**
     * Unwrap [raw] to a live [LegendRuleDoesNotApplyTo] — directly, or behind a
     * [ConditionalStaticAbility] whose condition holds for [sourceId] controlled by [controllerId] —
     * else `null`.
     */
    private fun activeExemption(
        state: GameState,
        raw: StaticAbility,
        sourceId: EntityId,
        controllerId: EntityId
    ): LegendRuleDoesNotApplyTo? = when (raw) {
        is LegendRuleDoesNotApplyTo -> raw
        is ConditionalStaticAbility -> (raw.ability as? LegendRuleDoesNotApplyTo)?.takeIf {
            predicateEvaluator.conditions.evaluate(
                state,
                raw.condition,
                EffectContext(sourceId = sourceId, controllerId = controllerId)
            )
        }
        else -> null
    }

    /**
     * Whether [entityId] (controlled by [playerId]) is exempt from the legend rule because it
     * matches one of [exemptionFilters] — the "legend rule doesn't apply to [filter] you control"
     * statics that player controls. Short-circuits when there are none (the common case).
     */
    private fun isExemptFromLegendRule(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        entityId: EntityId,
        exemptionFilters: List<GameObjectFilter>
    ): Boolean {
        if (exemptionFilters.isEmpty()) return false
        val ctx = PredicateContext(controllerId = playerId)
        return exemptionFilters.any { filter ->
            predicateEvaluator.matches(state, projected, entityId, filter, ctx)
        }
    }

    override fun check(state: GameState): ExecutionResult = check(state, state)

    /**
     * The rule applies to what the pass found at its start (CR 704.3), so the duplicates and the
     * exemptions are read off [passStartState]. Legends that only become duplicates because of what
     * this pass has already moved — the creature exempting them just died — wait for the next pass.
     */
    override fun check(state: GameState, passStartState: GameState): ExecutionResult {
        val duplicates = stillDuplicated(state, findDuplicates(passStartState, state.apnapOrder))
        if (duplicates.isEmpty()) return ExecutionResult.success(state)
        // The answers come after this pass is over, so remember its start now, for every set at once:
        // they all leave in the one event.
        val lookBack = LookBackGrants.frozen(
            passStartState, duplicates.flatMap { it.legendIds }, cardRegistry, predicateEvaluator.conditions
        )
        return ask(decisionHandler, state, duplicates, lookBack)
    }

    /** Every set of same-named legends a player of [players] has to choose from, in that order. */
    private fun findDuplicates(state: GameState, players: List<EntityId>): List<LegendDuplicates> {
        val projected = state.projectedState
        if (!projected.anyHasType("LEGENDARY")) return emptyList()
        return players.flatMap { playerId ->
            // The rule counts the legends a player *controls* (CR 704.5j), not the ones they own.
            val permanents = state.controlledBattlefield(playerId)

            // Collect this player's legend-rule exemptions once, not per legendary permanent.
            val exemptionFilters = collectExemptionFilters(state, projected, playerId, permanents)

            val legendaryByName = mutableMapOf<String, MutableList<EntityId>>()

            for (entityId in permanents) {
                val container = state.getEntity(entityId) ?: continue
                val cardComponent = container.get<CardComponent>() ?: continue

                if (projected.isLegendary(entityId) &&
                    !isExemptFromLegendRule(state, projected, playerId, entityId, exemptionFilters)
                ) {
                    // Use the current (projected) name, not just the printed one: a Layer-3
                    // SetName continuous effect (e.g. Witness Protection, "named Legitimate
                    // Businessperson") can make two otherwise-distinct legendary permanents
                    // share a name (CR 201.2a: "objects have the same name if they have at
                    // least one name in common"), which triggers the legend rule (CR 704.5j).
                    val currentName = projected.getName(entityId) ?: cardComponent.name
                    legendaryByName.getOrPut(currentName) { mutableListOf() }.add(entityId)
                }
            }

            legendaryByName.filterValues { it.size > 1 }.map { (name, ids) -> LegendDuplicates(playerId, name, ids) }
        }
    }

    companion object {
        /** The sets of [duplicates] that still leave their player a choice, as far as they are still there. */
        fun stillDuplicated(state: GameState, duplicates: List<LegendDuplicates>): List<LegendDuplicates> {
            if (duplicates.isEmpty()) return duplicates
            val battlefield = state.getBattlefield().toSet()
            return duplicates
                .filter { it.playerId in state.activePlayers }
                .map { set -> set.copy(legendIds = set.legendIds.filter { it in battlefield }) }
                .filter { it.legendIds.size > 1 }
        }

        /**
         * Ask which legend of the first of [duplicates] (not empty) to keep. The others wait their
         * turn in the continuation, with the already [discarded] legends, which stay on the
         * battlefield until every set has been answered.
         */
        fun ask(
            decisionHandler: DecisionHandler,
            state: GameState,
            duplicates: List<LegendDuplicates>,
            lookBack: Map<EntityId, LookBackGrants>,
            discarded: List<EntityId> = emptyList()
        ): ExecutionResult {
            val asked = duplicates.first()
            return decisionHandler.createCardSelectionDecision(
                state = state,
                playerId = asked.playerId,
                sourceId = null,
                sourceName = null,
                prompt = "Choose which ${asked.name} to keep (legend rule)",
                options = asked.legendIds,
                minSelections = 1,
                maxSelections = 1,
                ordered = false,
                phase = DecisionPhase.STATE_BASED,
                useTargetingUI = true,
                answer = LegendRuleContinuation(
                    playerId = asked.playerId,
                    allDuplicates = asked.legendIds,
                    lookBack = lookBack,
                    discarded = discarded,
                    unasked = duplicates.drop(1)
                ),
            )
        }
    }
}
