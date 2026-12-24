package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val YouReConfrontedByRobbers = card("You're Confronted by Robbers") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Stall for Time — Tap up to three target creatures.\n" +
        "• Call for Aid — Create three 1/1 white Soldier creature tokens."

    spell {
        modal(chooseCount = 1) {
            mode("Stall for Time") {
                target = TargetObject(filter = TargetFilter.Creature, count = 3, minCount = 0)
                effect = Effects.TapEachTarget()
            }
            mode("Call for Aid") {
                effect = Effects.CreateToken(
                    power = 1, toughness = 1, count = 3,
                    creatureTypes = setOf("Soldier"),
                    colors = setOf(Color.WHITE),
                    imageUri = "https://cards.scryfall.io/normal/front/b/5/b5000cf8-2104-4d85-95df-29efa92256f6.jpg?1783922324"
                )
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Durion"
        flavorText = "Their only mistake was giving the bard time to speak."
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f76e5d23-a45f-4100-8638-fce33f290fc6.jpg?1783922797"
    }
}
