package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CoronationOfChaos = card("Coronation of Chaos") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Up to three target creatures can't block this turn. Goad them. (Until your next turn, those " +
        "creatures attack each combat if able and attack a player other than you if able.)"

    spell {
        target = TargetObject(filter = TargetFilter.Creature, count = 3, minCount = 0)
        effect = Effects.ForEachTarget(Effects.CantBlock(EffectTarget.ContextTarget(0)) then Effects.Goad(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "168"
        artist = "Artur Nakhodkin"
        flavorText = "When Sarevok's deception was unmasked, the cheering crowd erupted into an outraged mob."
        imageUri = "https://cards.scryfall.io/normal/front/8/6/8647092a-9d09-42cb-bcda-4e5e7a6c8a1c.jpg?1783922743"
    }
}
