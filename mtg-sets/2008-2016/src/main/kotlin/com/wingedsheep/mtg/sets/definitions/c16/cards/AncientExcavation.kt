package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val AncientExcavation = card("Ancient Excavation") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Instant"
    oracleText = "Draw cards equal to the number of cards in your hand, then discard a card for each card drawn " +
        "this way.\n" +
        "Basic landcycling {2} ({2}, Discard this card: Search your library for a basic land card, reveal " +
        "it, put it into your hand, then shuffle.)"

    spell {
        effect = Effects.Pipeline {
            val before = storeNumber(DynamicAmounts.cardsDrawnThisTurn())
            run(Effects.DrawCards(DynamicAmounts.cardsInYourHand()))
            run(Effects.Discard(DynamicAmounts.cardsDrawnThisTurn() - before.amount))
        }
    }

    keywordAbility(KeywordAbility.basicLandcycling("{2}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "27"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/191f2e4f-2441-472a-b660-d20c07aeec20.jpg?1783937085"
        ruling("2016-11-08", "The number of cards drawn this way might not be equal to the number of cards in your hand (for example, if you apply Necroplasm’s dredge ability instead of drawing one of those cards). The number of cards that you actually drew is what determines how many cards you discard.")
        ruling("2016-11-08", "The number of cards in your hand is counted only as Ancient Excavation resolves. Ancient Excavation is on the stack at this time, so it’s not counted.")
    }
}
