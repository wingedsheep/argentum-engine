package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.ShufflePileEffect
import kotlin.reflect.KClass

/**
 * Executor for [ShufflePileEffect]: joins the named collections into one pile (each card once),
 * shuffles it with the game's random generator, and stores it under [ShufflePileEffect.storeAs].
 *
 * Every card of the pile that is face down outside the library is re-identified
 * ([GameState.reidentify]) in the shuffled order, so the fresh ids — minted in sequence — say
 * nothing about which card went in where, and the pile's cards are dealt back into the zone slots
 * they occupy in that shuffled order, so their positions say nothing either. The old ids are also
 * rewritten in every other stored collection of the same pipeline block, so a later step of that
 * block reading one of the source collections still finds its cards.
 */
class ShufflePileExecutor : EffectExecutor<ShufflePileEffect> {

    override val effectType: KClass<ShufflePileEffect> = ShufflePileEffect::class

    override fun execute(
        state: GameState,
        effect: ShufflePileEffect,
        context: EffectContext
    ): EffectResult {
        val stored = context.pipeline.storedCollections
        val pile = effect.from.flatMap { stored[it].orEmpty() }.distinct().filter { state.getEntity(it) != null }
        if (pile.isEmpty()) return EffectResult(state = state, updatedCollections = mapOf(effect.storeAs to emptyList()))

        val shuffle = FaceDownPileShuffle.shuffle(state, pile, stored)
        return EffectResult(state = shuffle.state, updatedCollections = shuffle.rewritten + (effect.storeAs to shuffle.pile))
    }
}
