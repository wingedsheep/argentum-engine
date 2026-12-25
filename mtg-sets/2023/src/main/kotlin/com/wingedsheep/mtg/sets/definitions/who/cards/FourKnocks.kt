package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val FourKnocks = card("Four Knocks") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Vanishing 4 (This enchantment enters with four time counters on it. At the beginning of your " +
        "upkeep, remove a time counter from it. When the last is removed, sacrifice it.)\n" +
        "At the beginning of your first main phase, draw a card."

    keywordAbility(KeywordAbility.vanishing(4))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Darren Tan"
        flavorText = "\"Wilfred, it's my honor. Better be quick. Three, two, one.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02fe50fc-6c6c-43e7-ad0e-8f13a254da2a.jpg?1783914678"
    }
}
