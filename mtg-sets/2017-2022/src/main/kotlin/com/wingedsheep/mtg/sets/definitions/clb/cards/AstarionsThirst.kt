package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AstarionsThirst = card("Astarion's Thirst") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Exile target creature. Put X +1/+1 counters on a commander creature you control, where X is the " +
        "power of the creature exiled this way."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val size = storeNumber(DynamicAmounts.powerOf(t))
            run(Effects.Exile(t))
            val commander = chooseExactly(1, gather(GameObjectFilter.Creature.commander().youControl()), useTargetingUI = true)
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, size.amount, commander.asTarget))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Winona Nelson"
        flavorText = "\"Stop bleeding. It's distracting.\"\n—Astarion, the Decadent"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/2366640a-ca4a-4325-8578-1ec78d0382cc.jpg?1783922768"
    }
}
