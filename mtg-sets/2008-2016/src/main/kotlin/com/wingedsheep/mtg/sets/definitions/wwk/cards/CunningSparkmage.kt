package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Cunning Sparkmage
 * {2}{R}
 * Creature — Human Shaman
 * 0/1
 * Haste
 * {T}: This creature deals 1 damage to any target.
 *
 * Canonical printing lives in Worldwake (the earliest real printing).
 */
val CunningSparkmage = card("Cunning Sparkmage") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Shaman"
    power = 0
    toughness = 1
    oracleText = "Haste\n" +
        "{T}: This creature deals 1 damage to any target."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Wayne Reynolds"
        flavorText = "\"I see the weaknesses you hide even from yourself.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/9/699842c1-6507-48ee-b98b-3774d1f07c76.jpg"
    }
}
