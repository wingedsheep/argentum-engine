package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Greenhilt Trainee
 * {3}{G}
 * Creature — Elf Warrior
 * 2/3
 *
 * {T}: Target creature gets +4/+4 until end of turn. Activate only if this creature's power
 * is 4 or greater.
 */
val GreenhiltTrainee = card("Greenhilt Trainee") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Warrior"
    power = 2
    toughness = 3
    oracleText = "{T}: Target creature gets +4/+4 until end of turn. Activate only if this creature's power is 4 or greater."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(4, 4, creature)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.CompareAmounts(
                    left = DynamicAmounts.sourcePower(),
                    operator = ComparisonOperator.GTE,
                    right = 4
                )
            )
        )
        description = "{T}: Target creature gets +4/+4 until end of turn. Activate only if this creature's power is 4 or greater."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "112"
        artist = "Chris Rahn"
        flavorText = "\"Our ancestors adapted to this world of metal. Just as they did, we will adapt to this world of evil.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/7/370f8ef5-c809-43cc-903a-077fad33cd30.jpg?1783941301"
        ruling("2011-06-01", "Once Greenhilt Trainee's ability is activated, it will resolve as normal even if Greenhilt Trainee's power is less than 4 at that time (perhaps because an Equipment attached to it was destroyed).")
    }
}
