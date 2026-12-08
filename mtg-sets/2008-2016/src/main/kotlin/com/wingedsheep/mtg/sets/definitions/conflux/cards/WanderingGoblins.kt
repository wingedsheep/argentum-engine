package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Wandering Goblins
 * {2}{R}
 * Creature — Goblin Warrior
 * 0/3
 * Domain — {3}: This creature gets +1/+0 until end of turn for each basic land type among lands you control.
 *
 * The bonus is counted once, as the ability resolves.
 */
val WanderingGoblins = card("Wandering Goblins") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 0
    toughness = 3
    oracleText = "Domain — {3}: This creature gets +1/+0 until end of turn for each basic land type among lands you control."

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.ModifyStats(DynamicAmounts.domain(), DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "Karl Kopinski"
        flavorText = "Tired of waiting for a dragon to eat them, some hardy goblins struck out to become meals for the unknown."
        imageUri = "https://cards.scryfall.io/normal/front/2/1/217281d9-a8f4-4e7a-987f-7ece0ae15eba.jpg?1783942475"
    }
}
