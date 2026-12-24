package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.references.Player

val HamzaGuardianOfArashin = card("Hamza, Guardian of Arashin") {
    manaCost = "{4}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Elephant Warrior"
    power = 5
    toughness = 5
    oracleText = "This spell costs {1} less to cast for each creature you control with a +1/+1 counter on it.\n" +
        "Creature spells you cast cost {1} less to cast for each creature you control with a +1/+1 counter " +
        "on it."

    val discount = CostModification.ReduceGenericBy(
        CostReductionSource.Dynamic(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE)).count(),
        ),
    )

    staticAbility {
        ability = ModifySpellCost(target = SpellCostTarget.SelfCast, modification = discount)
    }

    staticAbility {
        ability = ModifySpellCost(target = SpellCostTarget.YouCast(GameObjectFilter.Creature), modification = discount)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "278"
        artist = "Wisnu Tan"
        flavorText = "\"I stand with every member of my clan, and they stand with me.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c793d594-c319-4e97-8620-de8eddaf247d.jpg?1783928773"
        ruling("2020-11-10", "Once you announce you're casting a creature spell, no player may take actions until the spell has been paid for. Notably, opponents can't try to change the number of creatures you control with +1/+1 counters.")
        ruling("2020-11-10", "Hamza's first ability affects only generic mana costs. It can't reduce the total cost to cast the spell below {G}{W}.")
        ruling("2020-11-10", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions (such as that of Hamza, Guardian of Arashin). The total cost is locked in before any costs are paid. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
    }
}
