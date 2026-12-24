package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped

val WinterSoldierBuckyBarnes = card("Winter Soldier, Bucky Barnes") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier Hero"
    power = 2
    toughness = 2
    oracleText = "Winter Soldier enters tapped."

    replacementEffect(EntersTapped())

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "845"
        artist = "Mark Spears"
        flavorText = "\"Hey Steve, sorry for giving you the cold shoulder all those years I was a brainwashed killing machine.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/3/539be75b-3c86-449c-adaa-68a7af612ea5.jpg?1783902995"
    }
}
