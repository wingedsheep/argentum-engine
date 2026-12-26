package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val PrivateResearch = card("Private Research") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of your upkeep, you may put a page counter on this Aura.\n" +
        "When enchanted creature dies, draw a card for each page counter on this Aura."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.PAGE, 1, EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.DrawCards(DynamicAmounts.countersOnSelf(CounterType.PAGE))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "41"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f7f9849-a4bd-4501-9473-79345c751701.jpg?1783946078"
        ruling("2004-10-04", "Putting on a counter is optional. If you forget, you can't go back later even if it is something you usually do.")
    }
}
