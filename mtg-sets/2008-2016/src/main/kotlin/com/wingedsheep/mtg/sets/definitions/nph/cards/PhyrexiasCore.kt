package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Phyrexia's Core
 * Land
 * {T}: Add {C}.
 * {1}, {T}, Sacrifice an artifact: You gain 1 life.
 */
val PhyrexiasCore = card("Phyrexia's Core") {
    manaCost = ""
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}, {T}, Sacrifice an artifact: You gain 1 life."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Artifact))
        effect = Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "165"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db36c8e7-0c13-4f0d-9947-68cb0e9ea239.jpg?1783941289"
    }
}
