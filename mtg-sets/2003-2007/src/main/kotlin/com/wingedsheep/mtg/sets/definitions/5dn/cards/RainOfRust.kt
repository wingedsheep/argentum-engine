package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RainOfRust = card("Rain of Rust") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Destroy target artifact.\n" +
        "• Destroy target land.\n" +
        "Entwine {3}{R} (Choose both if you pay the entwine cost.)"

    entwine("{3}{R}")

    spell {
        entwineModal {
            mode("Destroy target artifact") {
                val artifact = target(TargetFilter.Artifact)
                effect = Effects.Destroy(artifact)
            }
            mode("Destroy target land") {
                val land = target(TargetFilter.Land)
                effect = Effects.Destroy(land)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "Greg Hildebrandt"
        flavorText = "On Mirrodin, mages who call upon the power of rust are shunned by their people and often turn mercenary to survive."
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13a6ecc6-83c8-408b-8600-687cdb383ca9.jpg?1783944393"
    }
}
