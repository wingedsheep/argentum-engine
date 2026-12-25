package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.KeywordAbility

val CoastalPeak = card("Coastal Peak") {
    colorIdentity = "UR"
    typeLine = "Land — Island Mountain"
    oracleText = "({T}: Add {U} or {R}.)\n" +
        "This land enters tapped.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    replacementEffect(EntersTapped())

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Julian Kok Joon Wen"
        flavorText = "Hidden across Arcavios are great sculptures chiseled by the claws of Galazeth Prismari himself."
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8af6ded-de96-4095-8a5b-9f1c79adea1a.jpg?1783903848"
        ruling("2026-03-20", "Unlike some other dual lands, Coastal Peak has two basic land types. It's not basic, so effects that search for basic lands can't find it, but it does have the appropriate land types for effects such as that of Frostboil Snarl.")
    }
}
