package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Creakwood Liege
 * {1}{B/G}{B/G}{B/G}
 * Creature — Horror
 * 2/2
 * Other black creatures you control get +1/+1.
 * Other green creatures you control get +1/+1.
 * At the beginning of your upkeep, you may create a 1/1 black and green Worm creature token.
 */
val CreakwoodLiege = card("Creakwood Liege") {
    manaCost = "{1}{B/G}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Creature — Horror"
    power = 2
    toughness = 2
    oracleText = "Other black creatures you control get +1/+1.\n" +
        "Other green creatures you control get +1/+1.\n" +
        "At the beginning of your upkeep, you may create a 1/1 black and green Worm creature token."

    // Other black creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.BLACK).youControl(),
                excludeSelf = true
            )
        )
    }

    // Other green creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.GREEN).youControl(),
                excludeSelf = true
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        optional = true
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.BLACK, Color.GREEN),
            creatureTypes = setOf("Worm")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Cole Eastburn"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/906ddeb6-4021-4e16-b0b9-dfe087673944.jpg"
    }
}
