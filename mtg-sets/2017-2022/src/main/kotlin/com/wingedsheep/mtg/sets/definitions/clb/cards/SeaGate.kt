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

val SeaGate = card("Sea Gate") {
    colorIdentity = "U"
    typeLine = "Land — Gate"
    oracleText = "This land enters tapped.\n" +
        "As this land enters, choose a color other than blue.\n" +
        "{T}: Add {U} or one mana of the chosen color."

    replacementEffect(EntersTapped())

    replacementEffect(EntersWithChoice(ChoiceType.COLOR, excludedColors = setOf(Color.BLUE)))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice(
            ManaColorSet.Union(listOf(ManaColorSet.Specific(setOf(Color.BLUE)), ManaColorSet.SourceChosenColor))
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "359"
        artist = "Kamila Szutenberg"
        flavorText = "An efficient route from a smuggler's ship to a patriar's manor."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d97f31e1-bcaf-4316-a2de-49e2cf7566ec.jpg?1783922655"
    }
}
