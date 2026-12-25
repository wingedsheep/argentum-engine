package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val BraidOfFire = card("Braid of Fire") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep—Add {R}. (At the beginning of your upkeep, put an age counter on this " +
        "permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)"

    cumulativeUpkeep(
        cost = Effects.AddMana(Color.RED, DynamicAmounts.countersOnSelf(CounterType.AGE)),
        costText = "Add {R}"
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Cyril Van Der Haegen"
        flavorText = "\"To a trained mind, the cold is but a momentary distraction.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41bab8de-6e0f-4ccd-a303-01e9c8c82d3f.jpg?1783943342"
        ruling("2009-10-01", "Braid of Fire is a very unusual card. \"Add {R}\" is a cost. This enchantment does nothing but add increasing amounts of mana during your upkeep.")
        ruling("2009-10-01", "Any of this mana that isn't spent during your upkeep step will be removed before your draw step begins. You cannot save it to be spent on the card you will draw this turn.")
    }
}
