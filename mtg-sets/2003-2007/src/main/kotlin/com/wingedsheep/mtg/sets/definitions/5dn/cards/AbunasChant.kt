package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AbunasChant = card("Abuna's Chant") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• You gain 5 life.\n" +
        "• Prevent the next 5 damage that would be dealt to target creature this turn.\n" +
        "Entwine {2} (Choose both if you pay the entwine cost.)"

    entwine("{2}")

    spell {
        entwineModal {
            mode("You gain 5 life") {
                effect = Effects.GainLife(5)
            }
            mode("Prevent the next 5 damage that would be dealt to target creature this turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.PreventDamage(target = creature, amount = DynamicAmounts.fixed(5))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "1"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9e0bf63-0399-40d6-9162-4562d7bcdd0e.jpg?1783944413"
    }
}
