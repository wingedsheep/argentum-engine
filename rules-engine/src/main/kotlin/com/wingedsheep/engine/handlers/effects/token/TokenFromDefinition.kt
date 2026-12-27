package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.state.components.identity.entryReplacements
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.battlefield.DevouredComponent
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.CardEntityFactory
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.DevourMintedTokenContinuation
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.BattlefieldEntry
import com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
import com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.DoubleFacedComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithDevour

/**
 * Mints a token that is a copy of a bare [CardDefinition] — one not instantiated in any zone —
 * and puts it onto [controllerId]'s battlefield.
 *
 * The existing token-copy path
 * ([CreateTokenCopyOfChosenPermanentExecutor.createTokenCopy]) copies the [CardComponent] off an
 * entity already in a zone; this is its sibling for the case where the source is a definition the
 * engine chose (Momir's "copy of a randomly chosen creature card"). The characteristic-copying is
 * shared with game setup via [CardEntityFactory] so a definition-derived component (protection,
 * morph, toxic, …) is never silently dropped from the token.
 *
 * The token enters as a token copy with the definition's full abilities (resolved by name through
 * the registry, like any token). It carries no cast-time `{X}` — it never went on the stack — so a
 * copied creature's own `{X}` reads 0, matching CR for cards put onto the battlefield without being
 * cast.
 *
 * Because the token is put onto the battlefield directly (not cast), it runs the same "as-enters"
 * replacement effects (CR 614) a directly-entering permanent would — mirroring
 * [com.wingedsheep.engine.handlers.actions.land.PlayLandHandler]:
 *  - **[EntersTapped]** (Diregraf Ghoul, "enters tapped") taps the token. The shock-land
 *    `payLifeCost` form is land-only, so a minted creature only ever has the simple form.
 *  - **self + global [EntersWithCounters]/[EntersWithDynamicCounters]** add counters (a creature
 *    that "enters with N +1/+1 counters", plus grants from other permanents) via
 *    [EntersWithReplacements].
 *  - **[EntersWithChoice]** (Alloy Golem, "as this enters, choose a color") pauses for a player
 *    decision via [PermanentEntryReplacements]; the chosen value is recorded in
 *    `CastChoicesComponent` and the token's ETB triggers fire from the resumer afterward.
 *  - **[EntersWithDevour]** (Predator Dragon's devour, Famished Worldsire's devour land) pauses
 *    for the controller to pick what to sacrifice — see [mint]'s `devourCounters` parameter for
 *    why that pause happens *before* the token is placed.
 *
 * Its generic "as this enters, …" ([com.wingedsheep.sdk.scripting.OnEnterRun]) is run by the caller,
 * like every other created token's ([TokenEntryGroups.finishEntries]).
 *
 * "When ~ enters" *triggered* abilities fire off the emitted [ZoneChangeEvent] (when there is no
 * choice) or from the [EntersWithChoiceOnBattlefieldContinuation] resumer (when a choice paused —
 * we deliberately omit the [ZoneChangeEvent] in that case so the triggers aren't detected twice).
 *
 * (The remaining as-enters replacements that pause for their own decision — Amplify reveal,
 * EntersAsCopy — are still not applied to minted tokens; a minted copy of such a creature simply
 * enters with zero amplify counters. They would require generalizing their spell-keyed
 * continuations the way devour's was.)
 */
object TokenFromDefinition {

    /**
     * @param devoured the permanents a Devour as-enters replacement (CR 702.82) sacrificed,
     *   or `null` when devour has not been resolved yet. Devour asks its question *before* the
     *   token exists rather than after: a devour creature is typically a 0/0 (Famished Worldsire),
     *   so placing the token first and counting the sacrifices afterwards would leave a 0/0 on the
     *   battlefield across a player decision for state-based actions to bin. The first call
     *   therefore pauses on [DevourMintedTokenContinuation], and its resumer calls back in with
     *   the sacrificed permanents' snapshots — placed alongside the token's printed enters-with counters, before
     *   its ETB triggers can see it. A definition with no devour never pauses and this stays null.
     * @param entryGroup the creation event the token belongs to ([TokenEntryGroups]); tokens that
     *   already entered in it don't modify how this one enters.
     */
    fun mint(
        state: GameState,
        cardDef: CardDefinition,
        controllerId: EntityId,
        cardRegistry: CardRegistry,
        staticAbilityHandler: StaticAbilityHandler? = null,
        devoured: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot>? = null,
        predicateEvaluator: PredicateEvaluator,
        entryGroup: String? = null,
    ): EffectResult {
        val board = TokenEntryGroups.boardBefore(state, entryGroup)
        // A battlefield-entry replacement sends the token elsewhere instead (Hallowed Moonlight).
        // Judged first, on the token as it would enter: a token that never enters asks no
        // as-enters question (devour) and fires no ETB trigger. Skipped on the devour resume,
        // which was only reached because the token wasn't diverted.
        val unplaced = if (devoured == null) {
            buildUnplaced(state, cardDef, controllerId, cardRegistry, staticAbilityHandler, predicateEvaluator, board)
        } else null
        if (unplaced != null) {
            TokenEntryRedirect.divert(unplaced.second, unplaced.first, board, predicateEvaluator, cardRegistry)?.let { diverted ->
                return EffectResult.success(diverted.state, listOf(diverted.event))
            }
        }

        // As-enters: Devour (CR 702.82) and its variants, raised before the token is minted — see
        // [devoured]. Skipped when the controller has nothing to sacrifice; devour then just
        // adds no counters, which is also what choosing zero permanents does (CR 702.82a).
        val devour = cardDef.entryReplacements(state, entrantId = null).filterIsInstance<EntersWithDevour>().firstOrNull()
        if (devoured == null && devour != null) {
            val candidates = PermanentEntryReplacements.devourSacrificeCandidates(
                TokenEntryGroups.withoutEntrants(state, entryGroup), controllerId, devour, enteringId = null,
                predicateEvaluator = predicateEvaluator
            )
            if (candidates.isNotEmpty()) {
                val decision = { decisionId: String -> SelectCardsDecision(
                    id = decisionId,
                    playerId = controllerId,
                    prompt = "${devour.description.substringBefore(" (")}: sacrifice any number of " +
                        "${devour.sacrificeFilter.description}s for ${cardDef.name}",
                    context = DecisionContext(
                        sourceId = null,
                        sourceName = cardDef.name,
                        phase = DecisionPhase.RESOLUTION
                    ),
                    options = candidates,
                    minSelections = 0,
                    maxSelections = candidates.size,
                    useTargetingUI = true
                ) }
                val continuation = DevourMintedTokenContinuation(
                    cardDefinitionId = cardDef.name,
                    controllerId = controllerId,
                    multiplier = devour.multiplier,
                    counterType = devour.counterType,
                    entryGroup = entryGroup
                )

                return EffectResult.from(state.suspendForDecision(decision, continuation, emptyList()))
            }
        }

        // The devour question didn't pause, so state is unchanged and the token built above stands.
        val (tokenId, built) = unplaced
            ?: buildUnplaced(state, cardDef, controllerId, cardRegistry, staticAbilityHandler, predicateEvaluator, board)
        var newState = BattlefieldEntry.place(built, controllerId, tokenId)

        // As-enters: enters tapped (CR 614). The payLifeCost (shock-land) form is land-only. Read from
        // the identity the token entered with — a granted entry copy replaced the minted definition.
        val enteringDef = newState.getEntity(tokenId)?.get<CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId) } ?: cardDef
        val entersTapped = enteringDef.entryReplacements(newState, tokenId).filterIsInstance<EntersTapped>().firstOrNull()
        var enteredTapped = false
        if (entersTapped != null && entersTapped.payLifeCost == null) {
            val shouldEnterTapped = entersTapped.unlessCondition?.let { condition ->
                !predicateEvaluator.conditions.evaluate(
                    EntersWithReplacements.prospectiveEntryView(newState, tokenId, board), condition, EffectContext(sourceId = tokenId, controllerId = controllerId)
                )
            } ?: true
            if (shouldEnterTapped) {
                newState = newState.updateEntity(tokenId) { c -> c.with(TappedComponent) }
                enteredTapped = true
            }
        }

        // As-enters: global "[filter] enter tapped/untapped" replacements from OTHER permanents
        // (Authority of the Consuls taps an opponent's minted creature token). Passing the self
        // enters-tapped result lets an "enters untapped" replacement override it per CR 614.
        newState = EnterTappedReplacements.applyCreatedTokenEntryTap(
            newState, tokenId, controllerId, beforeEntry = board, definedTapped = enteredTapped,
            predicateEvaluator = predicateEvaluator
        )

        // As-enters: the token's own + global "enters with counters" (CR 614).
        val (stateWithCounters, entersWithEvents) = EntersWithReplacements.applyOnEntry(
            newState, tokenId, controllerId, cardRegistry,
            predicateEvaluator = predicateEvaluator, replacementSourceState = board
        )
        newState = stateWithCounters
        val counterEvents = entersWithEvents.toMutableList()

        // As-enters: the Devour counters earned by the sacrifice made before the mint. Routed
        // through the same helper as the printed enters-with counters so placement modifiers
        // (Hardened Scales, Solemnity) and the "a counter was placed this turn" tracker apply.
        if (devour != null && !devoured.isNullOrEmpty()) {
            newState = newState.updateEntity(tokenId) { it.with(DevouredComponent(devoured)) }
            val (devourState, devourEvents) = EntersWithReplacements.placeEntryCounters(
                newState, tokenId, devour.counterType, devour.counterCount(devoured.size), controllerId, cardDef.name,
                predicateEvaluator = predicateEvaluator, replacementSourceState = board
            )
            newState = devourState
            counterEvents.addAll(devourEvents)
        }

        // As-enters: "choose X as this enters" (CR 614.12). Pauses for a player decision; the
        // resumer records the choice and fires the token's ETB triggers off a synthesized
        // ZoneChangeEvent — so we deliberately do NOT emit the entry ZoneChangeEvent here when we
        // pause (the resolution path would otherwise detect those triggers now AND again in the
        // resumer, firing them twice). Counters already added ride along as carryEvents.
        // Printed EntersWithChoice + a synthesized granted-riot choice (Spider-Punk: "Other Spiders
        // you control have riot" — CR 702.136b, each granted instance is a separate choice). Computed
        // by the shared helper so a minted token and a token copy resolve as-enters choices the same
        // way.
        val choicePlan = TokenEntryReplacements.firstEntersWithChoice(newState, tokenId, board, cardRegistry, predicateEvaluator = predicateEvaluator)
        if (choicePlan != null) {
            val cardComponent = newState.getEntity(tokenId)?.get<CardComponent>()
            if (cardComponent != null) {
                val paused = PermanentEntryReplacements.pauseForEntersWithChoice(
                    state = newState,
                    entityId = tokenId,
                    controllerId = controllerId,
                    cardComponent = cardComponent,
                    choice = choicePlan.choice,
                    fromZone = null,
                    carryEvents = counterEvents,
                    syntheticRiot = choicePlan.syntheticRiot,
                    syntheticRiotRemaining = choicePlan.syntheticRiotRemaining,
                    entryGroup = entryGroup,
                )
                if (paused != null) return EffectResult.from(paused)
            }
        }
        // CR 714.2b/714.3a: a token copy of a Saga enters as a Saga and gets its on-enter lore
        // counter (chapter I then triggers). BattlefieldEntry.place is the ad-hoc insertion path
        // and intentionally skips enters-with-counters setup, so apply the shared Saga-entry
        // helper here — the same one the standard moveToZone pipeline uses. No-op for non-Sagas.
        val (sagaState, sagaEvents) = ZoneMovementUtils.applySagaEntryIfNeeded(newState, tokenId, predicateEvaluator, replacementSourceState = board)
        newState = sagaState

        // CR 306.5b: same for a minted planeswalker — it enters with its printed loyalty counters,
        // or state-based actions (CR 704.5i) bin it on arrival. No-op for non-planeswalkers.
        val (entryCounterState, entryCounterEvents) = ZoneMovementUtils.applyIntrinsicEntryCountersIfNeeded(
            newState, tokenId, controllerId, cardRegistry,
            predicateEvaluator = predicateEvaluator, replacementSourceState = board
        )
        newState = entryCounterState

        val event = ZoneChangeEvent(
            entityId = tokenId,
            entityName = cardDef.name,
            fromZone = null,
            toZone = Zone.BATTLEFIELD,
            ownerId = controllerId,
            oldObject = null,
            newObject = newState.objectRef(tokenId)
        )

        return EffectResult.success(
            newState, listOf(event) + counterEvents + sagaEvents + entryCounterEvents
        )
    }

    /**
     * The token entity built from [cardDef] — owned and controlled by [controllerId], any granted
     * entry copy applied — but not yet on the battlefield.
     */
    private fun buildUnplaced(
        state: GameState,
        cardDef: CardDefinition,
        controllerId: EntityId,
        cardRegistry: CardRegistry,
        staticAbilityHandler: StaticAbilityHandler?,
        predicateEvaluator: PredicateEvaluator,
        board: GameState
    ): Pair<EntityId, GameState> {
        val (tokenId, stateWithId) = state.newEntity()

        // Token is owned and controlled by the player creating it.
        var container = CardEntityFactory.create(cardDef, ownerId = controllerId)
            .with(TokenComponent)
            .with(SummoningSicknessComponent)

        // CR 707.8a: a token copy of a double-faced card has both faces and can transform.
        cardDef.backFace?.let { backFace ->
            container = container.with(
                DoubleFacedComponent(
                    frontCardDefinitionId = cardDef.name,
                    backCardDefinitionId = backFace.name,
                    currentFace = DoubleFacedComponent.Face.FRONT
                )
            )
        }

        if (staticAbilityHandler != null) {
            container = staticAbilityHandler.addContinuousEffectComponent(container)
            container = staticAbilityHandler.addReplacementEffectComponent(container)
        }

        val withEntity = stateWithId.withEntity(tokenId, container)
        return tokenId to com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy
            .applyBeforeEntry(withEntity, tokenId, cardRegistry, predicateEvaluator, board)
    }
}
