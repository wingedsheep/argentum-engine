package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Yawning Fissure
 * {4}{R}
 * Sorcery
 * Each opponent sacrifices a land of their choice.
 */
val YawningFissure = card("Yawning Fissure") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each opponent sacrifices a land of their choice."

    spell {
        effect = Effects.Sacrifice(GameObjectFilter.Land, 1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "164"
        artist = "Véronique Meignaud"
        flavorText = "The mapmaker scowled. He sighed, unrolled his parchment, and painted a large black blob where the Eternal Meadow was once marked."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa364a1c-14e4-4dda-aa1f-edb879a64a2d.jpg"
    }
}
