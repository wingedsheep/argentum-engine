package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow
import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.engine.core.AttackTaxManaSelectionContinuation
import com.wingedsheep.engine.core.BlockTaxManaSelectionContinuation
import com.wingedsheep.engine.core.DecisionResponse
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ManaSourceOption
import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.mechanics.combat.CombatDefenders
import com.wingedsheep.engine.mechanics.combat.CombatTapCosts
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.CombatTapPayment
import com.wingedsheep.engine.core.CombatTapSelectionContinuation
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.LifePaymentPurpose
import com.wingedsheep.engine.handlers.effects.life.LifePaymentService
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.core.Outcome

/**
 * Resumes attack / block declarations that paused for the player to pick mana sources
 * for a mana tax (Propaganda, Ghostly Prison, Windborn Muse, Collective Restraint,
 * Whipgrass Entangler, and Norn's Annex, whose {W/P} pips may be paid with life).
 *
 * The prompt is a [com.wingedsheep.engine.core.SelectManaSourcesDecision] with the
 * auto-pay suggestion pre-selected, so the default response taps the same lands the
 * old auto-tap path used to — the player can swap selections or cancel before any
 * mana is spent.
 *
 * Branches:
 *  - `autoPay = true` → run the solver and tap its suggested sources, commit declaration.
 *  - manual non-empty selection → tap the chosen sources, commit declaration.
 *  - empty manual selection (`autoPay = false`) → clean no-op, declaration cancelled.
 *
 * Sources requiring a sub-cost (e.g. Springleaf Drum's "tap another creature") aren't
 * supported as combat-tax payment yet; selecting one returns an error.
 */
class CombatTaxContinuationResumer(
    private val services: com.wingedsheep.engine.core.EngineServices
) : ContinuationResumerModule {

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(com.wingedsheep.engine.core.AttackEnlistSelectionContinuation::class) { state, c, response, _ ->
            if (response !is com.wingedsheep.engine.core.CardsSelectedResponse) {
                ExecutionResult.error(state, "Expected enlist card selection")
            } else {
                val chosen = response.selectedCards.map { com.wingedsheep.engine.core.EnlistPayment(c.remaining.first(), it) }
                services.combatManager.attackPhase.chooseEnlist(state, c.attackingPlayer, c.attackers,
                    c.remaining.drop(1), c.chosen + chosen, c.bands, c.rollback)
            }
        },
        resumer(CombatTapSelectionContinuation::class) { state, c, response, _ ->
            resumeCombatTapSelection(state, c, response)
        },
        resumer(AttackTaxManaSelectionContinuation::class) { state, continuation, response, _ ->
            resumeAttackTaxSelection(state, continuation, response)
        },
        resumer(BlockTaxManaSelectionContinuation::class) { state, continuation, response, _ ->
            resumeBlockTaxSelection(state, continuation, response)
        },
        resumer(com.wingedsheep.engine.core.AttackPermanentCostSelectionContinuation::class) { state, continuation, response, _ ->
            resumeAttackPermanentCostSelection(state, continuation, response)
        },
        resumer(com.wingedsheep.engine.core.AttackExertSelectionContinuation::class) { state, continuation, response, _ ->
            resumeAttackExertSelection(state, continuation, response)
        },
    )

    /**
     * Pay one attacker's `CantAttackUnlessPermanentCost` with the chosen permanents — sacrifice
     * them or return them to their owners' hands — then either ask for the next attacker's cost
     * or commit the declaration.
     *
     * The choice is client-supplied, so each pick is re-checked against the same eligible set the
     * prompt offered. A sacrifice reuses `ForceSacrificeExecutor.sacrificePermanents`, so it emits
     * `PermanentsSacrificedEvent`, snapshots the sacrificed permanents' characteristics, and lets
     * dies/sacrifice triggers fire; a return moves them together through the zone-transition
     * service, which emits their zone-change events — a hand-rolled zone move here would silently
     * skip all of that.
     */
    private fun resumeAttackPermanentCostSelection(
        state: GameState,
        continuation: com.wingedsheep.engine.core.AttackPermanentCostSelectionContinuation,
        response: DecisionResponse,
    ): ExecutionResult {
        if (response !is com.wingedsheep.engine.core.CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for attack cost")
        }
        val chosen = response.selectedCards.distinct()
        if (chosen.size != continuation.count) {
            return ExecutionResult.error(
                state,
                "Must choose exactly ${continuation.count} permanents to attack"
            )
        }
        val requirement = continuation.requirement ?: com.wingedsheep.engine.mechanics.combat.AttackPermanentCosts.requirementFor(
            state, continuation.payingAttacker, services.cardRegistry, services.predicateEvaluator
        ) ?: return ExecutionResult.error(state, "Attacker no longer has an attack cost")
        val payable = com.wingedsheep.engine.mechanics.combat.AttackPermanentCosts.payableOptions(
            state, continuation.attackingPlayer, continuation.payingAttacker, requirement,
            continuation.count, continuation.remaining, services.cardRegistry, services.predicateEvaluator
        ).toSet()
        if (!payable.containsAll(chosen)) {
            return ExecutionResult.error(state, "Chosen permanents can't pay this attack cost")
        }

        val paidResult = when (requirement.action) {
            com.wingedsheep.sdk.scripting.AttackPermanentCostAction.SACRIFICE ->
                com.wingedsheep.engine.handlers.effects.zones.ForceSacrificeExecutor(services.zones, dynamicAmountEvaluator = services.dynamicAmountEvaluator)
                    .sacrificePermanents(state, continuation.attackingPlayer, chosen)
                    .toExecutionResult()
            com.wingedsheep.sdk.scripting.AttackPermanentCostAction.RETURN_TO_HAND -> {
                val moved = services.zones.moveToZoneBatch(state, chosen, com.wingedsheep.sdk.core.Zone.HAND)
                ExecutionResult.success(moved.state, moved.events)
            }
        }
        if (paidResult.outcome !is Outcome.Done) return paidResult
        // Each pick was payable on its own; a multi-permanent pick could still jointly take what a
        // later cost needs. Refuse it so the player picks again rather than meeting an empty prompt.
        if (!com.wingedsheep.engine.mechanics.combat.AttackPermanentCosts.remainingAffordable(
                paidResult.state, continuation.attackingPlayer, continuation.remaining,
                services.cardRegistry, services.predicateEvaluator
            )
        ) {
            return ExecutionResult.error(state, "That choice leaves another attacker's cost unpayable")
        }
        // A declared attacker paid away as the cost (an enchantment creature returned, a creature
        // sacrificed) is no longer on the battlefield, so it doesn't become an attacking creature
        // (CR 508.1k): drop it from the declaration and its band.
        val battlefield = paidResult.state.getBattlefield().toSet()
        val attackers = continuation.attackers.filterKeys { it in battlefield }
        val bands = continuation.bands.map { band -> band.filterTo(mutableSetOf()) { it in battlefield } }
            .filter { it.size > 1 }

        val next = continuation.remaining.firstOrNull()
        if (next != null) {
            return services.combatManager.attackPhase.pauseForNextAttackPermanentCost(
                state = paidResult.state,
                attackingPlayer = continuation.attackingPlayer,
                attackers = attackers,
                payingAttacker = next.attackerId,
                fixedRequirement = next.requirement,
                count = next.count,
                remaining = continuation.remaining.drop(1),
                bands = bands,
                carryEvents = paidResult.events.toList(),
            )
        }

        return services.combatManager.attackPhase.commitAttackDeclaration(
            state = paidResult.state,
            attackingPlayer = continuation.attackingPlayer,
            attackers = attackers,
            projected = paidResult.state.projectedState,
            taxEvents = paidResult.events.toList(),
            bands = bands,
        )
    }

    /** Commit the declaration with the attackers the player chose to exert (CR 701.43d). */
    private fun resumeAttackExertSelection(
        state: GameState,
        continuation: com.wingedsheep.engine.core.AttackExertSelectionContinuation,
        response: DecisionResponse,
    ): ExecutionResult {
        if (response !is com.wingedsheep.engine.core.CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for exert")
        }
        // The decision's own validation already rejects anything outside the offered attackers.
        val chosen = response.selectedCards.toSet()
        return services.combatManager.attackPhase.finishAttackDeclaration(
            state = state,
            attackingPlayer = continuation.attackingPlayer,
            attackers = continuation.attackers,
            projected = state.projectedState,
            taxEvents = emptyList(),
            bands = continuation.bands,
            exerted = chosen,
        )
    }

    private fun resumeCombatTapSelection(
        state: GameState, choice: CombatTapSelectionContinuation, response: DecisionResponse,
    ): ExecutionResult {
        // DecisionValidators has already checked that the answer is one of the offered options.
        val selected = (response as? CardsSelectedResponse)?.selectedCards?.singleOrNull()
            ?: return ExecutionResult.error(state, "Choose one permanent to tap")
        val payments = choice.chosen + CombatTapPayment(choice.remaining.first(), selected)
        if (choice.remaining.size > 1) {
            return CombatTapCosts.choose(state, services.predicateEvaluator,
                choice.copy(remaining = choice.remaining.drop(1), chosen = payments))
        }
        val blockers = choice.blockers
        if (blockers == null) {
            return services.combatManager.attackPhase.beginAttackPayments(
                state, choice.player, choice.attackers, choice.enlistments, choice.bands, choice.rollback, tapPayments = payments
            )
        }
        val declared = services.combatManager.blockPhase.beginBlockPayments(state, choice.player, blockers, payments)
        return finishBlockDeclaration(declared)
    }

    private fun resumeAttackTaxSelection(
        state: GameState,
        continuation: AttackTaxManaSelectionContinuation,
        response: DecisionResponse,
    ): ExecutionResult {
        if (response !is ManaSourcesSelectedResponse) {
            return ExecutionResult.error(state, "Expected mana sources selected response for attack tax")
        }
        if (response.isDecline(floatingCovers(state, continuation.attackingPlayer, continuation.manaCost))) {
            // Decline: no mana tapped, no AttackingComponent applied. Drop back into
            // DECLARE_ATTACKERS as a clean no-op (no error banner).
            val restored = continuation.rollback?.restore(state) ?: state
            return ExecutionResult.success(restored, listOf(com.wingedsheep.engine.core.AttackDeclarationCancelledEvent(continuation.attackingPlayer)))
        }

        val paid = payTax(state, continuation.attackingPlayer, continuation.manaCost, continuation.availableSources, response,
            continuation.enlistments.mapTo(mutableSetOf()) { it.enlistedId } + continuation.tapPayments.map { it.permanent })
            ?: return ExecutionResult.error(state, "Cannot pay attack tax of ${continuation.manaCost}")

        return services.combatManager.attackPhase.payEnlistAndContinue(
            state = paid.state,
            attackingPlayer = continuation.attackingPlayer,
            attackers = continuation.attackers,
            enlistments = continuation.enlistments,
            taxEvents = paid.events,
            lifePayments = continuation.lifePayments,
            tapPayments = continuation.tapPayments,
            bands = continuation.bands,
        )
    }

    private fun resumeBlockTaxSelection(
        state: GameState,
        continuation: BlockTaxManaSelectionContinuation,
        response: DecisionResponse,
    ): ExecutionResult {
        if (response !is ManaSourcesSelectedResponse) {
            return ExecutionResult.error(state, "Expected mana sources selected response for block tax")
        }
        if (response.isDecline(floatingCovers(state, continuation.payingPlayer, continuation.manaCost))) {
            return ExecutionResult.success(state.withPriority(continuation.blockingPlayer))
        }

        val selections = continuation.selections + com.wingedsheep.engine.core.BlockTaxSelection(
            continuation.payingPlayer, continuation.manaCost, continuation.availableSources, response)
        // Simulate the selected payments together, without exposing a partially paid declaration.
        // Explicit mana abilities used inside the window remain in `state` if the team cancels.
        var paidState = state
        val events = mutableListOf<GameEvent>()
        for (selection in selections) {
            if (!selection.response.autoPay &&
                !floatingCovers(paidState, selection.playerId, selection.manaCost)) {
                val currentSources = services.manaSolver.findAvailableManaSources(paidState, selection.playerId)
                    .mapTo(mutableSetOf()) { it.entityId }
                if (selection.response.selectedSources.distinct().size != selection.response.selectedSources.size ||
                    selection.response.selectedSources.any { it !in currentSources }) {
                    return ExecutionResult.error(state, "Selected block-tax mana source is no longer available")
                }
            }
            val paid = payTax(paidState, selection.playerId, selection.manaCost,
                selection.availableSources, selection.response, continuation.tapPayments.mapTo(mutableSetOf()) { it.permanent })
                ?: return ExecutionResult.error(state, "Cannot pay block tax of ${selection.manaCost}")
            paidState = paid.state
            events.addAll(paid.events)
        }
        if (continuation.remainingTaxes.isNotEmpty()) {
            return services.combatManager.blockPhase.pauseForBlockTaxConfirmation(
                state, continuation.blockingPlayer, continuation.blockers,
                continuation.remainingTaxes, selections, continuation.tapPayments)
        }
        val declared = services.combatManager.blockPhase.commitBlockDeclaration(
            state = paidState,
            blockingPlayer = continuation.blockingPlayer,
            blockers = continuation.blockers,
            taxEvents = events,
            tapPayments = continuation.tapPayments,
        )
        return finishBlockDeclaration(declared)
    }

    private fun finishBlockDeclaration(declared: ExecutionResult): ExecutionResult {
        if (declared.error != null || declared.pendingDecision != null) return declared
        return ExecutionResult.success(CombatDefenders.handOnAfterBlockDeclaration(declared.state), declared.events)
    }

    private data class TaxPayment(val state: GameState, val events: List<GameEvent>)

    private fun payTax(
        state: GameState,
        playerId: EntityId,
        manaCost: ManaCost,
        availableSources: List<ManaSourceOption>,
        response: ManaSourcesSelectedResponse,
        reserved: Set<EntityId> = emptySet(),
    ): TaxPayment? {
        var currentState = state
        val events = mutableListOf<GameEvent>()

        // Phyrexian pips paid with 2 life each (CR 107.4f) — Norn's Annex's {W/P} per attacker. The
        // player names them; auto-pay spends the fewest that leave the rest payable with mana. An
        // attack tax is not a spell or an ability, so only a total ban on paying life reaches it.
        val lifePips = if (response.autoPay) {
            services.manaSolver.choosePhyrexianLifePayments(
                state, playerId, manaCost, excludeSources = reserved, purpose = LifePaymentPurpose.OTHER,
            ) ?: return null
        } else response.phyrexianLifePayments
        val manaOwed = if (lifePips.isEmpty()) manaCost else {
            val reduced = manaCost.withPhyrexianPaidByLife(lifePips) ?: return null
            val life = lifePips.size * 2
            if (!state.canPayLife(playerId, life, LifePaymentPurpose.OTHER)) return null
            val (paidState, lifeEvents) = LifePaymentService.pay(services.zones, state, playerId, life) ?: return null
            currentState = paidState
            events.addAll(lifeEvents)
            reduced
        }

        // Use the ordinary payment window so the preview, chosen taps and auto-pay agree on
        // how much mana each land makes. Keep enlistment reservations and combat's sub-cost limits.
        val floated = ManaPaymentWindow.floatSelectedMana(
            services.zones, currentState, playerId, manaOwed, response,
            availableSources.filterNot { it.requiresSacrifice || it.requiresTappingAnotherPermanent },
            services, excludeSources = reserved
        )
        if (!floated.paid) return null
        currentState = floated.state
        events.addAll(floated.events)

        val playerEntity = currentState.getEntity(playerId) ?: return null
        val poolComponent = playerEntity.get<ManaPoolComponent>() ?: return null
        val pool = ManaPool(
            poolComponent.white, poolComponent.blue, poolComponent.black,
            poolComponent.red, poolComponent.green, poolComponent.colorless,
            restrictedMana = poolComponent.restrictedMana,
            snowMana = poolComponent.snowMana,
            manaUnits = poolComponent.manaUnits,
            snowColorless = poolComponent.snowColorless
        ).withSpendingColors(currentState, playerId)

        val newPool = pool.pay(manaOwed) ?: return null
        currentState = currentState.updateEntity(playerId) { container ->
            container.with(
                ManaPoolComponent(
                    white = newPool.white, blue = newPool.blue, black = newPool.black,
                    red = newPool.red, green = newPool.green, colorless = newPool.colorless,
                    restrictedMana = newPool.restrictedMana,
                    snowMana = newPool.snowMana,
                    manaUnits = newPool.manaUnits,
                    snowColorless = newPool.snowColorless
                )
            )
        }
        return TaxPayment(currentState, events)
    }

    /**
     * Whether [playerId]'s floating mana already covers [cost] — see
     * [ManaSourcesSelectedResponse.isDecline]. A player who taps their own sources during the
     * payment window (CR 605.3a) confirms with an empty selection, which must not read as a refusal.
     */
    private fun floatingCovers(state: GameState, playerId: EntityId, cost: ManaCost): Boolean =
        com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow.floatingManaCovers(state, playerId, cost)
}
