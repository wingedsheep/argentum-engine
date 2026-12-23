package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.div
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val FreyaliseSupplicant = card("Freyalise Supplicant") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "{T}, Sacrifice a red or white creature: This creature deals damage to any target equal to half " +
        "the sacrificed creature's power, rounded down."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature.withAnyColor(Color.RED, Color.WHITE)))
        val victim = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.sacrificedPower() / 2, victim)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "239"
        artist = "Liz Danforth & Douglas Shuler"
        flavorText = "\"We have joined with the Druids of the Juniper Order. Our faith is one.\"\n—Laina of the Elvish Council"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b1e718a-882a-4bdc-9d62-4dda88da0ba0.jpg?1783947478"
    }
}
