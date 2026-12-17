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
import com.wingedsheep.engine.state.components.identity.CopyOfComponent
import com.wingedsheep.engine.state.components.identity.RevertCopyWhenTurnedFaceDownComponent
import com.wingedsheep.engine.handlers.effects.copy.expireCopyLayers
import com.wingedsheep.sdk.scripting.Duration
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
 *
 * A copy effect that lasts "until this creature is turned face down" (Vesuvan Shapeshifter,
 * [com.wingedsheep.sdk.scripting.Duration.UntilTurnedFaceDown]) ends first, so the turn-up data is
 * read off the permanent's own card. Any other copy effect keeps applying underneath the face-down
 * status, and its copied morph ability is what turns the permanent back up.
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
        // Whether it can be turned face down is a question about the physical card, not about what
        // a copy effect currently makes it.
        val physicalId = container.get<CopyOfComponent>()?.originalCardDefinitionId
            ?: container.get<CardComponent>()?.cardDefinitionId
        val physicalDef = physicalId?.let { cardRegistry.getCard(it) }
        if (physicalDef != null && (physicalDef.isDoubleFaced || physicalDef.layout == CardLayout.MODAL_DFC) ||
            physicalId != null && cardRegistry.isMeldPart(physicalId)
        ) {
            return EffectResult.success(state)
        }

        // A copy that lasts "until this creature is turned face down" (Vesuvan Shapeshifter) ends
        // now, so the face-up characteristics the permanent would turn up to — and the morph cost it
        // turns up for — are its own again.
        val unmasked = if (container.has<RevertCopyWhenTurnedFaceDownComponent>()) {
            container.expireCopyLayers(cardRegistry) { it.duration == Duration.UntilTurnedFaceDown }
                .without<RevertCopyWhenTurnedFaceDownComponent>()
        } else container
        val cardDefinitionId = unmasked.get<CardComponent>()?.cardDefinitionId
        val cardDef = cardDefinitionId?.let { cardRegistry.getCard(it) }

        val controllerId = container.get<ControllerComponent>()?.playerId ?: context.controllerId
        val turnUpData = cardDefinitionId?.let { FaceDownTurnUp.dataFor(cardDef, it, FaceDownMode.HIDDEN) }

        val newState = state.updateEntity(targetId) { _ ->
            val faceDown = unmasked.with(FaceDownComponent)
            if (turnUpData != null) faceDown.with(turnUpData) else faceDown.without<MorphDataComponent>()
        }.let { LayerTimestamps.renew(it, targetId) } // CR 613.7f
            .let { s ->
                // Any other effect on it that lasts "until it's turned face down" ends too.
                if (s.floatingEffects.none { it.duration == Duration.UntilTurnedFaceDown }) s
                else s.copy(floatingEffects = s.floatingEffects.filterNot {
                    it.duration == Duration.UntilTurnedFaceDown && targetId in it.effect.affectedEntities
                })
            }

        return EffectResult.success(
            newState,
            listOf(TurnedFaceDownEvent(targetId, controllerId))
        )
    }
}
