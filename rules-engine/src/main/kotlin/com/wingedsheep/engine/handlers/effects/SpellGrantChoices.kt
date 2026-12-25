package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.chosenSubtype
import com.wingedsheep.engine.state.components.stack.chosenSubtype
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

/**
 * A permission for the next spell outlives its source. Freeze the source's choice when
 * granting permission, before the filter is evaluated relative to a spell in hand.
 */
internal fun GameObjectFilter.bindSpellGrantChoices(state: GameState, context: EffectContext): GameObjectFilter? {
    if (cardPredicates.none { it is CardPredicate.HasChosenSubtype || it is CardPredicate.CardTypeEqualsChosenComponent } &&
        anyOf.isEmpty()) return this
    val source = context.sourceId?.let { state.getEntity(it) }
    val predicates = cardPredicates.map { predicate ->
        when (predicate) {
            is CardPredicate.HasChosenSubtype -> {
                val type = source?.chosenSubtype() ?: context.lastKnownSourceSnapshot?.chosenSubtype ?: return null
                CardPredicate.HasSubtype(Subtype(type))
            }
            is CardPredicate.CardTypeEqualsChosenComponent -> {
                val choice = source?.get<CastChoicesComponent>()?.chosen?.get(predicate.slot)
                val name = (choice as? ChoiceValue.TextChoice)?.text ?: return null
                when (CardType.fromString(name)) {
                    CardType.ARTIFACT -> CardPredicate.IsArtifact
                    CardType.BATTLE -> CardPredicate.IsBattle
                    CardType.CREATURE -> CardPredicate.IsCreature
                    CardType.ENCHANTMENT -> CardPredicate.IsEnchantment
                    CardType.INSTANT -> CardPredicate.IsInstant
                    CardType.KINDRED -> CardPredicate.IsKindred
                    CardType.LAND -> CardPredicate.IsLand
                    CardType.PLANESWALKER -> CardPredicate.IsPlaneswalker
                    CardType.SORCERY -> CardPredicate.IsSorcery
                    else -> return null
                }
            }
            else -> predicate
        }
    }
    val alternatives = anyOf.mapNotNull { it.bindSpellGrantChoices(state, context) }
    if (anyOf.isNotEmpty() && alternatives.isEmpty()) return null
    return copy(cardPredicates = predicates, anyOf = alternatives)
}
