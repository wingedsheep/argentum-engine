package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Tel-Jilad Defiance
 * {1}{G}
 * Instant
 *
 * Target creature gains protection from artifacts until end of turn.
 * Draw a card.
 */
val TelJiladDefiance = card("Tel-Jilad Defiance") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gains protection from artifacts until end of turn.\nDraw a card."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantProtectionFromCardType(CardType.ARTIFACT, creature) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "129"
        artist = "Goran Josic"
        flavorText = "The Viridian elves had purged their culture of the trolls' traitorous influence. " +
            "In times of strife, however, the ancestral memories returned."
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef01d3f6-c172-43fb-bc65-ff12567111da.jpg?1783941715"
    }
}
