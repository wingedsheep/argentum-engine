package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FlourishingStrike = card("Flourishing Strike") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Flourishing Strike deals 5 damage to target creature with flying.\n" +
        "• Target creature gets +3/+3 until end of turn.\n" +
        "Entwine {2}{G} (Choose both if you pay the entwine cost.)"

    entwine("{2}{G}")

    spell {
        entwineModal {
            mode("Deal 5 damage to target creature with flying") {
                val flier = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
                effect = Effects.DealDamage(5, flier)
            }
            mode("Target creature gets +3/+3 until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(3, 3, creature)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "159"
        artist = "Jim Pavelec"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c4b23a5-d997-4f02-b136-44ee7be51c7b.jpg?1783926831"
    }
}
