package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val PrehistoricTurtlesaurus = card("Prehistoric Turtlesaurus") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Mutant Ninja Turtle Dinosaur"
    power = 4
    toughness = 5
    oracleText = "This spell costs {1} less to cast if you control a creature with a +1/+1 counter on it.\n" +
        "Vigilance (Attacking doesn't cause this creature to tap.)"

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.FixedIfControlFilter(
                    amount = 1,
                    filter = GameObjectFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE),
                )
            ),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Nathaniel Himawan"
        flavorText = "\"Dinobunga!\"\n—Michelangelo"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb73c782-d246-4a4c-b15c-e7d8f944221a.jpg?1783904133"
        ruling("2026-01-27", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions (such as that of Prehistoric Turtlesaurus's first ability). The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
    }
}
