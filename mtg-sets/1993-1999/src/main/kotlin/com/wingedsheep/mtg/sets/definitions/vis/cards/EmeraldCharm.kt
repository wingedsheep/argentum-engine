package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EmeraldCharm = card("Emerald Charm") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Untap target permanent.\n" +
        "• Destroy target non-Aura enchantment.\n" +
        "• Target creature loses flying until end of turn."

    spell {
        modal(chooseCount = 1) {
            mode("Untap target permanent") {
                val permanent = target(TargetFilter.Permanent)
                effect = Effects.Untap(permanent)
            }
            mode("Destroy target non-Aura enchantment") {
                val enchantment = target(TargetFilter(GameObjectFilter.Enchantment.notSubtype(Subtype.AURA)))
                effect = Effects.Destroy(enchantment)
            }
            mode("Target creature loses flying until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.RemoveKeyword(Keyword.FLYING, creature)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Greg Spalenka"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9c9199b-61b3-4794-878b-f065058f50f3.jpg?1783946983"
    }
}
