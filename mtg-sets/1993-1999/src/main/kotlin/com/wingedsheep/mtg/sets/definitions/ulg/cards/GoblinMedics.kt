package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GoblinMedics = card("Goblin Medics") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature becomes tapped, it deals 1 damage to any target."

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Jeff Laubenstein"
        flavorText = "\"First, do some harm.\"\n—Oath of Goblins"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72cc08b6-f31a-46b3-b233-f6bb2c6b1106.jpg?1783946237"
        ruling("2004-10-04", "The ability does trigger when it taps to attack.")
    }
}
