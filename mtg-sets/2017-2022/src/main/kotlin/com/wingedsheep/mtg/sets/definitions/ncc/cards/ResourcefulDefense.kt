package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ResourcefulDefense = card("Resourceful Defense") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a permanent you control leaves the battlefield, if it had counters on it, put those " +
        "counters on target permanent you control.\n" +
        "{4}{W}: Move any number of counters from target permanent you control onto a second target " +
        "permanent you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.youControl()).leaves()
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.lastKnownCounterCount(), ComparisonOperator.GTE, 1)
        val t = target(TargetFilter.PermanentYouControl)
        effect = Effects.MoveAllLastKnownCounters(t)
    }

    activatedAbility {
        cost = Costs.Mana("{4}{W}")
        val from = target(TargetFilter.PermanentYouControl)
        val to = target(TargetFilter.PermanentYouControl)
        effect = Effects.MoveChosenCountersToTarget(from, to)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Francis Tneh"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91f4dfc0-7478-4e47-89b4-685b72197ef0.jpg?1783923374"
    }
}
