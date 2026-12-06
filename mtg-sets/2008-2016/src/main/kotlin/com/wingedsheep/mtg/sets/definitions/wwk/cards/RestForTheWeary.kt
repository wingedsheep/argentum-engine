package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Rest for the Weary
 * {1}{W}
 * Instant
 * Target player gains 4 life.
 * Landfall — If you had a land enter the battlefield under your control this turn, that player
 * gains 8 life instead.
 *
 * Same shape as Groundswell: the landfall check is a past-event read of the
 * `LANDS_ENTERED_UNDER_CONTROL` turn tracker for the caster, evaluated as the spell resolves. The
 * 8 life replaces the 4, so it's an if/otherwise pointed at the same target player.
 */
val RestForTheWeary = card("Rest for the Weary") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target player gains 4 life.\n" +
        "Landfall — If you had a land enter the battlefield under your control this turn, " +
        "that player gains 8 life instead."

    spell {
        val t = target(Targets.Player)
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.landsEnteredUnderControlThisTurn(Player.You),
                ComparisonOperator.GTE,
                1,
            ),
            then = Effects.GainLife(8, t),
            otherwise = Effects.GainLife(4, t),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "18"
        artist = "James Paick"
        flavorText = "Zendikar is a brutal taskmaster, but sometimes it offers unexpected solace."
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75eb8537-42c9-41d5-be0a-1186bc8dee0b.jpg?1783942065"
        ruling("2024-11-08", "Whether you had a land enter the battlefield under your control this turn is checked as this spell resolves, not as you cast it.")
        ruling("2024-11-08", "The landfall ability checks for an action that has happened in the past. It doesn't matter if a land that entered the battlefield under your control previously in the turn is still on the battlefield, is still under your control, or is still a land.")
        ruling("2024-11-08", "The effect of this spell's landfall ability replaces its normal effect. If you had a land enter under your control this turn, only the landfall-based effect happens.")
    }
}
