package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DoubleTrouble = card("Double Trouble") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Double the power of each creature you control until end of turn."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.ModifyStats(DynamicAmounts.powerOf(EffectTarget.IterationEntity), DynamicAmounts.fixed(0), EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Nathaniel Himawan"
        flavorText = "\"Keep up, Spider-Man. We don't have all night!\"\n—Ghost-Spider, Gwen Stacy"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9a73605-3a17-4887-8395-5bb8d10714bd.jpg?1783905371"
        ruling("2025-09-19", "To double a creature's power, that creature gets +X/+0, where X is that creature's power as Double Trouble resolves.")
    }
}
