package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.KeywordAbility

val UmbralExpanse = card("Umbral Expanse") {
    colorIdentity = "WB"
    typeLine = "Land — Plains Swamp"
    oracleText = "({T}: Add {W} or {B}.)\n" +
        "This land enters tapped.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    replacementEffect(EntersTapped())

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Florian Herold"
        flavorText = "A neglected corner of the Adumbral Gardens, used by pages and diplomats seeking solitude for reflection and intrigue."
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15848965-01a8-48bf-aa61-8a753339c761.jpg?1783903846"
        ruling("2026-03-20", "Unlike some other dual lands, Umbral Expanse has two basic land types. It's not basic, so effects that search for basic lands can't find it, but it does have the appropriate land types for effects such as that of Shineshadow Snarl (included in the Secrets of Strixhaven Commander decks).")
    }
}
