package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Temper = card("Temper") {
    manaCost = "{X}{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent the next X damage that would be dealt to target creature this turn. For each 1 damage " +
        "prevented this way, put a +1/+1 counter on that creature."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.PreventDamage(
            target = t,
            amount = DynamicAmounts.xValue(),
            onPrevented = Effects.AddDynamicCounters(
                CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.preventedDamage(), EffectTarget.TriggeringEntity
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "Matthew D. Wilson"
        flavorText = "\"I don't need a plan, just a goal. The rest will follow on its own.\"\n—Gerrard"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e4bff910-24ab-45a0-b014-30bef6263c38.jpg?1783946571"
        ruling("2004-10-04", "You can make X be larger than the amount of damage, but you only get one counter for each actual point of damage prevented.")
        ruling("2004-10-04", "The +1/+1 counters do show up at the same time as any unprevented damage, which means they are there before you check for lethal damage.")
    }
}
