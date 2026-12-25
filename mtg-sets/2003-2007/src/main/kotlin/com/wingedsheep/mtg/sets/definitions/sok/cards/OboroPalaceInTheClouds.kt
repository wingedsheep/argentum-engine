package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OboroPalaceInTheClouds = card("Oboro, Palace in the Clouds") {
    colorIdentity = "U"
    typeLine = "Legendary Land"
    oracleText = "{T}: Add {U}.\n" +
        "{1}: Return Oboro to its owner's hand."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "164"
        artist = "Rob Alexander"
        flavorText = "Here the soratami wove their endless plots—graceful, artful, and deceitful, while the unwitting world moved below."
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffc2d68e-6543-43ec-b67a-afff1325a32f.jpg?1783944128"
    }
}
