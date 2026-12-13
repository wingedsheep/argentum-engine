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
import com.wingedsheep.sdk.scripting.EntersWithChoice

/**
 * "As this creature enters **or is turned face up**, it becomes your choice of 5/1 or 1/5"
 * ([EntersWithChoice.alsoAsTurnedFaceUp] — Aquamorph Entity): the turned-face-up half.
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

    /** The choice the card [container] currently is makes as it's turned face up, if any. */
    fun of(container: ComponentContainer, cardRegistry: CardRegistry): EntersWithChoice? =
        container.get<CardComponent>()?.let { cardRegistry.getCard(it.cardDefinitionId) }
            ?.script?.replacementEffects
            ?.firstNotNullOfOrNull { effect -> (effect as? EntersWithChoice)?.takeIf { it.alsoAsTurnedFaceUp } }

    /**
     * Queue [choice] for [entityId], which was just turned face up. A question already queued isn't
     * queued twice: a replayed damage event turns the same permanent face up again.
     */
    fun queue(state: GameState, entityId: EntityId, controllerId: EntityId, choice: EntersWithChoice?): GameState {
        if (choice == null) return state
        if (state.pendingReplacementRiders.any { it.turnedFaceUpChoice != null && it.subjectId == entityId }) return state
        return state.copy(
            pendingReplacementRiders = state.pendingReplacementRiders + PendingReplacementRider(
                effect = null,
                hostId = entityId,
                controllerId = controllerId,
                subjectId = entityId,
                turnedFaceUpChoice = choice,
            )
        )
    }

    /**
     * The queued question. A permanent that left, or that has no abilities once face up (Humility),
     * makes no choice.
     */
    fun ask(state: GameState, entityId: EntityId, controllerId: EntityId, choice: EntersWithChoice): EffectResult {
        if (!isFaceUpPermanent(state, entityId) || state.projectedState.hasLostAllAbilities(entityId)) {
            return EffectResult.success(state)
        }
        val card = state.getEntity(entityId)?.get<CardComponent>() ?: return EffectResult.success(state)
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

    private fun isFaceUpPermanent(state: GameState, entityId: EntityId): Boolean =
        entityId in state.getBattlefield() && state.getEntity(entityId)?.has<FaceDownComponent>() == false
}
