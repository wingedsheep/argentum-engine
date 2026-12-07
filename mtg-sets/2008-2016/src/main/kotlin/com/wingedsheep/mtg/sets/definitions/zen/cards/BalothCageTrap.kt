package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Baloth Cage Trap (Zendikar #156)
 * {3}{G}{G}
 * Instant — Trap
 *
 * If an opponent had an artifact enter the battlefield under their control this turn, you may pay
 * {1}{G} rather than pay this spell's mana cost.
 * Create a 4/4 green Beast creature token.
 *
 * The trap condition reads each opponent's entry log, matched against the permanent as it entered
 * (it needn't still be an artifact, or on the battlefield) — the Permafrost Trap shape.
 */
val BalothCageTrap = card("Baloth Cage Trap") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant — Trap"
    oracleText = "If an opponent had an artifact enter the battlefield under their control this turn, " +
        "you may pay {1}{G} rather than pay this spell's mana cost.\n" +
        "Create a 4/4 green Beast creature token."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{1}{G}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.permanentsEnteredUnderControlThisTurn(
                GameObjectFilter.Artifact,
                Player.EachOpponent
            ),
            ComparisonOperator.GTE,
            1
        )
    )

    spell {
        effect = Effects.CreateToken(
            power = 4,
            toughness = 4,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Beast")
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "156"
        artist = "Austin Hsu"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c00ac173-ea82-4364-812c-13173a700dd0.jpg?1783942137"
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
    }
}
