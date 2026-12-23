package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val EnergyBolt = card("Energy Bolt") {
    manaCost = "{X}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Energy Bolt deals X damage to target player or planeswalker.\n" +
        "• Target player gains X life."

    spell {
        modal(chooseCount = 1) {
            mode("Energy Bolt deals X damage to target player or planeswalker") {
                val recipient = target(Targets.PlayerOrPlaneswalker)
                effect = Effects.DealDamage(DynamicAmounts.xValue(), recipient)
            }
            mode("Target player gains X life") {
                val player = target(Targets.Player)
                effect = Effects.GainLife(DynamicAmounts.xValue(), player)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "263"
        artist = "Scott Kirschner"
        flavorText = "Life and death are two faces of the same coin."
        imageUri = "https://cards.scryfall.io/normal/front/7/1/711f4cff-0256-44b2-a2fe-1cae6e9edb2b.jpg?1783947052"
    }
}
