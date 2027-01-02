package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.FaceDownModeComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.RevealCollectionEffect
import kotlin.reflect.KClass

/**
 * Executor for [RevealCollectionEffect].
 *
 * Emits a [CardsRevealedEvent] for all cards in the named stored collection.
 * Does not move any cards. With [RevealCollectionEffect.turnFaceUp] it first turns each card that
 * sits face down in exile face up in place (drops its face-down markers — same object, still in
 * the same linked-exile pile); otherwise it is purely an event/information step.
 *
 * If the collection is empty, no event is emitted.
 */
class RevealCollectionExecutor : EffectExecutor<RevealCollectionEffect> {

    override val effectType: KClass<RevealCollectionEffect> = RevealCollectionEffect::class

    override fun execute(
        state: GameState,
        effect: RevealCollectionEffect,
        context: EffectContext
    ): EffectResult {
        val cards = context.pipeline.storedCollections[effect.from]
            ?: return EffectResult.error(state, "No collection named '${effect.from}' in storedCollections")

        if (cards.isEmpty()) {
            return EffectResult.success(state)
        }

        var newState = state
        if (effect.turnFaceUp) {
            for (cardId in cards) {
                val container = newState.getEntity(cardId) ?: continue
                if (!container.has<FaceDownComponent>()) continue
                if (newState.logicalZone(cardId)?.zoneType != Zone.EXILE) continue
                newState = newState.updateEntity(cardId) { c ->
                    c.without<FaceDownComponent>().without<FaceDownModeComponent>()
                }
            }
        }

        val cardNames = cards.map { cardId ->
            state.getEntity(cardId)?.get<CardComponent>()?.name ?: "Unknown"
        }
        val imageUris = cards.map { cardId ->
            state.getEntity(cardId)?.get<CardComponent>()?.imageUri
        }
        val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }

        val event = CardsRevealedEvent(
            revealingPlayerId = context.controllerId,
            cardIds = cards,
            cardNames = cardNames,
            imageUris = imageUris,
            source = sourceName,
            cardOwnerIds = LibraryRevealUtils.revealedCardOwners(state, cards, context.controllerId),
            revealToSelf = effect.revealToSelf,
            fromZone = effect.fromZone,
            toZone = effect.toZone,
            soughtIds = context.pipeline.storedCollections[PipelineState.soughtKey(effect.from)]
        )

        // Everyone has now seen these cards, so later steps may skip on them (#3340).
        val revealed = (context.pipeline.storedCollections[PipelineState.REVEALED_KEY].orEmpty() + cards).distinct()
        return EffectResult.success(newState, listOf(event))
            .copy(updatedCollections = mapOf(PipelineState.REVEALED_KEY to revealed))
    }
}
