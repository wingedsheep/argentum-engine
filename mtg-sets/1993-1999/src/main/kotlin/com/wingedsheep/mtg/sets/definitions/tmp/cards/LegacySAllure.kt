package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LegacySAllure = card("Legacy's Allure") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may put a treasure counter on this enchantment.\n" +
        "Sacrifice this enchantment: Gain control of target creature with power less than or equal to the " +
        "number of treasure counters on this enchantment. (This effect lasts indefinitely.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.TREASURE, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter(GameObjectFilter.Creature.powerAtMostDynamic(DynamicAmounts.countersOnSelf(CounterType.TREASURE))))
        effect = Effects.GainControl(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "71"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/649a89c5-71bd-4fee-ae35-78081e4e0353.jpg?1783946654"
        ruling("2004-10-04", "The “power less than or equal to the number of treasure counters on this card” restriction is a targeting restriction and will be checked on resolution in addition to on announcement. If the creature’s power changes to be greater than this before the effect resolves, then the Legacy’s Allure triggered ability doesn’t resolve, but the card stays in the graveyard.")
    }
}
