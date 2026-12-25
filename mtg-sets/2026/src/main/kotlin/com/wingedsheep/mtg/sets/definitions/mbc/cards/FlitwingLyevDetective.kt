package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ReplaceTokenCreationWithToken
import com.wingedsheep.sdk.scripting.references.Player

val FlitwingLyevDetective = card("Flitwing, Lyev Detective") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Faerie Detective"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "If you would create one or more tokens, you may create that many Clue tokens instead. (They're " +
        "artifacts with \"{2}, Sacrifice this token: Draw a card.\")"

    keywords(Keyword.FLYING)

    replacementEffect(
        ReplaceTokenCreationWithToken(
            tokens = listOf(Effects.CreateClue()),
            appliesTo = EventPattern.TokenCreationEvent(controller = Player.You),
            optional = true
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Dallas Williams"
        flavorText = "\"People often miss the little details. Thankfully, every tiny mistake they make is a big clue for me!\""
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82f58bb5-5838-4862-a3a3-69c6f05a0cd8.jpg?1792739723"
    }
}
