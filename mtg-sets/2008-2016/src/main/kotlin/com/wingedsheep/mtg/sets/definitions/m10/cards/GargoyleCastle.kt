package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Gargoyle Castle
 * Land
 * {T}: Add {C}.
 * {5}, {T}, Sacrifice this land: Create a 3/4 colorless Gargoyle artifact creature token with flying.
 */
val GargoyleCastle = card("Gargoyle Castle") {
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{5}, {T}, Sacrifice this land: Create a 3/4 colorless Gargoyle artifact creature token with flying."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.CreateToken(
            power = 3,
            toughness = 4,
            creatureTypes = setOf("Gargoyle"),
            keywords = setOf(Keyword.FLYING),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/a/f/af3aa149-00fa-4932-b004-f64c8b5d3ca7.jpg?1783942345"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "225"
        artist = "Paul Bonner"
        flavorText = "Most knew of the tower's wizard and gargoyle. Few realized which was guardian and which was master."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab512e43-894e-40af-ab8a-f33f258dd885.jpg"
    }
}
