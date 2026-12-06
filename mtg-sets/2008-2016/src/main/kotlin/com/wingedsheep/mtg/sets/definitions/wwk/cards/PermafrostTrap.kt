package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Permafrost Trap (Worldwake #34)
 * {2}{U}{U}
 * Instant — Trap
 *
 * If an opponent had a green creature enter the battlefield under their control this turn, you may
 * pay {U} rather than pay this spell's mana cost.
 * Tap up to two target creatures. Those creatures don't untap during their controller's next
 * untap step.
 *
 * The trap condition reads each opponent's entry log, matched against the creature as it entered
 * (it needn't still be green, or on the battlefield). The spell is the Frost Breath shape.
 */
val PermafrostTrap = card("Permafrost Trap") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant — Trap"
    oracleText = "If an opponent had a green creature enter the battlefield under their control this turn, " +
        "you may pay {U} rather than pay this spell's mana cost.\n" +
        "Tap up to two target creatures. Those creatures don't untap during their controller's next untap step."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{U}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.permanentsEnteredUnderControlThisTurn(
                GameObjectFilter.Creature.withColor(Color.GREEN),
                Player.EachOpponent
            ),
            ComparisonOperator.GTE,
            1
        )
    )

    spell {
        targets(TargetFilter.Creature, count = 2, optional = true)
        effect = Effects.ForEachTarget(
            Effects.Tap(EffectTarget.ContextTarget(0)),
            Effects.GrantKeyword(
                AbilityFlag.DOESNT_UNTAP,
                EffectTarget.ContextTarget(0),
                Duration.UntilAfterAffectedControllersNextUntap()
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Howard Lyon"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03b6dc43-62d3-4572-a2e1-b0e67dcc21c7.jpg?1783942062"
        ruling("2010-03-01", "You may target any two (or fewer) creatures. It's okay if any of them are already tapped. If you cast Permafrost Trap for {U}, you don't have to target the green creature that entered under an opponent's control.")
        ruling("2010-03-01", "If a targeted creature is untapped at the time its controller's next untap step begins, the second part of the ability has no effect on it.")
        ruling("2010-03-01", "If an affected creature changes controllers before its previous controller's next untap step, this ability will prevent it from untapping during its new controller's next untap step.")
    }
}
