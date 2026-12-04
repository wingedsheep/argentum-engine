package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Goblin Gaveleer
 * {R}
 * Creature — Goblin Warrior
 * 1/1
 * Trample
 * This creature gets +2/+0 for each Equipment attached to it.
 *
 * The Rabid Wombat shape with an Equipment-only attachment count; the bonus stacks with whatever
 * the Equipment itself grants (ruling).
 */
val GoblinGaveleer = card("Goblin Gaveleer") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    oracleText = "Trample\nThis creature gets +2/+0 for each Equipment attached to it."
    power = 1
    toughness = 1

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.equipmentAttachedToSelf() * 2,
            toughnessBonus = DynamicAmounts.fixed(0)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Svetlin Velinov"
        flavorText = "\"When everything looks like a nail, you really need to get yourself a hammer.\"\n—Krol, goblin furnace-priest"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f65af25-8007-415d-a3fa-7736f6118284.jpg?1783941725"
        ruling("2020-08-07", "Goblin Gaveleer's bonus is in addition to whatever bonus the Equipment gives it.")
    }
}
