package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JohtullWurm = card("Johtull Wurm") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 6
    toughness = 6
    oracleText = "Whenever this creature becomes blocked, it gets -2/-1 until end of turn for each creature " +
        "blocking it beyond the first."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        val extra = DynamicAmounts.max(DynamicAmounts.numberOfBlockers() - 1, DynamicAmounts.fixed(0))
        effect = Effects.ModifyStats(extra * -2, extra * -1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "250"
        artist = "Daniel Gelon"
        flavorText = "\"To bring her down we must be on all sides at once—leave one avenue open and we'll all be dead.\"\n—Taaveti of Kelsinko, Elvish Hunter"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64a22e88-f7b1-48c8-a199-e57edcd50654.jpg?1783947475"
    }
}
