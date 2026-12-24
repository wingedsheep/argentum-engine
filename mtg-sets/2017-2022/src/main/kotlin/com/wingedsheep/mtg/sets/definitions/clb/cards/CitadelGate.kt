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

val CitadelGate = card("Citadel Gate") {
    colorIdentity = "W"
    typeLine = "Land — Gate"
    oracleText = "This land enters tapped.\n" +
        "As this land enters, choose a color other than white.\n" +
        "{T}: Add {W} or one mana of the chosen color."

    replacementEffect(EntersTapped())

    replacementEffect(EntersWithChoice(ChoiceType.COLOR, excludedColors = setOf(Color.WHITE)))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice(
            ManaColorSet.Union(listOf(ManaColorSet.Specific(setOf(Color.WHITE)), ManaColorSet.SourceChosenColor))
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "349"
        artist = "Andreas Rocha"
        flavorText = "A beacon of order and safety, for those who can afford it."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0e6f002-9a10-49a1-8604-2b8ff57732dd.jpg?1783922660"
    }
}
