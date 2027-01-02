package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.SurveiledEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ScriedOrSurveiledThisTurnComponent
import com.wingedsheep.engine.state.components.player.SurveiledThisTurnComponent
import com.wingedsheep.sdk.scripting.effects.EmitSurveiledEventEffect
import kotlin.reflect.KClass

/**
 * Tail of the [com.wingedsheep.sdk.dsl.Patterns.Library.surveil] composite: emits a
 * [SurveiledEvent] so "Whenever you surveil" / "Whenever you scry or surveil" triggers
 * (CR 701.25) fire exactly once per surveil, after the kept/graveyard moves have all resolved.
 *
 * The carried count is the size of the named gather collection (`"surveiled"` by default) at
 * resolution time — the cards `GatherCardsEffect` actually pulled, which equals the surveil N
 * parameter unless the library held fewer (CR 701.25a). That count can be zero when the library
 * was empty; the event is still emitted, because CR 701.25d fires "whenever you surveil" triggers
 * "even if some or all of those actions were impossible." A literal "surveil 0" (CR 701.25c: no
 * surveil event occurs) never reaches this executor —
 * [com.wingedsheep.sdk.dsl.Patterns.Library.surveil] omits the tail entirely for N == 0.
 */
class EmitSurveiledEventExecutor : EffectExecutor<EmitSurveiledEventEffect> {

    override val effectType: KClass<EmitSurveiledEventEffect> = EmitSurveiledEventEffect::class

    override fun execute(
        state: GameState,
        effect: EmitSurveiledEventEffect,
        context: EffectContext
    ): EffectResult {
        // Actual cards looked at (CR 701.25a); may be 0 if the library was empty, in
        // which case the trigger still fires per CR 701.25d.
        val count = context.pipeline.storedCollections[effect.gatherCollection]?.size ?: 0

        val playerId = context.controllerId
        val sourceName = context.sourceId
            ?.let { state.getEntity(it)?.get<CardComponent>()?.name }
            ?: "Surveil"

        // Turn history for "if you've (scried or) surveilled this turn" — recorded here, where the
        // event is, so the conditions and the triggers can never disagree. "First time each turn"
        // is read before this surveil marks the player.
        val firstThisTurn = state.getEntity(playerId)?.has<SurveiledThisTurnComponent>() != true
        var marked = state.updateEntity(playerId) {
            it.with(ScriedOrSurveiledThisTurnComponent).with(SurveiledThisTurnComponent)
        }
        // Only cards that actually arrived in the graveyard qualify. Leaving that zone erases the stamp.
        for (id in context.pipeline.storedCollections[effect.gatherCollection].orEmpty()) {
            val arrival = marked.getEntity(id)
                ?.get<com.wingedsheep.engine.state.components.identity.PutIntoGraveyardThisTurnComponent>()
                ?: continue
            if (arrival.fromLibrary) marked = marked.updateEntity(id) { it.with(arrival.copy(surveilledBy = playerId)) }
        }
        return EffectResult.success(
            marked,
            listOf(
                SurveiledEvent(
                    playerId = playerId,
                    count = count,
                    sourceName = sourceName,
                    firstThisTurn = firstThisTurn,
                    graveyardCount = context.pipeline.storedCollections[effect.graveyardCollection]?.size ?: 0
                )
            )
        )
    }
}
