package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Festercreep
 * {1}{B}
 * Creature — Elemental
 * 0/0
 * This creature enters with a +1/+1 counter on it.
 * {1}{B}, Remove a +1/+1 counter from this creature: All other creatures get -1/-1 until end of turn.
 *
 * The -1/-1 set is locked in as the ability resolves ([Effects.ForEachInGroup], the Demon of Dark
 * Schemes / Orc General shape), so creatures entering later in the turn are untouched.
 */
val Festercreep = card("Festercreep") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elemental"
    power = 0
    toughness = 0
    oracleText = "This creature enters with a +1/+1 counter on it.\n" +
        "{1}{B}, Remove a +1/+1 counter from this creature: All other creatures get -1/-1 until end of turn."

    replacementEffect(EntersWithCounters(
        counterType = CounterType.PLUS_ONE_PLUS_ONE,
        count = 1,
        selfOnly = true
    ))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE, 1))
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature, excludeSelf = true),
            Effects.ModifyStats(-1, -1, EffectTarget.IterationEntity)
        )
        description = "{1}{B}, Remove a +1/+1 counter from this creature: All other creatures get -1/-1 until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "62"
        artist = "Jeff Easley"
        flavorText = "A single festercreep isn't alone. It's already an infestation."
        imageUri = "https://cards.scryfall.io/normal/front/6/1/614a9456-0ebf-4fba-b085-225f8c7e4a98.jpg?1783942793"
    }
}
