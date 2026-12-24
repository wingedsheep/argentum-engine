package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Avalanche Riders — Urza's Legacy #74
 * {3}{R} · Creature — Human Nomad · 2/2
 *
 * Haste
 * Echo {3}{R} (At the beginning of your upkeep, if this came under your control since the beginning of
 * your last upkeep, sacrifice it unless you pay its echo cost.)
 * When this creature enters, destroy target land.
 */
val AvalancheRiders = card("Avalanche Riders") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Nomad"
    power = 2
    toughness = 2
    oracleText = "Haste\n" +
        "Echo {3}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, destroy target land."

    keywords(Keyword.HASTE)
    echo(ManaCost.parse("{3}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val land = target(TargetFilter.Land)
        effect = Effects.Destroy(land)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bdc5330-c76b-40ca-a694-58fa4b9b7304.jpg?1783946237"
    }
}
