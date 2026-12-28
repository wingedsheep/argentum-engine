package com.wingedsheep.engine.handlers.effects.combat

import com.wingedsheep.engine.core.BlockerDeclarationPolicyChangedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.RestrictBlockingToSameSectorEffect
import kotlin.reflect.KClass

class RestrictBlockingToSameSectorExecutor : EffectExecutor<RestrictBlockingToSameSectorEffect> {
    override val effectType: KClass<RestrictBlockingToSameSectorEffect> = RestrictBlockingToSameSectorEffect::class

    override fun execute(state: GameState, effect: RestrictBlockingToSameSectorEffect, context: EffectContext): EffectResult =
        EffectResult.success(
            state.copy(restrictBlockingToSectorThisTurn = true),
            listOf(BlockerDeclarationPolicyChangedEvent),
        )
}
