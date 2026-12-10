package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hollowborn Barghest
 * {5}{B}{B}
 * Creature — Demon Dog
 * 7/6
 *
 * At the beginning of your upkeep, if you have no cards in hand, each opponent loses 2 life.
 * At the beginning of each opponent's upkeep, if that player has no cards in hand, they lose 2 life.
 *
 * Both are intervening-if triggers: the hand is checked when the trigger would fire and again on
 * resolution. The first reads your own hand ([Conditions.EmptyHand], as on Bloodhall Priest); the
 * second reads the upkeep player's hand through [Player.TriggeringPlayer], the same shape as
 * Shrieking Affliction.
 */
val HollowbornBarghest = card("Hollowborn Barghest") {
    manaCost = "{5}{B}{B}"
    typeLine = "Creature — Demon Dog"
    power = 7
    toughness = 6
    oracleText = "At the beginning of your upkeep, if you have no cards in hand, each opponent loses 2 life.\n" +
        "At the beginning of each opponent's upkeep, if that player has no cards in hand, they lose 2 life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.EmptyHand
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
        // "That player" is the player whose upkeep it is — bound by the step trigger.
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.count(Player.TriggeringPlayer, Zone.HAND),
            ComparisonOperator.EQ,
            0,
        )
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Eric Fortune"
        flavorText = "It leaves a trail of crumpled trees and dashed dreams."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/544fba3c-0db4-4ac3-ac70-ae9a5468ab5d.jpg?1783942754"
        ruling("2008-05-01", "The first ability checks whether you have no cards in hand both when it triggers and when it resolves. If you have any cards in your hand at the beginning of your upkeep, it won't trigger at all. If you have any cards in your hand when the ability resolves, it does nothing.")
        ruling("2008-05-01", "The second ability behaves the same way, except that it's checking your opponent instead of you.")
    }
}
