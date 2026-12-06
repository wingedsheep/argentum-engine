package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Searing Blaze — Worldwake #90 (canonical printing)
 * {R}{R} · Instant
 *
 * Searing Blaze deals 1 damage to target player or planeswalker and 1 damage to target creature
 * that player or that planeswalker's controller controls.
 * Landfall — If you had a land enter the battlefield under your control this turn, Searing Blaze
 * deals 3 damage to that player or planeswalker and 3 damage to that creature instead.
 *
 * Targeting is Chandra, Pyromaster's dependent pair (here the creature target is mandatory); the
 * landfall check is Tomb Hex's, read off the `LANDS_ENTERED_UNDER_CONTROL` tracker as the spell
 * resolves, and the 3+3 replaces the 1+1. Each damage instruction is per-target, so if one target
 * has become illegal the other still takes its damage (ruling).
 */
val SearingBlaze = card("Searing Blaze") {
    manaCost = "{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Searing Blaze deals 1 damage to target player or planeswalker and 1 damage to target " +
        "creature that player or that planeswalker's controller controls.\n" +
        "Landfall — If you had a land enter the battlefield under your control this turn, Searing Blaze " +
        "deals 3 damage to that player or planeswalker and 3 damage to that creature instead."

    spell {
        val recipient = target(Targets.PlayerOrPlaneswalker)
        // "That player or that planeswalker's controller": the first branch reads a player
        // target, the second the controller of a planeswalker target.
        val creature = target(
            TargetFilter(
                GameObjectFilter.Creature.targetPlayerControls(recipient) or
                    GameObjectFilter.Creature.targetPlayerControls(EffectTarget.TargetController),
            ),
        )
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.landsEnteredUnderControlThisTurn(Player.You),
                ComparisonOperator.GTE,
                1,
            ),
            then = Effects.DealDamage(3, recipient) then Effects.DealDamage(3, creature),
            otherwise = Effects.DealDamage(1, recipient) then Effects.DealDamage(1, creature),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/301f13dd-39b8-4a93-9c05-3dc4fa1f1c75.jpg?1783942047"
        ruling("2010-03-01", "You must choose two targets as you cast Searing Blaze: a player and a creature that player controls. If you can't (because there are no creatures on the battlefield, perhaps), then you can't cast the spell.")
        ruling("2010-03-01", "If either target is illegal by the time Searing Blaze resolves, it still deals damage to the other target.")
        ruling("2024-11-08", "Whether you had a land enter the battlefield under your control this turn is checked as this spell resolves, not as you cast it.")
        ruling("2024-11-08", "Having more than one land enter the battlefield under your control this turn provides no additional benefit.")
        ruling("2024-11-08", "The landfall ability checks for an action that has happened in the past. It doesn't matter if a land that entered the battlefield under your control previously in the turn is still on the battlefield, is still under your control, or is still a land.")
        ruling("2024-11-08", "The effect of this spell's landfall ability replaces its normal effect. If you had a land enter under your control this turn, only the landfall-based effect happens.")
    }
}
