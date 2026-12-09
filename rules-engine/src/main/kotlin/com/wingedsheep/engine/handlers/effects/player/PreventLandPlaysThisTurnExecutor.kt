package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.CantPlayLandsComponent
import com.wingedsheep.engine.state.components.player.LandDropsComponent
import com.wingedsheep.sdk.scripting.effects.PreventLandPlaysThisTurnEffect
import kotlin.reflect.KClass

/**
 * Executor for PreventLandPlaysThisTurnEffect: stamps [CantPlayLandsComponent] on the player —
 * the lock [com.wingedsheep.engine.legalactions.utils.LandDropUtils.playerCantPlayLands] reads,
 * so extra land drops granted before or after (Fastbond, Explore) can't get around it — and zeroes
 * the turn's remaining drops so readers of [LandDropsComponent] see no land play left.
 */
class PreventLandPlaysThisTurnExecutor : EffectExecutor<PreventLandPlaysThisTurnEffect> {

    override val effectType: KClass<PreventLandPlaysThisTurnEffect> = PreventLandPlaysThisTurnEffect::class

    override fun execute(
        state: GameState,
        effect: PreventLandPlaysThisTurnEffect,
        context: EffectContext
    ): EffectResult {
        val playerId = context.resolvePlayerTarget(effect.target, state)
            ?: return EffectResult.error(state, "No valid target for prevent land plays effect")

        if (state.getEntity(playerId) == null) {
            return EffectResult.error(state, "No player entity for prevent land plays effect")
        }

        val newState = state.updateEntity(playerId) { container ->
            val drops = container.get<LandDropsComponent>()
            val locked = container.with(CantPlayLandsComponent())
            if (drops == null) locked else locked.with(drops.copy(remaining = 0))
        }

        return EffectResult.success(newState)
    }
}
