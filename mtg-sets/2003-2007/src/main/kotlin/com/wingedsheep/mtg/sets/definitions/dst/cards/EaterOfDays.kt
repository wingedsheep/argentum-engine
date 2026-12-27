package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val EaterOfDays = card("Eater of Days") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Leviathan"
    power = 9
    toughness = 8
    oracleText = "Flying, trample\n" +
        "When this creature enters, you skip your next two turns."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.SkipNextTurn(count = DynamicAmounts.fixed(2))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "120"
        artist = "Mark Tedin"
        flavorText = "When Mirrodin's varied civilizations developed ways to fight the levelers, Memnarch upped the stakes."
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef6870db-8aca-4aee-8e4d-c56a7d8dc242.jpg?1783944424"
    }
}
