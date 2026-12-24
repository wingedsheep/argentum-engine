package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val XanthicStatue = card("Xanthic Statue") {
    manaCost = "{8}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{5}: Until end of turn, this artifact becomes an 8/8 Golem artifact creature with trample."

    activatedAbility {
        cost = Costs.Mana("{5}")
        effect = Effects.BecomeCreature(
            power = 8, toughness = 8, creatureTypes = setOf("Golem"),
            keywords = setOf(Keyword.TRAMPLE)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "163"
        artist = "Hannibal King"
        flavorText = "\"Until you have lived as a statue, do not talk to me of pigeons.\"\n—Karn, silver golem"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8becb285-cd91-4de0-af59-ddaa7d8c5366.jpg?1783946710"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
    }
}
