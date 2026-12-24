package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val EzzarootChanneler = card("Ezzaroot Channeler") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk Druid"
    power = 4
    toughness = 6
    oracleText = "Reach\n" +
        "Creature spells you cast cost {X} less to cast, where X is the amount of life you gained this turn.\n" +
        "{T}: You gain 2 life."

    keywords(Keyword.REACH)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Creature),
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.Dynamic(DynamicAmounts.lifeGainedThisTurn()),
            ),
        )
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7fd9ede-cc6e-4a96-934b-d91d4aa7fa0a.jpg?1783927590"
        ruling("2021-04-16", "To determine the total cost of a spell, start with the mana cost or alternative cost you’re paying, add any cost increases, then apply any cost reductions (such as that of Ezzaroot Channeler’s second ability). The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2021-04-16", "Ezzaroot Channeler’s second ability counts the total amount of life gained without considering any life you lost during that turn. For example, if you lost 3 life and gained 4 life earlier in the turn, creature spells you cast will cost {4} less.")
        ruling("2021-04-16", "The second ability’s cost reduction can reduce only generic mana in a spell’s total cost. It can’t reduce colored mana requirements.")
    }
}
