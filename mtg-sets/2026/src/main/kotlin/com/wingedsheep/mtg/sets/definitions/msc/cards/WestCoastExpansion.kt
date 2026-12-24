package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val WestCoastExpansion = card("West Coast Expansion") {
    manaCost = "{X}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw X cards. If X is 5 or more, you may cast a Hero spell from your hand without paying its mana " +
        "cost."

    spell {
        effect = Effects.DrawCards(DynamicAmounts.xValue()) then Effects.If(
            Conditions.CompareAmounts(DynamicAmounts.xValue(), ComparisonOperator.GTE, 5),
            Effects.Pipeline {
                val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
                castOneForFree(hand, filter = GameObjectFilter.Any.withSubtype("Hero"))
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "E. M. Gist"
        flavorText = "\"You know, not every caper takes place in New York.\"\n—Hawkeye, Clint Barton"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41533f78-4a4e-424a-9612-a8bdb2a14b4b.jpg?1783903287"
    }
}
