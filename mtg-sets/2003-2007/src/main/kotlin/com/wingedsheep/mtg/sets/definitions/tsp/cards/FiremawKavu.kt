package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Firemaw Kavu — Time Spiral #153
 * {5}{R}
 * Creature — Kavu
 * 4/2
 * Echo {5}{R}
 * When this creature enters, it deals 2 damage to target creature.
 * When this creature leaves the battlefield, it deals 4 damage to target creature.
 *
 * Two separate triggers. The leave half fires however the Kavu goes — an unpaid echo sacrifice,
 * a bounce, an exile — and deals its damage off last-known information, the Kavu already gone.
 */
val FiremawKavu = card("Firemaw Kavu") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Kavu"
    power = 4
    toughness = 2
    oracleText = "Echo {5}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, it deals 2 damage to target creature.\n" +
        "When this creature leaves the battlefield, it deals 4 damage to target creature."

    echo(ManaCost.parse("{5}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(2, creature)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(4, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "153"
        artist = "Greg Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d592bc85-41ca-48a4-b35a-4d86c8e76d54.jpg?1783943223"
    }
}
