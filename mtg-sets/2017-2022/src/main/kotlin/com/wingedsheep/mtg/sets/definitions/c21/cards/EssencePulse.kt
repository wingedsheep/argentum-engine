package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EssencePulse = card("Essence Pulse") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "You gain 2 life. Each creature gets -X/-X until end of turn, where X is the amount of life you " +
        "gained this turn."

    spell {
        effect = Effects.GainLife(2) then Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.ModifyStats(-DynamicAmounts.lifeGainedThisTurn(), -DynamicAmounts.lifeGainedThisTurn(), EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Kieran Yanner"
        flavorText = "\"There is nothing so invigorating and stubbornly belligerent as the pure energy of life.\"\n—Valentin, Witherbloom dean"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3e32d1b-e580-4d09-b285-c8d6c5297896.jpg?1783927600"
        ruling("2021-04-16", "This ability counts the total amount of life gained without considering any life you lost during that turn. For example, if you lost 3 life and gained 3 life earlier in the turn, you will gain 2 more life from Essence Pulse and each creature will get -5/-5.")
    }
}
