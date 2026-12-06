package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spell Pierce
 * {U}
 * Instant
 *
 * Counter target noncreature spell unless its controller pays {2}.
 */
val SpellPierce = card("Spell Pierce") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target noncreature spell unless its controller pays {2}."

    spell {
        val noncreatureSpell = target(TargetFilter.NoncreatureSpellOnStack)
        effect = Effects.CounterUnlessPays("{2}")
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Vance Kovacs"
        flavorText = "\"There's a hole in your plan.\"\n—Noyan Dar, Tazeem lullmage"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb3d3901-e4a6-45ab-a7b5-c65d91e1875e.jpg?1783942160"
    }
}
