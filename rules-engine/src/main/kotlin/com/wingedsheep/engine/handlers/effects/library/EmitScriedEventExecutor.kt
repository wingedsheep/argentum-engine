package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.ScriedEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ScriedOrSurveiledThisTurnComponent
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ReplaceKeywordAction
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.EmitScriedEventEffect
import kotlin.reflect.KClass

/**
 * Tail of the [com.wingedsheep.sdk.dsl.Patterns.Library.scry] composite: emits a
 * [ScriedEvent] so "Whenever you scry" triggers (CR 701.22) fire exactly once per
 * scry, after the top/bottom moves have all resolved.
 *
 * The carried count is the size of the named gather collection (`"scried"` by default)
 * at resolution time — the cards `GatherCardsEffect` actually pulled, which equals
 * the scry N parameter unless the library held fewer (CR 701.22a). That count can be
 * zero when the library was empty; the event is still emitted, because CR 701.22d fires
 * "whenever you scry" triggers "even if some or all of those actions were impossible."
 * A literal "scry 0" (CR 701.22b: no scry event occurs) never reaches this executor —
 * [com.wingedsheep.sdk.dsl.Patterns.Library.scry] omits the tail entirely for N == 0.
 */
class EmitScriedEventExecutor(
    private val executeEffect: ((GameState, Effect, EffectContext) -> EffectResult)? = null,
) : EffectExecutor<EmitScriedEventEffect> {

    override val effectType: KClass<EmitScriedEventEffect> = EmitScriedEventEffect::class

    override fun execute(
        state: GameState,
        effect: EmitScriedEventEffect,
        context: EffectContext
    ): EffectResult {
        // Actual cards looked at (CR 701.22a); may be 0 if the library was empty, in
        // which case the trigger still fires per CR 701.22d.
        val count = context.pipeline.storedCollections[effect.gatherCollection]?.size ?: 0
        val bottomCount = context.pipeline.storedCollections[effect.bottomCollection]?.size ?: 0

        // The scrying player — the controller, or the target of "Target player scries X". With no
        // player targeted, or one that became illegal, nobody scried.
        val playerId = TargetResolutionUtils.resolvePlayerRef(effect.player, context, state)
            ?: return EffectResult.success(state)
        val replacer = context.pipeline.storedCollections["scryReplacement:${effect.gatherCollection}"]?.firstOrNull()
        if (replacer != null && executeEffect != null) {
            val replacement = state.activeReplacementSource(replacer)?.replacementEffects
                ?.filterIsInstance<ReplaceKeywordAction>()?.firstOrNull { it.appliesTo == EventPattern.ScryEvent() }
            val x = context.pipeline.storedNumbers["scryCount:${effect.gatherCollection}"]
            if (replacement != null && x != null) {
                return executeEffect(state, replacement.replacementEffect,
                    EffectContext(controllerId = playerId, sourceId = replacer, xValue = x))
            }
        }
        val sourceName = context.sourceId
            ?.let { state.getEntity(it)?.get<CardComponent>()?.name }
            ?: "Scry"

        // Turn history for "if you've scried or surveilled this turn" — recorded here, where the
        // event is, so the condition and the trigger can never disagree.
        val marked = state.updateEntity(playerId) { it.with(ScriedOrSurveiledThisTurnComponent) }
        return EffectResult.success(
            marked,
            listOf(ScriedEvent(playerId = playerId, count = count, sourceName = sourceName, bottomCount = bottomCount))
        )
    }
}
