package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RabbleRouser = card("Rabble-Rouser") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 1
    toughness = 1
    oracleText = "Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1 counter on it.)\n" +
        "{R}, {T}: Attacking creatures get +X/+0 until end of turn, where X is this creature's power."

    replacementEffect(Patterns.Mechanic.bloodthirst(1))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        effect = Effects.Pipeline(
            descriptionOverride = "Attacking creatures get +X/+0 until end of turn, where X is this creature's power."
        ) {
            val x = storeNumber(DynamicAmounts.nonNegative(DynamicAmounts.sourcePower()))
            run(Patterns.Group.modifyStatsForAll(x.amount, DynamicAmounts.fixed(0), GroupFilter.AttackingCreatures))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "73"
        artist = "Justin Norman"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6877862-f7c5-493d-baaf-41a91d4c7982.jpg"
    }
}
