package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FlowstoneSalamander = card("Flowstone Salamander") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Salamander"
    power = 3
    toughness = 4
    oracleText = "{R}: This creature deals 1 damage to target creature blocking it."

    activatedAbility {
        cost = Costs.Mana("{R}")
        val t = target(TargetFilter.Creature.blockingSource())
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "175"
        artist = "Daniel Gelon"
        flavorText = "The Furnace of Rath is periodically illuminated by their sparkling yawns."
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf5b6749-42a6-498b-8908-b28d1749dea6.jpg?1783946630"
    }
}
