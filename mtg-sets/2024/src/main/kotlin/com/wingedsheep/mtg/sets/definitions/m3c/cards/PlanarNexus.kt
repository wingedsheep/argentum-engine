package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.TimingRule

val PlanarNexus = card("Planar Nexus") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "This land is every nonbasic land type. (Nonbasic land types include Cave, Desert, Gate, Lair, " +
        "Locus, Mine, Power-Plant, Sphere, Tower, and Urza's.)\n" +
        "{T}: Add {C}.\n" +
        "{1}, {T}: Add one mana of any color."

    (Subtype.ALL_LAND_TYPES - Subtype.ALL_BASIC_LAND_TYPES).forEach { landType ->
        staticAbility { ability = GrantSubtype(landType) }
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Sam Burley"
        flavorText = "The violence of the Conflux gave way to rebirth."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28603c1c-f9b4-4001-bc56-d1453d5cacf5.jpg?1783911414"
        ruling("2024-06-07", "Since Planar Nexus has the subtypes Urza's, Mine, Power-Plant, and Tower, it will satisfy all of the requirements for the abilities of Urza's Mine, Urza's Power Plant, and Urza's Tower to add additional mana. For example, if you control Planar Nexus and Urza's Tower, the ability of Urza's Tower will add {C}{C}{C}.")
        ruling("2024-06-07", "The list of nonbasic land types in the reminder text is exhaustive as of the release of Modern Horizons 3. The full list of land types can always be found in the Comprehensive Rules of Magic.")
    }
}
