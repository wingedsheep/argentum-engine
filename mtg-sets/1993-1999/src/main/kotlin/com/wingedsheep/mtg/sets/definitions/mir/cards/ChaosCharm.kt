package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ChaosCharm = card("Chaos Charm") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Destroy target Wall.\n" +
        "• Chaos Charm deals 1 damage to target creature.\n" +
        "• Target creature gains haste until end of turn."

    spell {
        modal(chooseCount = 1) {
            mode("Destroy target Wall") {
                val wall = target(TargetFilter.Permanent.withSubtype("Wall"))
                effect = Effects.Destroy(wall)
            }
            mode("Chaos Charm deals 1 damage to target creature") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.DealDamage(1, creature)
            }
            mode("Target creature gains haste until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.GrantKeyword(Keyword.HASTE, creature)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "163"
        artist = "Steve Luke"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebf8ccb8-57fb-491c-b07d-93348b33a765.jpg?1783947081"
    }
}
