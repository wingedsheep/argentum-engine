package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ElementalEruption = card("Elemental Eruption") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Create a 4/4 red Dragon Elemental creature token with flying and prowess.\n" +
        "Storm (When you cast this spell, copy it for each spell cast before it this turn.)"

    keywords(Keyword.STORM)

    spell {
        effect = Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Dragon", "Elemental"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.FLYING, Keyword.PROWESS),
            imageUri = "https://cards.scryfall.io/normal/front/a/5/a59cf525-c9b6-4dc1-9f98-199436fb90f4.jpg?1783911679"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Andrea Piparo"
        flavorText = "The crater screamed into the wind, and the wind carried its blazing voice across the sky."
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32126592-a988-4171-b52e-cca80b881aff.jpg?1783911964"
        ruling("2024-04-12", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with storm won’t affect the copies.")
        ruling("2024-04-12", "Spells cast from zones other than a player’s hand and spells that were countered or otherwise failed to resolve are counted by the storm ability.")
        ruling("2024-04-12", "The copies of Elemental Eruption created by its storm ability are put directly onto the stack. They aren’t cast and won’t be counted by other spells with storm cast later in the turn.")
    }
}
