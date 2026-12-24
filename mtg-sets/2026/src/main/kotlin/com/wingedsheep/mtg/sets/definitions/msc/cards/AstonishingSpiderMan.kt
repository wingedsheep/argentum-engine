package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AstonishingSpiderMan = card("Astonishing Spider-Man") {
    manaCost = "{2}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Spider Human Hero"
    power = 4
    toughness = 4
    oracleText = "Reach\n" +
        "Whenever Astonishing Spider-Man attacks, you may discard your hand. If you do, draw a card for " +
        "each card you've discarded this turn."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        optional = true
        effect = Patterns.Hand.discardHand() then Effects.DrawCards(DynamicAmounts.cardsDiscardedThisTurn())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "740"
        artist = "Leroy Steinmann"
        flavorText = "\"Watch out! Friendly neighborhood Spider-Man coming through!\""
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5787d4b-ce1e-49d9-9669-307bda264b33.jpg?1783903031"
    }
}
