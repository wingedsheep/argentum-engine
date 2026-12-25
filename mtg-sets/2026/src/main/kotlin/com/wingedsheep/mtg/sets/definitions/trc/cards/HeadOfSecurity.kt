package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val HeadOfSecurity = card("Head of Security") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Andorian Soldier"
    power = 2
    toughness = 2
    oracleText = "First strike (This creature deals combat damage before creatures without first strike.)"

    keywords(Keyword.FIRST_STRIKE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "133"
        artist = "Alexey Kot"
        flavorText = "\"The Vulcans say that the desert teaches men the meaning of endurance, but it's the ice that forges real strength.\"\n—Commander Shran, Andorian Imperial Guard"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94f68b16-121a-49e1-abf4-0bd2cd3e74ce.jpg?1786005815"
    }
}
