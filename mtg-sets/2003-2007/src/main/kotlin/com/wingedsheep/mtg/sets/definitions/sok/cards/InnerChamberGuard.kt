package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val InnerChamberGuard = card("Inner-Chamber Guard") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Samurai"
    power = 0
    toughness = 2
    oracleText = "Bushido 2 (Whenever this creature blocks or becomes blocked, it gets +2/+2 until end of turn.)"

    keywordAbility(KeywordAbility.bushido(2))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "13"
        artist = "Brian Snõddy"
        flavorText = "\"It seems that each time I visit Lord Konda his guards are more on edge, perhaps even more eager for the war to reach them.\"\n—Masako the Humorless"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d34bfb9-abc7-4469-9546-aa8988da8259.jpg?1783944171"
    }
}
