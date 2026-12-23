package com.wingedsheep.engine.handlers.effects.information

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.HandLookedAtEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.sdk.scripting.effects.LookAtTargetHandEffect
import kotlin.reflect.KClass

/**
 * Executor for LookAtTargetHandEffect.
 * "Look at target player's hand"
 *
 * This effect allows a player to see the cards in another player's hand.
 * Cards that are looked at remain revealed to the viewing player for the
 * rest of the game (tracked via RevealedToComponent).
 */
class LookAtTargetHandExecutor : EffectExecutor<LookAtTargetHandEffect> {

    override val effectType: KClass<LookAtTargetHandEffect> = LookAtTargetHandEffect::class

    override fun execute(
        state: GameState,
        effect: LookAtTargetHandEffect,
        context: EffectContext
    ): EffectResult {
        val targetPlayerId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.error(state, "No valid target player for look at hand")

        val viewingPlayerId = context.controllerId

        val hand = state.getHand(targetPlayerId)
        val count = effect.randomCount
        // Advance the game RNG only when there is a subset to choose. The private event
        // and the viewer's remembered identities must refer to the very same subset.
        val (handCards, afterChoice) = if (count != null && count < hand.size) {
            val (shuffled, next) = state.nextRandom { shuffle(hand) }
            shuffled.take(count) to next
        } else hand to state

        if (handCards.isEmpty()) {
            // Empty hand - nothing to reveal, but still emit event
            return EffectResult.success(
                state,
                listOf(HandLookedAtEvent(viewingPlayerId, targetPlayerId, emptyList()))
            )
        }

        val identityViewers = setOf(state.actorFor(viewingPlayerId)) - viewingPlayerId
        val newState = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils.markRevealed(
            afterChoice, handCards, identityViewers + viewingPlayerId)

        return EffectResult.success(
            newState,
            listOf(HandLookedAtEvent(viewingPlayerId, targetPlayerId, handCards, identityViewers))
        )
    }
}
