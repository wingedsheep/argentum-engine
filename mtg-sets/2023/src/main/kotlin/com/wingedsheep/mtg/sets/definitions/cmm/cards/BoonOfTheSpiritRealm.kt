package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoonOfTheSpiritRealm = card("Boon of the Spirit Realm") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Constellation — Whenever this enchantment or another enchantment you control enters, put a " +
        "blessing counter on this enchantment.\n" +
        "Creatures you control get +1/+1 for each blessing counter on this enchantment."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Enchantment.youControl()).enters()
        effect = Effects.AddCounters(CounterType.BLESSING, 1, EffectTarget.Self)
    }

    val blessings = DynamicAmounts.countersOnSelf(CounterType.BLESSING)

    staticAbility {
        ability = GrantDynamicStats(GroupFilter.AllCreaturesYouControl, blessings, blessings)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "720"
        artist = "Gaboleps"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a588fc39-ed88-4262-96cd-908fadc7f049.jpg?1783915485"
    }
}
