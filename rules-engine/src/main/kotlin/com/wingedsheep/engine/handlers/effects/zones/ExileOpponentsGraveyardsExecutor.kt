package com.wingedsheep.engine.handlers.effects.zones

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ZoneEntryOptions
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.ExileOpponentsGraveyardsEffect
import kotlin.reflect.KClass

/**
 * Executor for ExileOpponentsGraveyardsEffect.
 * Exiles all cards in each opponent's graveyard.
 */
class ExileOpponentsGraveyardsExecutor(
    private val zones: ZoneTransitionService
) : EffectExecutor<ExileOpponentsGraveyardsEffect> {

    override val effectType: KClass<ExileOpponentsGraveyardsEffect> = ExileOpponentsGraveyardsEffect::class

    override fun execute(
        state: GameState,
        effect: ExileOpponentsGraveyardsEffect,
        context: EffectContext
    ): EffectResult {
        val cards = state.turnOrder.filter { state.areOpponents(it, context.controllerId) }
            .flatMap { state.getZone(ZoneKey(it, Zone.GRAVEYARD)) }
        val moved = zones.moveToZoneBatch(state, cards, Zone.EXILE, ZoneEntryOptions(exiledBy = context.controllerId))
        return EffectResult.success(moved.state, moved.events)
    }
}
