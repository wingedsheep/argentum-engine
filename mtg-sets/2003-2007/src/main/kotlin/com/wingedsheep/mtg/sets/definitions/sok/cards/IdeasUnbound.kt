package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val IdeasUnbound = card("Ideas Unbound") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery — Arcane"
    oracleText = "Draw three cards. Discard three cards at the beginning of the next end step."

    spell {
        effect = Effects.DrawCards(3) then Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Patterns.Hand.discardCards(3)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "40"
        artist = "Mark Tedin"
        flavorText = "The apprentice stared in puzzlement. \"But Master, you finished writing those spells just yesterday. Don't you remember?\" The jushi's heart froze."
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b0fe46d-08d6-48c3-be0d-650d8d3d66af.jpg?1783944164"
        ruling("2005-06-01", "If you don’t have three or more cards in hand at the end of turn, you discard what cards you have.")
    }
}
