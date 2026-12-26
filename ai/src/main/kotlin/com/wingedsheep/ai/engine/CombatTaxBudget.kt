package com.wingedsheep.ai.engine

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.combat.CombatTaxes
import com.wingedsheep.engine.mechanics.combat.CombatTapCosts
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.LifePaymentPurpose
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.EntityId

/**
 * Trims a combat declaration down to what the player can actually pay the tax for — Ghostly Prison,
 * Windborn Muse, Baird, Archangel of Tithes, Whipgrass Entangler.
 *
 * **Why this exists.** A tax is part of the cost of declaring (CR 508.1a / 509.1a), and the engine
 * asks for it *after* the declaration, as a `SelectManaSourcesDecision` the declaring player may
 * decline. Declining is a clean no-op: no attackers, and the step is still waiting for a
 * declaration. So an AI that proposes an attack it cannot pay for, is asked to pay, and declines,
 * lands back in exactly the position it just chose from — and chooses the same attack again, for
 * ever. That livelock is what this fixes: price the plan before proposing it, and propose one that
 * can be paid for.
 *
 * The tax is monotone in the declared set ([CombatTaxes]), so a plan is made affordable by dropping
 * creatures one at a time — cheapest first, so the creatures that survive the trim are the ones
 * worth taxing. Mandatory attackers/blockers are never dropped: leaving one out is its own illegal
 * declaration, and which of the two illegalities the engine complains about is its call, not ours.
 */
object CombatTaxBudget {

    /**
     * [attackers] (creature → defender), reduced until its attack tax is payable.
     *
     * Returns the plan unchanged when there is no tax (the overwhelming majority of combats — one
     * cheap scan of the defender's permanents and no solver run), or when nothing can be dropped.
     */
    fun affordableAttack(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        cardRegistry: CardRegistry?,
        attackers: Map<EntityId, EntityId>,
        mandatory: Set<EntityId> = emptySet(),
    ): Map<EntityId, EntityId> {
        if (cardRegistry == null || attackers.isEmpty()) return attackers
        val predicateEvaluator = PredicateEvaluator(cardRegistry)
        val solver = ManaSolver(cardRegistry, predicateEvaluator)
        fun affordable(plan: Map<EntityId, EntityId>): Boolean {
            val cost = CombatTaxes.attackCosts(state, cardRegistry, plan, projected, predicateEvaluator)
            val reserved = if (!cost.requiresTapping) emptySet() else
                CombatTapCosts.plan(state, cardRegistry, predicateEvaluator, plan.keys) {
                    CombatMath.creatureValue(state, projected, it)
                } ?: return false
            return cost.life.all { (controller, owed) ->
                owed < state.lifeTotal(controller) && state.canPayLife(controller, owed, LifePaymentPurpose.OTHER)
            } && payable(state, playerId, solver, cost.mana, reserved)
        }
        if (affordable(attackers)) return attackers

        var plan = attackers
        for (attackerId in cheapestFirst(state, projected, attackers.keys - mandatory)) {
            plan = plan - attackerId
            if (plan.isEmpty()) return emptyMap()
            if (affordable(plan)) return plan
        }
        return plan
    }

    /**
     * [blockers] (blocker → the attackers it blocks), reduced until its block tax is payable.
     *
     * Blocks are dropped cheapest-blocker-first for the same reason attacks are: with only part of
     * the tax payable, the blocks worth keeping are the ones made by the creatures worth paying for.
     */
    fun affordableBlock(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        cardRegistry: CardRegistry?,
        blockers: Map<EntityId, List<EntityId>>,
        mandatory: Set<EntityId> = emptySet(),
    ): Map<EntityId, List<EntityId>> {
        if (cardRegistry == null) return blockers
        val declared = blockers.filterValues { it.isNotEmpty() }
        if (declared.isEmpty()) return blockers
        val predicateEvaluator = PredicateEvaluator(cardRegistry)
        val solver = ManaSolver(cardRegistry, predicateEvaluator)
        val taxes = CombatTaxes.blockTaxes(state, cardRegistry, projected, predicateEvaluator)
        fun unpaidControllers(plan: Map<EntityId, List<EntityId>>): Set<EntityId> {
            val life = taxes.life(plan)
            return plan.keys.groupBy { projected.getController(it) ?: playerId }.filter { (controller, ownedBlockers) ->
                // Paying the last of one's life for a block (Heat Wave) loses the game it was meant to save.
                val reserved = CombatTapCosts.plan(state, cardRegistry, predicateEvaluator, ownedBlockers.toSet(), plan) {
                    CombatMath.creatureValue(state, projected, it)
                } ?: return@filter true
                val owedLife = life[controller] ?: 0
                (owedLife > 0 && (owedLife >= state.lifeTotal(controller) ||
                    !state.canPayLife(controller, owedLife, LifePaymentPurpose.OTHER))) ||
                    !payable(state, controller, solver, CombatTaxes.genericCost(CombatTaxes.blockTax(
                        state, cardRegistry, plan.filterKeys { it in ownedBlockers }, projected, predicateEvaluator, taxes)), reserved)
            }.keys
        }

        var plan = declared
        var unpaid = unpaidControllers(plan)
        if (unpaid.isEmpty()) return blockers
        while (unpaid.isNotEmpty()) {
            val removable = (plan.keys - mandatory).filterTo(mutableSetOf()) {
                (projected.getController(it) ?: playerId) in unpaid
            }
            val next = cheapestFirst(state, projected, removable).firstOrNull() ?: break
            plan = plan - next
            unpaid = unpaidControllers(plan)
        }
        return plan
    }

    /**
     * Whether [playerId] can cover [tax] right now — generic mana, or Norn's Annex's {W/P} pips, which
     * may each be paid with 2 life instead (the fewest such payments, as auto-pay would make them).
     *
     * Deliberately the *narrower* question than [ManaSolver.canPay]: floating mana first, then the
     * auto-tap solver for what is left, which is exactly what
     * `CombatTaxContinuationResumer.payTax` will do when the prompt comes back. `canPay` would also
     * count Treasures and Springleaf-Drum-style sources, and combat-tax payment refuses both — so
     * trusting it here would leave the AI declaring an attack whose prompt it can only decline,
     * which is the livelock this class exists to prevent.
     */
    private fun payable(
        state: GameState, playerId: EntityId, solver: ManaSolver, tax: ManaCost, reserved: Set<EntityId>,
    ): Boolean {
        if (tax.isEmpty()) return true
        val lifePips = solver.choosePhyrexianLifePayments(state, playerId, tax, excludeSources = reserved, purpose = LifePaymentPurpose.OTHER)
            ?: return false
        val manaPart = tax.withPhyrexianPaidByLife(lifePips) ?: return false
        if (manaPart.isEmpty()) return true
        val pool = state.getEntity(playerId)?.get<ManaPoolComponent>()?.let {
            ManaPool(it.white, it.blue, it.black, it.red, it.green, it.colorless, it.restrictedMana, snowMana = it.snowMana, snowColorless = it.snowColorless)
        } ?: ManaPool()
        val remaining = pool.payPartial(manaPart).remainingCost
        return remaining.isEmpty() || solver.solve(state, playerId, remaining, excludeSources = reserved) != null
    }

    private fun cheapestFirst(
        state: GameState,
        projected: ProjectedState,
        creatures: Set<EntityId>,
    ): List<EntityId> = creatures.sortedBy { CombatMath.creatureValue(state, projected, it) }
}
