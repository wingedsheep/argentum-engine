package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TestOfFaith = card("Test of Faith") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent the next 3 damage that would be dealt to target creature this turn. For each 1 damage " +
        "prevented this way, put a +1/+1 counter on that creature."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.PreventDamage(
            target = t,
            amount = DynamicAmounts.fixed(3),
            onPrevented = Effects.AddDynamicCounters(
                CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.preventedDamage(), EffectTarget.TriggeringEntity
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Vance Kovacs"
        flavorText = "Those who survive the test bear a mark of power anyone can recognize."
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e519c3ab-1963-4aa1-843f-3cc1b6aec7b2.jpg?1783944450"
        ruling("2004-12-01", "The +1/+1 counters are put onto the creature at the same time the damage is prevented. If a 1/1 creature would be dealt 6 damage, 3 damage is prevented and three +1/+1 counters are put on the creature. The creature ends up as a 4/4 creature with 3 damage marked on it.")
    }
}
