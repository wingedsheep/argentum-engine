package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gnathosaur
 * {4}{R}{R}
 * Creature — Dinosaur
 * 5/4
 * Sacrifice an artifact: This creature gains trample until end of turn.
 */
val Gnathosaur = card("Gnathosaur") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dinosaur"
    power = 5
    toughness = 4
    oracleText = "Sacrifice an artifact: This creature gains trample until end of turn."

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Artifact)
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self)
        description = "Sacrifice an artifact: This creature gains trample until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Jason Chan"
        flavorText = "Mirran creatures that could withstand the Phyrexian oil found an abundance of crunchy snacks."
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27dcb0c8-e6d5-4f6b-a74f-e495b5e42606.jpg"
    }
}
