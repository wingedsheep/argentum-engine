package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val EssenceFlare = card("Essence Flare") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+0.\n" +
        "At the beginning of the upkeep of enchanted creature's controller, put a -0/-1 counter on that " +
        "creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.MINUS_ZERO_MINUS_ONE, 1, EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "Richard Kane Ferguson"
        flavorText = "Never underestimate the power of the soul unleashed."
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13ebb5dd-d7f1-4b06-8585-7004045be542.jpg?1783947515"
        ruling("2008-10-01", "The -0/-1 counters stay on the creature even if Essence Flare is removed.")
    }
}
