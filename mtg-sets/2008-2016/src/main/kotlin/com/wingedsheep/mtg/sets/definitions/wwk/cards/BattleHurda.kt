package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Battle Hurda
 * {4}{W}
 * Creature — Giant
 * 3/3
 * First strike
 */
val BattleHurda = card("Battle Hurda") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Giant"
    power = 3
    toughness = 3
    oracleText = "First strike"

    keywords(Keyword.FIRST_STRIKE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "4"
        artist = "Christopher Moeller"
        flavorText = "\"Murasan hurdas were too aggressive to tolerate a harness, so we put them on guard duty. " +
            "Now the bandits can't get within spitting distance of us.\"\n—Bruse Tarl, Goma Fada nomad"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f540b83-67fd-4630-a461-69bc84b88ed3.jpg"
    }
}
