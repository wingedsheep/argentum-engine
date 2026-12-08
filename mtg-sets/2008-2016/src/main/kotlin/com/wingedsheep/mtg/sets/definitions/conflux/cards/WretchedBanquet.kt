package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Wretched Banquet
 * {B}
 * Sorcery
 * Destroy target creature if it has the least power or is tied for least power among creatures on
 * the battlefield.
 *
 * The spell targets any creature; the power comparison is made only as it resolves, against every
 * creature on the battlefield (both players), so the target stays legal either way. Composes the
 * Fatal Push resolution gate with the global least-power predicate Drop of Honey uses
 * (`hasLeastPowerAmongAllCreatures`, ties included, projected power).
 */
val WretchedBanquet = card("Wretched Banquet") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target creature if it has the least power or is tied for least power " +
        "among creatures on the battlefield."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.If(
            condition = Conditions.TargetMatchesFilter(
                GameObjectFilter.Creature.hasLeastPowerAmongAllCreatures(),
                creature,
            ),
            then = Effects.Destroy(creature),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Nils Hamm"
        flavorText = "\"The meek inherit nothing.\"\n—Sedris, the Traitor King"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bdaf55b-2de3-4c8a-90ae-9c88c9d00fd7.jpg?1783942481"
    }
}
