package com.wingedsheep.engine.handlers.effects.combat

import com.wingedsheep.engine.core.BlocksCreatedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockedComponent
import com.wingedsheep.sdk.scripting.effects.BecomeBlockedEffect
import kotlin.reflect.KClass

class BecomeBlockedExecutor : EffectExecutor<BecomeBlockedEffect> {
    override val effectType: KClass<BecomeBlockedEffect> = BecomeBlockedEffect::class

    override fun execute(state: GameState, effect: BecomeBlockedEffect, context: EffectContext): EffectResult {
        val id = context.resolveTarget(effect.attacker, state) ?: return EffectResult.success(state)
        val attacker = state.getEntity(id) ?: return EffectResult.success(state)
        if (!attacker.has<AttackingComponent>() || attacker.has<BlockedComponent>()) return EffectResult.success(state)

        // CR 509.3c-d: only "becomes blocked" fires. There is no blocker to trigger
        // "becomes blocked by a creature", and no new blocker declaration.
        val event = BlocksCreatedEvent(
            blockers = emptyMap(),
            newBlockers = emptySet(),
            newlyBlockedAttackers = setOf(id),
            previousBlockedCounts = emptyMap(),
            blockedCounts = emptyMap()
        )
        val blocked = state.updateEntity(id) { it.with(BlockedComponent(emptyList())) }
        return EffectResult.success(blocked, listOf(event))
    }
}
