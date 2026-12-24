package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val MaraxusOfKeld = card("Maraxus of Keld") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Warrior"
    oracleText = "Maraxus's power and toughness are each equal to the number of untapped artifacts, creatures, and " +
        "lands you control."

    val count = DynamicAmounts.count(
        Player.You, Zone.BATTLEFIELD,
        GameObjectFilter.Artifact.untapped() or GameObjectFilter.Creature.untapped() or GameObjectFilter.Land.untapped()
    )
    dynamicPower(count)
    dynamicToughness(count)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111"
        artist = "Adrian Smith"
        flavorText = "\"I have no master. I am chaos.\"\n—Maraxus of Keld"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59329155-a423-4e8d-a7d4-c99555ff5ed1.jpg?1783946725"
        ruling("2008-04-01", "A permanent that's more than one of these types (such as an artifact creature) counts only once.")
    }
}
