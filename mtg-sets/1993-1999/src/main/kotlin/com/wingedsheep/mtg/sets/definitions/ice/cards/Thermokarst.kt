package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Thermokarst = card("Thermokarst") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Destroy target land. If that land was a snow land, you gain 1 life."

    spell {
        val land = target(TargetFilter.Land)
        effect = Effects.Pipeline {
            val life = storeNumber(
                DynamicAmounts.conditional(
                    Conditions.TargetMatchesFilter(GameObjectFilter.Land.snow(), land),
                    DynamicAmounts.fixed(1),
                    DynamicAmounts.fixed(0)
                )
            )
            run(Effects.Destroy(land))
            run(Effects.GainLife(life.amount, EffectTarget.Controller))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "268"
        artist = "Ken Meyer, Jr."
        flavorText = "\"Finally we understand the lesson of our home: loss begets renewal.\"\n—Kolbjörn, Elder Druid of the Juniper Order"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00ae906b-2c4d-48e9-9f2d-217777e22292.jpg?1783947471"
    }
}
