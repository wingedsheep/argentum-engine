package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Corpsehatch
 * {3}{B}{B}
 * Sorcery
 *
 * Destroy target nonblack creature. Create two 0/1 colorless Eldrazi Spawn creature tokens.
 * They have "Sacrifice this token: Add {C}."
 *
 * Modeling notes:
 *  - The Spawn are part of the same spell, so if the only target is illegal on resolution the
 *    whole spell does nothing — no tokens either.
 */
val Corpsehatch = card("Corpsehatch") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target nonblack creature. Create two 0/1 colorless Eldrazi Spawn creature " +
        "tokens. They have \"Sacrifice this token: Add {C}.\""

    spell {
        val t = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Destroy(t) then Effects.CreateEldraziSpawn(2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "103"
        artist = "Kekai Kotaki"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c91c152d-1829-438c-b571-74361e09df62.jpg?1783941987"
    }
}
