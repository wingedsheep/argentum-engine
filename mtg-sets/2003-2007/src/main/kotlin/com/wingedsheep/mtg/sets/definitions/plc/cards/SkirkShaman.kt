package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Skirk Shaman — Planar Chaos #123
 * {1}{R}{R} · Creature — Goblin Shaman · 2/2 · Common
 *
 * This creature can't be blocked except by artifact creatures and/or red creatures.
 *
 * Elven Riders' shape: the blocker filter is the union of artifact creatures and red creatures.
 */
val SkirkShaman = card("Skirk Shaman") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 2
    toughness = 2
    oracleText = "This creature can't be blocked except by artifact creatures and/or red creatures."

    staticAbility {
        ability = CantBeBlockedExceptBy(
            GameObjectFilter.ArtifactCreature or GameObjectFilter.Creature.withColor(Color.RED)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "123"
        artist = "Chippy"
        flavorText = "In a shaman's grimy hands, a concoction of dried Skirk Ridge herbs can become the face of panic."
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47307d3f-14e8-42bd-acf4-1383e5790e6f.jpg?1783943142"
    }
}
