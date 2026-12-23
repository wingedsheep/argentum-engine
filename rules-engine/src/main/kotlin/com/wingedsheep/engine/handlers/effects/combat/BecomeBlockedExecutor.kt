package com.wingedsheep.engine.handlers.effects.combat

import com.wingedsheep.engine.core.BlocksCreatedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockedComponent
import com.wingedsheep.engine.state.components.combat.CombatPartnersThisTurnComponent
import com.wingedsheep.sdk.scripting.effects.BecomeBlockedEffect
import kotlin.reflect.KClass

class BecomeBlockedExecutor : EffectExecutor<BecomeBlockedEffect> {
    override val effectType: KClass<BecomeBlockedEffect> = BecomeBlockedEffect::class

    override fun execute(state: GameState, effect: BecomeBlockedEffect, context: EffectContext): EffectResult {
        val id = context.resolveTarget(effect.attacker, state) ?: return EffectResult.success(state)
        val attack = state.getEntity(id)?.get<AttackingComponent>() ?: return EffectResult.success(state)
        // CR 702.22i: an effect that blocks one member of a band blocks the entire band.
        val band = attack.bandId
        val attackers = if (band == null) listOf(id) else state.getBattlefield().filter {
            state.getEntity(it)?.get<AttackingComponent>()?.bandId == band
        }
        val newlyBlocked = attackers.filterTo(linkedSetOf()) { state.getEntity(it)?.has<BlockedComponent>() != true }
        if (newlyBlocked.isEmpty()) return EffectResult.success(state)

        // CR 509.3c-d: only "becomes blocked" fires. There is no blocker to trigger
        // "becomes blocked by a creature", and no new blocker declaration.
        val event = BlocksCreatedEvent(
            blockers = emptyMap(),
            newBlockers = emptySet(),
            newlyBlockedAttackers = newlyBlocked,
            previousBlockedCounts = emptyMap(),
            blockedCounts = emptyMap()
        )
        val blocked = newlyBlocked.fold(state) { current, attacker ->
            current.updateEntity(attacker) {
                val history = it.get<CombatPartnersThisTurnComponent>() ?: CombatPartnersThisTurnComponent()
                it.with(BlockedComponent(emptyList())).with(history.copy(becameBlocked = true))
            }
        }
        return EffectResult.success(blocked, listOf(event))
    }
}
