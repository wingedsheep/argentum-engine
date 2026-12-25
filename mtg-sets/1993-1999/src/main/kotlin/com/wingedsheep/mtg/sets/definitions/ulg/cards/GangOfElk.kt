package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GangOfElk = card("Gang of Elk") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elk Beast"
    power = 5
    toughness = 4
    oracleText = "Whenever this creature becomes blocked, it gets +2/+2 until end of turn for each creature " +
        "blocking it."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.ModifyStats(
            DynamicAmounts.numberOfBlockers() * 2,
            DynamicAmounts.numberOfBlockers() * 2,
            EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "102"
        artist = "Una Fricker"
        flavorText = "The elk is Gaea's favorite, who wears the forest on its brow."
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a84177f-43a3-4d14-9a4c-2ca931cfe092.jpg?1783946229"
        ruling("2004-10-04", "Gang of Elk gets the bonus once for each blocker.")
    }
}
