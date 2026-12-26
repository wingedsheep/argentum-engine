package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val KeldonFirebombers = card("Keldon Firebombers") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, each player sacrifices all lands they control except for three."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            eachPlayerKeepsAndSacrificesRest(3, GameObjectFilter.Land)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "94"
        artist = "Randy Gallegos"
        flavorText = "\"If there isn't enough of Jamuraa left to stand on, I will still claim it for Keld.\"\n—Latulla, Keldon overseer"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3fc78b5-c259-4c67-810c-99655e72c2da.jpg?1783945777"
    }
}
