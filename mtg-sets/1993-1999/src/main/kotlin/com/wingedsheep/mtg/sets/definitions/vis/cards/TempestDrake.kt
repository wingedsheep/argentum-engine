package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TempestDrake = card("Tempest Drake") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 2
    oracleText = "Flying, vigilance"

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "139"
        artist = "Gerry Grace"
        flavorText = "\"Its speed will be equaled only by the swiftness of my enemy's fall.\"\n—Kaervek"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54aa5262-d0d9-4b4a-8027-00393568b3df.jpg?1783946975"
    }
}
