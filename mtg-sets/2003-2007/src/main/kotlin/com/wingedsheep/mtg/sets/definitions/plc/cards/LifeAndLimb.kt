package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Life and Limb — Planar Chaos #133
 * {3}{G} · Enchantment
 *
 * All Forests and all Saprolings are 1/1 green Saproling creatures and Forest lands in addition to
 * their other types. (They're affected by summoning sickness.)
 *
 * Modeling notes:
 *  - One ability across layers 4, 5 and 7b, so it affects the same permanents in each (CR 613.6).
 *  - "Green" has no "in addition to its other colors", so it replaces the old colors (CR 105.3).
 *  - Mana from the Forest type comes with the type itself (CR 305.6).
 */
val LifeAndLimb = card("Life and Limb") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "All Forests and all Saprolings are 1/1 green Saproling creatures and Forest lands in addition to " +
        "their other types. (They're affected by summoning sickness.)"

    val forestsAndSaprolings = GroupFilter(GameObjectFilter.Permanent.withAnySubtype("Forest", "Saproling"))
    staticAbility {
        ability = CompositeStaticAbility(
            listOf(
                GrantAdditionalTypesToGroup(
                    filter = forestsAndSaprolings,
                    addCardTypes = listOf("CREATURE", "LAND"),
                    addSubtypes = listOf("Saproling", "Forest")
                ),
                SetColors(setOf(Color.GREEN), forestsAndSaprolings),
                SetBasePowerToughnessStatic(1, 1, forestsAndSaprolings)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "133"
        artist = "Jim Nelson"
        flavorText = "\"It was a sight of pain and awe—a twisted forest, migrating across the salt plain in search of " +
            "richer soil.\"\n—Edahlis, greenseeker"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0efe9e8e-7fb3-4a6d-be3d-7965d2ffb0a3.jpg?1783943139"
        ruling(
            "2021-03-19",
            "Each Forest and Saproling will have the card types creature and land, and the subtypes Forest and " +
                "Saproling. Each subtype maintains its correlation to the proper type: Forest isn't a creature type " +
                "and Saproling isn't a land type."
        )
        ruling("2021-03-19", "Each Forest has the ability \"{T}: Add {G}.\"")
        ruling(
            "2021-03-19",
            "Forests enter the battlefield as land creatures, and abilities that trigger whenever a creature enters " +
                "the battlefield will trigger. Because you haven't controlled these creatures since your turn began, " +
                "you can't pay the {T} cost of their mana ability."
        )
        ruling(
            "2021-03-19",
            "Saprolings enter the battlefield as land creatures, and abilities that trigger whenever a land enters " +
                "the battlefield will trigger."
        )
    }
}
