package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PartingThoughts = card("Parting Thoughts") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target creature. You draw X cards and you lose X life, where X is the number of counters " +
        "on that creature."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val counters = storeNumber(DynamicAmounts.countersOn(t, null))
            run(Effects.Destroy(t))
            run(Effects.DrawCards(counters.amount))
            run(Effects.LoseLife(counters.amount, EffectTarget.Controller))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "15"
        artist = "Seb McKinnon"
        flavorText = "\"To spend your life seeking, only to find regret upon achieving . . . this is the most delicious irony of all.\"\n—Leshrac, Walker of Night"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e60b5a1-923c-4c67-ae06-2a498dc46506.jpg?1783937088"
        ruling("2016-11-08", "Parting Thoughts counts every kind of counter on that creature. Effects such as that of Giant Growth, Auras, and Equipment aren’t counters.")
        ruling("2016-11-08", "Parting Thoughts can target a creature without any counters on it. You’ll lose no life and draw no cards.")
        ruling("2016-11-08", "If a creature has +1/+1 counters and -1/-1 counters on it, state-based actions remove the same number of each so that it has only one of those kinds of counters on it. There won’t be any counters of the other kind for Parting Thoughts to count.")
    }
}
