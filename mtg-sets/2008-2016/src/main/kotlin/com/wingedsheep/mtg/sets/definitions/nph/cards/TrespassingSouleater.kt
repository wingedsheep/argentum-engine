package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Trespassing Souleater
 * {3}
 * Artifact Creature — Phyrexian Construct
 * 2/2
 * {U/P}: This creature can't be blocked this turn. ({U/P} can be paid with either {U} or 2 life.)
 */
val TrespassingSouleater = card("Trespassing Souleater") {
    manaCost = "{3}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Phyrexian Construct"
    power = 2
    toughness = 2
    oracleText = "{U/P}: This creature can't be blocked this turn. ({U/P} can be paid with either {U} or 2 life.)"

    activatedAbility {
        cost = Costs.Mana("{U/P}")
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "163"
        artist = "Scott Chou"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5263269-9f64-43de-9e82-408644dbc628.jpg?1783941289"
    }
}
