package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AnabaAncestor = card("Anaba Ancestor") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Spirit"
    power = 1
    toughness = 1
    oracleText = "{T}: Another target Minotaur creature gets +1/+1 until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val minotaur = target(TargetFilter.Creature.withSubtype(Subtype.MINOTAUR).other())
        effect = Effects.ModifyStats(1, 1, minotaur)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Anson Maddocks"
        flavorText = "\"The Ancestors are the wisdom of the tribe and the soul of the Homelands. I am eternally in their debt.\"\n—Taysir"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4d33cc0-525d-4e25-927b-b6b18087c27b.jpg?1783947286"
    }
}
