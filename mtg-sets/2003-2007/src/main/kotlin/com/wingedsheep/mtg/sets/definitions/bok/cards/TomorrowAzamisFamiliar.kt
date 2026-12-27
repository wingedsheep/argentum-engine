package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

val TomorrowAzamisFamiliar = card("Tomorrow, Azami's Familiar") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Spirit"
    power = 1
    toughness = 5
    oracleText = "If you would draw a card, look at the top three cards of your library instead. Put one of those cards into your hand and the rest on the bottom of your library in any order."

    replacementEffect(
        ReplaceDrawWith(
            replacementEffect = Patterns.Library.lookAtTopAndKeep(
                count = 3,
                keepCount = 1,
                restDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
                restOrder = CardOrder.ControllerChooses
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Christopher Rush"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/095813f9-d559-40bd-a50f-7c1f6e494e60.jpg?1783944201"
        ruling("2005-02-01", "Tomorrow’s ability makes you look at the top three cards, not draw them. Therefore it won’t trigger abilities that trigger when cards are drawn.")
        ruling("2005-02-01", "If you would draw two cards, you look at the top three cards of your library, keep one, and put the rest on the bottom of your library in any order. Then you look at the new top three cards of your library, keep one, and put the rest on the bottom of your library in any order.")
        ruling("2005-02-01", "If you have fewer than three cards in your library, you keep one and put the rest back. If you have no cards in your library, you do nothing.")
        ruling("2005-02-01", "Having multiple Tomorrows on the battlefield does nothing extra.")
        ruling("2005-02-01", "Since Tomorrow replaces all your card drawing with looking at cards, you can’t lose the game by being required to draw more cards than are in your library with Tomorrow on the battlefield.")
    }
}
