package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LastNightTogether = card("Last Night Together") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Sorcery"
    oracleText = "Choose two target creatures. Untap them. Put two +1/+1 counters on each of them. They gain " +
        "vigilance, indestructible, and haste until end of turn. After this main phase, there is an " +
        "additional combat phase. Only the chosen creatures can attack during that combat phase."

    spell {
        val (first, second) = targets(TargetFilter.Creature, count = 2, minCount = 2)
        effect = Effects.ForEachTarget(Effects.Untap(EffectTarget.ContextTarget(0))) then
            Effects.ForEachTarget(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.ContextTarget(0))) then
            Effects.ForEachTarget(
                Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.ContextTarget(0)),
                Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.ContextTarget(0)),
                Effects.GrantKeyword(Keyword.HASTE, EffectTarget.ContextTarget(0))
            ) then Effects.AddCombatPhaseRestrictedTo(
                GameObjectFilter.Creature.withStatePredicate(StatePredicate.IsEntity(first)) or
                    GameObjectFilter.Creature.withStatePredicate(StatePredicate.IsEntity(second))
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Pierre Loyvet"
        flavorText = "\"The Towers sang, and you cried.\"\n—River Song"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d4ed521-eff6-4bdd-939d-8304b26ad256.jpg?1783914630"
    }
}
