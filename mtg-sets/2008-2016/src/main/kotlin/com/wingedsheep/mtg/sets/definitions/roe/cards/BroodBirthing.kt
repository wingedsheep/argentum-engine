package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Brood Birthing — Rise of the Eldrazi #138
 * {1}{R} · Instant
 *
 * If you control an Eldrazi Spawn, create three 0/1 colorless Eldrazi Spawn creature tokens. They
 * have "Sacrifice this token: Add {C}." Otherwise, create one of those tokens.
 *
 * "An Eldrazi Spawn" is a permanent with both the Eldrazi and Spawn subtypes (a lone Spawn, such as
 * Spawning Pit's token, doesn't count). Checked as the spell resolves.
 */
val BroodBirthing = card("Brood Birthing") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "If you control an Eldrazi Spawn, create three 0/1 colorless Eldrazi Spawn creature tokens. " +
        "They have \"Sacrifice this token: Add {C}.\" Otherwise, create one of those tokens."

    spell {
        effect = Effects.If(
            condition = Conditions.YouControl(
                GameObjectFilter.Permanent.withSubtype("Eldrazi").withSubtype("Spawn")
            ),
            then = Effects.CreateEldraziSpawn(3),
            otherwise = Effects.CreateEldraziSpawn(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "138"
        artist = "Anthony Francisco"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e44f7ff-1cfa-4bc4-a0f7-9d71ba48a97a.jpg?1783941978"
        ruling("2010-06-15", "Whether you control an Eldrazi Spawn is checked as Brood Birthing resolves.")
        ruling(
            "2010-06-15",
            "If you put a single token onto the battlefield this way, it's exactly like the ones specified " +
                "earlier: it's a 0/1 colorless Eldrazi Spawn creature token that has \"Sacrifice this creature: Add {C}.\""
        )
    }
}
