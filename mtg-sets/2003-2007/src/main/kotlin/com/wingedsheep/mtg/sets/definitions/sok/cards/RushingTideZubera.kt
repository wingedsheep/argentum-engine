package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val RushingTideZubera = card("Rushing-Tide Zubera") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Zubera Spirit"
    power = 3
    toughness = 3
    oracleText = "When this creature dies, if 4 or more damage was dealt to it this turn, draw three cards."

    triggeredAbility {
        trigger = Triggers.self.dies()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.lastKnownDamageDealtToSource(), ComparisonOperator.GTE, 4
        )
        effect = Effects.DrawCards(3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Mark Brill"
        flavorText = "Cut off from the kakuriyo by the destruction of their honden, the zubera sought new ways to bring their secrets home."
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51a5357b-b479-46a7-8c3a-d51ed8f71a17.jpg?1783944159"
        ruling("2005-06-01", "Rushing-Tide Zubera’s ability counts all damage dealt to it this turn, from all sources.")
    }
}
