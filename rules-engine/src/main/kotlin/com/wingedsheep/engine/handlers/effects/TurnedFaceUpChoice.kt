package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.TurnedFaceUpChoiceContinuation
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.replacement.PendingReplacementRider
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.EntryCharacteristicsBaking
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.engine.core.CopiableCharacteristicsChangedEvent
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TurnFaceUpEvent
import com.wingedsheep.engine.core.TurnedFaceUpCopyContinuation
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.core.ReplacementRidersContinuation
import com.wingedsheep.engine.handlers.effects.copy.EffectCopyEntry
import com.wingedsheep.engine.handlers.effects.permanent.types.becomeCopyInPlace
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.state.components.identity.ownText
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.ReplacementEffect

/**
 * "As this creature enters **or is turned face up**, it becomes your choice of 5/1 or 1/5"
 * ([EntersWithChoice.alsoAsTurnedFaceUp] — Aquamorph Entity) and "As this creature enters or is
 * turned face up, you may choose another creature on the battlefield. If you do, … it becomes a
 * copy of that creature" ([EntersAsCopy.alsoAsTurnedFaceUp] — Vesuvan Shapeshifter): the
 * turned-face-up half.
 *
 * Every route that turns a permanent face up — the morph special action, an effect, and
 * [com.wingedsheep.engine.mechanics.FaceUpInstead] — calls [queue] once the permanent is face up.
 * None of them can pause there, so the question is a [PendingReplacementRider], asked by [ask] when
 * the effect ends (or at the settle boundary) and before state-based actions and priority. That is
 * what keeps a printed star/star creature from dying as a 0/0: the choice is part of turning face up
 * (CR 614.1e, 708.11), and nobody can act in between.
 *
 * Combat damage is the one event that reads the creature's power before either drain point, so
 * [com.wingedsheep.engine.mechanics.combat.CombatDamageManager] asks before damage is assigned.
 */
object TurnedFaceUpChoice {

    /** Copy candidates are matched on their battlefield characteristics only, like other as-enters permanent choices. */
    private val copyCandidates = PredicateEvaluator(cardRegistry = null)

    /**
     * The choice the card [container] currently is makes as it's turned face up, if any: an
     * [EntersWithChoice] or an [EntersAsCopy] marked `alsoAsTurnedFaceUp`. As printed: [queue] applies
     * the permanent's text changes, once it is face up.
     */
    fun of(container: ComponentContainer, cardRegistry: CardRegistry): ReplacementEffect? =
        container.get<CardComponent>()?.let { cardRegistry.getCard(it.cardDefinitionId) }
            ?.script?.replacementEffects
            ?.firstOrNull { effect ->
                (effect as? EntersWithChoice)?.alsoAsTurnedFaceUp == true ||
                    (effect as? EntersAsCopy)?.alsoAsTurnedFaceUp == true
            }

    /**
     * Queue [choice] for [entityId], which was just turned face up. A question already queued isn't
     * queued twice: a replayed damage event turns the same permanent face up again.
     */
    fun queue(state: GameState, entityId: EntityId, controllerId: EntityId, choice: ReplacementEffect?): GameState {
        if (choice == null) return state
        if (state.pendingReplacementRiders.any { it.turnedFaceUpChoice != null && it.subjectId == entityId }) return state
        return state.copy(
            pendingReplacementRiders = state.pendingReplacementRiders + PendingReplacementRider(
                effect = null,
                hostId = entityId,
                controllerId = controllerId,
                subjectId = entityId,
                turnedFaceUpChoice = TextChanges.of(state, entityId)?.let(choice::ownText) ?: choice,
            )
        )
    }

    /**
     * The queued question. A permanent that left, or that has no abilities once face up (Humility),
     * makes no choice.
     */
    fun ask(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        choice: ReplacementEffect,
        heldTurnUp: TurnFaceUpEvent? = null,
    ): EffectResult {
        // A turn-up held for this question is released however it ends.
        val released = listOfNotNull(heldTurnUp)
        if (!isFaceUpPermanent(state, entityId) || state.projectedState.hasLostAllAbilities(entityId)) {
            return EffectResult.success(state, released)
        }
        val card = state.getEntity(entityId)?.get<CardComponent>() ?: return EffectResult.success(state, released)
        if (choice is EntersAsCopy) return askCopy(state, entityId, controllerId, card, choice, heldTurnUp)
        if (choice !is EntersWithChoice) return EffectResult.success(state)
        val prompt = PermanentEntryReplacements.entersChoicePrompt(state, entityId, controllerId, card, choice, fromZone = null)
            ?: return EffectResult.success(state)
        return EffectResult.from(
            prompt.state.suspendForDecision(
                prompt.question,
                TurnedFaceUpChoiceContinuation(entityId, prompt.answer.modeOptionIds),
                prompt.events,
            )
        )
    }

    /** Record the chosen option and write what it makes the permanent *become* into its copiable values. */
    fun answer(state: GameState, entityId: EntityId, modeId: String, cardRegistry: CardRegistry): GameState {
        if (!isFaceUpPermanent(state, entityId)) return state
        return state.updateEntity(entityId) {
            EntryCharacteristicsBaking.bake(
                it.withCastChoice(ChoiceSlot.MODE, ChoiceValue.TextChoice(modeId)), modeId, cardRegistry
            )
        }
    }

    /**
     * "You may choose another creature on the battlefield" — the permanent itself is never a
     * candidate. With nothing to copy, or once declined, it stays its own face-up card.
     */
    private fun askCopy(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        card: CardComponent,
        choice: EntersAsCopy,
        heldTurnUp: TurnFaceUpEvent?,
    ): EffectResult {
        val candidates = PermanentEntryReplacements.entersAsCopyCandidates(state, entityId, controllerId, choice, copyCandidates)
        if (candidates.isEmpty()) return EffectResult.success(state, listOfNotNull(heldTurnUp))
        val filterDesc = choice.copyFilter.description
        val question = { decisionId: String ->
            SelectCardsDecision(
                id = decisionId,
                playerId = controllerId,
                prompt = if (choice.optional) "You may choose another $filterDesc for ${card.name} to copy"
                    else "Choose another $filterDesc for ${card.name} to copy",
                context = DecisionContext(sourceId = entityId, sourceName = card.name, phase = DecisionPhase.RESOLUTION),
                options = candidates,
                minSelections = if (choice.optional) 0 else 1,
                maxSelections = 1,
                useTargetingUI = true,
            )
        }
        return EffectResult.from(
            state.suspendForDecision(question, TurnedFaceUpCopyContinuation(entityId, controllerId, choice, heldTurnUp))
        )
    }

    /**
     * The permanent becomes a copy of [copiedId] (CR 707.2) for [EntersAsCopy.duration], with the
     * replacement's "except …" riders. It is already on the battlefield, so nothing about entering
     * applies to the copy (the copied creature's enters abilities don't); its own "as this is turned
     * face up" choice ([EntersWithChoice.alsoAsTurnedFaceUp]) is queued next — a replacement
     * applies to an event only once, so a copied Vesuvan doesn't ask again. Returns null when the
     * copy can't be made.
     */
    fun answerCopy(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        copiedId: EntityId,
        choice: EntersAsCopy,
        cardRegistry: CardRegistry,
    ): Pair<GameState, List<GameEvent>>? {
        if (!isFaceUpPermanent(state, entityId) || copiedId !in state.getBattlefield()) return null
        val copied = state.getEntity(copiedId)?.copiableCardComponent() ?: return null
        val next = becomeCopyInPlace(state, entityId, copied, EffectCopyEntry.exceptionsOf(choice), choice.duration, controllerId, cardRegistry)
            ?: return null
        val copiedChoice = of(next.getEntity(entityId)!!, cardRegistry) as? EntersWithChoice
        return queue(next, entityId, controllerId, copiedChoice) to listOf(CopiableCharacteristicsChangedEvent(entityId))
    }

    /**
     * The settle boundary's half of the copy choice: while a permanent's "what does it copy as it's
     * turned face up" question is open — or still queued behind another permanent's question from
     * the same turn-up — its [TurnFaceUpEvent] is taken out of [events] and held on that question,
     * to be emitted once it's answered. Turning face up and the copy are one event (CR 614.1e), so
     * its "when this is turned face up" abilities, and every "whenever a permanent is turned face
     * up" reading its face-up characteristics, trigger on what it became.
     */
    fun park(state: GameState, events: List<GameEvent>): Pair<GameState, List<GameEvent>> {
        if (state.pendingDecision == null) return state to events
        val turnUps = events.filterIsInstance<TurnFaceUpEvent>().associateBy { it.entityId }
        if (turnUps.isEmpty()) return state to events
        val held = mutableListOf<TurnFaceUpEvent>()
        fun hold(rider: PendingReplacementRider): PendingReplacementRider {
            if (rider.turnedFaceUpChoice !is EntersAsCopy || rider.heldTurnUp != null) return rider
            val turnUp = turnUps[rider.subjectId] ?: return rider
            held += turnUp
            return rider.copy(heldTurnUp = turnUp)
        }
        val stack = state.continuationStack.map { frame ->
            when {
                frame is ReplacementRidersContinuation -> frame.copy(riders = frame.riders.map(::hold))
                frame is Suspension && frame.answer is TurnedFaceUpCopyContinuation -> {
                    val asking = frame.answer as TurnedFaceUpCopyContinuation
                    val turnUp = turnUps[asking.entityId]
                    if (asking.heldTurnUp != null || turnUp == null) frame
                    else frame.copy(answer = asking.copy(heldTurnUp = turnUp)).also { held += turnUp }
                }
                else -> frame
            }
        }
        val riders = state.pendingReplacementRiders.map(::hold)
        if (held.isEmpty()) return state to events
        return state.copy(continuationStack = stack, pendingReplacementRiders = riders) to events.filterNot { it in held }
    }

    private fun isFaceUpPermanent(state: GameState, entityId: EntityId): Boolean =
        entityId in state.getBattlefield() && state.getEntity(entityId)?.has<FaceDownComponent>() == false
}
