package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Weirding Shaman
 * {1}{B}
 * Creature — Goblin Shaman
 * 2/1
 * {3}{B}, Sacrifice a Goblin: Create two 1/1 black Goblin Rogue creature tokens.
 *
 * "A Goblin" includes Weirding Shaman itself, so [Costs.Sacrifice] rather than `SacrificeAnother`.
 */
val WeirdingShaman = card("Weirding Shaman") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Goblin Shaman"
    power = 2
    toughness = 1
    oracleText = "{3}{B}, Sacrifice a Goblin: Create two 1/1 black Goblin Rogue creature tokens."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{3}{B}"),
            Costs.Sacrifice(GameObjectFilter.Permanent.withSubtype(Subtype.GOBLIN))
        )
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Goblin", "Rogue"),
            count = 2,
            imageUri = "https://cards.scryfall.io/normal/front/f/4/f44d5271-5d10-46b2-9ba2-5788d99de2e6.jpg?1783942839"
        )
        description = "{3}{B}, Sacrifice a Goblin: Create two 1/1 black Goblin Rogue creature tokens."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "Matt Cavotta"
        flavorText = "All boggarts have an auntie, but they don't all have a mum."
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe1d40cc-2871-4a33-bc58-5250fd3d4f0e.jpg?1783942788"
    }
}
