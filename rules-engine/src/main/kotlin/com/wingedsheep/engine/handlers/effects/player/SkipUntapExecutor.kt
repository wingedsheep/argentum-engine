package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.SkipUntapComponent
import com.wingedsheep.sdk.scripting.effects.SkipUntapEffect
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import kotlin.reflect.KClass

/**
 * Executor for SkipUntapEffect.
 * "[Permanents] [that player] controls don't untap during their next untap step."
 *
 * Adds the effect's filter to the affected player's SkipUntapComponent (alongside any filter an
 * earlier effect left there). At that player's next untap step every permanent they then control
 * matching one of the filters stays tapped, and the component is removed.
 *
 * The affected player comes from the effect's own [SkipUntapEffect.target], resolved through the
 * shared player resolver. That matters for the cards whose clause names a player it never
 * *targeted*: Pollen Lullaby freezes the clash opponent, read back from the source's chosen-opponent
 * slot via [com.wingedsheep.sdk.scripting.references.Player.ChosenOpponent], and there is no entry
 * in `context.targets` to find them in. The resolver still routes the default
 * `PlayerRef(TargetPlayer)` back to the first chosen target, so the targeted cards (Exhaustion,
 * Mana Vapors, Blinding Beam) are unchanged.
 *
 * A [SkipUntapEffect.lockedAtResolution] effect (Sleep) adds no filter: it snapshots the matching
 * permanents the player controls now (projected) into the component's object set instead, as
 * [com.wingedsheep.engine.state.ObjectRef]s so a flickered permanent is a new object it doesn't hold.
 */
class SkipUntapExecutor(
    private val predicateEvaluator: PredicateEvaluator
) : EffectExecutor<SkipUntapEffect> {

    override val effectType: KClass<SkipUntapEffect> = SkipUntapEffect::class

    override fun execute(
        state: GameState,
        effect: SkipUntapEffect,
        context: EffectContext
    ): EffectResult {
        val targetPlayerId = TargetResolutionUtils.resolvePlayerTarget(effect.target, context, state)
            ?: return EffectResult.error(state, "No valid player target for SkipUntapEffect")

        val newState = state.updateEntity(targetPlayerId) { container ->
            val pending = container.get<SkipUntapComponent>() ?: SkipUntapComponent()
            container.with(
                if (!effect.lockedAtResolution) pending.copy(permanents = pending.permanents + effect.permanents)
                else {
                    val projected = state.projectedState
                    // Samite Alchemist locks just the creature named at activation. Keep the
                    // resolving ability's bindings while checking the affected player's board.
                    val predicates = PredicateContext.fromEffectContext(context).copy(controllerId = targetPlayerId)
                    // "This creature doesn't untap during your next untap step" (Reveka) names one object,
                    // held even if someone else controls it as this resolves: the untap step checks control.
                    val namesOneObject = effect.permanents.statePredicates.any {
                        it is StatePredicate.IsSource || it is StatePredicate.IsEntity
                    }
                    val candidates = if (namesOneObject) state.getBattlefield().toList()
                        else projected.getBattlefieldControlledBy(targetPlayerId)
                    val locked = candidates.filter { id ->
                        predicateEvaluator.matches(
                            state, projected, id, effect.permanents,
                            predicates
                        )
                    }.mapNotNull(state::objectRef)
                    pending.copy(objects = pending.objects + locked)
                }
            )
        }

        return EffectResult.success(newState)
    }
}
