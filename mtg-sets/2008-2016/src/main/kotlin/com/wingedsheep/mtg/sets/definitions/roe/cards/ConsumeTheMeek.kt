package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Consume the Meek
 * {3}{B}{B}
 * Instant
 * Destroy each creature with mana value 3 or less. They can't be regenerated.
 */
val ConsumeTheMeek = card("Consume the Meek") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy each creature with mana value 3 or less. They can't be regenerated."

    spell {
        effect = Effects.DestroyAll(
            GameObjectFilter.Creature.manaValueAtMost(3),
            noRegenerate = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Chippy"
        flavorText = "\"Why does it destroy? It does, and to talk of reasons wastes time and breath.\"\n" +
            "—Nirthu, lone missionary"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/921ebea0-48bf-4338-9e84-2cd06ffe6f4b.jpg?1783941987"
    }
}
