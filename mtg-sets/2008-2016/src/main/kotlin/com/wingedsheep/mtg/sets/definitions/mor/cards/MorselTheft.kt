package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Morsel Theft
 * {2}{B}{B}
 * Kindred Sorcery — Rogue
 * Prowl {1}{B} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Rogue.)
 * Target player loses 3 life and you gain 3 life. If this spell's prowl cost was paid, draw a card.
 *
 * The spell's Rogue subtype is what prowl matches against (CR 702.76a); the draw reads
 * [Conditions.ProwlCostWasPaid] off the resolving spell.
 */
val MorselTheft = card("Morsel Theft") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Kindred Sorcery — Rogue"
    oracleText = "Prowl {1}{B} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Rogue.)\n" +
        "Target player loses 3 life and you gain 3 life. If this spell's prowl cost was paid, draw a card."

    keywordAbility(KeywordAbility.prowl("{1}{B}"))

    spell {
        val t = target(Targets.Player)
        effect = Effects.LoseLife(3, t) then
            Effects.GainLife(3) then
            Effects.If(Conditions.ProwlCostWasPaid, then = Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "68"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/cac48152-81c0-4cdc-8e3c-bfbe7b068b28.jpg?1783942792"
        ruling("2024-06-07", "This cards was originally printed with the \"tribal\" card type. That card type has been replaced with \"kindred\". This change does not affect the gameplay function of this card.")
    }
}
