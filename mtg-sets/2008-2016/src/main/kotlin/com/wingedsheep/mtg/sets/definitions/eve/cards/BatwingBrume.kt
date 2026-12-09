package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Batwing Brume
 * {1}{W/B}
 * Instant
 *
 * Prevent all combat damage that would be dealt this turn if {W} was spent to cast this spell. Each
 * player loses 1 life for each attacking creature they control if {B} was spent to cast this spell.
 * (Do both if {W}{B} was spent.)
 *
 * Two independent `ManaSpentToCastIncludes` riders, checked on resolution against the whole cost's
 * payment — the generic {1} counts too (2008-08-01 ruling), and the per-colour tally is what the
 * condition reads, so {W}{B} runs both halves. The life loss is per player: `ForEachPlayer(Each)`
 * rebinds "you" to the visited player, so `attackingCreaturesYouControl()` counts *that* player's
 * attackers and `EffectTarget.Controller` is that player.
 */
val BatwingBrume = card("Batwing Brume") {
    manaCost = "{1}{W/B}"
    typeLine = "Instant"
    oracleText = "Prevent all combat damage that would be dealt this turn if {W} was spent to cast this spell. " +
        "Each player loses 1 life for each attacking creature they control if {B} was spent to cast this spell. " +
        "(Do both if {W}{B} was spent.)"

    spell {
        effect = Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredWhite = 1),
            then = Effects.PreventAllCombatDamage(),
        ) then Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredBlack = 1),
            then = Effects.ForEachPlayer(
                Player.Each,
                Effects.LoseLife(DynamicAmounts.attackingCreaturesYouControl(), EffectTarget.Controller),
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "81"
        artist = "Richard Kane Ferguson"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/165960f2-b26a-4204-8234-9c00a98a8b34.jpg?1783942676"
        ruling("2008-08-01", "The spell cares about what mana was spent to pay its total cost, not just what mana was spent to pay the hybrid part of its cost.")
        ruling("2008-08-01", "The spell checks on resolution to see if any mana of the stated colors was spent to pay its cost. If so, it doesn't matter how much mana of that color was spent.")
        ruling("2008-08-01", "If the spell is copied, the copy will never have had mana of the stated color paid for it, no matter what colors were spent on the original spell.")
    }
}
