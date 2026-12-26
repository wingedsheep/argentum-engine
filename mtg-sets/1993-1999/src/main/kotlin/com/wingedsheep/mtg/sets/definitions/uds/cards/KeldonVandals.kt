package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KeldonVandals = card("Keldon Vandals") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Rogue"
    power = 4
    toughness = 1
    oracleText = "Echo {2}{R} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, destroy target artifact."

    echo(ManaCost.parse("{2}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "91"
        artist = "Greg Staples"
        flavorText = "Keldons divide all their spoils into two groups: trophies and catapult ammunition."
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f18cdf4d-42ce-4f2d-8b8f-8cf52a1b8db4.jpg?1783946066"
    }
}
