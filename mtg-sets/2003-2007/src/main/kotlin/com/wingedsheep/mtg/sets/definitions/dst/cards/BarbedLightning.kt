package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BarbedLightning = card("Barbed Lightning") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Barbed Lightning deals 3 damage to target creature.\n" +
        "• Barbed Lightning deals 3 damage to target player or planeswalker.\n" +
        "Entwine {2} (Choose both if you pay the entwine cost.)"

    entwine("{2}")

    spell {
        entwineModal {
            mode("Deal 3 damage to target creature") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.DealDamage(3, creature)
            }
            mode("Deal 3 damage to target player or planeswalker") {
                val recipient = target(Targets.PlayerOrPlaneswalker)
                effect = Effects.DealDamage(3, recipient)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Hugh Jamieson"
        flavorText = "Every creature on Mirrodin is a lightning rod."
        imageUri = "https://cards.scryfall.io/normal/front/2/5/2509482a-68d8-4e94-9d1e-5b069ebdc2e4.jpg?1783944441"
    }
}
