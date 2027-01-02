package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.DiscoveredEvent
import com.wingedsheep.engine.core.DiscoverMayCastContinuation
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent as EngineGameEvent
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ZoneEntryOptions
import com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.DiscoverEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.EmitDiscoveredEventEffect
import kotlin.reflect.KClass
import com.wingedsheep.engine.core.Outcome

/**
 * Executor for [DiscoverEffect] (CR 701.57).
 *
 * Walks the controller's library top-down, exiling cards until a nonland card with
 * mana value ≤ N (the threshold, evaluated from [DiscoverEffect.amount]) is exiled —
 * the "discovered card" (CR 701.57c) — or the library is exhausted.
 *
 *  - **Discovered card found** → pause with a two-option decision (cast for free /
 *    put into hand) and push a [DiscoverMayCastContinuation]; the resumer in
 *    [com.wingedsheep.engine.handlers.continuations.LibraryAndZoneContinuationResumer]
 *    bottom-randomizes the other exiled cards, then either free-casts the discovered
 *    card or moves it to hand, then runs any [DiscoverEffect.thenEffect].
 *  - **No nonland ≤ N found** (library exhausted) → every exiled card is bottom-randomized
 *    here, and no cast/hand decision is offered (there is no castable stopping card). But per
 *    CR 701.57c the *final* card exiled is still the "discovered card" if its mana value is ≤ N
 *    (a land at the bottom of the library has mana value 0), so a [DiscoverEffect.thenEffect]
 *    keyed on the discovered card still runs, reading that card's mana value (Hit the Mother Lode
 *    decking itself out still makes its Treasures). If the final card's mana value exceeds N,
 *    nothing was discovered and no `thenEffect` runs.
 *
 * Mirrors [CascadeExecutor] (they share the bottom-randomize helper) but uses an explicit
 * ≤ threshold and keeps the discovered card on the non-cast branch.
 */
class DiscoverExecutor(
    private val zones: ZoneTransitionService,
    /** Runs a [DiscoverEffect.thenEffect] through the registry. */
    private val runEffect: (GameState, Effect, EffectContext) -> EffectResult,
    /** Whether a cast prohibition forbids (player) casting (card) right now (Drannith Magistrate). */
    private val castForbidden: (GameState, EntityId, EntityId) -> Boolean = { _, _, _ -> false },
    private val decisionHandler: DecisionHandler = DecisionHandler()
) : EffectExecutor<DiscoverEffect> {
    private val amountEvaluator = zones.predicateEvaluator.amounts

    override val effectType: KClass<DiscoverEffect> = DiscoverEffect::class

    override fun execute(
        state: GameState,
        effect: DiscoverEffect,
        context: EffectContext
    ): EffectResult {
        val controllerId = context.controllerId
        // A negative N (the toughness of a creature that died to -X/-X) counts as 0 (CR 107.1b).
        val threshold = amountEvaluator.evaluate(state, effect.amount, context).coerceAtLeast(0)

        var currentState = state
        val allEvents = mutableListOf<EngineGameEvent>()
        val exiledCards = mutableListOf<EntityId>()
        var discoveredCard: EntityId? = null

        val library = currentState.getZone(ZoneKey(controllerId, Zone.LIBRARY))
        for (cardId in library) {
            exiledCards.add(cardId)
            val card = currentState.getEntity(cardId)?.get<CardComponent>()
            if (card != null && !card.typeLine.isLand && card.manaValue <= threshold) {
                discoveredCard = cardId
                break
            }
        }

        val sourceName = context.sourceId?.let {
            currentState.getEntity(it)?.get<CardComponent>()?.name
        }

        // Fires "whenever you discover" once the discover completes (CR 701.57b). Bundled into the
        // discover's follow-up so it runs from a *completed* resolution — a game event emitted while
        // paused for the may-cast decision does not reliably fire watcher triggers.
        val emitDiscovered = EmitDiscoveredEventEffect(threshold)

        if (exiledCards.isEmpty()) {
            // CR 701.57b: the player still "discovered" even though the library was empty and no
            // card could be exiled — emit inline (no decision pauses this branch).
            return EffectResult.success(
                currentState,
                listOf(DiscoveredEvent(playerId = controllerId, value = threshold, sourceName = sourceName ?: "Discover"))
            )
        }

        allEvents.add(
            CardsRevealedEvent(
                revealingPlayerId = controllerId,
                cardIds = exiledCards.toList(),
                cardNames = exiledCards.map { id ->
                    currentState.getEntity(id)?.get<CardComponent>()?.name ?: "Unknown"
                },
                imageUris = exiledCards.map { id ->
                    currentState.getEntity(id)?.get<CardComponent>()?.imageUri
                },
                source = sourceName,
                soughtIds = listOfNotNull(discoveredCard)
            )
        )

        for (cardId in exiledCards) {
            val result = ZoneMovementUtils.moveCardToZone(zones, currentState, cardId, Zone.EXILE, ZoneEntryOptions(exiledBy = context.controllerId))
            if (result.outcome is Outcome.Done) {
                currentState = result.state
                allEvents.addAll(result.events)
            }
        }

        if (discoveredCard == null) {
            // Library exhausted without exiling a nonland card with mana value ≤ N — no castable
            // stopping card, so no may-cast/hand decision; every exiled card is bottom-randomized.
            val bottomEvents = CascadeExecutor.bottomRandomize(zones, currentState, controllerId, exiledCards) { newState ->
                currentState = newState
            }
            // CR 701.57c: the final card exiled is still the "discovered card" if its mana value is
            // ≤ N (a land at the bottom of the library has mana value 0). When so, a thenEffect keyed
            // on the discovered card still runs (Hit the Mother Lode decking itself out on lands still
            // makes Treasures); otherwise nothing was discovered and there is no follow-up. Either way
            // the DiscoveredEvent still fires (CR 701.57b), bundled as the tail of the follow-up.
            val finalCardMv = currentState.getEntity(exiledCards.last())?.get<CardComponent>()?.manaValue
            val runThen = effect.thenEffect?.takeIf { finalCardMv != null && finalCardMv <= threshold }
            val discoveredCollections = effect.storeDiscoveredAs
                ?.let { mapOf(it to listOf(exiledCards.last())) }
                ?: emptyMap()
            val tail = CompositeEffect(listOfNotNull(runThen, emitDiscovered))
            val thenResult = runEffect(
                currentState,
                tail,
                EffectContext(
                    resolvingTriggeredAbility = context.resolvingTriggeredAbility,
                    sourceId = context.sourceId,
            objectReferences = context.objectReferences,
                    controllerId = controllerId,
                    pipeline = PipelineState.EMPTY.copy(storedCollections = discoveredCollections),
                    // The follow-up is a program this discover built: the label handed to this call.
                    programOrigin = context.programOrigin,
                )
            )
            return if (thenResult.outcome is Outcome.Paused) {
                EffectResult.propagatePause(thenResult.state, allEvents + bottomEvents + thenResult.events)
            } else {
                EffectResult.success(thenResult.state, allEvents + bottomEvents + thenResult.events)
            }
        }

        if (castForbidden(currentState, controllerId, discoveredCard)) {
            // A cast prohibition (Drannith Magistrate) leaves only the "put it into your hand" branch,
            // so take it without asking.
            val bottomEvents = CascadeExecutor.bottomRandomize(
                zones, currentState, controllerId, exiledCards.filter { it != discoveredCard }
            ) { newState -> currentState = newState }
            val handEvents = mutableListOf<EngineGameEvent>()
            val moved = ZoneMovementUtils.moveCardToZone(zones, currentState, discoveredCard, Zone.HAND)
            if (moved.outcome is Outcome.Done) {
                currentState = moved.state
                handEvents.addAll(moved.events)
            }
            val thenResult = runEffect(
                currentState,
                CompositeEffect(listOfNotNull(effect.thenEffect, emitDiscovered)),
                EffectContext(
                    resolvingTriggeredAbility = context.resolvingTriggeredAbility,
                    sourceId = context.sourceId,
                    objectReferences = context.objectReferences,
                    controllerId = controllerId,
                    pipeline = PipelineState.EMPTY.copy(
                        storedCollections = effect.storeDiscoveredAs?.let { mapOf(it to listOf(discoveredCard)) } ?: emptyMap()
                    ),
                    programOrigin = context.programOrigin,
                )
            )
            val events = allEvents + bottomEvents + handEvents + thenResult.events
            return if (thenResult.outcome is Outcome.Paused) EffectResult.propagatePause(thenResult.state, events)
            else EffectResult.success(thenResult.state, events)
        }

        val discoveredName = currentState.getEntity(discoveredCard)
            ?.get<CardComponent>()?.name ?: "the discovered card"
        val continuation = DiscoverMayCastContinuation(
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = context.sourceId,
            objectReferences = context.objectReferences,
            exiledCards = exiledCards.toList(),
            discoveredCardId = discoveredCard,
            maxManaValue = threshold,
            storeDiscoveredAs = effect.storeDiscoveredAs,
            programOrigin = context.programOrigin,
            // The card's own follow-up (if any) runs first, then the DiscoveredEvent tail fires so
            // "whenever you discover" watchers see a completed discover (CR 701.57b). The resumer
            // runs this at every completion path — including after a free cast — because it is now
            // always non-null.
            thenEffect = CompositeEffect(listOfNotNull(effect.thenEffect, emitDiscovered))
        )

        val pause = decisionHandler.createYesNoDecision(
            state = currentState,
            playerId = controllerId,
            sourceId = context.sourceId,
            sourceName = sourceName,
            prompt = "Cast $discoveredName without paying its mana cost? (Decline to put it into your hand.)",
            yesText = "Cast for free",
            noText = "Put into hand",
            phase = DecisionPhase.RESOLUTION,
            answer = continuation
        )

        val stateWithCont = pause.state

        return EffectResult.propagatePause(
            stateWithCont,
            allEvents + pause.events
        )
    }
}
