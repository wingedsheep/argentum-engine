package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.webSlinging
import com.wingedsheep.sdk.model.Rarity

val AmazingSpiderGirl = card("Amazing Spider-Girl") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Spider Human Hero"
    power = 5
    toughness = 4
    oracleText = "Web-slinging {2}{W} (You may cast this spell for {2}{W} if you also return a tapped creature you " +
        "control to its owner's hand.)\n" +
        "Flying, vigilance"

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    webSlinging("{2}{W}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "583"
        artist = "Scott M. Fischer"
        flavorText = "\"I've got to do this Spider-thing no matter what pain or misery awaits me—this is a Spider-Girl World!\"\n—Spider-Girl, Mayday Parker"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/794dda34-8bc5-4cb9-8460-07f93426dd34.jpg?1783903088"
    }
}
