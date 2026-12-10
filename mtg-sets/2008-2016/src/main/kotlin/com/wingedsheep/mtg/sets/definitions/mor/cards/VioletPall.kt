package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Violet Pall — Morningtide #81
 * {4}{B} · Kindred Instant — Faerie
 *
 * Destroy target nonblack creature. Create a 1/1 black Faerie Rogue creature token with flying.
 *
 * The caster gets the token, not the destroyed creature's controller (ruling).
 */
val VioletPall = card("Violet Pall") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Kindred Instant — Faerie"
    oracleText = "Destroy target nonblack creature. Create a 1/1 black Faerie Rogue creature token with flying."

    spell {
        val creature = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Destroy(creature) then
            Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.BLACK),
                creatureTypes = setOf("Faerie", "Rogue"),
                keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/1/6/1666cae8-8750-4091-8e45-259e76268db9.jpg?1783942773",
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "81"
        artist = "Jeff Miracola"
        flavorText = "A faerie is the offspring of Oona and mischief."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdfd0fa3-37d2-403e-99fe-8c9e57515e9d.jpg?1783942788"
        ruling("2008-04-01", "You get the token, not the player who controlled the creature.")
    }
}
