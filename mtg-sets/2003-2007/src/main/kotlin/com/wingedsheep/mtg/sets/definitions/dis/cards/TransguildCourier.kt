package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TransguildCourier = card("Transguild Courier") {
    manaCost = "{4}"
    colorIdentity = "WUBRG"
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 3
    oracleText = "Transguild Courier is all colors."

    colorIndicator = "WUBRG"

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "168"
        artist = "John Avon"
        flavorText = "Reluctant to meet face to face, the leaders of the ten guilds prefer to do official business through a go-between immune to bribes and threats."
        imageUri = "https://cards.scryfall.io/normal/front/4/4/449a9db4-f219-4a6a-b9a3-3dd3edec2a16.jpg?1783943380"
        ruling("2006-05-01", "Transguild Courier appears in a multicolored card frame, but it's still an artifact.")
        ruling("2011-09-22", "This card is white, blue, black, red, and green in all zones. It is multicolored.")
    }
}
