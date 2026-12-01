package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Insatiable Souleater
 * {4}
 * Artifact Creature — Phyrexian Beast
 * 5/1
 * {G/P}: This creature gains trample until end of turn. ({G/P} can be paid with either {G} or 2 life.)
 */
val InsatiableSouleater = card("Insatiable Souleater") {
    manaCost = "{4}"
    colorIdentity = "G"
    typeLine = "Artifact Creature — Phyrexian Beast"
    power = 5
    toughness = 1
    oracleText = "{G/P}: This creature gains trample until end of turn. ({G/P} can be paid with either {G} or 2 life.)"

    activatedAbility {
        cost = Costs.Mana("{G/P}")
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "140"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/171d5213-5bb4-4f5b-9ddd-e2a7ac092ec6.jpg?1783941295"
    }
}
