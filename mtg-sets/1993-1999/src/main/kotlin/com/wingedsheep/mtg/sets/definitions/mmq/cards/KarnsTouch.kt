package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KarnsTouch = card("Karn's Touch") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target noncreature artifact becomes an artifact creature with power and toughness each equal to " +
        "its mana value until end of turn. (It retains its abilities.)"

    spell {
        val t = target(TargetFilter(GameObjectFilter.Artifact.notCreature()))
        effect = Effects.BecomeCreatureWithManaValueStats(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07845861-f974-43b7-829c-79a4a41ac3e3.jpg?1783945964"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
    }
}
