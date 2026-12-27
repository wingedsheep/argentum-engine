package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Vivify = card("Vivify") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target land becomes a 3/3 creature until end of turn. It's still a land.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.Land)
        effect = Effects.AnimateLand(t, 3, 3) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "281"
        artist = "Greg Staples"
        flavorText = "Near the Krosan border, farmers keep watch over their fields lest the sod get up and wander away."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8b5e7ed-a0ab-48f6-8f69-56a8bd115007.jpg?1783945208"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
    }
}
