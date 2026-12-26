package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val GoblinMarshal = card("Goblin Marshal") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 3
    toughness = 3
    oracleText = "Echo {4}{R}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters or dies, create two 1/1 red Goblin creature tokens."

    echo(ManaCost.parse("{4}{R}{R}"))

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.dies())
        effect = Effects.CreateToken(
            power = 1, toughness = 1, colors = setOf(Color.RED),
            creatureTypes = setOf("Goblin"), count = 2
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a85b2f9-c12c-46dd-ae04-470ebf5ec6d9.jpg?1783946067"
    }
}
