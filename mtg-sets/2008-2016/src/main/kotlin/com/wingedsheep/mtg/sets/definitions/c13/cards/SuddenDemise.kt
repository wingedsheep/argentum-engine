package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SuddenDemise = card("Sudden Demise") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose a color. Sudden Demise deals X damage to each creature of the chosen color."

    spell {
        effect = Effects.ChooseColorThen(
            then = Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.withChosenColor()),
                Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.IterationEntity),
            ),
            prompt = "Choose a color",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Dan Murayama Scott"
        flavorText = "In the Skyfang Mountains, one misstep can mean the end of an entire clan."
        imageUri = "https://cards.scryfall.io/normal/front/7/2/7217afaa-00e1-45a7-bb7f-66a770487b77.jpg?1783939666"
        ruling("2013-10-17", "Sudden Demise will deal damage to a multicolored creature if one of its colors is the chosen color.")
        ruling("2013-10-17", "You choose the value for X as you cast Sudden Demise. You don’t choose the color until it resolves.")
    }
}
