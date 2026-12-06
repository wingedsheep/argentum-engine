package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Mysteries of the Deep
 * {4}{U}
 * Instant
 * Draw two cards.
 * Landfall — If you had a land enter the battlefield under your control this turn, draw three
 * cards instead.
 *
 * Same shape as Rest for the Weary: the landfall check reads the caster's
 * `LANDS_ENTERED_UNDER_CONTROL` turn tracker as the spell resolves, and the three cards replace
 * the two, so it's an if/otherwise.
 */
val MysteriesOfTheDeep = card("Mysteries of the Deep") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Draw two cards.\n" +
        "Landfall — If you had a land enter the battlefield under your control this turn, " +
        "draw three cards instead."

    spell {
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.landsEnteredUnderControlThisTurn(Player.You),
                ComparisonOperator.GTE,
                1,
            ),
            then = Effects.DrawCards(3),
            otherwise = Effects.DrawCards(2),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Véronique Meignaud"
        flavorText = "\"The Roil is destructive, but not random. It's Zendikar's way of revealing secrets.\"\n—Ilori, merfolk falconer"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/1907b1e9-ae1e-43fb-9033-3c4322277fff.jpg"
        ruling("2024-11-08", "Whether you had a land enter the battlefield under your control this turn is checked as this spell resolves, not as you cast it.")
        ruling("2024-11-08", "Having more than one land enter the battlefield under your control this turn provides no additional benefit.")
        ruling("2024-11-08", "The landfall ability checks for an action that has happened in the past. It doesn't matter if a land that entered the battlefield under your control previously in the turn is still on the battlefield, is still under your control, or is still a land.")
        ruling("2024-11-08", "Once the spell resolves, having a land enter under your control provides no further benefit.")
        ruling("2024-11-08", "The effect of this spell's landfall ability replaces its normal effect. If you had a land enter under your control this turn, only the landfall-based effect happens.")
    }
}
