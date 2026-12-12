package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Witch's Mist
 * {2}{B}
 * Enchantment
 *
 * {2}{B}, {T}: Destroy target creature that was dealt damage this turn.
 */
val WitchsMist = card("Witch's Mist") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{2}{B}, {T}: Destroy target creature that was dealt damage this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.Tap)
        val creature = target(TargetFilter(GameObjectFilter.Creature.wasDealtDamageThisTurn()))
        effect = Effects.Destroy(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "Ittoku"
        flavorText = "\"Hear us, Overmother. Let the strong thrive under your gelatinous hand, and let the weak writhe under your serrated heel.\"\n—Prayer of the devoted"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/651c7735-088d-495b-a58f-69abf4cac197.jpg"
    }
}
