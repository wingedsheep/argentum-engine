package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ImmoralBargain = card("Immoral Bargain") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice X creatures.\n" +
        "Destroy X target nonland permanents."

    additionalCost(Costs.additional.SacrificeX(GameObjectFilter.Creature))

    spell {
        targets(TargetFilter.NonlandPermanent, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Diana Franco"
        flavorText = "To control a spell, you must first strip it of its flesh and bones."
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc01f092-80fb-4643-8ada-c2e5aeb68658.jpg?1783903851"
    }
}
