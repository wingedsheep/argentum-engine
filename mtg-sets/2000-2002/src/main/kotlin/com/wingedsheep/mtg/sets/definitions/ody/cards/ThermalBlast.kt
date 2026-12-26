package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ThermalBlast = card("Thermal Blast") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Thermal Blast deals 3 damage to target creature.\n" +
        "Threshold — Thermal Blast deals 5 damage instead if there are seven or more cards in your graveyard."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.conditional(Conditions.CardsInGraveyardAtLeast(7), 5, 3), t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "224"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/623cc141-0f75-4e67-b852-6c144d98e619.jpg?1783945223"
    }
}
