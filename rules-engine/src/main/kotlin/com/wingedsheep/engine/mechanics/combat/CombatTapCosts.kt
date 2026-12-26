package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.BipartiteMatching
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackedThisCombatComponent
import com.wingedsheep.engine.state.components.combat.BlockedThisCombatComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CantAttackOrBlockUnlessPay

/** Mandatory declaration costs paid by tapping permanents outside the declaration. */
object CombatTapCosts {
    private fun abilities(state: GameState, registry: CardRegistry, predicates: PredicateEvaluator) =
        state.projectedState.combatTapCosts ?: CombatStaticScan.collect(state, registry, predicates) {
            (it as? CantAttackOrBlockUnlessPay)?.takeIf { ability -> ability.tapUndeclared != null }
        }.also { state.projectedState.combatTapCosts = it }

    internal fun taxesBlocks(state: GameState, registry: CardRegistry, predicates: PredicateEvaluator) =
        abilities(state, registry, predicates).any { it.ability.appliesToBlocking }

    /** A null blocker assignment denotes an attack. Each creature pays once even if blocking a band. */
    internal fun requirements(
        state: GameState, registry: CardRegistry, predicates: PredicateEvaluator,
        declared: Set<EntityId>, blockers: Map<EntityId, List<EntityId>>? = null,
    ): List<CombatTapCost> {
        if (declared.isEmpty()) return emptyList()
        val taxes = abilities(state, registry, predicates)
        if (taxes.isEmpty()) return emptyList()
        val projected = state.projectedState
        return buildList {
            for ((holder, _, ability) in taxes) {
                if (blockers == null && !ability.appliesToAttacking) continue
                if (blockers != null && !ability.appliesToBlocking) continue
                val creature = state.getEntity(holder)?.get<AttachedToComponent>()?.targetId ?: holder
                if (creature !in declared) continue
                val player = projected.getController(creature) ?: continue
                val ctx = EffectContext(sourceId = creature, controllerId = player)
                val filter = ability.blockedAttackers
                if (blockers != null && filter != null && blockers[creature].orEmpty().none {
                        predicates.matches(state, projected, it, filter, PredicateContext.fromEffectContext(ctx))
                    }) continue
                val cost = CombatTapCost(creature, player, ability.tapUndeclared ?: continue)
                repeat(predicates.amounts.evaluate(state, ability.amount, ctx, projected).coerceAtLeast(0)) { add(cost) }
            }
        }
    }

    fun canPay(
        state: GameState, registry: CardRegistry, predicates: PredicateEvaluator,
        declared: Set<EntityId>, blockers: Map<EntityId, List<EntityId>>? = null,
    ) = affordable(state, predicates, requirements(state, registry, predicates, declared, blockers), declared)

    // A declared attacker remains ineligible after a control change or removal from combat.
    // This cost has no tap symbol, so summoning sickness doesn't prevent payment.
    private fun eligible(state: GameState, predicates: PredicateEvaluator, cost: CombatTapCost, id: EntityId): Boolean {
        val projected = state.projectedState
        val entity = state.getEntity(id) ?: return false
        return projected.getController(id) == cost.controller && !entity.has<TappedComponent>() &&
            !entity.has<AttackedThisCombatComponent>() && !entity.has<BlockedThisCombatComponent>() &&
            predicates.matches(state, projected, id, cost.filter,
                PredicateContext(controllerId = cost.controller, sourceId = cost.source))
    }

    internal fun affordable(
        state: GameState, predicates: PredicateEvaluator, costs: List<CombatTapCost>, excluded: Set<EntityId>,
    ): Boolean = costs.isEmpty() || BipartiteMatching.canSaturateLeft(
        costs, state.getBattlefield().filterNot { it in excluded }
    ) { cost, id -> eligible(state, predicates, cost, id) }

    private fun options(
        state: GameState, predicates: PredicateEvaluator, costs: List<CombatTapCost>, excluded: Set<EntityId>,
    ): List<EntityId> {
        val cost = costs.first()
        val later = costs.drop(1)
        return state.getBattlefield().filter { id ->
            id !in excluded && eligible(state, predicates, cost, id) && affordable(state, predicates, later, excluded + id)
        }
    }

    /** Price a declaration using the same options as the prompts, so reserved taps cannot also make mana. */
    fun plan(
        state: GameState, registry: CardRegistry, predicates: PredicateEvaluator,
        declared: Set<EntityId>, blockers: Map<EntityId, List<EntityId>>? = null,
        value: (EntityId) -> Double,
    ): Set<EntityId>? {
        val costs = requirements(state, registry, predicates, declared, blockers)
        if (costs.isEmpty()) return emptySet()
        val reserved = mutableSetOf<EntityId>()
        for (index in costs.indices) {
            val choices = options(state, predicates, costs.drop(index), declared + reserved)
            reserved.add(choices.minByOrNull(value) ?: return null)
        }
        return reserved
    }

    internal fun choose(
        state: GameState, predicates: PredicateEvaluator, choice: CombatTapSelectionContinuation,
        events: List<GameEvent> = emptyList(),
    ): ExecutionResult {
        val cost = choice.remaining.first()
        val excluded = (choice.blockers?.keys ?: choice.attackers.keys) +
            choice.enlistments.map { it.enlistedId } + choice.chosen.map { it.permanent }
        val options = options(state, predicates, choice.remaining, excluded)
        val name = nameVisibleToAll(state, cost.source, state.getEntity(cost.source)?.get<CardComponent>()?.name ?: "Creature")
        val verb = if (choice.blockers == null) "attack" else "block"
        if (options.isEmpty()) return ExecutionResult.error(state, "No available permanent to tap to $verb with $name")
        return state.suspendForDecision(
            question = { id -> SelectCardsDecision(
                id = id, playerId = cost.controller,
                prompt = "Tap ${cost.filter.indefiniteArticle} ${cost.filter.description} to $verb with $name",
                context = DecisionContext(sourceId = cost.source, sourceName = name, phase = DecisionPhase.COMBAT),
                options = options, minSelections = 1, maxSelections = 1, useTargetingUI = true,
            ) },
            answer = choice,
            events = events,
        )
    }

    internal fun pay(
        state: GameState, predicates: PredicateEvaluator, payments: List<CombatTapPayment>,
    ): ExecutionResult {
        var paid = state
        val events = mutableListOf<GameEvent>()
        for ((cost, permanent) in payments) {
            if (permanent !in paid.getBattlefield() || !eligible(paid, predicates, cost, permanent)) {
                return ExecutionResult.error(state, "The chosen permanent can no longer pay this combat cost")
            }
            val (next, taps) = tap(paid, permanent, tappedById = cost.controller)
            paid = next
            events.addAll(taps)
        }
        return ExecutionResult.success(paid, events)
    }
}
