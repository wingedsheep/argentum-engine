package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val RoninCavekeeper = card("Ronin Cavekeeper") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Samurai"
    power = 4
    toughness = 3
    oracleText = "Bushido 2 (Whenever this creature blocks or becomes blocked, it gets +2/+2 until end of turn.)"

    keywordAbility(KeywordAbility.bushido(2))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "111"
        artist = "Paolo Parente"
        flavorText = "The akki were surprised to encounter a human who could fight in the caves as well as they."
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c532e5a-01f4-4258-ba48-99257cc577d4.jpg?1783944144"
    }
}
