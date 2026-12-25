package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

val PillarOfTheParuns = card("Pillar of the Paruns") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add one mana of any color. Spend this mana only to cast a multicolored spell."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(
            restriction = ManaRestriction.AnyOf((2..5).map { ManaRestriction.SpellsWithExactColorCount(it) })
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "176"
        artist = "Dany Orizio"
        flavorText = "Built on the very ground where the Ten signed the Guildpact, the tower is a monument to the past and a reminder of who holds power in the present."
        imageUri = "https://cards.scryfall.io/normal/front/2/3/236dcb39-b81e-4ae2-b153-01be0577ed93.jpg?1783943377"
    }
}
