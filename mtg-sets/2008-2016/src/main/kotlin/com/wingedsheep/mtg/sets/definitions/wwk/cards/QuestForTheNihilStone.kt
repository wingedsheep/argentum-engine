package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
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
 * Quest for the Nihil Stone
 * {B}
 * Enchantment
 *
 * Whenever an opponent discards a card, you may put a quest counter on this enchantment.
 * At the beginning of each opponent's upkeep, if that player has no cards in hand and this
 * enchantment has two or more quest counters on it, you may have that player lose 5 life.
 *
 * "That player" is the opponent whose upkeep it is — bound as the triggering player by the
 * step trigger. The counter check falls back to last-known information if the Quest has left
 * the battlefield before the trigger resolves, as the ruling requires.
 */
val QuestForTheNihilStone = card("Quest for the Nihil Stone") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent discards a card, you may put a quest counter on this enchantment.\n" +
        "At the beginning of each opponent's upkeep, if that player has no cards in hand and this " +
        "enchantment has two or more quest counters on it, you may have that player lose 5 life."

    triggeredAbility {
        trigger = Triggers.anOpponent.discards()
        optional = true
        effect = Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.All(
            Conditions.CompareAmounts(
                DynamicAmounts.count(Player.TriggeringPlayer, Zone.HAND),
                ComparisonOperator.EQ,
                0
            ),
            Conditions.SourceCounterCountAtLeast(CounterType.QUEST, 2)
        )
        optional = true
        effect = Effects.LoseLife(5, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c604a567-71dd-47d9-ae5d-b87b4db98df4.jpg?1783942055"
        ruling("2010-03-01", "The second ability has an “intervening ‘if’ clause.” That means (1) the ability won’t trigger at all unless, as an opponent’s upkeep starts, that player has no cards in hand and Quest for the Nihil Stone has two or more quest counters on it, and (2) the ability will do nothing if that player has at least one card in hand and/or Quest for the Nihil Stone has fewer than two quest counters on it by the time it resolves. (If Quest for the Nihil Stone is no longer on the battlefield by that point, its last existence on the battlefield is checked to see how many quest counters were on it.)")
    }
}
