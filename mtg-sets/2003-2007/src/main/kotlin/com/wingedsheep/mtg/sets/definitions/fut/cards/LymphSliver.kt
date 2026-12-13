package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Lymph Sliver
 * {4}{W}
 * Creature — Sliver
 * 3/3
 *
 * All Sliver creatures have absorb 1. (If a source would deal damage to a Sliver, prevent 1 of that damage.)
 */
val LymphSliver = card("Lymph Sliver") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Sliver"
    power = 3
    toughness = 3
    oracleText = "All Sliver creatures have absorb 1. (If a source would deal damage to a Sliver, prevent 1 of that damage.)"

    staticAbility {
        ability = GrantKeyword(
            KeywordAbility.grantedAbsorb(1),
            GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver")),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "Ittoku"
        flavorText = "Its skin remains in a flowing, liquid state that keeps its body coated with potent restorative lymph."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9cdb51f-c785-47d1-b23c-de74eeb22a31.jpg?1783943124"
        ruling("2021-03-19", "If multiple sources would deal damage to a Sliver at once, prevent 1 damage from each of those sources.")
        ruling("2021-03-19", "If multiple replacement effects apply to a creature being dealt damage, the controller of the creature chooses the order to apply them, not the controller of the source of damage.")
        ruling("2013-07-01", "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some abilities, like flying, having more than one instance of the ability doesn't provide any additional benefit.")
        ruling("2013-07-01", "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures.")
    }
}
