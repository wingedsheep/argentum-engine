package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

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

val Skullcage = card("Skullcage") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of each opponent's upkeep, this artifact deals 2 damage to that player unless " +
        "they have exactly three or exactly four cards in hand."

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
        val hand = DynamicAmounts.count(Player.TriggeringPlayer, Zone.HAND)
        effect = Effects.If(
            condition = Conditions.Any(
                Conditions.CompareAmounts(hand, ComparisonOperator.LT, 3),
                Conditions.CompareAmounts(hand, ComparisonOperator.GT, 4)
            ),
            then = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "151"
        artist = "Ron Spencer"
        flavorText = "Only a focused mind can survive it."
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68f32bf4-e58b-42f9-8829-4c985dc94963.jpg?1783944374"
        ruling("2004-12-01", "Skullcage’s ability deals damage if the player has zero, one, two, five, or more than five cards in hand when its ability resolves.")
        ruling("2004-12-01", "Skullcage doesn’t check hand size when it triggers, only when it resolves.")
    }
}
