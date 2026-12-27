package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val GalvanicRelay = card("Galvanic Relay") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Exile the top card of your library. During your next turn, you may play that card.\n" +
        "Storm (When you cast this spell, copy it for each spell cast before it this turn.)"

    spell {
        effect = Patterns.Exile.impulse(1, MayPlayExpiry.DuringYourNextTurn)
    }

    keywords(Keyword.STORM)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Lucas Staniec"
        flavorText = "Abandoned years ago, the experiment continues to iterate upon itself."
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06373318-e548-4664-b227-17e3b6fd0a88.jpg?1783926844"
        ruling("2021-06-18", "You can play the exiled card only on your next turn after Galvanic Relay resolves. Notably, this means you cannot play it the same turn you cast Galvanic Relay.")
        ruling("2021-06-18", "Playing the card has the same timing restrictions and requires the same payments as normal, but it can only be played next turn.")
    }
}
