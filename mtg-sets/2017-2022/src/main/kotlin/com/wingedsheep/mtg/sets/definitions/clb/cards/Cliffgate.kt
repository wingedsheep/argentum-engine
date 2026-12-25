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

val Cliffgate = card("Cliffgate") {
    colorIdentity = "R"
    typeLine = "Land — Gate"
    oracleText = "This land enters tapped.\n" +
        "As this land enters, choose a color other than red.\n" +
        "{T}: Add {R} or one mana of the chosen color."

    replacementEffect(EntersTapped())

    replacementEffect(EntersWithChoice(ChoiceType.COLOR, excludedColors = setOf(Color.RED)))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice(
            ManaColorSet.Union(listOf(ManaColorSet.Specific(setOf(Color.RED)), ManaColorSet.SourceChosenColor))
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "350"
        artist = "Emmanuel Shiu"
        flavorText = "A partition between the hopeless living and the restless dead."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/557470dc-c594-4b26-81b9-356bedb0c215.jpg?1783922659"
    }
}
