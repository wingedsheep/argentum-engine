package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val BurningEyeZubera = card("Burning-Eye Zubera") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Zubera Spirit"
    power = 3
    toughness = 3
    oracleText = "When this creature dies, if 4 or more damage was dealt to it this turn, this creature deals 3 damage to any target."

    triggeredAbility {
        trigger = Triggers.self.dies()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.lastKnownDamageDealtToSource(), ComparisonOperator.GTE, 4
        )
        val t = target(Targets.Any)
        effect = Effects.DealDamage(3, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "95"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae9ca5c3-8367-4e08-a318-634f9d36dbdc.jpg?1783944148"
        ruling("2005-06-01", "Burning-Eye Zubera’s ability counts all damage dealt to it this turn, from all sources.")
    }
}
