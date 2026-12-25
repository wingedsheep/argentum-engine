package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.engine.core.AnswerContinuation
import com.wingedsheep.engine.core.AttackTaxManaSelectionContinuation
import com.wingedsheep.engine.core.ManaActionPaymentContinuation
import com.wingedsheep.engine.core.MayPayManaSelectionContinuation
import com.wingedsheep.engine.handlers.effects.mana.ManaProvenanceTracker
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.core.restoreSuspension
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.ManaSourceOption
import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.PermanentsSacrificedEvent
import com.wingedsheep.engine.core.TappedEvent
import com.wingedsheep.engine.core.ReopenManaPaymentDecisionContinuation
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/**
 * CR 605.3a — "A player may activate an activated mana ability whenever they have priority,
 * **whenever they are casting a spell or activating an ability that requires a mana payment, or
 * whenever a rule or effect asks for a mana payment**, even if it's in the middle of casting or
 * resolving a spell or activating or resolving an ability."
 *
 * A [SelectManaSourcesDecision] is exactly that third clause: the engine has stopped the game to
 * ask one player for mana (ward, "you may pay {B}", a pay-to-attack tax, a draw replacement, …).
 * While it is open, that player holds no priority, so the ordinary `priorityPlayerId` gate in
 * `ActivateAbilityHandler` would reject every mana ability — leaving the pre-computed
 * [SelectManaSourcesDecision.availableSources] menu as the only way to produce mana. That menu is
 * deliberately narrow: [ManaSolver.findAvailableManaSources] only models `{T}`-shaped abilities, so
 * anything with a discard/Forage/sacrifice-something-else sub-cost, or a cost with no `{T}` at all
 * (Ashnod's Altar), was simply unreachable during a payment.
 *
 * This object is the single definition of "a mana payment is being asked for right now". Both the
 * engine's authority check (`ActivateAbilityHandler.validate`) and the server's offer
 * (`GameSession.getLegalActions`) read it, so the two can't drift.
 *
 * Activating a mana ability inside the window must leave the window itself untouched: the mana goes
 * to the pool, the decision is re-raised (refreshed — see [refresh]), and the player pays with the
 * floating mana when they confirm. Every payment resumer already spends the pool before tapping
 * anything, so no resumer needed to change.
 */
object ManaPaymentWindow {

    /**
     * The open mana-payment decision [playerId] is being asked to pay, or `null` if the game isn't
     * currently asking them for mana.
     *
     * [actorId] is the seat submitting the action, which may be driving another player's turn
     * (Mindslaver-style control). The window belongs to the *paying* player; the actor only needs
     * to be whoever currently drives them.
     */
    fun openFor(state: GameState, actorId: EntityId): SelectManaSourcesDecision? {
        val decision = state.pendingDecision as? SelectManaSourcesDecision ?: return null
        return decision.takeIf { state.actorFor(it.playerId) == actorId }
    }

    /**
     * The zones other than the battlefield whose cards can carry a mana ability that functions there
     * (CR 113.6m; still mana abilities, CR 605.1a): the hand (Simian Spirit Guide's "Exile this card from your hand") and the
     * graveyard (Jack-o'-Lantern's "Exile this card from your graveyard"). Both spend the card, so
     * auto-pay never activates them; the player does, at priority or inside this window.
     */
    val OFF_BATTLEFIELD_MANA_ZONES: List<Zone> = listOf(Zone.HAND, Zone.GRAVEYARD)

    /**
     * Whether [playerId] can produce mana that auto-pay deliberately never spends: a life-funded
     * mana action (Channel) or a mana ability that functions from the hand or graveyard (Simian
     * Spirit Guide, Jack-o'-Lantern — CR 113.6m, its cost spends the card). A cast or activation
     * auto-pay can't cover then opens this window instead of failing, so the player produces that
     * mana themselves (CR 605.3a).
     */
    fun hasManualOnlyMana(state: GameState, playerId: EntityId, cardRegistry: CardRegistry): Boolean =
        state.playerActionPermissions.any {
            it.playerId == playerId && it.action.timing == com.wingedsheep.sdk.scripting.effects.PlayerActionTiming.ManaAbility
        } || OFF_BATTLEFIELD_MANA_ZONES.any { zone ->
            state.getZone(ZoneKey(playerId, zone)).any { cardId ->
                if (state.projectedState.hasLostAbilitiesInGraveyard(cardId)) return@any false
                val card = state.getEntity(cardId)?.get<CardComponent>() ?: return@any false
                cardRegistry.getCard(card.cardDefinitionId)?.script?.activatedAbilities
                    ?.any { it.isManaAbility && it.activateFromZone == zone } == true
            }
        }

    /**
     * Builds a mana-payment window for [cost] — the source menu, the auto-pay suggestion, and the
     * decision itself, inside the fresh-suspension question factory; [floatSelectedMana] applies whatever the player submits.
     *
     * Sources whose every mana ability costs mana of its own are left out too: see [withoutManaCosts].
     *
     * Sources carrying a secondary tap sub-cost (Springleaf Drum) are left out. Resolving those
     * needs a nested "which permanent do you tap?" prompt, which only the ward resumer implements —
     * and since CR 605.3a now lets the player activate any mana ability while the window is open,
     * leaving them off the menu costs nothing: the player taps the Drum themselves and the mana is
     * waiting in their pool.
     */
    fun buildDecision(
        state: GameState,
        playerId: EntityId,
        cost: com.wingedsheep.sdk.core.ManaCost,
        decisionId: String,
        prompt: String,
        context: com.wingedsheep.engine.core.DecisionContext,
        canDecline: Boolean,
        manaSolver: ManaSolver,
        excludeSources: Set<EntityId> = emptySet(),
        spellContext: SpellPaymentContext? = null,
        /** Colors the suggestion pays generic mana with first ([rewardingVariants]). */
        rewardedColors: Set<Color> = emptySet(),
    ): SelectManaSourcesDecision {
        val solver = manaSolver
        val options = solver.findAvailableManaSources(state, playerId, spellContext)
            .filter { it.tapPermanentsSubCost == null && it.entityId !in excludeSources &&
                (spellContext == null || it.restriction?.isSatisfiedBy(spellContext) != false) }
            .pickOptions()
        val suggestion = suggest(solver, state, playerId, remainingAfterFloating(state, playerId, cost, spellContext), options,
            PaymentTerms(spellContext, rewardedColors, excludeSources))

        return SelectManaSourcesDecision(
            id = decisionId,
            playerId = playerId,
            prompt = prompt,
            context = context,
            availableSources = options,
            requiredCost = cost.toString(),
            autoPaySuggestion = suggestion.sources,
            canDecline = canDecline,
            autoPaySucceeds = suggestion.autoPays,
        )
    }

    /** What a payment is for, as far as choosing its mana goes. */
    private class PaymentTerms(
        val context: SpellPaymentContext? = null,
        val rewardedColors: Set<Color> = emptySet(),
        val excludeSources: Set<EntityId> = emptySet(),
    )

    /** The terms an open window was built with, read back from the [answer] it waits for. */
    private fun termsOf(answer: AnswerContinuation): PaymentTerms = when (answer) {
        is MayPayManaSelectionContinuation -> PaymentTerms(
            SpellPaymentContext.forResolutionCost(answer.manaCost, answer.cumulativeUpkeep), answer.rewardedColors)
        is ManaActionPaymentContinuation -> PaymentTerms(answer.paymentContext, excludeSources = answer.excludedSources)
        is AttackTaxManaSelectionContinuation -> PaymentTerms(excludeSources = answer.enlistments.mapTo(mutableSetOf()) { it.enlistedId })
        else -> PaymentTerms()
    }

    private class Suggestion(val sources: List<EntityId>, val autoPays: Boolean)

    /**
     * The sources to preselect for [owed], and whether auto-pay can pay it. Where auto-pay would use a
     * source that can't be picked (a Signet, with its own {1}), sources that can are suggested if they suffice.
     */
    private fun suggest(
        solver: ManaSolver, state: GameState, playerId: EntityId, owed: ManaCost, options: List<ManaSourceOption>, terms: PaymentTerms,
    ): Suggestion {
        if (owed.isEmpty()) return Suggestion(emptyList(), autoPays = true)
        fun solve(exclude: Set<EntityId>) =
            solver.solveRewarding(state, playerId, owed, terms.context, terms.rewardedColors, exclude)?.sources?.map { it.entityId }
        val auto = solve(terms.excludeSources) ?: return Suggestion(emptyList(), autoPays = false)
        val offered = options.mapTo(mutableSetOf()) { it.entityId }
        val unpickable = auto.filterTo(mutableSetOf()) { it !in offered }
        if (unpickable.isEmpty()) return Suggestion(auto, autoPays = true)
        val others = solver.findAvailableManaSources(state, playerId, terms.context).map { it.entityId }.filter { it !in offered }
        return Suggestion(solve(terms.excludeSources + others) ?: (auto - unpickable), autoPays = true)
    }

    /** Outcome of applying a [ManaSourcesSelectedResponse] to a window opened by [buildDecision]. */
    /**
     * Whether [response] names sources by hand. When those come up short it is a mistake to correct,
     * so the payment is refused and the question stands; only declining, or an automatic payment
     * that can't be made, counts as not paying.
     */
    fun isHandPicked(response: com.wingedsheep.engine.core.ManaSourcesSelectedResponse): Boolean =
        response.selectedSources.isNotEmpty() && !response.autoPay && !response.declined

    data class FloatResult(
        val state: GameState,
        val events: List<GameEvent>,
        /** False when the player refused, or the submission couldn't produce the mana. */
        val paid: Boolean
    )

    /**
     * Taps (or sacrifices) whatever the player submitted and puts the mana in their pool, leaving
     * the caller's own payment code to spend it. Floating mana the player already had — including
     * anything they made with a mana ability inside the window — is left alone and counts toward
     * the cost.
     *
     * Returns `paid = false` for a refusal, or when the submission doesn't add up; the caller runs
     * its "didn't pay" branch either way.
     */
    fun floatSelectedMana(
        zones: ZoneTransitionService,
        state: GameState,
        playerId: EntityId,
        cost: com.wingedsheep.sdk.core.ManaCost,
        response: ManaSourcesSelectedResponse,
        availableSources: List<ManaSourceOption>,
        services: com.wingedsheep.engine.core.EngineServices,
        excludeSources: Set<EntityId> = emptySet(),
        spellContext: SpellPaymentContext? = null,
    ): FloatResult {
        val remaining = remainingAfterFloating(state, playerId, cost, spellContext)
        if (response.isDecline(remaining.isEmpty())) return FloatResult(state, emptyList(), paid = false)
        if (remaining.isEmpty()) return FloatResult(state, emptyList(), paid = true)

        val (current, events) = if (response.autoPay) {
            floatAutoPayment(services, state, playerId, remaining, excludeSources, spellContext)
        } else {
            PickedManaSources(services, state, playerId, remaining, spellContext)
                .tap(response.selectedSources, availableSources.filter { it.entityId !in excludeSources })
        } ?: return FloatResult(state, emptyList(), paid = false)
        return FloatResult(current, events, paid = true)
    }

    /** Taps what auto-pay picks for [cost] and floats what it makes; null when auto-pay can't pay it. */
    private fun floatAutoPayment(
        services: com.wingedsheep.engine.core.EngineServices,
        state: GameState,
        playerId: EntityId,
        cost: ManaCost,
        excludeSources: Set<EntityId>,
        spellContext: SpellPaymentContext?,
    ): Pair<GameState, List<GameEvent>>? {
        val solution = services.manaSolver.solve(state, playerId, cost, excludeSources = excludeSources, spellContext = spellContext)
            ?: return null
        val made = ManaMade()
        for ((sourceId, production) in solution.manaProduced) {
            val source = solution.sources.firstOrNull { it.entityId == sourceId }
            val restriction = production.color?.let { source?.colorRestrictions?.get(it) } ?: source?.restriction
            val tag = ManaProvenanceTracker.sourceTag(state, sourceId)
            made.add(production.color, if (production.color != null) production.amount else production.colorless, restriction, tag, production.snow)
            // The other colors of a "two mana of different colors" tap.
            for ((extra, amount) in production.extraColors) made.add(extra, amount, restriction, tag)
        }
        made.pool = made.pool.withTapBonuses(solution, cost, spellContext)
        for (spent in solution.activationCostMana) {
            val source = spent.sourceId?.takeIf { it in solution.manaProduced } ?: continue
            made.units.remove(ManaUnit(if (spent.colorless) null else spent.color, ManaProvenanceTracker.sourceTag(state, source)))
        }
        val (tapped, events) = services.manaAbilitySideEffectExecutor.tapSourcesWithSideEffects(state, solution, playerId)
        return made.addTo(tapped, playerId) to events
    }

    /**
     * Pays a selected source's activation cost: a `{T}, Sacrifice this` source (a Treasure) is
     * sacrificed, everything else is tapped. A [com.wingedsheep.engine.core.TappedEvent] fires
     * either way so "becomes tapped" triggers see the tap sub-cost.
     */
    internal fun tapOrSacrifice(
        services: com.wingedsheep.engine.core.EngineServices,
        state: GameState,
        source: ManaSourceOption,
        fallbackControllerId: EntityId,
        production: ManaProduction,
    ): Pair<GameState, List<GameEvent>> {
        val sourceId = source.entityId
        if (!source.requiresSacrifice) {
            return services.manaAbilitySideEffectExecutor.tapForManaPayingLife(state, sourceId, fallbackControllerId, production)
        }
        val controller = state.getEntity(sourceId)
            ?.get<com.wingedsheep.engine.state.components.identity.ControllerComponent>()?.playerId
            ?: fallbackControllerId
        val events = mutableListOf<GameEvent>(
            com.wingedsheep.engine.core.TappedEvent(
                sourceId,
                source.name,
                firstThisTurn = com.wingedsheep.engine.core.isFirstTapThisTurn(state, sourceId)
            )
        )
        val preState = com.wingedsheep.engine.handlers.effects.ZoneTransitionService
            .trackPermanentSacrifice(state, listOf(sourceId), controller)
        val transition = services.zones.moveToZone(preState, sourceId, com.wingedsheep.sdk.core.Zone.GRAVEYARD)
        events.add(com.wingedsheep.engine.core.PermanentsSacrificedEvent(controller, listOf(sourceId)))
        events.addAll(transition.events)
        com.wingedsheep.engine.core.permanentTappedForManaEvent(
            transition.state, sourceId, fallbackControllerId,
            production.producedColors
        )?.let(events::add)
        return transition.state to events
    }

    /** [cost] minus [playerId]'s floating mana. */
    private fun remainingAfterFloating(
        state: GameState,
        playerId: EntityId,
        cost: com.wingedsheep.sdk.core.ManaCost,
        spellContext: SpellPaymentContext? = null,
    ): com.wingedsheep.sdk.core.ManaCost {
        return state.floatingMana(playerId).payPartial(cost, spellContext).remainingCost
    }

    /**
     * Sets the window aside so a mana ability can resolve against a decision-free state, and
     * queues its restoration.
     *
     * The [ReopenManaPaymentDecisionContinuation] holds the complete payment suspension, so if the mana ability raises a decision of its own (choosing a
     * color for Birds of Paradise, a Fertile Ground tap bonus) that decision nests on top and the
     * window is re-raised only once the ability has fully resolved.
     */
    fun suspend(state: GameState, decision: SelectManaSourcesDecision): GameState {
        val (frame, popped) = state.popContinuation()
        check(frame is Suspension && frame.question == decision) {
            "Mana window must own the active suspension"
        }
        return popped.pushContinuation(ReopenManaPaymentDecisionContinuation(frame))
    }

    /**
     * Re-raises the window that [suspend] set aside, popping its continuation frame.
     *
     * Returns `null` when the frame isn't on top — the mana ability paused for a nested decision,
     * so the frame stays put and the auto-resumer will re-raise the window later.
     */
    fun resumeIfPending(
        state: GameState,
        events: List<GameEvent>,
        manaSolver: ManaSolver
    ): ExecutionResult? {
        val frame = state.peekContinuation() as? ReopenManaPaymentDecisionContinuation ?: return null
        val (_, popped) = state.popContinuation()
        return reopen(popped, frame.suspension, events, manaSolver)
    }

    /** Restores the same suspension, with its question refreshed against the current board. */
    fun reopen(
        state: GameState,
        suspension: Suspension,
        events: List<GameEvent>,
        manaSolver: ManaSolver
    ): ExecutionResult {
        val decision = suspension.question as SelectManaSourcesDecision
        val refreshed = refresh(state, decision, manaSolver, termsOf(suspension.answer))
        return ExecutionResult.propagatePause(
            state.restoreSuspension(suspension.copy(question = refreshed)), events
        )
    }

    /**
     * Recomputes the menu against the current board so a source the player just tapped by hand
     * stops being offered, and the auto-pay suggestion covers only what the floating mana doesn't.
     *
     * The refreshed [SelectManaSourcesDecision.availableSources] is always a subset of the original
     * — activating a mana ability consumes sources, it never creates them — which matters because
     * the payment continuation still validates the player's final submission against the list it
     * captured when the window first opened.
     */
    private fun refresh(
        state: GameState,
        decision: SelectManaSourcesDecision,
        manaSolver: ManaSolver,
        terms: PaymentTerms,
    ): SelectManaSourcesDecision {
        val solver = manaSolver
        val stillAvailable = solver.findAvailableManaSources(state, decision.playerId, terms.context)
            .mapTo(mutableSetOf()) { it.entityId }

        // Keep the original entries (the continuation validates against those) but drop the ones
        // the board no longer offers.
        val availableSources = decision.availableSources.filter { it.entityId in stillAvailable }

        val remaining = remainingCost(state, decision, terms.context)
        // A life-payable prompt (Norn's Annex) re-splits its Phyrexian pips between life and mana
        // for what is still owed, so the refreshed suggestion never offers both for one pip.
        val suggestedLife = if (decision.phyrexianLifePayable && remaining != null && !remaining.isEmpty()) {
            solver.choosePhyrexianLifePayments(
                state, decision.playerId, remaining, purpose = com.wingedsheep.engine.state.LifePaymentPurpose.OTHER,
            ).orEmpty()
        } else emptyList()
        val manaOwed = remaining?.withPhyrexianPaidByLife(suggestedLife) ?: remaining
        val suggestion = if (manaOwed == null) Suggestion(emptyList(), autoPays = false)
            else suggest(solver, state, decision.playerId, manaOwed, availableSources, terms)

        return decision.copy(
            availableSources = availableSources,
            autoPaySuggestion = suggestion.sources,
            autoPaySucceeds = suggestion.autoPays,
            suggestedPhyrexianLifePayments = if (decision.phyrexianLifePayable) suggestedLife else decision.suggestedPhyrexianLifePayments,
        )
    }

    /**
     * Whether [playerId]'s floating mana already covers [cost] in full.
     *
     * Payment resumers use this to tell "I refuse to pay" apart from "I already floated the mana
     * myself" — both submit an empty source selection.
     */
    fun floatingManaCovers(
        state: GameState,
        playerId: EntityId,
        cost: com.wingedsheep.sdk.core.ManaCost,
        /** The payment being made; restricted floating mana counts only where it admits it. */
        spellContext: SpellPaymentContext? = null,
    ): Boolean {
        return remainingAfterFloating(state, playerId, cost, spellContext).isEmpty()
    }

    /** [SelectManaSourcesDecision.requiredCost] minus what the player already has floating. */
    private fun remainingCost(
        state: GameState,
        decision: SelectManaSourcesDecision,
        spellContext: SpellPaymentContext?,
    ): ManaCost? = runCatching { ManaCost.parse(decision.requiredCost) }.getOrNull()
        ?.let { remainingAfterFloating(state, decision.playerId, it, spellContext) }
}
