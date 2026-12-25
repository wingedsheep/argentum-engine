package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Orcish Bloodpainter
 * {2}{R}
 * Creature — Orc Shaman
 * 2/1
 *
 * {T}, Sacrifice a creature: This creature deals 1 damage to any target.
 */
val OrcishBloodpainter = card("Orcish Bloodpainter") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc Shaman"
    oracleText = "{T}, Sacrifice a creature: This creature deals 1 damage to any target."
    power = 2
    toughness = 1

    activatedAbility {
        val anyTarget = target(Targets.Any)
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.DealDamage(1, anyTarget)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94"
        artist = "Alan Pollack"
        flavorText = "Blood calls to blood."
        imageUri = "https://cards.scryfall.io/normal/front/7/4/746eaf30-3ded-4a9f-a4ec-1925edcc8e94.jpg"
    }
}
