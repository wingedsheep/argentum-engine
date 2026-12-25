package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JhoirasToolbox = card("Jhoira's Toolbox") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "{2}: Regenerate target artifact creature."

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        effect = Effects.Regenerate(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "128"
        artist = "Mike Raabe"
        flavorText = "It entertained Jhoira to craft a kit that could bring her the tools."
        imageUri = "https://cards.scryfall.io/normal/front/e/d/edb38309-c02c-496c-894f-786a2f6e3d1c.jpg?1783946221"
    }
}
