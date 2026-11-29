package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.chosenSubtype
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.chosenSubtype as snapshotChosenSubtype
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.serialization.ScriptTreeWalker

/**
 * Freezes the parts of a filter that only the resolving context can answer — the player
 * references and, when an evaluator is supplied, the dynamic numbers — for effects whose filter
 * outlives the resolution that created it.
 *
 * A granted static ability or a "can't block this turn" group effect is read later — at block
 * declaration, on every projection — where the ability's targets, its pipeline choices, its
 * trigger and its combat position are gone. The Black Gate's "creatures that player controls"
 * names a player chosen mid-resolution; The Motherlode, Excavator's "creatures that player
 * controls without flying can't block this turn" names the defending player, which can no longer
 * be read off the source once it has left combat. Per those cards' rulings the player is fixed
 * when the ability resolves while the set of their creatures stays live — so only the player is
 * baked, never the matching objects.
 *
 * Context-bound references are rewritten to [EffectTarget.SpecificEntity]: positional, pipeline
 * and bound-variable targets, the first target's controller ([EffectTarget.TargetController] —
 * Mark for Death's "creatures that player controls"), the target / triggering / chosen / defending player, and the
 * leaf predicates [ControllerPredicate.ControlledByTargetPlayer],
 * [ControllerPredicate.ControlledByTargetOpponent] and
 * [ControllerPredicate.ControlledByTriggeringPlayer]. Anything that doesn't resolve now (no
 * such player in this context) is left symbolic, as are the state-relative references (you,
 * the active player, any defending player) that mean the same thing at the point of use.
 *
 * With [DynamicAmountEvaluator] supplied, the dynamic-amount card predicates are evaluated once
 * against the resolving context and rewritten to their fixed siblings —
 * [CardPredicate.PowerAtMostDynamic] → [CardPredicate.PowerAtMost], and likewise for
 * `PowerEqualsDynamic`, `ToughnessEqualsDynamic`, `ManaValueAtMostDynamic` and
 * `ManaValueEqualsDynamic`. Information an effect needs from the game is determined only once,
 * when the effect is applied (CR 608.2h): Rumbling Ruin's "creatures your opponents control with power less than or equal to
 * that number can't block this turn" counts the +1/+1 counters as the ability resolves, while
 * which creatures have power that low stays live. Only the number is baked, never the matching
 * objects. The layer projector can't evaluate a dynamic amount (it has no resolving context), so
 * an unbaked dynamic predicate in a floating group filter matches nothing. Amounts phrased
 * relative to the object under test (`Player.Candidate`) have no single value and stay symbolic.
 *
 * A group's "other than the target / triggering object" exclusion is pinned the same way, to
 * [GroupFilter.excludedEntities], and so is an identity test against an object the resolving
 * context names: [StatePredicate.IsEntity] over a target, pipeline, bound-variable, triggering,
 * damage or cost reference is rewritten to [EffectTarget.SpecificEntity] — Terrifying Presence's
 * "prevent all combat damage that would be dealt by creatures other than target creature this
 * turn" keeps excluding that creature long after the spell (and its targets) are gone. A
 * reference that names nothing now stays symbolic.
 */
object ResolutionFilterBaker {

    fun bake(
        filter: GroupFilter,
        context: EffectContext,
        state: GameState,
        amounts: DynamicAmountEvaluator? = null
    ): GroupFilter {
        val baked = bake(filter.baseFilter, context, state, amounts)
        val withBase = if (baked == filter.baseFilter) filter else filter.copy(baseFilter = baked)
        return bakeExclusions(withBase, context)
    }

    /**
     * "Other creatures that player controls" — [GroupFilter.excludeTarget] and
     * [GroupFilter.excludeTriggeringEntity] name an object only the resolving context knows, so
     * they are pinned to its id in [GroupFilter.excludedEntities]. A flag whose object this context
     * doesn't have stays symbolic.
     */
    private fun bakeExclusions(filter: GroupFilter, context: EffectContext): GroupFilter {
        val target = if (filter.excludeTarget) {
            when (val first = context.targets.firstOrNull()) {
                is ChosenTarget.Permanent -> first.entityId
                is ChosenTarget.Card -> first.cardId
                else -> null
            }
        } else null
        val triggering = if (filter.excludeTriggeringEntity) context.triggeringEntityId else null
        if (target == null && triggering == null) return filter
        return filter.copy(
            excludeTarget = filter.excludeTarget && target == null,
            excludeTriggeringEntity = filter.excludeTriggeringEntity && triggering == null,
            excludedEntities = filter.excludedEntities + listOfNotNull(target, triggering)
        )
    }

    fun bake(
        filter: GameObjectFilter,
        context: EffectContext,
        state: GameState,
        amounts: DynamicAmountEvaluator? = null
    ): GameObjectFilter {
        val predicate = filter.controllerPredicate?.let { bake(it, context, state) }
        val cardPredicates =
            if (amounts == null) filter.cardPredicates
            else filter.cardPredicates.map { bake(it, context, state, amounts) }
        val statePredicates = filter.statePredicates.map { bake(it, context, state) }
        val anyOf = filter.anyOf.map { bake(it, context, state, amounts) }
        return if (predicate == filter.controllerPredicate && cardPredicates == filter.cardPredicates &&
            statePredicates == filter.statePredicates && anyOf == filter.anyOf
        ) filter
        else filter.copy(
            controllerPredicate = predicate,
            cardPredicates = cardPredicates,
            statePredicates = statePredicates,
            anyOf = anyOf
        )
    }

    /** [StatePredicate.IsEntity] over a context-bound reference, pinned to the object it names now. */
    private fun bake(predicate: StatePredicate, context: EffectContext, state: GameState): StatePredicate =
        when (predicate) {
            is StatePredicate.IsEntity ->
                if (!isContextBoundObject(predicate.reference)) predicate
                else TargetResolutionUtils.resolveEntity(predicate.reference, context, state)
                    ?.let { StatePredicate.IsEntity(EffectTarget.SpecificEntity(it)) }
                    ?: predicate
            is StatePredicate.Not -> bake(predicate.predicate, context, state).let {
                if (it == predicate.predicate) predicate else StatePredicate.Not(it)
            }
            is StatePredicate.And -> predicate.predicates.map { bake(it, context, state) }.let {
                if (it == predicate.predicates) predicate else StatePredicate.And(it)
            }
            is StatePredicate.Or -> predicate.predicates.map { bake(it, context, state) }.let {
                if (it == predicate.predicates) predicate else StatePredicate.Or(it)
            }
            else -> predicate
        }

    /**
     * [filter] with every identity test pinned to [leavingId] rewritten to name nothing, for when
     * that object leaves the battlefield: it comes back as a new object (CR 400.7) the pinned
     * effect never saw. "Creatures other than target creature" then covers the returned creature,
     * and a positive pin matches nothing — the empty [StatePredicate.Or] is the constant false.
     */
    fun unpin(filter: GameObjectFilter, leavingId: com.wingedsheep.sdk.model.EntityId): GameObjectFilter {
        fun rewrite(predicate: StatePredicate): StatePredicate = when (predicate) {
            is StatePredicate.IsEntity ->
                if ((predicate.reference as? EffectTarget.SpecificEntity)?.entityId == leavingId) StatePredicate.Or(emptyList())
                else predicate
            is StatePredicate.Not -> rewrite(predicate.predicate).let { if (it == predicate.predicate) predicate else StatePredicate.Not(it) }
            is StatePredicate.And -> predicate.predicates.map(::rewrite).let { if (it == predicate.predicates) predicate else StatePredicate.And(it) }
            is StatePredicate.Or -> predicate.predicates.map(::rewrite).let { if (it == predicate.predicates) predicate else StatePredicate.Or(it) }
            else -> predicate
        }
        val statePredicates = filter.statePredicates.map(::rewrite)
        val anyOf = filter.anyOf.map { unpin(it, leavingId) }
        return if (statePredicates == filter.statePredicates && anyOf == filter.anyOf) filter
        else filter.copy(statePredicates = statePredicates, anyOf = anyOf)
    }

    /**
     * An object reference only the resolving context can answer. The source, its attachments and
     * the granter mean the same object at the point of use, so they stay symbolic.
     */
    private fun isContextBoundObject(reference: EffectTarget.SingleEntity): Boolean = when (reference) {
        is EffectTarget.ContextTarget, is EffectTarget.BoundVariable, is EffectTarget.PipelineTarget,
        EffectTarget.TriggeringEntity, EffectTarget.TargetingSource, EffectTarget.DamageSource,
        EffectTarget.DamageRecipient, is EffectTarget.DiscardedAsCost, is EffectTarget.RevealedAsCost,
        is EffectTarget.SacrificedAsCost, is EffectTarget.ExiledAsCost, is EffectTarget.TappedAsCost -> true
        else -> false
    }

    private fun bake(
        predicate: CardPredicate,
        context: EffectContext,
        state: GameState,
        amounts: DynamicAmountEvaluator
    ): CardPredicate {
        fun value(amount: DynamicAmount): Int? =
            if (referencesCandidate(amount)) null else amounts.evaluate(state, amount, context)
        return when (predicate) {
            is CardPredicate.PowerAtMostDynamic -> value(predicate.amount)?.let { CardPredicate.PowerAtMost(it) }
            is CardPredicate.PowerEqualsDynamic -> value(predicate.amount)?.let { CardPredicate.PowerEquals(it) }
            is CardPredicate.ToughnessEqualsDynamic ->
                value(predicate.amount)?.let { CardPredicate.ToughnessEquals(it) }
            is CardPredicate.ManaValueAtMostDynamic ->
                value(predicate.amount)?.let { CardPredicate.ManaValueAtMost(it) }
            is CardPredicate.ManaValueEqualsDynamic ->
                value(predicate.amount)?.let { CardPredicate.ManaValueEquals(it) }
            is CardPredicate.And -> CardPredicate.And(predicate.predicates.map { bake(it, context, state, amounts) })
            is CardPredicate.Or -> CardPredicate.Or(predicate.predicates.map { bake(it, context, state, amounts) })
            is CardPredicate.Not -> CardPredicate.Not(bake(predicate.predicate, context, state, amounts))
            else -> null
        } ?: predicate
    }

    /** Whether [amount] reads the object under test, which has no value at resolution. */
    private fun referencesCandidate(amount: DynamicAmount): Boolean {
        var found = false
        ScriptTreeWalker.forEachNode(DynamicAmount.serializer(), amount) { if (it == Player.Candidate) found = true }
        return found
    }

    /**
     * [filter] with every predicate that reads a *choice* bound to that choice now, for a filter
     * that outlives the resolution — and the resolving context, and possibly the source — that
     * installed it:
     * - [CardPredicate.HasChosenSubtype] ("a creature of the chosen type" — Circle of Solace's
     *   shield, Progenitor's Icon's "the next spell of the chosen type") becomes
     *   [CardPredicate.HasSubtype] of the type chosen on the source, read as the source last
     *   existed when it has already left the battlefield;
     * - [CardPredicate.HasChosenColor] ("sources of the color of your choice" — Avacyn, Guardian
     *   Angel) becomes [CardPredicate.HasColor] of the color chosen while this effect resolves
     *   (an enclosing `ChooseColorThen`).
     * Only the choice is pinned: whether an object has that type or color is still read when the
     * filter is used. Null when the filter asks for a choice that was never made.
     */
    fun bindChosenValues(filter: GameObjectFilter, context: EffectContext, state: GameState): GameObjectFilter? {
        val chosenType by lazy {
            context.sourceId?.let { id ->
                context.lastKnownSourceSnapshot?.takeIf { it.entityId == id }?.snapshotChosenSubtype
                    ?: state.getEntity(id)?.chosenSubtype()
            }
        }
        var missing = false
        fun bind(predicate: CardPredicate): CardPredicate = when (predicate) {
            CardPredicate.HasChosenSubtype ->
                chosenType?.let { CardPredicate.HasSubtype(Subtype(it)) } ?: predicate.also { missing = true }
            CardPredicate.HasChosenColor ->
                context.chosenColor?.let { CardPredicate.HasColor(it) } ?: predicate.also { missing = true }
            is CardPredicate.And -> CardPredicate.And(predicate.predicates.map(::bind))
            is CardPredicate.Or -> CardPredicate.Or(predicate.predicates.map(::bind))
            is CardPredicate.Not -> CardPredicate.Not(bind(predicate.predicate))
            else -> predicate
        }
        fun bindFilter(f: GameObjectFilter): GameObjectFilter {
            val cardPredicates = f.cardPredicates.map(::bind)
            val anyOf = f.anyOf.map(::bindFilter)
            return if (cardPredicates == f.cardPredicates && anyOf == f.anyOf) f
            else f.copy(cardPredicates = cardPredicates, anyOf = anyOf)
        }
        val bound = bindFilter(filter)
        return if (missing) null else bound
    }

    /**
     * [target] pinned to the concrete player it names now, when it is context-bound (a target, a
     * chosen or triggering player) — Xanathar, Guild Kingpin's "their library" on a granted
     * library-top permission. Left as is when it is state-relative or names no player here.
     */
    fun bakePlayer(target: EffectTarget, context: EffectContext, state: GameState): EffectTarget =
        if (!isContextBound(target)) target
        else context.resolvePlayerTarget(target, state)
            ?.takeIf { it in state.turnOrder }
            ?.let { EffectTarget.SpecificEntity(it) }
            ?: target

    private fun bake(
        predicate: ControllerPredicate,
        context: EffectContext,
        state: GameState
    ): ControllerPredicate = when (predicate) {
        is ControllerPredicate.ControlledByReferencedPlayer ->
            if (isContextBound(predicate.target)) pinned(predicate.target, context, state) ?: predicate
            else predicate
        ControllerPredicate.ControlledByTargetPlayer ->
            pinned(EffectTarget.PlayerRef(Player.TargetPlayer), context, state) ?: predicate
        ControllerPredicate.ControlledByTargetOpponent ->
            pinned(EffectTarget.PlayerRef(Player.TargetOpponent), context, state) ?: predicate
        ControllerPredicate.ControlledByTriggeringPlayer ->
            pinned(EffectTarget.PlayerRef(Player.TriggeringPlayer), context, state) ?: predicate
        is ControllerPredicate.And -> ControllerPredicate.And(predicate.predicates.map { bake(it, context, state) })
        is ControllerPredicate.Or -> ControllerPredicate.Or(predicate.predicates.map { bake(it, context, state) })
        is ControllerPredicate.Not -> ControllerPredicate.Not(bake(predicate.predicate, context, state))
        else -> predicate
    }

    private fun pinned(target: EffectTarget, context: EffectContext, state: GameState): ControllerPredicate? =
        context.resolvePlayerTarget(target, state)
            ?.takeIf { it in state.turnOrder }
            ?.let { ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.SpecificEntity(it)) }

    private fun isContextBound(target: EffectTarget): Boolean = when (target) {
        is EffectTarget.PipelineTarget, is EffectTarget.ContextTarget, is EffectTarget.BoundVariable,
        EffectTarget.TargetController -> true
        is EffectTarget.PlayerRef -> when (target.player) {
            Player.TargetPlayer, Player.TargetOpponent, Player.Any, Player.TriggeringPlayer,
            Player.DefendingPlayer, Player.ChosenOpponent, Player.ChosenPlayer,
            is Player.ContextPlayer, is Player.BoundVariable -> true
            else -> false
        }
        else -> false
    }
}
