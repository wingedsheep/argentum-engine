package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Gutless Ghoul
 * {2}{B}
 * Snow Creature — Zombie
 * 2/2
 *
 * {1}, Sacrifice a creature: You gain 2 life.
 */
val GutlessGhoul = card("Gutless Ghoul") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Snow Creature — Zombie"
    oracleText = "{1}, Sacrifice a creature: You gain 2 life."
    power = 2
    toughness = 2

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Kensuke Okabayashi"
        flavorText = "\"Make sure those wretches feed only upon the plagued. The blood of the healthy is reserved for me alone.\"\n—Garza Zol, plague queen"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8bb97ce-d9cf-47db-93cb-02745ebeb05e.jpg"
    }
}
