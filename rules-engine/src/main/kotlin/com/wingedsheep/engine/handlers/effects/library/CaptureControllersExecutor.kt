package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.combat.CombatPartnersThisTurnComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.scripting.effects.CaptureControllersEffect
import kotlin.reflect.KClass

/**
 * Executor for [CaptureControllersEffect]. Reads `storedCollections[from]` and writes a
 * parallel `List<EntityId>` of controllers to `storedCollections[storeAs]`.
 *
 * For each entity:
 *   1. `SpellOnStackComponent.casterId` for a spell still on the stack.
 *   2. `state.projectedState.getController(id)` if available (battlefield permanents).
 *   3. Else its raw `ControllerComponent.playerId`.
 *   4. Else `OwnerComponent.playerId` / `CardComponent.ownerId` as a last-resort fallback.
 *
 * With `asLastBlockedBy` set, an entity's block record (`CombatPartnersThisTurnComponent
 * .controllerWhenBlockedBy`) for that blocker answers first; the ladder above is the fallback.
 *
 * Permanents on the battlefield always satisfy (1) or (2). Cards live somewhere with at
 * least an owner, so the captured list is the same length and order as [from].
 */
class CaptureControllersExecutor : EffectExecutor<CaptureControllersEffect> {

    override val effectType: KClass<CaptureControllersEffect> = CaptureControllersEffect::class

    override fun execute(
        state: GameState,
        effect: CaptureControllersEffect,
        context: EffectContext
    ): EffectResult {
        val cards = context.pipeline.storedCollections[effect.from]
            ?: return EffectResult.error(state, "No collection named '${effect.from}' in storedCollections")

        val blockerId = effect.asLastBlockedBy?.let { context.resolveTarget(it, state) }
        val controllers = cards.map { entityId ->
            val entity = state.getEntity(entityId) ?: return@map context.controllerId
            if (blockerId != null) {
                entity.get<CombatPartnersThisTurnComponent>()?.controllerWhenBlockedBy?.get(blockerId)
                    ?.let { return@map it }
            }
            if (entityId in state.stack) {
                entity.get<SpellOnStackComponent>()?.casterId?.let { return@map it }
            }
            val projected = state.projectedState.getController(entityId)
            if (projected != null) return@map projected
            entity.get<ControllerComponent>()?.playerId
                ?: entity.get<OwnerComponent>()?.playerId
                ?: entity.get<CardComponent>()?.ownerId
                ?: context.controllerId
        }

        return EffectResult.success(state).copy(
            updatedCollections = mapOf(effect.storeAs to controllers),
            updatedStoredNumbers = if (effect.capturePower) cards.indices.associate { i ->
                "${effect.storeAs}_power_$i" to (state.projectedState.getPower(cards[i]) ?: 0)
            } else emptyMap(),
        )
    }
}
