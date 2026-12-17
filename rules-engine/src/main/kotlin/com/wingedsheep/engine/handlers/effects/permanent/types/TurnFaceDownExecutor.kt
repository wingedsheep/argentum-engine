package com.wingedsheep.engine.handlers.effects.permanent.types

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.TurnedFaceDownEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.FaceDownTurnUp
import com.wingedsheep.engine.mechanics.layers.LayerTimestamps
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.DoubleFacedComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.MeldedComponent
import com.wingedsheep.engine.state.components.identity.MorphDataComponent
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.TurnFaceDownEffect
import kotlin.reflect.KClass

/**
 * Executor for TurnFaceDownEffect.
 * "Turn target creature face down." (Backslide, Master of the Veil, Ixidron's "as this enters").
 *
 * Adds [FaceDownComponent]: with no characteristics listed by the effect, the permanent becomes a
 * 2/2 face-down creature with no text, no name, no subtypes and no mana cost (CR 708.2a).
 *
 * It also re-derives the permanent's turn-up data. A permanent turned face down by an effect
 * keeps no mechanic of its own — it was never manifested, cloaked or cast face down *this time* —
 * so the only way back up is a printed morph or disguise ability (CR 702.37e / 702.168d), exactly
 * the [FaceDownMode.HIDDEN] procedures. Deriving it here (rather than trusting whatever
 * [MorphDataComponent] the entity carries) covers a morph creature cast face *up* (it never had
 * turn-up data), and drops a stale manifest/cloak procedure from a permanent that was manifested,
 * turned face up, and is now turned face down again. A permanent with neither ability gets no
 * data: it stays face down until an effect turns it up.
 */
class TurnFaceDownExecutor(
    private val cardRegistry: CardRegistry
) : EffectExecutor<TurnFaceDownEffect> {

    override val effectType: KClass<TurnFaceDownEffect> = TurnFaceDownEffect::class

    override fun execute(
        state: GameState,
        effect: TurnFaceDownEffect,
        context: EffectContext
    ): EffectResult {
        val targetId = context.resolveTarget(effect.target)
            ?: return EffectResult.error(state, "No valid target for turn face down")

        val container = state.getEntity(targetId)
            ?: return EffectResult.error(state, "Target entity not found")

        // Already face down: nothing happens (CR 708.2b). A meld card — melded or not yet melded
        // (CR 713.7) — or a double-faced permanent (CR 712.13) can't be turned face down either.
        if (container.has<FaceDownComponent>() || container.has<MeldedComponent>() ||
            container.has<DoubleFacedComponent>()
        ) {
            return EffectResult.success(state)
        }
        val cardDefinitionId = container.get<CardComponent>()?.cardDefinitionId
        val cardDef = cardDefinitionId?.let { cardRegistry.getCard(it) }
        if (cardDef != null && (cardDef.isDoubleFaced || cardDef.layout == CardLayout.MODAL_DFC) ||
            cardDefinitionId != null && cardRegistry.isMeldPart(cardDefinitionId)
        ) {
            return EffectResult.success(state)
        }

        val controllerId = container.get<ControllerComponent>()?.playerId ?: context.controllerId
        val turnUpData = cardDefinitionId?.let { FaceDownTurnUp.dataFor(cardDef, it, FaceDownMode.HIDDEN) }

        val newState = state.updateEntity(targetId) { c ->
            val faceDown = c.with(FaceDownComponent)
            if (turnUpData != null) faceDown.with(turnUpData) else faceDown.without<MorphDataComponent>()
        }.let { LayerTimestamps.renew(it, targetId) } // CR 613.7f

        return EffectResult.success(
            newState,
            listOf(TurnedFaceDownEvent(targetId, controllerId))
        )
    }
}
