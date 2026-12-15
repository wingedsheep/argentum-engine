package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Timbermare
 * {3}{G}
 * Creature — Elemental Horse
 * 5/5
 * Haste
 * Echo {5}{G}
 * When this creature enters, tap all other creatures.
 */
val Timbermare = card("Timbermare") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental Horse"
    power = 5
    toughness = 5
    oracleText = "Haste\n" +
        "Echo {5}{G} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, tap all other creatures."

    keywords(Keyword.HASTE)
    echo(ManaCost.parse("{5}{G}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Group.tapAll(GroupFilter.AllOtherCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Dan Dos Santos"
        flavorText = "Only nature wreaks such lovely havoc."
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d604bac-58b7-4479-8ab8-2e0680746e0e.jpg?1783943138"
    }
}
