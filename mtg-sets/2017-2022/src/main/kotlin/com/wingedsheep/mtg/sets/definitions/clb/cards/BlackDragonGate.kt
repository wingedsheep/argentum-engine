package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val BlackDragonGate = card("Black Dragon Gate") {
    colorIdentity = "B"
    typeLine = "Land — Gate"
    oracleText = "This land enters tapped.\n" +
        "As this land enters, choose a color other than black.\n" +
        "{T}: Add {B} or one mana of the chosen color."

    replacementEffect(EntersTapped())

    replacementEffect(EntersWithChoice(ChoiceType.COLOR, excludedColors = setOf(Color.BLACK)))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice(
            ManaColorSet.Union(listOf(ManaColorSet.Specific(setOf(Color.BLACK)), ManaColorSet.SourceChosenColor))
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "347"
        artist = "Sergey Glushakov"
        flavorText = "An imposing visage that looms over all who would rise above their station."
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4ceb589-c741-44ac-98c8-3d997953ee61.jpg?1783922660"
    }
}
