package com.wingedsheep.mtg.sets.definitions.drc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PriestOfTheCrossing = card("Priest of the Crossing") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Zombie Bird Cleric"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "At the beginning of each end step, put X +1/+1 counters on each creature you control, where X is " +
        "the number of creatures that died under your control this turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.creaturesDiedThisTurn(), EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Edgar Sánchez Hidalgo"
        flavorText = "\"Each cataclysm only strengthens our resolve.\"\n—Pytamun, Nef-tomb priest"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0740a86-84eb-4720-b4d7-c5f5e561ddc7.jpg?1783907754"
    }
}
