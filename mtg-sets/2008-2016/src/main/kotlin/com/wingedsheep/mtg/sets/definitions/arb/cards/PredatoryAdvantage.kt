package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Predatory Advantage
 * {3}{R}{G}
 * Enchantment
 *
 * At the beginning of each opponent's end step, if that player didn't cast a creature spell this
 * turn, create a 2/2 green Lizard creature token.
 *
 * "That player" is the opponent whose end step it is — [Player.TriggeringPlayer] on a step trigger
 * (the Keeper of the Accord shape), so in Two-Headed Giant it triggers once per opposing player. The
 * clause is an intervening-if read off the turn's cast history: a countered creature spell still
 * counts as cast (2009-05-01 rulings).
 */
val PredatoryAdvantage = card("Predatory Advantage") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each opponent's end step, if that player didn't cast a creature spell this turn, create a 2/2 green Lizard creature token."

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.spellsCastThisTurn(Player.TriggeringPlayer, GameObjectFilter.Creature),
            ComparisonOperator.EQ,
            DynamicAmounts.fixed(0),
        )
        effect = Effects.CreateToken(
            power = 2,
            toughness = 2,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Lizard"),
            imageUri = "https://cards.scryfall.io/normal/front/8/3/83790fd3-f371-494c-97a2-3aa469a399f1.jpg?1783942408",
        )
        description = "At the beginning of each opponent's end step, if that player didn't cast a creature " +
            "spell this turn, create a 2/2 green Lizard creature token."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Raymond Swanland"
        flavorText = "Those who forget their past are doomed to be eaten by it."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/595ae3af-cc28-407a-a045-a6d71cd6be60.jpg?1783942429"
        ruling(
            "2009-05-01",
            "Predatory Advantage's ability has an \"intervening 'if' clause.\" That means (1) the ability won't trigger " +
                "at all unless the opponent whose turn it is didn't cast a creature spell that turn, and (2) the ability " +
                "will do nothing unless the opponent whose turn it is still hasn't cast a creature spell by the time it resolves.",
        )
        ruling(
            "2009-05-01",
            "Predatory Advantage checks whether a player cast a creature spell, not whether a creature entered the " +
                "battlefield under that player's control. If that player cast a creature spell but you countered it, " +
                "for example, you won't get a Lizard token that turn.",
        )
        ruling(
            "2009-05-01",
            "In a Two-Headed Giant game, Predatory Advantage's ability triggers twice at the end of the opposing team's " +
                "turn: once for each player. If neither of those players cast a creature spell that turn, you'll get two " +
                "Lizards. If one of those players cast a creature spell but the other didn't, you'll get one Lizard.",
        )
    }
}
