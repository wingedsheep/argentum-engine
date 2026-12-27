package com.wingedsheep.mtg.sets.definitions.ydft.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MotivatedMuralist = card("Motivated Muralist") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf Bard"
    power = 2
    toughness = 1
    oracleText = "Improvise\n" +
        "When this creature enters, conjure a card named Inspiring Statuary into your hand."

    keywords(Keyword.IMPROVISE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Conjure("Inspiring Statuary")
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "15"
        artist = "Alexandre Honoré"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f536096-7cf0-4407-a554-940e5322dc27.jpg?1783907497"
    }
}
