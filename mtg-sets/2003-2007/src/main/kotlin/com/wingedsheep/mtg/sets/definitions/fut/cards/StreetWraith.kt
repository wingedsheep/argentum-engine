package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Street Wraith
 * {3}{B}{B}
 * Creature — Wraith
 * 3/4
 * Swampwalk
 * Cycling—Pay 2 life.
 */
val StreetWraith = card("Street Wraith") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Wraith"
    power = 3
    toughness = 4
    oracleText = "Swampwalk (This creature can't be blocked as long as defending player controls a Swamp.)\n" +
        "Cycling—Pay 2 life. (Pay 2 life, Discard this card: Draw a card.)"
    keywords(Keyword.SWAMPWALK)
    keywordAbility(KeywordAbility.cycling(Costs.PayLife(2)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "90"
        artist = "Cyril Van Der Haegen"
        flavorText = "The lamps on Wyndmoor Street snuff themselves at midnight and refuse to relight, afraid to illuminate what lies in the darkness."
        imageUri = "https://cards.scryfall.io/normal/front/6/7/672e2815-bbcc-4338-a8ba-9aa97142ea69.jpg?1783943108"
    }
}
