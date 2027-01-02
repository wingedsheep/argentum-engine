package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.handlers.effects.RandomCardDraw
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.recordGuessOrPile
import com.wingedsheep.engine.handlers.effects.ChooserResolution
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.mechanics.CompelledActionImmunity
import com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.LifePaymentPurpose
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CompelledAction
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlin.reflect.KClass

/**
 * Executor for SelectFromCollectionEffect.
 *
 * Reads cards from a named collection in [EffectContext.storedCollections],
 * presents a selection decision to the player (or auto-selects), and stores
 * the selected and remainder collections.
 *
 * When a player decision is needed, pushes a [SelectFromCollectionContinuation]
 * and returns paused. The continuation handler splits the collections when
 * the player responds.
 */
class SelectFromCollectionExecutor(
    private val cardRegistry: CardRegistry,
    private val predicateEvaluator: PredicateEvaluator,
    /**
     * Whether `caster` could cast `card` as the given spell face right now (a face index as
     * [SelectFromCollectionContinuation.spellFaces] holds it) — the "if able" test a required
     * [SelectionMode.ChooseSpell] narrows its faces with.
     */
    private val faceCastable: (state: GameState, casterId: EntityId, cardId: EntityId, face: Int) -> Boolean,
) : EffectExecutor<SelectFromCollectionEffect> {
    private val amountEvaluator = predicateEvaluator.amounts

    /** Only the current player loop's collected battlefield picks are public. Never expose hand choices. */
    private fun previousPicks(state: GameState, effect: SelectFromCollectionEffect): List<EntityId> {
        if (!effect.useTargetingUI) return emptyList()
        val loop = state.continuationStack.lastOrNull { it is ForEachContinuation } as? ForEachContinuation
            ?: return emptyList()
        if (loop.effect.space !is IterationSpace.Players) return emptyList()
        val body = loop.effect.body
        if (body != effect && (body !is CompositeEffect || effect !in body.effects)) return emptyList()
        val aggregate = loop.effect.collectCollections[effect.storeSelected] ?: return emptyList()
        val picks = loop.effectContext.pipeline.storedCollections[aggregate].orEmpty()
        if (picks.isEmpty()) return emptyList()
        val battlefield = state.getBattlefield()
        return picks.filter { it in battlefield }
    }

    override val effectType: KClass<SelectFromCollectionEffect> = SelectFromCollectionEffect::class

    private val manaSolver by lazy { ManaSolver(cardRegistry, predicateEvaluator) }

    private val visibility = com.wingedsheep.engine.view.Visibility(cardRegistry, conditionEvaluator = predicateEvaluator.conditions)

    /**
     * Whether this selection only picks the cards a later step of the running program discards
     * (a `MoveCollection` of [SelectFromCollectionEffect.storeSelected] with [MoveType.Discard]),
     * for a spell or ability every owner of [cards] is protected from ([CompelledActionImmunity]).
     * The running program is the frame the interpreter pushed beneath this leaf.
     */
    private fun selectionFeedsForbiddenDiscard(
        state: GameState,
        effect: SelectFromCollectionEffect,
        context: EffectContext,
        cards: List<EntityId>
    ): Boolean {
        if (context.discardIsCost || cards.isEmpty()) return false
        val cause = context.effectControllerId ?: context.controllerId
        val owners = cards.mapTo(HashSet()) { cardId ->
            state.getEntity(cardId)?.get<com.wingedsheep.engine.state.components.identity.OwnerComponent>()?.playerId
                ?: state.getEntity(cardId)?.get<CardComponent>()?.ownerId ?: return false
        }
        if (!owners.all { CompelledActionImmunity.appliesTo(state, it, cause, CompelledAction.DISCARD, predicateEvaluator) }) return false
        if (!cards.all { cardId -> owners.any { cardId in state.getHand(it) } }) return false
        val frames = state.continuationStack
        val program = frames.lastOrNull() as? EffectProgram ?: return false
        val tail = program.followingSteps(effect) ?: return false
        if (tail.isNotEmpty()) return tail.any { it.discards(effect.storeSelected) }
        if (program.cursor.steps.size != 1) return false

        // A player loop can collect private picks and discard them together. Follow the
        // explicit export only when this pick ends the body and the next step discards it.
        val loop = frames.getOrNull(frames.lastIndex - 1) as? ForEachContinuation ?: return false
        if (loop.effect.space !is IterationSpace.Players || loop.effect.body != program.root) return false
        val combined = loop.effect.collectCollections[effect.storeSelected] ?: return false
        val outer = frames.getOrNull(frames.lastIndex - 2) as? EffectProgram ?: return false
        return outer.followingSteps(loop.effect)?.firstOrNull()?.discards(combined) == true
    }

    private fun Effect.discards(slot: String) =
        this is MoveCollectionEffect && from == slot && moveType == MoveType.Discard

    /**
     * A player choosing what to exile must be able to exile it. Random picks and
     * choices of what to keep (exile the remainder) have no such restriction.
     */
    private fun choosingForExile(
        state: GameState,
        effect: SelectFromCollectionEffect,
        context: EffectContext
    ): Boolean {
        when (effect.selection) {
            is SelectionMode.ChooseExactly, is SelectionMode.ChooseUpTo, SelectionMode.ChooseAnyNumber -> Unit
            else -> return false
        }
        // Picking which opponent decides replays this selection in a one-step program.
        // Its caller still holds the original selection and the move that follows it.
        val frames = state.continuationStack
        val replay = effect.chooser == Chooser.Opponent && context.opponentDeciderId != null
        val program = frames.getOrNull(if (replay) frames.lastIndex - 1 else frames.lastIndex) as? EffectProgram
            ?: return false
        val move = program.followingSteps(effect)?.firstOrNull() as? MoveCollectionEffect ?: return false
        return move.from == effect.storeSelected && move.filter == null &&
            (move.destination as? CardDestination.ToZone)?.zone == Zone.EXILE
    }

    /** Siblings after the current instruction, or null if the cursor doesn't point at [current]. */
    private fun EffectProgram.followingSteps(current: Effect): List<Effect>? {
        var node = root
        for ((depth, step) in cursor.steps.withIndex()) {
            if (step !is CursorStep.Child || node !is CompositeEffect) return null
            val siblings = node.effects
            node = siblings.getOrNull(step.index) ?: return null
            if (depth == cursor.steps.lastIndex && node == current) return siblings.drop(step.index + 1)
        }
        return null
    }

    override fun execute(
        state: GameState,
        effect: SelectFromCollectionEffect,
        context: EffectContext
    ): EffectResult {
        val original = effect
        // Resolve any dynamic selection restriction (e.g. TotalManaValueAtMost bound to X on a
        // pay-{X} reflexive) to a concrete integer cap up front, so the ceiling calc, the
        // decision, the continuation, and response normalization all see a fixed value.
        @Suppress("NAME_SHADOWING")
        val effect = effect.resolveDynamicRestrictions(state, context)
        val cards = context.pipeline.storedCollections[effect.from]
            ?: return EffectResult.error(state, "No collection named '${effect.from}' in storedCollections")

        val remainderName = effect.storeRemainder
        val unknown = context.pipeline.storedCollections[
            com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.UNDEFINED + ":" + effect.from
        ].orEmpty().toSet()
        val readsCharacteristics = effect.matchChosenCreatureType || effect.restrictions.any {
            when (it) {
                is SelectionRestriction.MaxAffordablePayment, is SelectionRestriction.ReducedMinimumIfMatches -> false
                is SelectionRestriction.OnePerCardType, is SelectionRestriction.OnePerColor,
                is SelectionRestriction.OnePerCardName, is SelectionRestriction.OnePerPower,
                is SelectionRestriction.OnePerManaValue,
                is SelectionRestriction.TotalManaValueAtMost, is SelectionRestriction.TotalPowerAtMost,
                is SelectionRestriction.DistinctCardTypesAtLeast,
                is SelectionRestriction.TotalPowerAtLeast,
                is SelectionRestriction.OnePerBasicLandType -> true
            }
        }
        // Keep the full collection for the remainder. Only the options and their count narrow.
        val candidates = if (context.resolvingTriggeredAbility != null && choosingForExile(state, original, context)) {
            cards.filter { SacrificeCostLegality.canBeExiled(state, it, context) }
        } else cards
        val characteristicEligible = if (readsCharacteristics) candidates.filterNot { it in unknown } else candidates

        // Every player sees whether a question is pending, so the question is skipped, or answered
        // here, only on facts every player has (#3340). A pool whose membership hidden cards
        // decided — a search, a filtered look at a hand — is always asked about, so an empty
        // answer ("fail to find", CR 701.23b) is a real one rather than a skipped question.
        val poolDeciders = HiddenPools.deciders(context.pipeline.storedCollections, effect.from)

        if (candidates.isEmpty() && poolDeciders.isEmpty()) {
            // No legal choices and everyone can see that, so skip even the choice of opponent.
            val collections = mutableMapOf(effect.storeSelected to emptyList<EntityId>())
            if (remainderName != null) collections[remainderName] = cards
            return EffectResult.success(state).copy(updatedCollections = collections)
        }

        // The chosen cards are about to be discarded by an opponent's spell or ability, and every
        // player whose hand they'd come from can't be made to discard (Tamiyo, Collector of Tales):
        // the discard won't happen, so the question isn't asked. Both facts are public.
        if (selectionFeedsForbiddenDiscard(state, original, context, cards)) {
            val collections = mutableMapOf(effect.storeSelected to emptyList<EntityId>())
            if (remainderName != null) collections[remainderName] = cards
            return EffectResult.success(state).copy(updatedCollections = collections)
        }

        val spellSelection = effect.selection as? SelectionMode.ChooseSpell
        if (spellSelection != null) {
            require(effect.restrictions.isEmpty() && !effect.matchChosenCreatureType) {
                "ChooseSpell expresses eligibility through its face filter, not card-selection restrictions"
            }
            val chooser = when (val outcome = ChooserResolution.resolve(state, effect.chooser, context, cards)) {
                is ChooserResolution.Outcome.Resolved -> outcome.playerId
                is ChooserResolution.Outcome.NeedsOpponentPick -> return ChooserResolution.pauseForOpponentPick(
                    state, outcome.opponents, effect, context, prompt = "Choose which opponent chooses the spell"
                )
                is ChooserResolution.Outcome.Unresolvable -> return EffectResult.error(state, outcome.reason)
            }
            val matchingFaces = spellFaces(state, cards.filterNot { it in unknown }, effect, context)
            // "Cast it if able": only a face the chooser could actually cast is a choice at all.
            val faces = if (!spellSelection.required) matchingFaces else matchingFaces
                .mapValues { (cardId, indices) -> indices.filter { faceCastable(state, chooser, cardId, it) } }
                .filterValues { it.isNotEmpty() }
            val hiddenDeciders = (poolDeciders + HiddenPools.hiddenOwners(state, cards, visibility, context.pipeline.storedCollections)).distinct()
            val searchControlled = LibrarySearchControl.decider(context.pipeline.storedCollections, effect.from, chooser) != chooser
            if (spellSelection.required && !effect.alwaysPrompt && !searchControlled &&
                hiddenDeciders.isEmpty() && faces.size <= 1
            ) {
                // Every player can see the pool, so a forced answer needs no question: nothing
                // castable selects nothing, one card with one castable face selects that face, and
                // one card with several faces skips straight to which spell it is cast as.
                val only = faces.keys.singleOrNull()
                val onlyFaces = only?.let { faces.getValue(it) }
                if (only != null && onlyFaces!!.size > 1) {
                    val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }
                    return EffectResult.from(state.suspendForDecision(
                        spellFaceQuestion(state, cardRegistry, chooser, context.sourceId, sourceName, only, onlyFaces),
                        SelectFromCollectionContinuation(
                            playerId = chooser, sourceId = context.sourceId, objectReferences = context.objectReferences,
                            sourceName = sourceName, allCards = cards, sourceCollection = effect.from,
                            storeSelected = effect.storeSelected, storeRemainder = effect.storeRemainder,
                            storedCollections = context.pipeline.storedCollections,
                            spellFaces = faces, selectedSpellCard = only,
                        )
                    ))
                }
                val collections = mutableMapOf(effect.storeSelected to listOfNotNull(only))
                remainderName?.let { collections[it] = cards - setOfNotNull(only) }
                return EffectResult.success(state).copy(
                    updatedCollections = collections,
                    updatedStoredNumbers = if (onlyFaces == null) emptyMap()
                        else mapOf(PipelineState.spellFaceKey(effect.storeSelected) to onlyFaces.single()),
                )
            }
            return createDecision(
                state, context, effect, faces.keys.toList(),
                if (spellSelection.required) minOf(1, faces.size) else 0, minOf(1, faces.size),
                decidingPlayerId = chooser,
                allCards = cards, nonSelectableCards = if (effect.showAllCards) cards - faces.keys else emptyList(),
                spellFaces = faces,
                hiddenDeciders = hiddenDeciders
            )
        }

        // A type chosen during resolution is an additional condition on the whole filter,
        // including a union. Use the same projected subtype rules as a literal type.
        val chosenType = context.chosenCreatureType
        val filter = if (effect.matchChosenCreatureType && chosenType != null) {
            effect.filter.withSubtype(chosenType)
        } else effect.filter
        var eligibleCards = if (filter == GameObjectFilter.Any) {
            characteristicEligible
        } else {
            val predicateContext = PredicateContext.fromEffectContext(context)
            characteristicEligible.filter { cardId ->
                val applicable = if (cardId in unknown) com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations
                    .filterForUndefinedCharacteristics(filter) ?: return@filter false else filter
                predicateEvaluator.matches(state, state.projectedState, cardId, applicable, predicateContext)
            }
        }

        // Resolve who makes the decision. `null` = default to the controller in createDecision.
        val decidingPlayerId = when (
            val outcome = ChooserResolution.resolve(
                state,
                effect.chooser,
                context,
                selectionCards = eligibleCards.ifEmpty { cards }
            )
        ) {
            is ChooserResolution.Outcome.Resolved ->
                if (effect.chooser == Chooser.Controller) null else outcome.playerId
            // "An opponent chooses…" with several opponents: the controller says which one, then
            // this same effect runs again and presents the selection to them.
            is ChooserResolution.Outcome.NeedsOpponentPick -> return ChooserResolution.pauseForOpponentPick(
                state, outcome.opponents, original, context,
                prompt = "Choose which opponent makes this choice"
            )
            // A chooser read off the cards ("that card's controller") has nobody to ask once the
            // pool is empty; nothing is selected, as before hidden pools were asked about.
            is ChooserResolution.Outcome.Unresolvable -> if (cards.isEmpty()) {
                return EffectResult.success(state).copy(
                    updatedCollections = listOfNotNull(effect.storeSelected, remainderName).associateWith { emptyList() }
                )
            } else {
                return EffectResult.error(state, "SelectFromCollection chooser: ${outcome.reason}")
            }
        }

        // OnePerColor(matchControllerPermanentColors = true) narrows eligibility to
        // cards whose colours intersect the chooser's permanent colours.
        val chooserId = decidingPlayerId ?: context.controllerId
        val controllerPermanentColors: Set<com.wingedsheep.sdk.core.Color>? =
            if (effect.restrictions.any { it is SelectionRestriction.OnePerColor && it.matchControllerPermanentColors }) {
                colorsAmongPermanentsControlledBy(state, chooserId)
            } else null
        if (controllerPermanentColors != null) {
            eligibleCards = eligibleCards.filter { cardId ->
                val cardColors = state.projectedState.colorSetOf(cardId)
                cardColors.any { it in controllerPermanentColors }
            }
        }

        // Restrictions can tighten the maximum number of selectable cards (e.g.,
        // OnePerCardType caps the max at the most cards that can each claim a distinct type).
        // They are also propagated into the continuation for response-time normalization.
        val limits = selectionLimits(effect.restrictions, state, context, eligibleCards, controllerPermanentColors)

        // Which cards are eligible is hidden when the pool was built from hidden cards, or when
        // this step reads the characteristics of a card some player can't see. Either way, how
        // many are eligible must not decide whether the chooser is asked.
        val readsCards = filter != GameObjectFilter.Any || readsCharacteristics
        val hiddenDeciders = if (readsCards) {
            // Cards with undefined characteristics were already excluded from these checks.
            // Their hidden identity cannot affect the restriction ceiling.
            val owners = HiddenPools.hiddenOwners(state, characteristicEligible, visibility, context.pipeline.storedCollections)
            (poolDeciders + owners).distinct()
        } else {
            poolDeciders
        }
        val eligibilityHidden = hiddenDeciders.isNotEmpty()
        val prior = context.pipeline.storedCollections
        val grouped = if (effect.asPile && cards.isNotEmpty()) state.recordGuessOrPile(context) else state
        fun ownerOf(card: EntityId): EntityId? =
            state.getEntity(card)?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.ownerId

        fun selectedWithoutAsking(selected: List<EntityId>, stateAfter: GameState = grouped): EffectResult {
            val collections = mutableMapOf(effect.storeSelected to selected)
            if (remainderName != null) collections[remainderName] = cards.filter { it !in selected }
            collections += HiddenPools.marks(listOfNotNull(effect.storeSelected, remainderName), hiddenDeciders, prior)
            collections += LibrarySearchControl.narrowPool(prior, effect.from, cards, selected, remainderName)
            return EffectResult.success(stateAfter).copy(updatedCollections = collections)
        }

        // A positive request capped at zero by hidden cards (distinct names in a library search,
        // or a mana payment the hand might have made) must still ask, just like a nonempty pool.
        fun noPicks(requested: Int): EffectResult {
            // Optional looks display the pool even when nothing can be picked. Exact choices
            // only show ineligible cards alongside a decision that would otherwise be needed.
            val look = effect.showAllCards && effect.selection !is SelectionMode.ChooseExactly
            val visiblyNothing = requested == 0 || limits.publicPayment <= 0 ||
                (!eligibilityHidden && minOf(limits.cards, eligibleCards.size) <= 0)
            val mustAsk = look || !visiblyNothing
            if (!mustAsk) return selectedWithoutAsking(emptyList())
            return createDecision(
                grouped, context, effect, emptyList(), 0, 0, decidingPlayerId,
                allCards = cards, nonSelectableCards = if (effect.showAllCards) cards else emptyList(),
                controllerPermanentColors = controllerPermanentColors, hiddenDeciders = hiddenDeciders,
                lookOnly = requested == 0
            )
        }

        fun requestedCount(amount: DynamicAmount): Int =
            amountEvaluator.evaluate(state, amount, context).coerceAtLeast(0)

        fun availableCount(requested: Int): Int =
            minOf(requested, limits.payment, minOf(limits.cards, eligibleCards.size)).coerceAtLeast(0)

        return when (val selection = effect.selection) {
            is SelectionMode.ChooseSpell -> error("Spell selection is handled before card filtering")
            is SelectionMode.All -> selectedWithoutAsking(eligibleCards)

            is SelectionMode.ChooseExactly -> {
                val requested = requestedCount(selection.count)
                val count = availableCount(requested)
                if (count == 0) return noPicks(requested)
                if (count == eligibleCards.size && effect.restrictions.isEmpty() && !effect.alwaysPrompt && !eligibilityHidden) {
                    // Must select all eligible, and everyone can see so — no choice needed. Over
                    // hidden cards it is asked: selecting every option is then the only answer,
                    // which auto-answers as forced.
                    selectedWithoutAsking(eligibleCards)
                } else {
                    val nonSelectable = if (effect.showAllCards) cards.filter { it !in eligibleCards } else emptyList()
                    val conditionalMinimums = conditionalMinimumsFor(state, context, effect.from, effect.restrictions, eligibleCards, count)
                    val minSelections = conditionalMinimums.minOfOrNull { it.minimumSelections } ?: count
                    createDecision(
                        grouped,
                        context,
                        effect,
                        eligibleCards,
                        minSelections,
                        count,
                        decidingPlayerId,
                        allCards = cards,
                        nonSelectableCards = nonSelectable,
                        controllerPermanentColors = controllerPermanentColors,
                        conditionalMinimums = conditionalMinimums,
                        hiddenDeciders = hiddenDeciders
                    )
                }
            }

            is SelectionMode.ChooseUpTo, SelectionMode.ChooseAnyNumber -> {
                val requested = if (selection is SelectionMode.ChooseUpTo) requestedCount(selection.count) else Int.MAX_VALUE
                val count = availableCount(requested)
                if (count == 0) return noPicks(requested)
                val nonSelectable = if (effect.showAllCards) cards.filter { it !in eligibleCards } else emptyList()
                createDecision(
                    grouped, context, effect, eligibleCards, 0, count, decidingPlayerId,
                    allCards = cards, nonSelectableCards = nonSelectable,
                    controllerPermanentColors = controllerPermanentColors, hiddenDeciders = hiddenDeciders
                )
            }

            is SelectionMode.Random -> {
                val count = availableCount(requestedCount(selection.count))
                // Preserve the seeded shuffle even at zero for existing game replays.
                val (shuffledEligible, stateAfterShuffle) = grouped.nextRandom { shuffle(eligibleCards) }
                val selected = shuffledEligible.take(count)
                val picked = selectedWithoutAsking(selected, stateAfterShuffle)
                if (selected.isEmpty()) return picked
                val owner = ownerOf(selected.first()) ?: context.controllerId
                val result = picked.copy(events = picked.events + listOfNotNull(
                    RandomCardDraw.eventFor(grouped, owner, eligibleCards, selected, context.sourceId, effect.randomDiscard)
                ))
                // A random card need not be a player's choice. An explicit chooser gets
                // the event even though the engine, not a picker, draws the card.
                if (decidingPlayerId != null && !effect.randomDiscard) {
                    return result.copy(events = result.events + PlayerActionTakenEvent(
                        decidingPlayerId, "Chose a card at random", randomChoice = true
                    ))
                }
                if (!effect.randomDiscard) result else result.copy(events = result.events + PlayerActionTakenEvent(
                    owner, "Discarded at random", randomChoice = true
                ))
            }
        }
    }

    /**
     * Compute the tightest upper bound on the number of cards that may be selected
     * given the active [restrictions]. Returns [Int.MAX_VALUE] when no restriction
     * narrows the bound.
     */
    private fun colorsAmongPermanentsControlledBy(
        state: GameState,
        playerId: EntityId
    ): Set<com.wingedsheep.sdk.core.Color> {
        val colors = mutableSetOf<com.wingedsheep.sdk.core.Color>()
        for (entityId in state.getBattlefield()) {
            if (state.projectedState.getController(entityId) != playerId) continue
            colors += state.projectedState.colorSetOf(entityId)
        }
        return colors
    }

    /**
     * Replace any dynamic-capped [SelectionRestriction.TotalManaValueAtMost] (one carrying a
     * [SelectionRestriction.TotalManaValueAtMost.maxAmount], e.g. `DynamicAmount.XValue`) with a
     * fixed-integer cap resolved against the current context. No-op when nothing is dynamic, so
     * the common case allocates nothing.
     */
    private fun SelectFromCollectionEffect.resolveDynamicRestrictions(
        state: GameState,
        context: EffectContext
    ): SelectFromCollectionEffect {
        if (restrictions.none {
                (it is SelectionRestriction.TotalManaValueAtMost && it.maxAmount != null) ||
                    (it is SelectionRestriction.TotalPowerAtMost && it.maxAmount != null)
            }
        ) {
            return this
        }
        return copy(
            restrictions = restrictions.map { restriction ->
                when (restriction) {
                    is SelectionRestriction.TotalManaValueAtMost -> restriction.maxAmount?.let {
                        SelectionRestriction.TotalManaValueAtMost(amountEvaluator.evaluate(state, it, context))
                    } ?: restriction
                    is SelectionRestriction.TotalPowerAtMost -> restriction.maxAmount?.let {
                        SelectionRestriction.TotalPowerAtMost(amountEvaluator.evaluate(state, it, context))
                    } ?: restriction
                    else -> restriction
                }
            }
        )
    }

    /**
     * [payment] is how many cards the payer can pay for, and [publicPayment] the most they could as
     * far as every player can tell: a mana ability in hand (a Spirit Guide) counts only in the
     * first, and a hand that might hold one leaves the second unlimited. The public one decides
     * whether to ask, the real one what the question offers (#3340).
     */
    private data class SelectionLimits(
        val payment: Int = Int.MAX_VALUE,
        val publicPayment: Int = Int.MAX_VALUE,
        val cards: Int = Int.MAX_VALUE
    )

    private fun powerOf(state: GameState, id: EntityId): Int? =
        com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.value(
            state, id, com.wingedsheep.sdk.scripting.values.CardNumericProperty.POWER
        )

    private fun selectionLimits(
        restrictions: List<SelectionRestriction>,
        state: GameState,
        context: EffectContext,
        eligibleCards: List<EntityId>,
        controllerPermanentColors: Set<com.wingedsheep.sdk.core.Color>? = null
    ): SelectionLimits {
        var payment = Int.MAX_VALUE
        var publicPayment = Int.MAX_VALUE
        var cards = Int.MAX_VALUE
        for (restriction in restrictions) {
            val limit = when (restriction) {
                is SelectionRestriction.OnePerCardType ->
                    // Each card fills one type slot, so the cap is a maximum matching of cards
                    // to their types — not the count of types present.
                    com.wingedsheep.engine.mechanics.targeting.OnePerCardType.maxDistinctAssignment(
                        eligibleCards.map { com.wingedsheep.engine.mechanics.targeting.OnePerCardType.cardTypesOf(state, it) }
                    )
                is SelectionRestriction.OnePerColor -> {
                    // Each colour contributes one slot. When matchControllerPermanentColors is
                    // set, eligibility is already filtered, so colourless cards are absent.
                    // Otherwise colourless cards are unconstrained and raise the ceiling
                    // by their full count.
                    val distinctColors = mutableSetOf<com.wingedsheep.sdk.core.Color>()
                    var colourlessCount = 0
                    for (cardId in eligibleCards) {
                        val cardColors = state.projectedState.colorSetOf(cardId)
                        if (cardColors.isEmpty()) colourlessCount++ else distinctColors += cardColors
                    }
                    if (restriction.matchControllerPermanentColors && controllerPermanentColors != null) {
                        // Slots are bounded by colours of controller's permanents, intersected with
                        // colours actually present in the eligible set.
                        distinctColors.intersect(controllerPermanentColors).size
                    } else {
                        distinctColors.size + colourlessCount
                    }
                }
                is SelectionRestriction.OnePerCardName -> {
                    eligibleCards.mapNotNull { cardId ->
                        state.getEntity(cardId)?.get<CardComponent>()?.name
                    }.toSet().size.coerceAtLeast(0)
                }
                is SelectionRestriction.OnePerPower -> {
                    eligibleCards.mapNotNull { powerOf(state, it) }.toSet().size
                }
                is SelectionRestriction.OnePerManaValue ->
                    // One slot per distinct mana value present; every card has one.
                    eligibleCards.mapNotNull { cardId ->
                        com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.value(
                            state, cardId, com.wingedsheep.sdk.scripting.values.CardNumericProperty.MANA_VALUE
                        )
                    }.toSet().size
                is SelectionRestriction.TotalManaValueAtMost -> {
                    // Greedy upper bound: how many cards fit under the cap when picking
                    // the cheapest first. Any selection of more cards than this is
                    // unsatisfiable, since even the cheapest combination would exceed.
                    val sortedMvs = eligibleCards
                        .map { state.getEntity(it)?.get<CardComponent>()?.manaValue ?: 0 }
                        .sorted()
                    var running = 0
                    var picked = 0
                    for (mv in sortedMvs) {
                        if (running + mv > restriction.max) break
                        running += mv
                        picked++
                    }
                    picked
                }
                is SelectionRestriction.DistinctCardTypesAtLeast -> {
                    val types = eligibleCards.flatMapTo(mutableSetOf()) {
                        state.getEntity(it)?.get<CardComponent>()?.typeLine?.cardTypes.orEmpty()
                    }
                    if (types.size < restriction.min) 0 else Int.MAX_VALUE
                }
                is SelectionRestriction.TotalPowerAtLeast -> {
                    // No nonempty choice can reach the floor if even all positive powers fall short.
                    val available = eligibleCards.sumOf { (state.projectedState.getPower(it) ?: 0).coerceAtLeast(0) }
                    if (available < restriction.min) 0 else Int.MAX_VALUE
                }
                is SelectionRestriction.TotalPowerAtMost -> {
                    // Greedy upper bound on the count: pick the lowest projected powers
                    // first. Any selection of more cards than this is unsatisfiable. Uses
                    // projected power (CLAUDE.md: battlefield P/T must read projection).
                    val sortedPowers = eligibleCards
                        .map { powerOf(state, it) ?: 0 }
                        .sorted()
                    var running = 0
                    var picked = 0
                    for (p in sortedPowers) {
                        if (running + p > restriction.max) break
                        running += p
                        picked++
                    }
                    picked
                }
                is SelectionRestriction.OnePerBasicLandType -> {
                    // One slot per distinct basic land type present among eligible lands.
                    // Typeless lands contribute nothing (they can't be kept).
                    eligibleCards.flatMap { cardId ->
                        state.getEntity(cardId)?.get<CardComponent>()?.typeLine?.subtypes
                            ?.filter { it.value in com.wingedsheep.sdk.core.Subtype.ALL_BASIC_LAND_TYPES }
                            ?: emptySet()
                    }.toSet().size
                }
                is SelectionRestriction.ReducedMinimumIfMatches -> Int.MAX_VALUE
                is SelectionRestriction.MaxAffordablePayment -> {
                    // Cap at what the payer could actually pay for: floor(available / per-card).
                    // Available mana counts floating mana plus untapped sources, matching the
                    // affordability pre-pass of the downstream Gate.MayPay. The life axis caps at
                    // floor(life / per-card) — payable down to 0 (CR 119.4), never while the
                    // payer can't pay life (CR 119.8).
                    val payerId = TargetResolutionUtils
                        .resolvePlayerTarget(EffectTarget.PlayerRef(restriction.payer), context, state)
                        ?: context.controllerId
                    val manaCap = if (restriction.manaPerSelected <= 0) Int.MAX_VALUE
                        else manaSolver.getAvailableManaCount(state, payerId) / restriction.manaPerSelected
                    val lifeCap = when {
                        restriction.lifePerSelected <= 0 -> Int.MAX_VALUE
                        state.isLifePaymentBlocked(payerId, LifePaymentPurpose.OTHER) -> 0
                        else -> maxOf(0, state.lifeTotal(payerId)) / restriction.lifePerSelected
                    }
                    val publicManaCap = if (manaSolver.mayHoldHiddenManaAbilities(state, payerId)) Int.MAX_VALUE else manaCap
                    publicPayment = minOf(publicPayment, publicManaCap, lifeCap)
                    minOf(manaCap, lifeCap)
                }
            }
            if (restriction is SelectionRestriction.MaxAffordablePayment) payment = minOf(payment, limit)
            else cards = minOf(cards, limit)
        }
        return SelectionLimits(payment, publicPayment, cards)
    }

    private fun spellFaces(
        state: GameState, cards: List<EntityId>, effect: SelectFromCollectionEffect, context: EffectContext
    ): Map<EntityId, List<Int>> = buildMap {
        val predicateContext = PredicateContext.fromEffectContext(context)
        for (id in cards) {
            if (id in state.getBattlefield()) continue
            val card = state.getEntity(id)?.get<CardComponent>() ?: continue
            val definition = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            val faces = buildList {
                // A split card's combined characteristics are not a castable face.
                if (!definition.isSplit) add(-1 to card)
                if (id in state.getHand(context.controllerId) && com.wingedsheep.engine.mechanics.SplitSpellCasts.hasFuse(definition)) {
                    val fused = com.wingedsheep.engine.mechanics.SplitSpellCasts.fusedDefinition(definition)
                    add(com.wingedsheep.engine.mechanics.SplitSpellCasts.FUSED_FACE to card.copy(
                        manaCost = fused.manaCost, typeLine = fused.typeLine, colors = fused.colors,
                        oracleText = fused.oracleText, baseKeywords = fused.keywords))
                }
                if (definition.layout == com.wingedsheep.sdk.model.CardLayout.MODAL_DFC) {
                    definition.backFace?.let { face ->
                        add(-2 to card.copy(
                            name = face.name, typeLine = face.typeLine, manaCost = face.manaCost,
                            oracleText = face.oracleText, baseStats = face.creatureStats,
                            baseKeywords = face.keywords, colors = face.colors
                        ))
                    }
                }
                if (!definition.isPreparation) definition.cardFaces.forEachIndexed { index, face ->
                    add(index to card.copy(
                        name = face.name, typeLine = face.typeLine, manaCost = face.manaCost,
                        oracleText = face.oracleText, baseKeywords = face.keywords, colors = face.manaCost.colors
                    ))
                }
            }.filter { (index, face) ->
                // Nor is an aftermath half anywhere but in a graveyard (CR 702.127a).
                !face.typeLine.isLand && com.wingedsheep.engine.mechanics.AftermathCasts.zoneFailure(
                    state, definition,
                    com.wingedsheep.engine.core.CastSpell(context.controllerId, id, faceIndex = index.takeIf { it >= 0 })
                ) == null
            }.filter { (_, face) ->
                val candidateState = if (face === card) state else state.updateEntity(id) { it.with(face) }
                // The candidate is outside the battlefield; its face overlay changes no projected permanent.
                predicateEvaluator.matches(candidateState, state.projectedState, id, effect.filter, predicateContext)
            }.map { it.first }
            if (faces.isNotEmpty()) put(id, faces)
        }
    }

    /**
     * @param cards The cards presented as selectable options in the decision
     * @param allCards The full collection for remainder computation (defaults to [cards]).
     *   When a filter narrows the selectable options, allCards should contain all cards
     *   so that non-eligible cards are included in the remainder.
     * @param lookOnly The effect asked for no cards at all (a search for X cards with X = 0), so the
     *   decision only shows them. It isn't a library-search pick: nothing was sought that could
     *   fail to be found, and a client must not answer it unseen as a failed search.
     */
    private fun createDecision(
        state: GameState,
        context: EffectContext,
        effect: SelectFromCollectionEffect,
        cards: List<EntityId>,
        minSelections: Int,
        maxSelections: Int,
        decidingPlayerId: EntityId? = null,
        allCards: List<EntityId> = cards,
        nonSelectableCards: List<EntityId> = emptyList(),
        controllerPermanentColors: Set<com.wingedsheep.sdk.core.Color>? = null,
        conditionalMinimums: List<ConditionalSelectionMinimum> = emptyList(),
        spellFaces: Map<EntityId, List<Int>>? = null,
        hiddenDeciders: List<EntityId> = emptyList(),
        lookOnly: Boolean = false
    ): EffectResult {
        // A searcher someone else controls while they search (Opposition Agent) doesn't make the pick.
        val playerId = LibrarySearchControl.decider(
            context.pipeline.storedCollections, effect.from, decidingPlayerId ?: context.controllerId
        )
        val sourceName = context.sourceId?.let { sourceId ->
            state.getEntity(sourceId)?.get<CardComponent>()?.name
        }

        // Build card info for hidden-zone cards (library cards are normally hidden)
        val allDisplayCards = cards + nonSelectableCards
        val cardInfoMap = allDisplayCards.associateWith { cardId ->
            val container = state.getEntity(cardId)
            val cardComponent = container?.get<CardComponent>()
            SearchCardInfo(
                name = cardComponent?.name ?: "Unknown",
                manaCost = cardComponent?.manaCost?.toString() ?: "",
                typeLine = cardComponent?.typeLine?.toString() ?: "",
                imageUri = null,
                colors = if (cardComponent == null) emptyList() else state.projectedState.colorsOf(cardId).toList(),
                power = if (effect.restrictions.any {
                        it is SelectionRestriction.OnePerPower || it is SelectionRestriction.TotalPowerAtLeast ||
                            it is SelectionRestriction.TotalPowerAtMost
                    }) powerOf(state, cardId) else cardComponent?.baseStats?.basePower,
                zone = state.logicalZone(cardId)?.zoneType
            )
        }

        // A choice among cards outside the game (a wish, Learn) says so: the cards on offer come
        // from a zone the player never otherwise sees, and "Choose up to 1 card" alone reads as if
        // they were drawn from nowhere.
        val fromOutside = cards.isNotEmpty() &&
            cards.all { state.logicalZone(it)?.zoneType == com.wingedsheep.sdk.core.Zone.SIDEBOARD }
        val where = if (fromOutside) " from outside the game" else ""
        // `{counter}` names the counter kind a `CounterKindsAmong` loop is visiting ("Choose a
        // token to get a {counter} counter" — Exotic Pets), so each per-kind pick says which.
        val prompt = effect.prompt?.let { template ->
            val text = context.chosenCounterType?.let { template.replace("{counter}", it.printed) } ?: template
            if ("{object}" in text) {
                val name = context.iterationEntityId?.let { state.getEntity(it)?.get<CardComponent>()?.name }
                text.replace("{object}", name ?: "this permanent")
            } else text
        } ?: when {
            minSelections == maxSelections -> "Choose $minSelections card${if (minSelections != 1) "s" else ""}$where"
            minSelections == 0 -> "Choose up to $maxSelections card${if (maxSelections != 1) "s" else ""}$where"
            else -> "Choose $minSelections to $maxSelections cards$where"
        }

        val librarySearch = !lookOnly && context.pipeline.storedCollections[PipelineState.searchedKey(effect.from)]
            .orEmpty().isNotEmpty()
        // The controlling player picks for the searcher, and what they find is exiled for the picker.
        val controlledSearch = playerId != (decidingPlayerId ?: context.controllerId)

        val decision = { decisionId: String -> SelectCardsDecision(
            id = decisionId,
            playerId = playerId,
            prompt = if (controlledSearch) {
                // The authored prompt speaks to the searcher, and names a destination the cards
                // won't reach: say whose search it is and where the found cards go instead.
                val what = prompt.replace(Regex("\\byour\\b"), "their").replace(Regex(" to put .*$"), "")
                "You control your opponent's search. $what — the cards found are exiled, and you may play them"
            } else prompt,
            context = DecisionContext(
                sourceId = context.sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            options = cards,
            minSelections = minSelections,
            maxSelections = maxSelections,
            ordered = false,
            cardInfo = cardInfoMap,
            selectedLabel = if (controlledSearch) "Exile — you may play it" else effect.selectedLabel,
            remainderLabel = effect.remainderLabel,
            useTargetingUI = effect.useTargetingUI,
            previouslyChosenPermanents = previousPicks(state, effect),
            nonSelectableOptions = nonSelectableCards,
            onePerCardType = effect.restrictions.any { it is SelectionRestriction.OnePerCardType },
            onePerColor = effect.restrictions.any { it is SelectionRestriction.OnePerColor },
            availableColors = controllerPermanentColors?.map { it.name },
            onePerCardName = effect.restrictions.any { it is SelectionRestriction.OnePerCardName },
            onePerBasicLandType = effect.restrictions.any { it is SelectionRestriction.OnePerBasicLandType },
            onePerPower = effect.restrictions.any { it is SelectionRestriction.OnePerPower },
            onePerManaValue = effect.restrictions.any { it is SelectionRestriction.OnePerManaValue },
            maxTotalManaValue = effect.restrictions
                .filterIsInstance<SelectionRestriction.TotalManaValueAtMost>()
                .also {
                    require(it.size <= 1) {
                        "SelectFromCollectionEffect has multiple TotalManaValueAtMost restrictions; " +
                            "compose a single cap instead."
                    }
                }
                .singleOrNull()?.max,
            minDistinctCardTypes = effect.restrictions.filterIsInstance<SelectionRestriction.DistinctCardTypesAtLeast>()
                .maxOfOrNull { it.min },
            minTotalPower = effect.restrictions.filterIsInstance<SelectionRestriction.TotalPowerAtLeast>()
                .maxOfOrNull { it.min },
            maxTotalPower = effect.restrictions
                .filterIsInstance<SelectionRestriction.TotalPowerAtMost>()
                .also {
                    require(it.size <= 1) {
                        "SelectFromCollectionEffect has multiple TotalPowerAtMost restrictions; " +
                            "compose a single cap instead."
                    }
                }
                .singleOrNull()?.max,
            conditionalMinimums = conditionalMinimums,
            librarySearch = librarySearch,
            declineLabel = if (librarySearch && minSelections == 0) "Fail to find" else null
        ) }

        val continuation = SelectFromCollectionContinuation(
            playerId = playerId,
            sourceId = context.sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            allCards = allCards,
            sourceCollection = effect.from,
            storeSelected = effect.storeSelected,
            storeRemainder = effect.storeRemainder,
            storedCollections = context.pipeline.storedCollections,
            restrictions = effect.restrictions,
            spellFaces = spellFaces,
            shownCards = allDisplayCards,
            // Only a fixed count leaves the answer's size to the hidden cards: "choose up to" and
            // "any number" sizes are the chooser's own choice, which a later skip may follow.
            hiddenPoolDeciders = if (effect.selection is SelectionMode.ChooseExactly) hiddenDeciders else emptyList()
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation))
    }

    private fun conditionalMinimumsFor(
        state: GameState,
        context: EffectContext,
        contextSelectionCollection: String,
        restrictions: List<SelectionRestriction>,
        eligibleCards: List<EntityId>,
        requiredSelections: Int
    ): List<ConditionalSelectionMinimum> {
        if (requiredSelections <= 0) return emptyList()
        val predicateContext = PredicateContext.fromEffectContext(context)
        return restrictions.mapNotNull { restriction ->
            val reduced = restriction as? SelectionRestriction.ReducedMinimumIfMatches ?: return@mapNotNull null
            if (reduced.reducedMinimum >= requiredSelections) return@mapNotNull null
            val unknown = context.pipeline.storedCollections[
                com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.UNDEFINED + ":" + contextSelectionCollection
            ].orEmpty().toSet()
            val matchingOptions = eligibleCards.filter { cardId ->
                val filter = if (cardId in unknown) com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations
                    .filterForUndefinedCharacteristics(reduced.filter) ?: return@filter false else reduced.filter
                predicateEvaluator.matches(state, state.projectedState, cardId, filter, predicateContext)
            }
            if (matchingOptions.size < reduced.requiredMatches) return@mapNotNull null
            ConditionalSelectionMinimum(
                requiredSelections = requiredSelections,
                minimumSelections = reduced.reducedMinimum,
                matchingOptions = matchingOptions,
                requiredMatches = reduced.requiredMatches,
                description = reduced.description
            )
        }
    }

    companion object {
        /**
         * "Choose which spell to cast": the option prompt naming each castable face of [cardId]
         * ([faces], indexed as [SelectFromCollectionContinuation.spellFaces] holds them). The
         * caller supplies the continuation, which reads the answer as an index into [faces].
         */
        fun spellFaceQuestion(
            state: GameState,
            cardRegistry: CardRegistry,
            playerId: EntityId,
            sourceId: EntityId?,
            sourceName: String?,
            cardId: EntityId,
            faces: List<Int>,
        ): (String) -> com.wingedsheep.engine.core.ChooseOptionDecision {
            val card = state.getEntity(cardId)?.get<CardComponent>()
                ?: error("Spell card $cardId is missing")
            val definition = cardRegistry.getCard(card.cardDefinitionId)
            val options = faces.map {
                when (it) {
                    -1 -> card.name
                    -2 -> definition!!.backFace!!.name
                    com.wingedsheep.engine.mechanics.SplitSpellCasts.FUSED_FACE -> "${card.name} (fused)"
                    else -> definition!!.cardFaces[it].name
                }
            }
            return { id ->
                com.wingedsheep.engine.core.ChooseOptionDecision(
                    id = id, playerId = playerId, prompt = "Choose which spell to cast",
                    context = DecisionContext(sourceId = sourceId, sourceName = sourceName, phase = DecisionPhase.RESOLUTION),
                    options = options,
                    optionCardIds = faces.indices.associateWith { listOf(cardId) }
                )
            }
        }
    }
}
