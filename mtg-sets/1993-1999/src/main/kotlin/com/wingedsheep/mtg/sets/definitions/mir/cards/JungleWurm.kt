package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JungleWurm = card("Jungle Wurm") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 5
    toughness = 5
    oracleText = "Whenever this creature becomes blocked, it gets -1/-1 until end of turn for each creature " +
        "blocking it beyond the first."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        val penalty = -DynamicAmounts.nonNegative(DynamicAmounts.numberOfBlockers() - 1)
        effect = Effects.ModifyStats(penalty, penalty, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "224"
        artist = "Tom Kyffin"
        flavorText = "Broad as a baobab—and about as smart."
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f17f81b9-1fa1-4062-a9b3-048179274c05.jpg?1783947064"
    }
}
