package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val ElminstersSimulacrum = card("Elminster's Simulacrum") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "For each opponent, you create a token that's a copy of up to one target creature that player " +
        "controls."

    spell {
        targets(TargetFilter.CreatureOpponentControls, ownerDistribution = OwnerDistribution.UP_TO_ONE, distributeByController = true)
        effect = Effects.ForEachTarget(Effects.CreateTokenCopyOfTarget(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "68"
        artist = "Irina Nordsol"
        flavorText = "\"Why simply sit back and applaud the good ideas of others when I can improve upon them?\"\n—Elminster"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/351a6e6a-758d-417d-82c9-2c78db37d91e.jpg?1783922790"
    }
}
