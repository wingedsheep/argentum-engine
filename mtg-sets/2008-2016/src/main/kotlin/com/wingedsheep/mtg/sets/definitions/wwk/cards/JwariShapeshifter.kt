package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Jwari Shapeshifter
 * {1}{U}
 * Creature — Shapeshifter Ally
 * 0/0
 * You may have this creature enter as a copy of any Ally creature on the battlefield.
 *
 * Clone shape restricted to Allies — an optional [EntersAsCopy] whose `copyFilter` is an Ally
 * creature. The current Oracle wording has no "except it's an Ally" exception, so the copy takes
 * only the copied creature's types. Declining leaves a 0/0 that dies to state-based actions.
 */
val JwariShapeshifter = card("Jwari Shapeshifter") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter Ally"
    power = 0
    toughness = 0
    oracleText = "You may have this creature enter as a copy of any Ally creature on the battlefield."

    replacementEffect(
        EntersAsCopy(
            optional = true,
            copyFilter = GameObjectFilter.Creature.withSubtype("Ally"),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Kev Walker"
        flavorText = "\"The best expedition would be an entire team of me.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/8/587f91f6-b46e-4dd5-a86d-1048054dd3c0.jpg"
    }
}
