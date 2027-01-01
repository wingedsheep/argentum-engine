package com.wingedsheep.engine.handlers.effects.permanent.phasing

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.PhaseOutUntilLeavesEffect
import kotlin.reflect.KClass

/**
 * Executor for [PhaseOutUntilLeavesEffect] — the phasing analogue of `MoveUntilSourceLeavesEffect`
 * (Oubliette). Phases the target permanent out (with indirect phasing of its attachments,
 * Rule 702.26g) and links each phased-out permanent to the effect's source via
 * [PhasedOutComponent.phaseInOnSourceLeaves], so the untap step leaves them out and the source's
 * leaves-battlefield trigger ([PhaseInLinkedToSourceExecutor]) phases them back in.
 *
 * The targeted creature itself carries [PhasedOutComponent.tapOnPhaseIn] (when requested) so it
 * phases in tapped — its attachments do not tap.
 */
class PhaseOutUntilLeavesExecutor : EffectExecutor<PhaseOutUntilLeavesEffect> {

    override val effectType: KClass<PhaseOutUntilLeavesEffect> = PhaseOutUntilLeavesEffect::class

    override fun execute(
        state: GameState,
        effect: PhaseOutUntilLeavesEffect,
        context: EffectContext
    ): EffectResult {
        val sourceId = context.sourceId ?: return EffectResult.success(state)
        // Nothing phases out until an event that already happened (CR 610.4b-c): a source that left and
        // came back is another object. One that is phased out itself never left. A face-up plane is also
        // an active source until the players planeswalk away.
        val stillThere = state.logicalZone(sourceId)?.zoneType == Zone.BATTLEFIELD && !context.sourceReferenceLost
        if (!stillThere && sourceId !in state.faceUpVariants) return EffectResult.success(state)

        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.success(state)
        if (targetId !in state.getBattlefield()) return EffectResult.success(state)

        val events = mutableListOf<GameEvent>()
        val result = Phasing.phaseOut(
            state, listOf(targetId), events,
            phaseInOnSourceLeaves = sourceId, tapOnPhaseIn = effect.tapOnPhaseIn,
            returnsByAbility = effect.returnsByAbility
        )
        return EffectResult.success(result, events)
    }
}
