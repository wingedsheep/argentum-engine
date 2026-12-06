package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Needlebite Trap (Zendikar #105)
 * {5}{B}{B}
 * Instant — Trap
 *
 * If an opponent gained life this turn, you may pay {B} rather than pay this spell's mana cost.
 * Target player loses 5 life and you gain 5 life.
 *
 * The trap reads only the life opponents *gained* this turn (summed across opponents, so any one
 * of them gaining life springs it) — life lost the same turn never nets against it.
 */
val NeedlebiteTrap = card("Needlebite Trap") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant — Trap"
    oracleText = "If an opponent gained life this turn, you may pay {B} rather than pay this spell's mana cost.\n" +
        "Target player loses 5 life and you gain 5 life."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{B}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.lifeGainedThisTurn(Player.EachOpponent),
            ComparisonOperator.GTE,
            1
        )
    )

    spell {
        val t = target(Targets.Player)
        effect = Effects.LoseLife(5, t) then Effects.GainLife(5)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "Daarken"
        flavorText = "The traps around the vampire city of Malakir hint at the thirst of its inhabitants."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8dee4c4e-9505-43e5-88af-db5f9e56a749.jpg?1783942150"
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
        ruling("2009-10-01", "Needlebite Trap's alternative cost condition checks only whether life was gained. It doesn't care whether life was also lost. For example, if an opponent gained 4 life and lost 6 life during the turn, that player will have a lower life total than they started the turn with — but you can still cast Needlebite Trap by paying {B}.")
    }
}
