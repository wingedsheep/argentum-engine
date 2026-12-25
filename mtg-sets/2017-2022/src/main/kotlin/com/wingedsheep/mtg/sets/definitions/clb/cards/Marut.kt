package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val Marut = card("Marut") {
    manaCost = "{8}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 7
    toughness = 7
    oracleText = "Trample\n" +
        "When this creature enters, if mana from a Treasure was spent to cast it, create a Treasure token " +
        "for each mana from a Treasure spent to cast it. (It's an artifact with \"{T}, Sacrifice this " +
        "token: Add one mana of any color.\")"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.manaSpentFromSubtype(Subtype("Treasure")), ComparisonOperator.GT, 0)
        effect = Effects.CreateTreasure(DynamicAmounts.manaSpentFromSubtype(Subtype("Treasure")))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "322"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3ce857f-2870-4dc9-a763-9ce710e4b375.jpg?1783922671"
    }
}
