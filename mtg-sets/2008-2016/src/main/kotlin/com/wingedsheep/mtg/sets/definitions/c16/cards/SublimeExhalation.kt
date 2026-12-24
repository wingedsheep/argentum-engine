package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val SublimeExhalation = card("Sublime Exhalation") {
    manaCost = "{6}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Undaunted (This spell costs {1} less to cast for each opponent.)\n" +
        "Destroy all creatures."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.Dynamic(DynamicAmounts.playerCount()),
            ),
        )
    }

    spell {
        effect = Effects.DestroyAll(GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Lake Hurwitz"
        flavorText = "Exhale, and let the winds carry your soul for all eternity."
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac6d4a9e-a7fd-480e-96cf-5cf6d2390189.jpg?1783937091"
        ruling("2016-11-08", "Causing an opponent to lose the game after you've announced that you're casting a spell with undaunted and determined its total cost won't cause you to have to pay more mana.")
        ruling("2016-11-08", "Effects that reduce what you pay to cast a spell don't affect its mana value.")
    }
}
