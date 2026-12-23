package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YavimayaAncients = card("Yavimaya Ancients") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    power = 2
    toughness = 7
    oracleText = "{G}: This creature gets +1/-2 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.ModifyStats(1, -2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "104a"
        artist = "Quinton Hoover"
        flavorText = "\"The Ancients teach us that if we can but last, we shall prevail.\"\n—Kaysa, Elder Druid of the Juniper Order"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94fc4db5-08e5-4cf8-bf47-f7c6a58162b2.jpg?1783947167"
    }
}
