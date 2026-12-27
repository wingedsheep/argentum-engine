package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.BattlefieldFilterUtils
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.MoveUntilSourceLeavesEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * The adjacent moves of one sentence as one event: "Destroy target creature and target land"
 * (Spiteful Blow), "Exile this creature and target creature" (Hunting Kavu), "Destroy target
 * enchantment and each other enchantment that shares a color with it" (Leave No Trace). The steps
 * still run one by one, but every permanent they take off the battlefield is remembered as it was
 * before the first of them left (CR 603.10a), as a loop over one group is.
 *
 * A step that moves permanents somewhere other than the battlefield directly after one that moves
 * permanents there in the same way (destroyed, sacrificed or just put there) continues it. Any other
 * step in between opens a new instruction, a nested sequence included, so `Effects.Sentences` keeps
 * a second sentence, or a printed "then", apart.
 */
class MoveInstructions(private val zones: ZoneTransitionService) {

    /**
     * The steps of the move instruction that opens at [index] of [steps], when it takes two or more
     * permanents off the battlefield that [context] doesn't remember yet; otherwise empty.
     */
    fun at(state: GameState, steps: List<Effect>, index: Int, context: EffectContext): List<Effect> {
        val first = steps.getOrNull(index)?.let(::wayOf) ?: return emptyList()
        var end = index + 1
        while (end < steps.size && wayOf(steps[end]) == first) end++
        if (end - index < 2) return emptyList()
        val run = steps.subList(index, end)
        val leaving = leaving(state, run, context)
        return if (leaving.size < 2 || leaving.all { it in context.lookBackGrants }) emptyList() else run
    }

    /** The context [steps] run in as one event: what each permanent they move was before any left. */
    fun remembering(state: GameState, steps: List<Effect>, context: EffectContext): EffectContext =
        context.remembering(state, zones.freezeLookBack(state, leaving(state, steps, context))).copy(
            // The cards arrive in a graveyard together, so their owner orders them after the last move.
            deferGraveyardOrdering = context.deferGraveyardOrdering || wayOf(steps.first())?.first == Zone.GRAVEYARD,
        )

    private fun leaving(state: GameState, steps: List<Effect>, context: EffectContext): Set<EntityId> {
        val battlefield = state.getBattlefield().toSet()
        return steps.flatMapTo(linkedSetOf()) { membersOf(state, it, context) }.filterTo(linkedSetOf()) { it in battlefield }
    }

    private fun membersOf(state: GameState, step: Effect, context: EffectContext): List<EntityId> = when (step) {
        is MoveToZoneEffect -> listOfNotNull(context.resolveTarget(step.target, state))
        is SacrificeTargetEffect -> listOfNotNull(context.resolveTarget(step.target, state))
        is MoveUntilSourceLeavesEffect -> when (val target = step.target) {
            is EffectTarget.GroupRef -> BattlefieldFilterUtils.resolveGroup(state, target.filter, context, zones.predicateEvaluator)
            else -> listOfNotNull(context.resolveTarget(target, state))
        }
        is MoveCollectionEffect -> context.pipeline.storedCollections[step.from].orEmpty()
        is ForEachEffect -> when (val space = step.space) {
            IterationSpace.Targets -> context.targets.map { it.toEntityId() }
            is IterationSpace.TargetsOf -> declaredTargets(space, context)
            is IterationSpace.Collection -> context.pipeline.storedCollections[space.collection].orEmpty()
            is IterationSpace.Group -> BattlefieldFilterUtils.resolveGroup(state, space.filter, context, zones.predicateEvaluator)
            else -> emptyList()
        }
        else -> emptyList()
    }
}

/** Where [step] moves things and how, or null when it isn't a move off the battlefield. */
internal fun wayOf(step: Effect): Pair<Zone, MoveType>? = when (step) {
    is MoveToZoneEffect -> (step.destination to if (step.byDestruction) MoveType.Destroy else MoveType.Default)
        .takeIf { step.duringNextUntapOf == null }
    is SacrificeTargetEffect -> Zone.GRAVEYARD to MoveType.Sacrifice
    is MoveUntilSourceLeavesEffect -> step.destination to MoveType.Default
    is MoveCollectionEffect -> (step.destination as? CardDestination.ToZone)?.let { it.zone to step.moveType }
    is ForEachEffect -> memberMoveOf(step)?.let(::wayOf)
    else -> null
}?.takeIf { it.first != Zone.BATTLEFIELD }

/** The one object [step] moves, or null when it isn't the move of a single object. */
internal fun movedBy(step: Effect): EffectTarget? = when (step) {
    is MoveToZoneEffect -> step.target
    is SacrificeTargetEffect -> step.target
    is MoveUntilSourceLeavesEffect -> step.target
    else -> null
}

/**
 * The move [loop] makes of each target, collection member or permanent of a group, when that is all
 * it does. It is one instruction, and so one simultaneous event.
 */
internal fun memberMoveOf(loop: ForEachEffect): Effect? {
    val member = when (loop.space) {
        IterationSpace.Targets -> EffectTarget.ContextTarget(0)
        is IterationSpace.TargetsOf, is IterationSpace.Collection, is IterationSpace.Group -> EffectTarget.IterationEntity
        else -> return null
    }
    return loop.body.takeIf { movedBy(it) == member }
}

/**
 * One declaration's targets, in slot order: the named-target map holds only still-legal targets (it
 * is built from the 608.2b-aligned list), so an illegal one is never visited.
 */
internal fun declaredTargets(space: IterationSpace.TargetsOf, context: EffectContext): List<EntityId> {
    val named = context.pipeline.namedTargets
    named[space.group]?.let { return listOf(it.toEntityId()) }
    val prefix = "${space.group}["
    return named.entries
        .mapNotNull { (key, target) ->
            key.takeIf { it.startsWith(prefix) && it.endsWith("]") }
                ?.substring(prefix.length, key.length - 1)?.toIntOrNull()?.let { it to target }
        }
        .sortedBy { it.first }
        .map { it.second.toEntityId() }
}
