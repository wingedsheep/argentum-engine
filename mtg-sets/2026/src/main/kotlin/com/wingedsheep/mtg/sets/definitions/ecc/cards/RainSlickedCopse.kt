package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.KeywordAbility

val RainSlickedCopse = card("Rain-Slicked Copse") {
    colorIdentity = "UG"
    typeLine = "Land — Forest Island"
    oracleText = "({T}: Add {G} or {U}.)\n" +
        "This land enters tapped.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    replacementEffect(EntersTapped())

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Adam Paquette"
        flavorText = "A forest that never thirsts always flourishes."
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07be68c1-1272-4209-84b9-4fff9211b23e.jpg?1783904600"
        ruling("2025-11-17", "This land has two basic land types. It's not basic, so cards such as Tend the Sprigs can't find it, but it does have the appropriate land types for effects such as that of Kishla Village (from the Tarkir: Dragonstorm release).")
    }
}
