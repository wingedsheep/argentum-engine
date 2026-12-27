package com.wingedsheep.engine.mechanics.stack

import com.wingedsheep.engine.state.components.identity.entryReplacements
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutorRegistry
import com.wingedsheep.engine.handlers.effects.copy.withCopyIdentity
import com.wingedsheep.engine.state.components.identity.revertTextBoxExchange
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.*
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.targets.*

/**
 * Resolves a permanent spell (CR 608.3): asks the "as this enters" questions its replacement effects
 * pose (CR 614.12) — pausing for each — and then puts it onto the battlefield through [PermanentEntry].
 */
internal class PermanentSpellResolver(
    private val cardRegistry: CardRegistry,
    private val effects: EffectExecutorRegistry,
    private val predicateEvaluator: PredicateEvaluator,
    private val permanentEntry: PermanentEntry,
    private val zones: com.wingedsheep.engine.handlers.effects.ZoneTransitionService,
    private val entersWithChoicePrompt: EntersWithChoicePrompt
) {
    private val amountEvaluator = predicateEvaluator.amounts
    /**
     * Resolve a permanent spell - put it on the battlefield.
     * May pause for player input (e.g., Clone choosing a creature to copy).
     *
     * Before the permanent enters, its "as this enters" replacement effects (CR 614.12) each ask
     * their question in turn — enters as a copy, the enters-with choices, amplify, exile-for-counters,
     * devour, then "pay life or enter tapped". The first one that has something to ask pauses
     * resolution; its continuation resumer completes the entry.
     */
    fun resolvePermanentSpell(
        resolvingState: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardComponent: CardComponent?
    ): ExecutionResult {
        // "If a creature would enter under an opponent's control, it enters under your control
        // instead" (Gather Specimens) applies before every other replacement that modifies how it
        // enters — so it is settled first, and the new controller answers the questions below.
        val state = stampEntryController(resolvingState, spellId, spellComponent)
        val controllerId = entryController(state, spellId, spellComponent)
        val ownerId = cardComponent?.ownerId ?: controllerId

        val cardDef = cardComponent?.cardDefinitionId?.let { cardRegistry.getCard(it) }
        // A granted "they enter as copies of the chosen creature" (Mystic Reflection) is a copy
        // effect too: install it and skip the spell's own copy choice — in either order the
        // permanent would end up a copy of the bound object. Grants copying different objects are
        // ordered by the controller (CR 616.1), which comes down to choosing the copy applied last.
        // A face-down spell is modified too, becoming a copy under its face-down status (CR 708.10).
        if (cardComponent != null) {
            val granted = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.find(state, spellId, predicateEvaluator, controllerId)
            if (granted != null) {
                if (granted.needsOrder) {
                    return state.suspendForDecision(
                        com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.question(
                            state, granted.options, spellId, cardComponent.name, controllerId),
                        GrantedEntryCopyOrderContinuation(spellId, granted.options, replay = null),
                    )
                }
                return resolveWithGrantedCopy(state, spellId, granted.choice)
            }
        }
        if (cardDef != null && !spellComponent.castFaceDown) {
            pauseForEntersAsCopy(state, spellId, spellComponent, cardComponent, cardDef, controllerId, ownerId)
                ?.let { return it }
        }
        return resolveRemainingEntry(state, spellId, spellComponent, cardComponent)
    }

    /**
     * Record on the resolving spell the player a [com.wingedsheep.sdk.scripting.RedirectEntryController]
     * makes it enter under, judged on the spell as it would enter (a face-down spell as a 2/2
     * creature). No-op when nothing redirects it, or when it was already recorded.
     */
    private fun stampEntryController(state: GameState, spellId: EntityId, spellComponent: SpellOnStackComponent): GameState {
        if (state.getEntity(spellId)?.has<EntryControllerComponent>() != false) return state
        val redirected = com.wingedsheep.engine.handlers.effects.EntryControllerRedirects.resolveCard(
            state, spellId, spellComponent.casterId, cardRegistry, predicateEvaluator,
            faceDown = spellComponent.castFaceDown,
        )
        if (redirected == spellComponent.casterId) return state
        return state.updateEntity(spellId) { it.with(EntryControllerComponent(redirected)) }
    }

    /** Who the resolving spell enters under, before an as-enters opponent choice (Captive Audience). */
    private fun entryController(state: GameState, spellId: EntityId, spellComponent: SpellOnStackComponent): EntityId =
        state.getEntity(spellId)?.get<EntryControllerComponent>()?.playerId ?: spellComponent.casterId

    /**
     * Finish resolving a permanent spell once its EntersOnlyIfPaid question is answered: [paid], the
     * rest of its entry runs; otherwise it goes to its owner's graveyard and never enters.
     */
    fun resolveAfterEntryPayment(state: GameState, spellId: EntityId, paid: Boolean): ExecutionResult {
        val container = state.getEntity(spellId)
            ?: return ExecutionResult.error(state, "Spell entity not found: $spellId")
        val spellComponent = container.get<SpellOnStackComponent>()
            ?: return ExecutionResult.error(state, "Spell has no SpellOnStackComponent")
        val cardComponent = container.get<CardComponent>()
        if (!paid) {
            return putIntoGraveyardInsteadOfEntering(state, spellId, cardComponent?.ownerId ?: spellComponent.casterId)
        }
        return resolveRemainingEntry(state, spellId, spellComponent, cardComponent, entryPaid = true)
    }

    /**
     * The unpaid half of EntersOnlyIfPaid: the resolving card goes from the stack to its owner's
     * graveyard instead of entering. It resolved — it was not countered — and a graveyard
     * replacement (Rest in Peace) or a stack-exit rider (flashback) still decides where it lands.
     *
     * With [entryRedirect] it is instead a battlefield-entry replacement that sent the permanent
     * elsewhere ("if a creature would enter and it wasn't cast, exile it instead" catching a copy of
     * a creature spell, which wasn't cast — CR 707.10): it goes to that replacement's zone. A spell
     * copy that lands there is no token yet and ceases to exist as a copy of a card outside the stack.
     */
    private fun putIntoGraveyardInsteadOfEntering(
        state: GameState,
        spellId: EntityId,
        ownerId: EntityId,
        entryRedirect: com.wingedsheep.engine.handlers.effects.ZoneChangeRedirectResult? = null,
    ): ExecutionResult {
        val container = state.getEntity(spellId)
            ?: return ExecutionResult.error(state, "Spell entity not found: $spellId")
        val redirect = entryRedirect ?: com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
            .checkZoneChangeRedirect(state, spellId, Zone.STACK, Zone.GRAVEYARD, predicateEvaluator = predicateEvaluator)
        val destZone = StackExitRider.overrideZone(container) ?: redirect.destinationZone
        // The resolving spell has already been taken off the stack (SpellResolver does that before
        // a permanent spell's entry), so it only needs its stack-only components stripped and a
        // place in its new zone — what [StackExitRider.moveOffStack] does for a spell still there.
        val offStack = if (spellId in state.stack) state.removeFromStack(spellId)
        else state.withoutObjectGrants(spellId).withoutObjectKeywordGrants(spellId)
        var newState = com.wingedsheep.engine.mechanics.CastCharacteristics.end(offStack, spellId)
        // So does text it took on for the entry, before the copy it sits on top of.
        newState = newState.updateEntity(spellId) { it.revertTextBoxExchange(cardRegistry) }
        // A spell that took on a copied identity as it would enter (a Clone copying Mox Diamond)
        // is its printed card again once it goes elsewhere (CR 400.7).
        val copyOf = container.get<com.wingedsheep.engine.state.components.identity.CopyOfComponent>()
        copyOf?.originalCardComponent?.let { original ->
            newState = newState.updateEntity(spellId) { c ->
                c.withCopyIdentity(original, cardRegistry)
                    .without<com.wingedsheep.engine.state.components.identity.CopyOfComponent>()
            }
        }
        val name = newState.getEntity(spellId)?.get<CardComponent>()?.name ?: "Unknown"
        newState = newState.updateEntity(spellId) { c ->
            c.without<SpellOnStackComponent>()
                .without<EntryControllerComponent>()
                .without<com.wingedsheep.engine.state.components.identity.TextReplacementComponent>()
                .without<TargetsComponent>()
                .without<com.wingedsheep.engine.state.components.identity.AfterResolveDestinationComponent>()
        }
        newState = newState.addToZone(ZoneKey(ownerId, destZone), spellId)
        val event = ZoneChangeEvent(
            spellId, name, Zone.STACK, destZone, ownerId,
            oldObject = state.objectRef(spellId), newObject = newState.objectRef(spellId)
        )
        if (destZone == Zone.GRAVEYARD) {
            newState = com.wingedsheep.engine.handlers.effects.ZoneTransitionService
                .recordSpellGraveyardArrival(newState, spellId, ownerId)
        }
        if (destZone == Zone.EXILE && redirect.linkSourceId != null) {
            newState = com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
                .linkExiledToSource(newState, spellId, redirect.linkSourceId)
        }
        val shuffle = destZone == Zone.LIBRARY && redirect.libraryPlacementFor(destZone) ==
            com.wingedsheep.engine.handlers.effects.LibraryPlacement.Shuffled
        if (shuffle) newState = SpellZoneMoves.shuffleOwnerLibrary(newState, ownerId)
        val (afterRider, riderEvents) = redirect.additionalEffect
            ?.takeIf { destZone == redirect.destinationZone }
            ?.let { extra ->
                com.wingedsheep.engine.handlers.effects.ZoneMovementUtils.applyReplacementAdditionalEffect(
                    zones, newState, extra, redirect.effectControllerId, spellId,
                    sourceId = redirect.effectSourceId, riderTiming = redirect.riderTiming
                )
            } ?: (newState to emptyList())
        val shuffled = if (shuffle) listOf(LibraryShuffledEvent(ownerId, causeControllerId = redirect.effectControllerId))
            else emptyList()
        return ExecutionResult.success(afterRider, listOf(event) + shuffled + riderEvents)
    }

    /**
     * Install the granted entry copy [choice] on the resolving spell, spend every grant that
     * modifies its entry, and finish entry from the copied identity.
     */
    fun resolveWithGrantedCopy(
        state: GameState,
        spellId: EntityId,
        choice: com.wingedsheep.engine.handlers.effects.copy.EntryCopyChoice,
    ): ExecutionResult {
        // Judged under the player it enters under — a Gather Specimens redirect was recorded on the
        // spell before the copy question, so "creatures you control enter as a copy" reads that player.
        val entrantController = state.getEntity(spellId)?.get<SpellOnStackComponent>()
            ?.let { entryController(state, spellId, it) }
        val granted = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.find(
            state, spellId, predicateEvaluator, entrantController
        ) ?: return resolveAfterEntryCopy(state, spellId)
        val copied = com.wingedsheep.engine.handlers.effects.copy.EffectCopyEntry.apply(state, spellId, granted.chosen(choice))
        return resolveAfterEntryCopy(
            com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.spend(copied, granted), spellId)
    }

    /**
     * The as-enters steps after "enters as a copy" has been settled. The copy applies first: CR
     * 614.12 picks the entry replacements from the permanent as it would exist on the battlefield,
     * taking into account replacement effects that already modified its entry. So once the spell
     * has taken on the copied identity, its remaining choices and entry replacements are the copied
     * card's — a Clone copying a "choose a color" permanent makes a color choice of its own; the
     * original's choice is not a copiable value.
     *
     * Called by the clone resumer with the copy already stamped on the spell; reads the spell's
     * current components so the copied definition drives every step.
     */
    fun resolveAfterEntryCopy(state: GameState, spellId: EntityId): ExecutionResult {
        val container = state.getEntity(spellId)
            ?: return ExecutionResult.error(state, "Spell entity not found: $spellId")
        val spellComponent = container.get<SpellOnStackComponent>()
            ?: return ExecutionResult.error(state, "Spell has no SpellOnStackComponent")
        return resolveRemainingEntry(state, spellId, spellComponent, container.get<CardComponent>())
    }

    private fun resolveRemainingEntry(
        resolvingState: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        resolvingCard: CardComponent?,
        entryPaid: Boolean = false,
    ): ExecutionResult {
        val controllerId = entryController(resolvingState, spellId, spellComponent)
        // Text it would have on the battlefield (Volrath's Shapeshifter) supplies the choices and
        // replacements below (CR 614.12).
        val state = if (spellComponent.castFaceDown) resolvingState
            else com.wingedsheep.engine.mechanics.GraveyardText.apply(resolvingState, spellId, controllerId, cardRegistry)
        val cardComponent = if (state === resolvingState) resolvingCard else state.getEntity(spellId)?.get<CardComponent>()
        val ownerId = cardComponent?.ownerId ?: controllerId
        val cardDef = cardComponent?.cardDefinitionId?.let { cardRegistry.getCard(it) }
        // A battlefield-entry replacement that sends it elsewhere instead — Hallowed Moonlight's
        // "if a creature would enter and it wasn't cast, exile it instead" catching a copy of a
        // creature spell (a copy put onto the stack wasn't cast, CR 707.10). Judged on the permanent
        // as it would exist on the battlefield, once any entry copy has settled (CR 614.12), and
        // before every as-enters question, since a permanent that never enters asks none.
        val entryRedirect = com.wingedsheep.engine.handlers.effects.ZoneMovementUtils.checkZoneChangeRedirect(
            state, spellId, Zone.STACK, Zone.BATTLEFIELD, predicateEvaluator = predicateEvaluator,
            entersAsCreature = {
                com.wingedsheep.engine.handlers.effects.EntryCharacteristics.wouldBeCreature(
                    state, spellId, controllerId, entryCopy = null, faceDown = spellComponent.castFaceDown,
                    cardRegistry, predicateEvaluator
                )
            }
        )
        if (entryRedirect.destinationZone != Zone.BATTLEFIELD) {
            return putIntoGraveyardInsteadOfEntering(state, spellId, ownerId, entryRedirect)
        }
        // "If this would enter, you may [pay] instead. If you don't, put it into its owner's
        // graveyard" (EntersOnlyIfPaid). Asked of the permanent as it would exist on the battlefield
        // (CR 614.12) — after any entry copy, so a Clone copying Mox Diamond pays and a Mox Diamond
        // entering as a copy of something else doesn't — and before every other as-enters question,
        // since it decides whether the permanent enters at all. Unaffordable, it goes straight to
        // the graveyard.
        val entryCost = com.wingedsheep.engine.handlers.effects.EntryPayment.costOf(cardDef, state, spellId)
        if (entryCost != null && !entryPaid && cardComponent != null && !spellComponent.castFaceDown) {
            com.wingedsheep.engine.handlers.effects.EntryPayment.sacrificeAll(
                state, controllerId, spellId, entryCost, zones
            )?.let { sacrifice ->
                val result = resolveRemainingEntry(sacrifice.state, spellId, spellComponent, cardComponent, entryPaid = true)
                return result.copy(events = sacrifice.events + result.events)
            }
            if (!com.wingedsheep.engine.handlers.effects.EntryPayment.canPay(
                    state, controllerId, entryCost, spellId, cardRegistry, predicateEvaluator)
            ) {
                return putIntoGraveyardInsteadOfEntering(state, spellId, ownerId)
            }
            return com.wingedsheep.engine.handlers.effects.EntryPayment.ask(
                state, controllerId, spellId, cardComponent.name, entryCost, predicateEvaluator,
                EntersOnlyIfPaidSpellContinuation(spellId, controllerId, entryCost),
                optional = com.wingedsheep.engine.handlers.effects.EntryPayment.clauseOf(cardDef, state, spellId)?.paymentOptional ?: true,
            )
        }
        if (cardDef != null && !spellComponent.castFaceDown) {
            pauseForFirstEntersWithChoice(state, spellId, cardComponent, cardDef, controllerId, ownerId)
                ?.let { return it }
            pauseForRevealCounters(state, spellId, cardComponent, cardDef, controllerId, ownerId)
                ?.let { return it }
            pauseForExileCounters(state, spellId, spellComponent, cardComponent, cardDef, controllerId, ownerId)
                ?.let { return it }
            pauseForDevour(state, spellId, cardComponent, cardDef, controllerId, ownerId)
                ?.let { return it }
        }

        // Check for "pay life or enter tapped" (shock lands) before entering the battlefield
        if (cardDef != null && !spellComponent.castFaceDown) {
            pauseForPayLifeOrEnterTapped(state, spellId, cardComponent, cardDef, controllerId, ownerId)
                ?.let { return it }
        }

        return enterBattlefield(state, spellId, spellComponent, cardComponent, cardDef, controllerId)
    }

    /** Check for EntersAsCopy replacement effect before entering the battlefield (Clone, Mockingbird). */
    private fun pauseForEntersAsCopy(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardComponent: CardComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition,
        controllerId: EntityId,
        ownerId: EntityId
    ): ExecutionResult? {
        val entersAsCopy = cardDef.entryReplacements(state, spellId).filterIsInstance<EntersAsCopy>()
            .firstOrNull { it.copyOf == null }
            ?.takeIf {
                com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements.entersAsCopyConditionHolds(
                    state, spellId, controllerId, it, predicateEvaluator
                )
            }
            ?.let {
                com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements.withConditionalExceptions(
                    state, spellId, controllerId, it, predicateEvaluator
                )
            }
        if (entersAsCopy != null) {
            // Find candidates to copy. Battlefield copies (Clone) read permanents in play;
            // graveyard copies (Superior Spider-Man) read creature cards across every graveyard.
            val copyFilter = entersAsCopy.copyFilter
            val copyFromGraveyard = entersAsCopy.copyFromZone == Zone.GRAVEYARD
            val candidatePool = if (copyFromGraveyard) {
                state.turnOrder.flatMap { state.getGraveyard(it) }
            } else {
                state.getBattlefield()
            }
            var candidates = candidatePool.filter { entityId ->
                predicateEvaluator.matches(
                    state, state.projectedState, entityId, copyFilter,
                    PredicateContext(controllerId = controllerId)
                )
            }

            // Filter by mana value ≤ total mana spent (for Mockingbird-style effects)
            if (entersAsCopy.filterByTotalManaSpent) {
                val xValue = spellComponent.xValue ?: 0
                // Total mana spent = X + non-X portion of mana cost
                val baseNonXCost = cardComponent.manaCost.symbols
                    .filterNot { it is com.wingedsheep.sdk.core.ManaSymbol.X }
                    .sumOf { it.cmc }
                val totalManaSpent = xValue + baseNonXCost
                candidates = candidates.filter { entityId ->
                    val targetCard = state.getEntity(entityId)?.get<CardComponent>()
                    (targetCard?.manaValue ?: 0) <= totalManaSpent
                }
            }

            if (candidates.size >= (if (entersAsCopy.additionalExileCounters != null) 2 else 1)) {
                // Present the selection decision
                val filterDesc = copyFilter.description
                val whereDesc = if (copyFromGraveyard) "$filterDesc card in a graveyard" else "$filterDesc"
                // Store the operation that consumes the copy choice.
                val continuation = CloneEntersContinuation(
                    spellId = spellId,
                    controllerId = controllerId,
                    ownerId = ownerId,
                    castFaceDown = spellComponent.castFaceDown,
                    additionalSubtypes = entersAsCopy.additionalSubtypes,
                    additionalColors = entersAsCopy.additionalColors,
                    additionalKeywords = entersAsCopy.additionalKeywords,
                    exceptions = entersAsCopy.exceptions,
                    nameOverride = entersAsCopy.nameOverride,
                    powerOverride = entersAsCopy.powerOverride,
                    toughnessOverride = entersAsCopy.toughnessOverride,
                    exileCopiedCard = entersAsCopy.exileCopiedCard,
                    whenCopied = entersAsCopy.whenCopied,
                    entersWithCounters = entersAsCopy.entersWithCounters,
                    duration = entersAsCopy.duration
                )
                return state.suspendForDecision(
                    question = { decisionId ->
                        SelectCardsDecision(
                            id = decisionId,
                            playerId = controllerId,
                            prompt = if (entersAsCopy.additionalExileCounters != null) {
                                CopyExilePair.prompt(entersAsCopy)
                            } else if (entersAsCopy.optional) {
                                "You may choose a $whereDesc to copy"
                            } else {
                                "Choose a $whereDesc to copy"
                            },
                            context = DecisionContext(
                                sourceId = spellId,
                                sourceName = cardComponent.name,
                                phase = DecisionPhase.RESOLUTION
                            ),
                            options = candidates,
                            minSelections = if (entersAsCopy.optional) 0 else 1,
                            maxSelections = 1,
                            // Battlefield copies click permanents in-place; graveyard copies use the
                            // modal card-list overlay (graveyards aren't on the battlefield).
                            useTargetingUI = !copyFromGraveyard
                        )
                    },
                    answer = { continuation.copy(exilePair = CopyExilePair.start(entersAsCopy, it)) }
                )
            }
            // No matching permanents on battlefield - fall through to enter as itself (0/0)
        }
        return null
    }

    private fun pauseForFirstEntersWithChoice(
        state: GameState,
        spellId: EntityId,
        cardComponent: CardComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition,
        controllerId: EntityId,
        ownerId: EntityId
    ): ExecutionResult? {
        // Check for EntersWithChoice replacement effects (color first, then creature type, then creature)
        // Process in priority order: COLOR → CREATURE_TYPE → CREATURE_ON_BATTLEFIELD
        // When a card has multiple choices (e.g., Riptide Replicator: color + creature type),
        // the first one pauses; its continuation resumer chains to the next.
        val printedChoices = cardDef.entryReplacements(state, spellId).filterIsInstance<EntersWithChoice>()
        // Granted Riot ("Other Spiders you control have riot") is not printed on the entering
        // spell, so synthesize its enters-with choice — one per granting lord (CR 702.136b) —
        // when a battlefield lord grants RIOT to it.
        val grantedRiotCount = com.wingedsheep.engine.mechanics.RiotSynthesis
            .grantedRiotInstanceCount(state, spellId, cardRegistry, predicateEvaluator)
        val syntheticRiotChoice = if (grantedRiotCount > 0) {
            com.wingedsheep.engine.mechanics.RiotSynthesis.grantedChoice(state, spellId, cardRegistry, predicateEvaluator, grantedRiotCount)
        } else null
        // Granted read ahead ("Sagas you control have read ahead") likewise synthesizes the Saga's
        // NUMBER choice; it is answered like a printed one.
        val readAheadChoice = com.wingedsheep.engine.mechanics.ReadAheadSynthesis
            .grantedChoice(state, spellId, cardDef, cardRegistry, predicateEvaluator)
        val entersWithChoices = printedChoices + listOfNotNull(syntheticRiotChoice, readAheadChoice)
        val firstChoice = entersWithChoices
            .sortedBy { it.choiceType.ordinal }
            .firstOrNull()
        if (firstChoice != null) {
            val isSynthetic = firstChoice === syntheticRiotChoice
            val result = entersWithChoicePrompt.pauseForEntersWithChoice(
                state, spellId, controllerId, ownerId, cardComponent, firstChoice,
                syntheticRiot = isSynthetic,
                syntheticRiotRemaining = if (isSynthetic) grantedRiotCount - 1 else 0
            )
            if (result != null) return result
            // null means choice couldn't be presented (e.g., no creatures on battlefield) — fall through
        }
        return null
    }

    private fun pauseForRevealCounters(
        state: GameState,
        spellId: EntityId,
        cardComponent: CardComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition,
        controllerId: EntityId,
        ownerId: EntityId
    ): ExecutionResult? {
        // Check for EntersWithRevealCounters replacement effect (Amplify mechanic)
        val revealCountersEffect = cardDef.entryReplacements(state, spellId).filterIsInstance<com.wingedsheep.sdk.scripting.EntersWithRevealCounters>().firstOrNull()
        if (revealCountersEffect != null) {
            // Find cards in the reveal source zone that match the effect's filter
            val revealZone = ZoneKey(controllerId, revealCountersEffect.revealSource)
            val predicateContext = PredicateContext(controllerId = controllerId, sourceId = spellId)
            val validCards = state.getZone(revealZone).filter { cardId ->
                predicateEvaluator.matches(state, state.projectedState, cardId, revealCountersEffect.filter, predicateContext)
            }

            // Amplify reveals from the hand: which of its cards share a type is hidden, so a
            // non-empty hand is asked even with nothing to reveal (#3340). That empty selection is
            // forced and is answered without a prompt. Only an empty zone skips the question.
            val ask = validCards.isNotEmpty() ||
                (revealCountersEffect.revealSource.isHidden && state.getZone(revealZone).isNotEmpty())
            if (ask) {
                val continuation = RevealCountersContinuation(
                    spellId = spellId,
                    controllerId = controllerId,
                    ownerId = ownerId,
                    counterType = revealCountersEffect.counterType,
                    countersPerReveal = revealCountersEffect.countersPerReveal
                )
                return state.suspendForDecision(
                    question = { decisionId ->
                        SelectCardsDecision(
                            id = decisionId,
                            playerId = controllerId,
                            prompt = "Reveal cards from your ${revealCountersEffect.revealSource.name.lowercase()} that match ${cardComponent.name} (${revealCountersEffect.countersPerReveal} ${revealCountersEffect.counterType.printed} counter${if (revealCountersEffect.countersPerReveal > 1) "s" else ""} each)",
                            context = DecisionContext(
                                sourceId = spellId,
                                sourceName = cardComponent.name,
                                phase = DecisionPhase.RESOLUTION
                            ),
                            options = validCards,
                            minSelections = 0,
                            maxSelections = validCards.size
                        )
                    },
                    answer = continuation
                )
            }
            // No valid cards — enter normally without counters
        }
        return null
    }

    private fun pauseForExileCounters(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardComponent: CardComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition,
        controllerId: EntityId,
        ownerId: EntityId
    ): ExecutionResult? {
        val exileCountersEffect = cardDef.entryReplacements(state, spellId)
            .filterIsInstance<com.wingedsheep.sdk.scripting.EntersWithExileCounters>()
            .firstOrNull()
        if (exileCountersEffect != null) {
            val predicateContext = PredicateContext(controllerId = controllerId, sourceId = spellId)
            val owners = if (exileCountersEffect.anyPlayersZone) state.turnOrder else listOf(controllerId)
            val candidates = owners.flatMap { state.getZone(ZoneKey(it, exileCountersEffect.sourceZone)) }.filter { cardId ->
                predicateEvaluator.matches(state, state.projectedState, cardId, exileCountersEffect.filter, predicateContext)
            }
            val evaluatedMax = amountEvaluator.evaluate(
                state,
                exileCountersEffect.maxCards,
                EffectContext(
                    sourceId = spellId,
                    controllerId = controllerId,
                    xValue = spellComponent.xValue ?: 0
                )
            ).coerceAtLeast(0)
            val maxCards = evaluatedMax.coerceAtMost(candidates.size)
            val zoneName = exileCountersEffect.sourceZone.name.lowercase()
            val fromText = if (exileCountersEffect.anyPlayersZone) zoneName else "your $zoneName"
            // "creature cards", but "creature cards an opponent owns" — an owner clause follows the noun.
            val filterText = " " + exileCountersEffect.filter.description
            val ownerClause = OWNER_CLAUSES.firstOrNull { filterText.contains(it) }
            val kind = (if (ownerClause == null) filterText else filterText.substringBefore(ownerClause))
                .trim().removeSuffix("card").trim().takeUnless { it.isBlank() || it.equals("any", ignoreCase = true) }
            val cards = listOfNotNull(kind, "cards", ownerClause?.trim()).joinToString(" ")
            val count = if (exileCountersEffect.allOrNone) "$maxCards" else "up to $maxCards"
            val selectPrompt = if (exileCountersEffect.destination == Zone.EXILE) {
                "Exile $count $cards from $fromText"
            } else {
                "Put $count $cards from $fromText into their owners' ${exileCountersEffect.destination.name.lowercase()}s"
            }
            val context = DecisionContext(
                sourceId = spellId,
                sourceName = cardComponent.name,
                phase = DecisionPhase.RESOLUTION
            )
            val continuation = ExileCountersContinuation(
                spellId = spellId,
                controllerId = controllerId,
                ownerId = ownerId,
                counterType = exileCountersEffect.counterType,
                countersPerCard = exileCountersEffect.countersPerCard,
                destination = exileCountersEffect.destination
            )
            if (exileCountersEffect.allOrNone) {
                // "You may move exactly N. If you do, …" — not offered when fewer than N can move.
                if (evaluatedMax <= 0 || candidates.size < evaluatedMax) return null
                val totalCounters = evaluatedMax * exileCountersEffect.countersPerCard
                return state.suspendForDecision(
                    question = { decisionId ->
                        YesNoDecision(
                            id = decisionId,
                            playerId = controllerId,
                            prompt = "${selectPrompt.replaceFirstChar { it.uppercase() }}?",
                            context = context,
                            yesText = "Yes ($totalCounters ${exileCountersEffect.counterType.printed} counter${if (totalCounters == 1) "" else "s"})",
                            noText = "No"
                        )
                    },
                    answer = continuation.copy(
                        exactCount = evaluatedMax,
                        candidates = candidates,
                        selectPrompt = selectPrompt
                    )
                )
            }
            if (candidates.isNotEmpty() && maxCards > 0) {
                return state.suspendForDecision(
                    question = { decisionId ->
                        SelectCardsDecision(
                            id = decisionId,
                            playerId = controllerId,
                            prompt = selectPrompt,
                            context = context,
                            options = candidates,
                            minSelections = 0,
                            maxSelections = maxCards
                        )
                    },
                    answer = continuation
                )
            }
        }
        return null
    }

    private companion object {
        /** Owner/controller clauses a filter description appends after its noun. */
        val OWNER_CLAUSES = listOf(" an opponent owns", " you own", " an opponent controls", " you control")
    }

    private fun pauseForDevour(
        state: GameState,
        spellId: EntityId,
        cardComponent: CardComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition,
        controllerId: EntityId,
        ownerId: EntityId
    ): ExecutionResult? {
        // Check for EntersWithDevour replacement effect (CR 702.82, Devour variants).
        // Pauses for the controller to pick which permanents to sacrifice; the resumer
        // sacrifices them, places multiplier × count counters on the entering spell
        // entity, then completes the entry.
        val entryGrants = state.getEntity(spellId)?.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()
            ?.entryReplacementGrants.orEmpty()
        val devourEffect = (entryGrants.asSequence() + cardDef.entryReplacements(state, spellId).asSequence())
            .filterIsInstance<com.wingedsheep.sdk.scripting.EntersWithDevour>().firstOrNull()
        if (devourEffect != null) {
            val candidates = com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
                .devourSacrificeCandidates(state, controllerId, devourEffect, enteringId = spellId, predicateEvaluator = predicateEvaluator)

            if (candidates.isNotEmpty()) {
                val devourLabel = devourEffect.description.substringBefore(" (")
                val continuation = DevourEntersContinuation(
                    spellId = spellId,
                    controllerId = controllerId,
                    ownerId = ownerId,
                    multiplier = devourEffect.multiplier,
                    counterType = devourEffect.counterType
                )
                return state.suspendForDecision(
                    question = { decisionId ->
                        SelectCardsDecision(
                            id = decisionId,
                            playerId = controllerId,
                            prompt = "$devourLabel: sacrifice any number of ${devourEffect.sacrificeFilter.description}s for ${cardComponent.name}",
                            context = DecisionContext(
                                sourceId = spellId,
                                sourceName = cardComponent.name,
                                phase = DecisionPhase.RESOLUTION
                            ),
                            options = candidates,
                            minSelections = 0,
                            maxSelections = candidates.size,
                            useTargetingUI = true
                        )
                    },
                    answer = continuation
                )
            }
            // No valid permanents to sacrifice — enter with zero devour counters
        }
        return null
    }

    private fun pauseForPayLifeOrEnterTapped(
        state: GameState,
        spellId: EntityId,
        cardComponent: CardComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition,
        controllerId: EntityId,
        ownerId: EntityId
    ): ExecutionResult? {
        val entersTapped = cardDef.entryReplacements(state, spellId).filterIsInstance<EntersTapped>().firstOrNull()
        if (entersTapped?.payLifeCost != null) {
            val continuation = PayLifeOrEnterTappedSpellContinuation(
                spellId = spellId,
                controllerId = controllerId,
                ownerId = ownerId,
                lifeCost = entersTapped.payLifeCost!!
            )
            return state.suspendForDecision(
                question = { decisionId ->
                    YesNoDecision(
                        id = decisionId,
                        playerId = controllerId,
                        prompt = "Pay ${entersTapped.payLifeCost} life to have ${cardComponent.name} enter untapped?",
                        context = DecisionContext(
                            sourceId = spellId,
                            sourceName = cardComponent.name,
                            phase = DecisionPhase.RESOLUTION
                        )
                    )
                },
                answer = continuation
            )
        }
        return null
    }

    /**
     * Put the permanent onto the battlefield ([PermanentEntry]) once no "as this enters" question
     * is outstanding, then run its generic `OnEnterRun` replacement.
     */
    private fun enterBattlefield(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardComponent: CardComponent?,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        controllerId: EntityId
    ): ExecutionResult {
        // Normal permanent entry
        val (afterEntry, enterEvents) = permanentEntry.enterPermanentOnBattlefield(state, spellId, spellComponent, cardComponent, cardDef)
        // The Saga's entry lore counter(s) and their CountersAddedEvent are placed by
        // [PermanentEntry.enterPermanentOnBattlefield] itself, so the as-enters-choice resume paths
        // (read ahead's chapter number) get them too.
        val enteredState = afterEntry

        // The generic "as this permanent enters, …" replacement ([OnEnterRun]) of a permanent cast
        // as a spell — Nameless Race's "as this creature enters, pay any amount of life". Runs after
        // entry, so the effect sees a real permanent.
        //
        // The effect may pause for a decision; the paused result carries the entry events with it so
        // the ETB triggers are deferred to the resume path rather than lost. Skipped for a face-down
        // entry (CR 708.2 — no abilities).
        if (cardDef != null && !spellComponent.castFaceDown) {
            val onEnterResult = com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
                .runOnEnterRunEffect(
                    enteredState, spellId, controllerId, cardRegistry,
                    effects::execute,
                    xValue = spellComponent.xValue,
                    parentOrigin = enteredState.objectRef(spellId)?.let { com.wingedsheep.engine.core.ProgramOrigin.Resolving(it) },
                )
            if (onEnterResult != null) {
                return onEnterResult.toExecutionResult().copy(
                    events = enterEvents + onEnterResult.events,
                )
            }
        }

        return ExecutionResult.success(enteredState, enterEvents)
    }
}
