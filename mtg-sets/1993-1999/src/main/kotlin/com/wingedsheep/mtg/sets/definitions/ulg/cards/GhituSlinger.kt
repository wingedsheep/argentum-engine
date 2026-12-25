package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val GhituSlinger = card("Ghitu Slinger") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Nomad"
    power = 2
    toughness = 2
    oracleText = "Echo {2}{R} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, it deals 2 damage to any target."

    echo(ManaCost.parse("{2}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "77"
        artist = "Melissa A. Benson"
        flavorText = "If you survive a slinger attack, the slinger wished you to live."
        imageUri = "https://cards.scryfall.io/normal/front/6/7/67e4bc1d-6a4b-408a-8921-433249c960f9.jpg?1783946237"
    }
}
