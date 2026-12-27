package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.ObjectNames
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/** Resolve names and dynamic mana values before the pipeline and its targets disappear. */
internal class SpellFilterSnapshot(private val amounts: DynamicAmountEvaluator) {
    fun lockIn(filter: GameObjectFilter, state: GameState, context: EffectContext): GameObjectFilter {
        val predicates = filter.cardPredicates.map { lockIn(it, state, context) }
        val anyOf = filter.anyOf.map { lockIn(it, state, context) }
        return if (predicates == filter.cardPredicates && anyOf == filter.anyOf) filter
        else filter.copy(cardPredicates = predicates, anyOf = anyOf)
    }

    private fun lockIn(predicate: CardPredicate, state: GameState, context: EffectContext): CardPredicate =
        when (predicate) {
            is CardPredicate.ManaValueEqualsDynamic ->
                CardPredicate.ManaValueEquals(amounts.evaluate(state, predicate.amount, context))
            is CardPredicate.ManaValueAtMostDynamic ->
                CardPredicate.ManaValueAtMost(amounts.evaluate(state, predicate.amount, context))
            is CardPredicate.NameEqualsChosen ->
                context.pipeline.chosenValues[predicate.variableName]?.let(CardPredicate::NameEquals) ?: predicate
            is CardPredicate.SharesNameWith -> if (predicate.splicedOnto) {
                val names = TargetResolutionUtils.resolveEntity(predicate.entity, context, state)
                    ?.let { state.spellOrLastKnown(it)?.get<SpellOnStackComponent>()?.splicedCardNames }
                if (names.isNullOrEmpty()) MATCHES_NOTHING else CardPredicate.Or(names.map(CardPredicate::NameEquals))
            } else lockedName(predicate.entity, state, context)
            is CardPredicate.And -> CardPredicate.And(predicate.predicates.map { lockIn(it, state, context) })
            is CardPredicate.Or -> CardPredicate.Or(predicate.predicates.map { lockIn(it, state, context) })
            is CardPredicate.Not -> CardPredicate.Not(lockIn(predicate.predicate, state, context))
            else -> predicate
        }

    /**
     * The referenced entity's name as of now, as a fixed [CardPredicate.NameEquals]. Projected
     * first so a copy or a renamed permanent is read under the name it has on the battlefield; base
     * card data second for a reference with no projection entry. A face-down or nameless reference
     * — or one that no longer resolves — has no name (CR 708.2), so the ban matches nothing
     * ([MATCHES_NOTHING]). Not `NameEquals("")`: a spell announced face down is checked under an
     * empty name, so that would ban every face-down cast (morph, disguise).
     */
    private fun lockedName(entity: EffectTarget.SingleEntity, state: GameState, context: EffectContext): CardPredicate {
        val projected = state.projectedState
        val referenceId = TargetResolutionUtils.resolveEntity(entity, context, state, projected)
        val name = referenceId?.takeUnless { projected.isFaceDown(it) }?.let { id ->
            state.getEntity(id)?.let { ObjectNames.of(it, projected.getName(id)) }
        }
        return name?.takeIf { it.isNotBlank() }?.let(CardPredicate::NameEquals) ?: MATCHES_NOTHING
    }

    private companion object {
        /** An empty disjunction: true of no object, on every evaluation path. */
        val MATCHES_NOTHING: CardPredicate = CardPredicate.Or(emptyList())
    }
}
