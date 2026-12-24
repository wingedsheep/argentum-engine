package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CinderGiant = card("Cinder Giant") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant"
    power = 5
    toughness = 3
    oracleText = "At the beginning of your upkeep, this creature deals 2 damage to each other creature you control."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl.other(),
            Effects.DealDamage(2, EffectTarget.IterationEntity)
        )
        description = "At the beginning of your upkeep, this creature deals 2 damage to each other creature you control."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "93"
        artist = "Rogério Vilela"
        flavorText = "\"The giant wept tears of embers for the deaths of his allies.\"\n—Azeworai, \"The Lonely Giant\""
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de97c939-2c44-4c43-9d66-1087bcee692b.jpg?1783946729"
    }
}
