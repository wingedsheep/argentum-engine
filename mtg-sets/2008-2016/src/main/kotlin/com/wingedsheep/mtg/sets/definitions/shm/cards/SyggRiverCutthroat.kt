package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sygg, River Cutthroat
 * {U/B}{U/B}
 * Legendary Creature — Merfolk Rogue
 * 1/3
 * At the beginning of each end step, if an opponent lost 3 or more life this turn, you may draw a
 * card. (Damage causes loss of life.)
 *
 * Current Oracle wording (the printed card drew once per such opponent). "An opponent lost 3 or
 * more life" is a per-opponent threshold checked as an intervening "if", so it is
 * `countPlayersWith(EachOpponent, lifeLostThisTurn() >= 3) >= 1` — Bloodchief Ascension's shape.
 * It triggers at most once per end step, counts life lost regardless of life gained, and on every
 * player's turn (rulings 2008-05-01).
 */
val SyggRiverCutthroat = card("Sygg, River Cutthroat") {
    manaCost = "{U/B}{U/B}"
    typeLine = "Legendary Creature — Merfolk Rogue"
    power = 1
    toughness = 3
    oracleText = "At the beginning of each end step, if an opponent lost 3 or more life this turn, " +
        "you may draw a card. (Damage causes loss of life.)"

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.countPlayersWith(
                scope = Player.EachOpponent,
                condition = Conditions.CompareAmounts(
                    DynamicAmounts.lifeLostThisTurn(),
                    ComparisonOperator.GTE,
                    3
                )
            ),
            ComparisonOperator.GTE,
            1
        )
        optional = true
        effect = Effects.DrawCards(1)
        description = "At the beginning of each end step, if an opponent lost 3 or more life this " +
            "turn, you may draw a card."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "176"
        artist = "Jeremy Enecio"
        flavorText = "\"It's not a matter of deserving. It's a matter of strength. The power to hold " +
            "versus the power to take.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/9/3926f037-aaec-416e-a486-b59aae6faf44.jpg?1783942728"
        ruling(
            "2008-05-01",
            "It doesn't matter how the opponent lost life or who caused it, as long as the total loss of life is 3 or more."
        )
        ruling(
            "2008-05-01",
            "Sygg's ability checks only whether life was lost. It doesn't care whether life was also gained."
        )
        ruling(
            "2008-05-01",
            "You don't specify an opponent when the ability triggers. If multiple opponents have lost 3 or more life over the course of the turn, the ability will trigger only once."
        )
        ruling(
            "2008-05-01",
            "Sygg's ability will trigger even if Sygg wasn't on the battlefield at the time some or all of the life was lost."
        )
        ruling(
            "2008-05-01",
            "Sygg's ability checks to see if it triggers at the end of every turn. It doesn't have to be your turn, and it doesn't have to be the turn of the opponent that lost life."
        )
    }
}
