package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AnimateLand = card("Animate Land") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Until end of turn, target land becomes a 3/3 creature that's still a land."

    spell {
        val t = target(TargetFilter.Land)
        effect = Effects.BecomeCreature(target = t, power = 3, toughness = 3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "101"
        artist = "Rebecca Guay"
        flavorText = "Irony is getting walked on by the earth instead of the other way around."
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20ff4e7d-fa50-48d2-8ab6-6b86e3a05e86.jpg?1783945817"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
    }
}
