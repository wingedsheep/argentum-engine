package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Spikeshot Elder — Scars of Mirrodin #104
 * {R} · Creature — Goblin Shaman 1/1
 *
 * {1}{R}{R}: This creature deals damage equal to its power to any target.
 *
 * Power is read as the ability resolves, so pumps after activation count; if the Elder has
 * left the battlefield its last-known power is used.
 */
val SpikeshotElder = card("Spikeshot Elder") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 1
    toughness = 1
    oracleText = "{1}{R}{R}: This creature deals damage equal to its power to any target."

    activatedAbility {
        cost = Costs.Mana("{1}{R}{R}")
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), t)
        description = "{1}{R}{R}: This creature deals damage equal to its power to any target."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Izzy"
        flavorText = "Now that he knows a thousand ways of hurting people, his next shamanic quest is to discover a thousand more."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fad5621d-eb77-4b4a-80e7-1bfa75a6fcfb.jpg?1783941722"
    }
}
