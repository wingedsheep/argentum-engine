package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.BattlefieldEntry
import com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils
import com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy
import com.wingedsheep.engine.mechanics.ReadAheadSynthesis
import com.wingedsheep.engine.mechanics.RiotSynthesis
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.ReceivedCountersThisTurnComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.entryChoices
import com.wingedsheep.engine.state.components.identity.entryReplacements
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersWithChoice

/**
 * The "as-enters" replacement pipeline shared by every path that puts a **token** onto the
 * battlefield. Tokens an effect describes itself ([CreateTokenExecutor]), predefined ones
 * ([CreatePredefinedTokenExecutor]), and "those tokens plus …" ones and copies made instead of other
 * tokens ([TokenCreationReplacementHelper]) all go through [place] and [enter], and
 * [TokenCreationEvent] asks what they have to choose. An Aura token ([CreateAuraTokenExecutor]) is
 * placed attached to its host, and goes through [enter].
 *
 * Tokens with a card's abilities are placed one at a time, each asking its own questions:
 * [TokenFromDefinition.mint] (a token minted from a bare card definition) and the four token-copy
 * executors ([CreateTokenCopyOfTargetExecutor], [CreateTokenCopyOfSourceExecutor],
 * [CreateTokenCopyOfChosenPermanentExecutor], [CreateTokenCopyOfEquippedCreatureExecutor]).
 *
 * Those executors place their tokens via the ad-hoc [com.wingedsheep.engine.handlers.effects.BattlefieldEntry.place]
 * path, which deliberately skips all enters-with replacement setup. Per CR 707.2 a copy has the
 * copied card's abilities, so a token copy must still run the copied card's "enters with counters"
 * (CR 614.1c) and "as this enters, choose …" (CR 614.12) replacements, plus any **granted** riot
 * (CR 702.136 / 702.136b — each granted instance is a separate choice) from a lord such as
 * Spider-Punk. The generic "as this enters, …" ([com.wingedsheep.sdk.scripting.OnEnterRun]) is not
 * this object's: [TokenEntryGroups.finishEntries] queues it for the whole instruction at once.
 *
 * Counters are applied inline by the caller through
 * [com.wingedsheep.engine.handlers.effects.EntersWithReplacements.applyOnEntry] (non-pausing). The
 * choice half is what needs a player decision mid-loop, so this object centralizes computing **which**
 * choice a just-placed token owes; the caller then pauses via
 * [com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements.pauseForEntersWithChoice],
 * whose existing [com.wingedsheep.engine.core.EntersWithChoiceOnBattlefieldContinuation] resumer
 * records the value, applies the granted-riot branch, loops per riot instance, chains any further
 * printed choice, places a Saga's entry lore counters (a read-ahead Saga's count is the chosen
 * number, CR 702.155b — so a paused token skips its own Saga-entry step), and fires the token's ETB
 * triggers.
 */
object TokenEntryReplacements {

    /** The outcome of [place]: [diverted] is the creation of a token sent elsewhere than the battlefield. */
    data class Placement(val state: GameState, val diverted: ZoneChangeEvent?)

    /**
     * Put the finished token [tokenId] onto the battlefield as its creation event does: as a copy if
     * something has it enter as one, or elsewhere if a replacement sends it there (Hallowed
     * Moonlight), and tapped or untapped as it is created ([tapped]) and others have it enter.
     * [beforeEntry] is the board before the event ([TokenEntryGroups.boardBefore]). [entering] is what
     * happens as it enters but before it stands there, such as what it devours. The whole batch then
     * goes through [enter].
     */
    fun place(
        state: GameState,
        tokenId: EntityId,
        controllerId: EntityId,
        beforeEntry: GameState,
        tapped: Boolean,
        attacking: Boolean = false,
        cardRegistry: CardRegistry?,
        predicateEvaluator: PredicateEvaluator,
        entering: (GameState) -> GameState = { it },
    ): Placement {
        val built = if (cardRegistry == null) state
            else GrantedEntryCopy.applyBeforeEntry(state, tokenId, cardRegistry, predicateEvaluator, beforeEntry)
        TokenEntryRedirect.divert(built, tokenId, beforeEntry, predicateEvaluator, cardRegistry)
            ?.let { return Placement(it.state, it.event) }
        val placed = BattlefieldEntry.place(entering(built), controllerId, tokenId)
        return Placement(
            EnterTappedReplacements.applyCreatedTokenEntryTap(
                placed, tokenId, controllerId, beforeEntry = beforeEntry,
                definedTapped = tapped, attacking = attacking, predicateEvaluator = predicateEvaluator
            ),
            diverted = null,
        )
    }

    /**
     * The tokens of one batch as they entered. Those [choosing] how they enter have no entry event
     * among [events]: it comes once [TokenCreationEvent] has asked, when every token of the event exists.
     */
    data class Entered(val state: GameState, val events: List<GameEvent>, val choosing: List<EntityId>)

    /**
     * The rest of the entry of [tokens], all of them placed ([place]) under [controllerId]'s control:
     * the counters they enter with (CR 614.1c), and which of them owe an "as this enters, choose …"
     * (CR 614.12) — a riot they were granted, or the choice of a card they enter as a copy of.
     * Nothing is left to choose outside a token-creation event, when [group] is null.
     */
    fun enter(
        state: GameState,
        tokens: List<EntityId>,
        controllerId: EntityId,
        group: String?,
        beforeEntry: GameState,
        cardRegistry: CardRegistry?,
        predicateEvaluator: PredicateEvaluator,
    ): Entered {
        var newState = state
        val counterEvents = mutableListOf<GameEvent>()
        for (tokenId in tokens) {
            val (countered, events) = if (cardRegistry != null && definitionOf(newState, tokenId, cardRegistry) != null) {
                EntersWithReplacements.applyOnEntry(
                    newState, tokenId, controllerId, cardRegistry,
                    predicateEvaluator = predicateEvaluator, replacementSourceState = beforeEntry
                )
            } else EntersWithReplacements.applyGlobal(
                newState, tokenId, controllerId, cardRegistry,
                predicateEvaluator = predicateEvaluator, replacementSourceState = beforeEntry
            )
            newState = countered
            counterEvents += events
        }
        val choosing = if (group == null || cardRegistry == null) emptyList() else {
            val granted = RiotSynthesis.anyEntryChoiceGranted(beforeEntry, cardRegistry)
            tokens.filter { tokenId ->
                (granted || definitionOf(newState, tokenId, cardRegistry).entryReplacements(newState, tokenId).any { it is EntersWithChoice }) &&
                    firstEntersWithChoice(newState, tokenId, beforeEntry, cardRegistry, predicateEvaluator) != null
            }
        }
        return Entered(newState, (tokens - choosing.toSet()).map { entryEvent(newState, it) } + counterEvents, choosing)
    }

    private fun definitionOf(state: GameState, tokenId: EntityId, cardRegistry: CardRegistry): CardDefinition? =
        state.getEntity(tokenId)?.get<CardComponent>()?.let { cardRegistry.getCard(it.cardDefinitionId) }

    /** The creation of [tokenId], which stands on the battlefield. Its owner is who created it (CR 111.2). */
    internal fun entryEvent(state: GameState, tokenId: EntityId): ZoneChangeEvent {
        val token = state.getEntity(tokenId)!!
        val card = token.get<CardComponent>()!!
        return ZoneChangeEvent(
            entityId = tokenId,
            entityName = card.name,
            fromZone = null,
            toZone = Zone.BATTLEFIELD,
            ownerId = card.ownerId ?: token.get<ControllerComponent>()!!.playerId,
            oldObject = null,
            newObject = state.objectRef(tokenId)
        )
    }

    /**
     * Give a just-placed token the counters its creating effect says it is created / enters with —
     * "create a … token with a +1/+1 counter on it" ([com.wingedsheep.sdk.scripting.effects.CreateTokenEffect.initialCounters]),
     * "the token enters with half that many +1/+1 counters on it"
     * ([com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfTargetEffect.initialCounters]).
     *
     * CR 122.6 counts those as counters being *put on* it, and CR 122.6a makes its controller the
     * player putting them there. So the counter-placement replacements apply (Hardened Scales,
     * Doubling Season), read against the battlefield as it stood before the tokens were created
     * ([preCreationState]) and the token's own prospective characteristics (CR 614.12), like any
     * other entrant. Stamps the same per-permanent history marker the ordinary placement paths do,
     * so counter-history readings (Kid Loki's "you've put one or more +1/+1 counters on this turn")
     * see the token and a later placement on it reports firstThisTurn = false. No
     * CountersAddedEvent is emitted: the counters arrive as part of the token's creation, not as a
     * separate placement event. Non-positive amounts put nothing.
     */
    fun applyInitialCounters(
        state: GameState,
        tokenId: EntityId,
        preCreationState: GameState,
        controllerId: EntityId,
        initialCounters: Map<CounterType, Int>,
        predicateEvaluator: PredicateEvaluator,
    ): GameState {
        if (initialCounters.values.none { it > 0 }) return state
        val prospective = EntersWithReplacements.prospectiveEntryView(state, tokenId, preCreationState)
        var counters = state.getEntity(tokenId)?.get<CountersComponent>() ?: CountersComponent()
        var history = ReceivedCountersThisTurnComponent()
        for ((counterType, amount) in initialCounters) {
            if (amount <= 0) continue
            val placed = ReplacementEffectUtils.applyCounterPlacementModifiers(
                prospective, tokenId, counterType, amount, placerId = controllerId,
                predicateEvaluator = predicateEvaluator, replacementSourceState = preCreationState, byEffect = true
            )
            if (placed <= 0) continue
            counters = counters.withAdded(counterType, placed, at = state.timestamp)
            history = history.with(counterType, byController = true)
        }
        return state.updateEntity(tokenId) { c ->
            val withCounters = c.with(counters)
            if (history.counterTypes.isNotEmpty()) withCounters.with(history) else withCounters
        }
    }

    /**
     * The [EntersWithChoice] a just-placed token owes as it enters, together with the granted-riot
     * bookkeeping the choice pause needs. `null` when the token owes no choice (the common case).
     *
     * @property choice the first choice to present (printed choices and a synthesized granted-riot
     *   choice are pooled and ordered by [com.wingedsheep.sdk.scripting.ChoiceType.ordinal], matching
     *   [TokenFromDefinition]).
     * @property syntheticRiot true when [choice] is the synthesized granted-riot choice (the resumer
     *   then applies the chosen +1/+1-counter / haste branch directly — a granted permanent has no
     *   printed static to fall back on).
     * @property syntheticRiotRemaining the number of *further* granted-riot choices still owed after
     *   [choice] (CR 702.136b), 0 unless [syntheticRiot].
     */
    data class EntersWithChoicePlan(
        val choice: EntersWithChoice,
        val syntheticRiot: Boolean,
        val syntheticRiotRemaining: Int
)

    /**
     * Compute the first "as-enters" choice a token already on the battlefield owes, pooling the copied
     * card's printed [EntersWithChoice]s (looked up by the token's `cardDefinitionId`) with a
     * synthesized granted-riot choice. Returns `null` when there is nothing to choose.
     *
     * Kept identical in ordering to [TokenFromDefinition] so a minted token and a token copy resolve
     * their as-enters choices the same way. [beforeEntry] is the board before the creation event:
     * another token created in it grants this one no riot (CR 614.12).
     */
    fun firstEntersWithChoice(
        placed: GameState,
        tokenId: EntityId,
        beforeEntry: GameState,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator
    ): EntersWithChoicePlan? {
        val state = EntersWithReplacements.prospectiveEntryView(placed, tokenId, beforeEntry)
        val cardComponent = state.getEntity(tokenId)?.get<CardComponent>() ?: return null
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
        val controllerId = state.projectedState.getController(tokenId) ?: return null
        val printedChoices = cardDef.entryChoices(state, tokenId, controllerId, predicateEvaluator.conditions)
        val grantedRiotCount = RiotSynthesis.grantedRiotInstanceCount(
            state, tokenId, cardRegistry, predicateEvaluator
        )
        val syntheticRiotChoice = if (grantedRiotCount > 0) RiotSynthesis.grantedChoice(state, tokenId, cardRegistry, predicateEvaluator, grantedRiotCount) else null
        val readAheadChoice = ReadAheadSynthesis.grantedChoice(state, tokenId, cardDef, cardRegistry, predicateEvaluator)
        val firstChoice = (printedChoices + listOfNotNull(syntheticRiotChoice, readAheadChoice))
            .sortedBy { it.choiceType.ordinal }
            .firstOrNull() ?: return null
        val isSynthetic = firstChoice === syntheticRiotChoice
        return EntersWithChoicePlan(
            choice = firstChoice,
            syntheticRiot = isSynthetic,
            syntheticRiotRemaining = if (isSynthetic) grantedRiotCount - 1 else 0
        )
    }
}
