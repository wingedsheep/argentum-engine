package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val StumpsquallHydra = card("Stumpsquall Hydra") {
    manaCost = "{X}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Hydra"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, distribute X +1/+1 counters among it and any number of commanders."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DistributeCountersAmongFiltered(
            totalCounters = DynamicAmounts.castX(),
            filter = GameObjectFilter.Permanent.sourceItself() or GameObjectFilter.Permanent.commander(),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "367"
        artist = "Grzegorz Rutkowski"
        flavorText = "In preparation to grow new heads, a hydra may rid itself of older ones."
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fe8096b-332a-4832-b957-7a35bb350e4e.jpg?1783928734"
        ruling("2020-11-10", "If Stumpsquall Hydra leaves the battlefield before its triggered ability resolves, you can still distribute the counters among any number of commanders, including none of them.")
        ruling("2020-11-10", "Because Stumpsquall Hydra's ability doesn't target, you choose how to distribute X +1/+1 counters as its ability resolves. Players can't take actions between the time you decide this distribution and the time counters are put on the appropriate permanents.")
        ruling("2020-11-10", "You can't put +1/+1 counters on commanders that aren't on the battlefield.")
        ruling("2020-11-10", "You may put +1/+1 counters on commanders that aren't currently creatures (such as Tevesh Szat, Doom of Fools).")
    }
}
