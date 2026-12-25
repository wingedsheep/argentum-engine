package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.engine.state.components.player.ManaSourceTag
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
 * Selecting a source by id pays no mana to activate it. Leave paid modes to explicit activation
 * inside the window (CR 605.3a) or auto-pay, keeping any free mode of the same permanent.
 * The preview includes guaranteed same-type copies. Payment credits the actual tap and its
 * triggered mana separately.
 */
internal fun ManaSource.directTapOption(): ManaSourceOption? {
    val colors = producesColors - colorActivationManaCost.keys
    val colorless = producesColorless && (!hasComposite || compositePrimaryColor != null || compositeActivationCost == 0)
    if (colors.isEmpty() && !colorless) return null
    val amount = colors.maxOfOrNull { amountFor(it) } ?: amountFor(null)
    val mixed = (hasComposite && compositeActivationCost == 0) || differentColors
    val copies = if (mixed || tapPermanentsSubCost != null) 0 else mirrorManaPerTap
    return ManaSourceOption(
        entityId = entityId,
        name = name,
        producesColors = colors,
        producesColorless = colorless,
        requiresSacrifice = requiresSacrifice,
        requiresTappingAnotherPermanent = tapPermanentsSubCost != null,
        manaAmount = amount + copies
    )
}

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
    ): SelectManaSourcesDecision {
        val solver = manaSolver
        val options = solver.findAvailableManaSources(state, playerId, spellContext)
            .filter { it.tapPermanentsSubCost == null && it.entityId !in excludeSources &&
                (spellContext == null || it.restriction?.isSatisfiedBy(spellContext) != false) }
            .mapNotNull { it.directTapOption() }
        val remaining = remainingAfterFloating(state, playerId, cost, spellContext)
        val suggestion = if (remaining.isEmpty()) emptyList()
            else solver.solve(state, playerId, remaining, excludeSources = excludeSources, spellContext = spellContext)?.sources?.map { it.entityId }.orEmpty()

        return SelectManaSourcesDecision(
            id = decisionId,
            playerId = playerId,
            prompt = prompt,
            context = context,
            availableSources = options,
            requiredCost = cost.toString(),
            autoPaySuggestion = suggestion.filter { id -> options.any { it.entityId == id } },
            canDecline = canDecline
        )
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

        var current = state
        val events = mutableListOf<GameEvent>()
        var produced = ManaPool()
        // What produced each floated unit, snapshotted before the source is tapped or sacrificed,
        // so the floated mana remembers its source like mana from an activated ability does
        // ("mana from a Treasure", "spend only mana produced by Treasures").
        val unitTags = mutableListOf<ManaUnit>()
        val restrictedTags = mutableListOf<ManaSourceTag>()
        fun record(tag: ManaSourceTag, color: Color?, amount: Int, restricted: Boolean) {
            if (restricted) repeat(amount) { restrictedTags.add(tag) }
            else repeat(amount) { unitTags.add(ManaUnit(color, tag)) }
        }

        if (response.autoPay) {
            val solution = services.manaSolver.solve(current, playerId, remaining, excludeSources = excludeSources, spellContext = spellContext)
                ?: return FloatResult(state, emptyList(), paid = false)
            val tags = solution.manaProduced.keys.associateWith { ManaProvenanceTracker.sourceTag(current, it) }
            val (afterTaps, tapEvents) = services.manaAbilitySideEffectExecutor
                .tapSourcesWithSideEffects(current, solution, playerId)
            current = afterTaps
            events.addAll(tapEvents)
            for ((sourceId, p) in solution.manaProduced) {
                val source = solution.sources.firstOrNull { it.entityId == sourceId }
                val restriction = p.color?.let { source?.colorRestrictions?.get(it) } ?: source?.restriction
                val amount = if (p.color != null) p.amount else p.colorless
                produced = if (restriction != null) produced.addRestricted(p.color, amount, restriction)
                    else produced.addProduction(p.copy(extraColors = emptyMap()))
                record(tags.getValue(sourceId), p.color, amount, restriction != null)
                // The other colors of a "two mana of different colors" tap.
                for ((extra, extraAmount) in p.extraColors) {
                    produced = if (restriction != null) produced.addRestricted(extra, extraAmount, restriction)
                        else produced.add(extra, extraAmount)
                    record(tags.getValue(sourceId), extra, extraAmount, restriction != null)
                }
            }
            produced = produced.withTapBonuses(solution)
        } else {
            val byId = availableSources.filter { it.entityId !in excludeSources }.associateBy { it.entityId }
            val actualSources = services.manaSolver.findAvailableManaSources(state, playerId, spellContext).associateBy { it.entityId }
            if (response.selectedSources.distinct().size != response.selectedSources.size) return FloatResult(state, emptyList(), paid = false)
            // The part of the cost the mana floated so far hasn't covered, so a source that can
            // make several colors (a Treasure) makes the one the cost still needs.
            var stillNeeded = remaining
            for (sourceId in response.selectedSources) {
                if (sourceId !in byId) return FloatResult(state, emptyList(), paid = false)
                val actual = actualSources[sourceId] ?: return FloatResult(state, emptyList(), paid = false)
                val source = actual.directTapOption() ?: return FloatResult(state, emptyList(), paid = false)
                if (spellContext != null && actual.restriction?.isSatisfiedBy(spellContext) == false) return FloatResult(state, emptyList(), paid = false)
                val tag = ManaProvenanceTracker.sourceTag(current, sourceId)
                val color = neededColor(source.producesColors, source.manaAmount, stillNeeded, spellContext)
                val tap = actual.forTap(color)
                val amountMade = tap.amountFor(color)
                val tapped = tapOrSacrifice(services, current, sourceId, source, playerId,
                    producedAmount = amountMade + tap.compositeBonusMana.values.sum() + tap.compositeColorlessMana)
                current = tapped.first
                events.addAll(tapped.second)
                val restriction = color?.let { actual.colorRestrictions[it] } ?: actual.restriction
                if (actual.differentColors && color != null && source.manaAmount > 1) {
                    // "Two mana of different colors": each unit a color the cost still wants, none twice.
                    val made = mutableListOf(color)
                    stillNeeded = ManaPool().add(color).payPartial(stillNeeded, spellContext).remainingCost
                    repeat(source.manaAmount - 1) {
                        val next = neededColor(source.producesColors - made.toSet(), 1, stillNeeded, spellContext)
                            ?: return@repeat
                        made += next
                        stillNeeded = ManaPool().add(next).payPartial(stillNeeded, spellContext).remainingCost
                    }
                    for (unitColor in made) {
                        produced = if (restriction != null) produced.addRestricted(unitColor, 1, restriction)
                            else produced.add(unitColor, 1)
                        record(tag, unitColor, 1, restriction != null)
                    }
                    continue
                }
                produced = when {
                    restriction != null -> produced.addRestricted(color, amountMade, restriction)
                    color != null -> produced.add(color, amountMade)
                    source.producesColorless -> produced.addColorless(amountMade)
                    else -> produced
                }.let { if (actual.isSnow && restriction == null) it.markSnow(color, amountMade) else it }
                if (color != null || source.producesColorless) record(tag, color, amountMade, restriction != null)
                // A composite tap ("{T}: Add {W}{U}{B}{R}{G}") adds its extra fixed colors too.
                for ((extraColor, amount) in tap.compositeBonusMana) {
                    val extraRestriction = tap.compositeRestrictions[extraColor] ?: actual.restriction
                    produced = if (extraRestriction != null) produced.addRestricted(extraColor, amount, extraRestriction)
                        else produced.add(extraColor, amount)
                    record(tag, extraColor, amount, extraRestriction != null)
                }
                if (tap.compositeColorlessMana > 0) {
                    val extraRestriction = tap.compositeRestrictions[null] ?: actual.restriction
                    produced = if (extraRestriction == null) produced.addColorless(tap.compositeColorlessMana)
                        else produced.addRestricted(null, tap.compositeColorlessMana, extraRestriction)
                    record(tag, null, tap.compositeColorlessMana, extraRestriction != null)
                }
                produced = produced.withSelectedTapBonuses(tap, color, remaining, spellContext)
                stillNeeded = produced.payPartial(remaining, spellContext).remainingCost
            }
        }

        return FloatResult(current.addToManaPool(playerId, produced, unitTags, restrictedTags), events, paid = true)
    }

    /**
     * The color a source able to make any of [colors] makes for this payment: the first one that
     * pays the most of [stillNeeded], falling back to the first color it can make.
     */
    private fun neededColor(
        colors: Set<Color>,
        amount: Int,
        stillNeeded: com.wingedsheep.sdk.core.ManaCost,
        spellContext: SpellPaymentContext?,
    ): Color? {
        if (colors.size <= 1) return colors.firstOrNull()
        return colors.minByOrNull { color ->
            ManaPool().add(color, amount).payPartial(stillNeeded, spellContext).remainingCost.cmc
        }
    }

    /**
     * Pays a selected source's activation cost: a `{T}, Sacrifice this` source (a Treasure) is
     * sacrificed, everything else is tapped. A [com.wingedsheep.engine.core.TappedEvent] fires
     * either way so "becomes tapped" triggers see the tap sub-cost.
     */
    private fun tapOrSacrifice(
        services: com.wingedsheep.engine.core.EngineServices,
        state: GameState,
        sourceId: EntityId,
        source: ManaSourceOption,
        fallbackControllerId: EntityId,
        producedAmount: Int,
    ): Pair<GameState, List<GameEvent>> {
        if (!source.requiresSacrifice) {
            return services.manaAbilitySideEffectExecutor.tapForManaPayingLife(state, sourceId, fallbackControllerId,
                ManaAbilityLifeCost.creditedProduction(source.producesColors, producedAmount))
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
            setOfNotNull(source.producesColors.firstOrNull())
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
        val pool = state.getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.ManaPoolComponent>()
            ?: return cost
        return ManaPool(pool.white, pool.blue, pool.black, pool.red, pool.green, pool.colorless, restrictedMana = pool.restrictedMana, snowMana = pool.snowMana, manaUnits = pool.manaUnits, snowColorless = pool.snowColorless).withSpendingColors(state, playerId)
            .payPartial(cost, spellContext).remainingCost
    }

    /**
     * Adds [produced] to [playerId]'s pool, preserving restricted mana and provenance: [units] are
     * the floated unrestricted units with their sources, [restrictedTags] the sources of the floated
     * restricted entries in the order they were added.
     */
    private fun GameState.addToManaPool(
        playerId: EntityId,
        produced: ManaPool,
        units: List<ManaUnit> = emptyList(),
        restrictedTags: List<ManaSourceTag> = emptyList(),
    ): GameState =
        updateEntity(playerId) { container ->
            val pool = container.get<com.wingedsheep.engine.state.components.player.ManaPoolComponent>()
                ?: com.wingedsheep.engine.state.components.player.ManaPoolComponent()
            val taggedRestricted = produced.restrictedMana.mapIndexed { i, entry ->
                restrictedTags.getOrNull(i)?.let { entry.copy(source = it) } ?: entry
            }
            val withProvenance = units.fold(pool) { acc, unit -> acc.withProvenance(unit.source, 1) }
            container.with(
                withProvenance.copy(
                    white = pool.white + produced.white,
                    blue = pool.blue + produced.blue,
                    black = pool.black + produced.black,
                    red = pool.red + produced.red,
                    green = pool.green + produced.green,
                    colorless = pool.colorless + produced.colorless,
                    restrictedMana = pool.restrictedMana + taggedRestricted,
                    snowMana = (pool.snowMana.keys + produced.snowMana.keys).associateWith {
                        (pool.snowMana[it] ?: 0) + (produced.snowMana[it] ?: 0)
                    },
                    manaUnits = pool.manaUnits + units,
                    snowColorless = pool.snowColorless + produced.snowColorless
                )
            )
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
        val refreshed = refresh(state, decision, manaSolver)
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
    fun refresh(
        state: GameState,
        decision: SelectManaSourcesDecision,
        manaSolver: ManaSolver
    ): SelectManaSourcesDecision {
        val solver = manaSolver
        val stillAvailable = solver.findAvailableManaSources(state, decision.playerId)
            .mapNotNull { it.directTapOption() }
            .associateBy { it.entityId }

        // Keep the original entries (the continuation validates against those) but drop the ones
        // the board no longer offers.
        val availableSources = decision.availableSources.filter { it.entityId in stillAvailable }

        val remaining = remainingCost(state, decision)
        // A life-payable prompt (Norn's Annex) re-splits its Phyrexian pips between life and mana
        // for what is still owed, so the refreshed suggestion never offers both for one pip.
        val suggestedLife = if (decision.phyrexianLifePayable && remaining != null && !remaining.isEmpty()) {
            solver.choosePhyrexianLifePayments(
                state, decision.playerId, remaining, purpose = com.wingedsheep.engine.state.LifePaymentPurpose.OTHER,
            ).orEmpty()
        } else emptyList()
        val manaOwed = remaining?.withPhyrexianPaidByLife(suggestedLife) ?: remaining
        val autoPaySuggestion = when {
            manaOwed == null || manaOwed.isEmpty() -> emptyList()
            else -> solver.solve(state, decision.playerId, manaOwed)?.sources?.map { it.entityId }
                ?: emptyList()
        }

        return decision.copy(
            availableSources = availableSources,
            autoPaySuggestion = autoPaySuggestion.filter { id -> availableSources.any { it.entityId == id } },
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
        val pool = state.getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.ManaPoolComponent>()
            ?: return false
        return ManaPool(pool.white, pool.blue, pool.black, pool.red, pool.green, pool.colorless, restrictedMana = pool.restrictedMana, snowMana = pool.snowMana, manaUnits = pool.manaUnits, snowColorless = pool.snowColorless).withSpendingColors(state, playerId)
            .payPartial(cost, spellContext)
            .remainingCost
            .isEmpty()
    }

    /** [SelectManaSourcesDecision.requiredCost] minus what the player already has floating. */
    private fun remainingCost(
        state: GameState,
        decision: SelectManaSourcesDecision
    ): com.wingedsheep.sdk.core.ManaCost? {
        val cost = runCatching { com.wingedsheep.sdk.core.ManaCost.parse(decision.requiredCost) }
            .getOrNull() ?: return null
        val pool = state.getEntity(decision.playerId)
            ?.get<com.wingedsheep.engine.state.components.player.ManaPoolComponent>()
            ?: return cost
        return ManaPool(pool.white, pool.blue, pool.black, pool.red, pool.green, pool.colorless, snowMana = pool.snowMana, manaUnits = pool.manaUnits, snowColorless = pool.snowColorless).withSpendingColors(state, decision.playerId)
            .payPartial(cost)
            .remainingCost
    }
}
