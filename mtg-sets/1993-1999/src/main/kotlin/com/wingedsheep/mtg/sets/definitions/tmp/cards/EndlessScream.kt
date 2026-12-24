package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val EndlessScream = card("Endless Scream") {
    manaCost = "{X}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "This Aura enters with X scream counters on it.\n" +
        "Enchanted creature gets +1/+0 for each scream counter on this Aura."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    replacementEffect(EntersWithDynamicCounters(CounterType.SCREAM, DynamicAmounts.castX()))

    staticAbility {
        ability = GrantDynamicStats(
            GroupFilter.attachedCreature(),
            DynamicAmounts.countersOnSelf(CounterType.SCREAM),
            DynamicAmounts.fixed(0)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "132"
        artist = "Joel Biske"
        flavorText = "\"I have made Crovax weep; now I will make him scream. The pain will not end, but will bind him to me.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9474231-34c5-4563-8a61-fd1bc2693f86.jpg?1783946640"
    }
}
