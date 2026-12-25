package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val JotunOwlKeeper = card("Jötun Owl Keeper") {
    manaCost = "{2}{W}"
    colorIdentity = "UW"
    typeLine = "Creature — Giant"
    oracleText = "Cumulative upkeep {W} or {U} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "When this creature dies, create a 1/1 white Bird creature token with flying for each age counter on " +
        "it."
    power = 3
    toughness = 3

    cumulativeUpkeep(ManaCost.parse("{W/U}"), costText = "{W} or {U}")

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateToken(
            count = DynamicAmounts.lastKnownSourceCounters(CounterType.AGE),
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Bird"),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/6/1/6105623a-ff2c-46bf-8881-e8b899d47d54.jpg?1783906788",
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/1566c8a2-aaca-4ce0-a36b-620ea6f135cb.jpg?1783943371"
    }
}
