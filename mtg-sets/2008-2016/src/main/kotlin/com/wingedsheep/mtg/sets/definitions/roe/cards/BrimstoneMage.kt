package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Brimstone Mage
 * {2}{R}
 * Creature — Human Shaman
 * 2/2
 *
 * Level up {3}{R} ({3}{R}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-2 — 2/3, "{T}: This creature deals 1 damage to any target."
 * LEVEL 3+ — 2/4, "{T}: This creature deals 3 damage to any target."
 */
val BrimstoneMage = card("Brimstone Mage") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Shaman"
    oracleText = "Level up {3}{R} ({3}{R}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-2\n2/3\n{T}: This creature deals 1 damage to any target.\n" +
        "LEVEL 3+\n2/4\n{T}: This creature deals 3 damage to any target."
    power = 2
    toughness = 2

    levelUp("{3}{R}")
    levelStriation(1, 2, power = 2, toughness = 3) {
        activatedAbility {
            cost = Costs.Tap
            val t = target(Targets.Any)
            effect = Effects.DealDamage(1, t)
        }
    }
    levelStriation(3, power = 2, toughness = 4) {
        activatedAbility {
            cost = Costs.Tap
            val t = target(Targets.Any)
            effect = Effects.DealDamage(3, t)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "137"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f65ebef-e159-4698-8852-650b7b6a08d3.jpg?1783941978"
        ruling("2010-06-15", "A creature's level is based on how many level counters it has on it, not how many times its level up ability has been activated or has resolved.")
    }
}
