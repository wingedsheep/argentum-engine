package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RatsOfRath = card("Rats of Rath") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat"
    power = 2
    toughness = 1
    oracleText = "{B}: Destroy target artifact, creature, or land you control."

    activatedAbility {
        cost = Costs.Mana("{B}")
        val t = target(TargetFilter((GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land).youControl()))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "150"
        artist = "John Matson"
        flavorText = "\"These creatures offer new challenges in the scrutiny of entrails.\"\n—Oracle *en*-Vec"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7cb8d3a2-ed96-4490-9432-401da19ad3c5.jpg?1783946637"
    }
}
