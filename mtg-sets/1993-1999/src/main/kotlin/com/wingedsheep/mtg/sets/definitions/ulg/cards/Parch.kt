package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Parch = card("Parch") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Parch deals 2 damage to any target.\n" +
        "• Parch deals 4 damage to target blue creature."

    spell {
        modal {
            mode("Deal 2 damage to any target") {
                val t = target(Targets.Any)
                effect = Effects.DealDamage(2, t)
            }
            mode("Deal 4 damage to target blue creature") {
                val t = target(TargetFilter(GameObjectFilter.Creature.withColor(Color.BLUE)))
                effect = Effects.DealDamage(4, t)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "Ron Spencer"
        flavorText = "\"Your porous flesh betrays you.\"\n—Fire Eye, viashino bey"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3ab8065-cecc-4b19-be93-7cf791a93e62.jpg?1783946234"
        ruling("2004-10-04", "You choose the mode when you announce the spell.")
        ruling("2004-10-04", "You can choose to use the 2 damage mode on a blue creature if you want.")
    }
}
