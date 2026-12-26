package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CommonCause = card("Common Cause") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Nonartifact creatures get +2/+2 as long as they all share a color."

    val creatures = GameObjectFilter.Creature.nonartifact()

    staticAbility {
        // A single color must be present on every nonartifact creature, across all players.
        condition = Conditions.Any(*Color.entries.map { color ->
            Conditions.AnyPlayerControls(creatures.notColor(color, fixedColor = true), negate = true)
        }.toTypedArray())
        ability = ModifyStats(2, 2, GroupFilter(creatures))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "John Matson"
        flavorText = "Mercadia City's troops are at their best when they have no enemy to fight."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eae4c25f-2005-4ac0-a5f0-2fc250520995.jpg?1783945982"
        ruling("2004-10-04", "It really does mean “all creatures”, including your opponent’s.")
        ruling("2004-10-04", "The ability gives +2/+2 to all creatures which are not artifact creatures, as long as every one of those creatures is of the same color. They can have additional colors beyond the one they share, but they all have to share one color. If any creature is not of the shared color, the bonus is lost.")
    }
}
