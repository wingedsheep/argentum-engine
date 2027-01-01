package com.wingedsheep.engine.handlers.effects.drawing

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.EachPlayerDrawsForDamageDealtToSourceEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for [EachPlayerDrawsForDamageDealtToSourceEffect].
 *
 * Reads [com.wingedsheep.engine.event.TriggerContext.lastKnownDamageDealtByPlayers] (captured on the trigger's
 * source when it left the battlefield) and has each tracked player draw that many cards.
 * Players that dealt no damage to the source this turn are not included in the map and
 * therefore draw nothing. Used for Grothama, All-Devouring's LTB ability.
 */
class EachPlayerDrawsForDamageDealtToSourceExecutor(
    private val executeEffect: (GameState, Effect, EffectContext) -> EffectResult
) : EffectExecutor<EachPlayerDrawsForDamageDealtToSourceEffect> {

    override val effectType: KClass<EachPlayerDrawsForDamageDealtToSourceEffect> =
        EachPlayerDrawsForDamageDealtToSourceEffect::class

    override fun execute(
        state: GameState,
        effect: EachPlayerDrawsForDamageDealtToSourceEffect,
        context: EffectContext
    ): EffectResult {
        val perPlayer = context.triggerContext?.lastKnownDamageDealtByPlayers ?: emptyMap()
        if (perPlayer.isEmpty()) return EffectResult.success(state, emptyList())

        val draws = state.apnapOrder.mapNotNull { playerId ->
            val amount = perPlayer[playerId]?.takeIf { it > 0 } ?: return@mapNotNull null
            DrawCardsEffect(amount, EffectTarget.SpecificEntity(playerId))
        }
        return if (draws.isEmpty()) EffectResult.success(state) else executeEffect(state, CompositeEffect(draws), context)
    }
}
