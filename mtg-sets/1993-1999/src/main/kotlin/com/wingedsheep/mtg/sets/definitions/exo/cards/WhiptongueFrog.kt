package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WhiptongueFrog = card("Whiptongue Frog") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Frog"
    power = 1
    toughness = 3
    oracleText = "{U}: This creature gains flying until end of turn."

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Jeff Miracola"
        flavorText = "Their favorite food? Wind dancers."
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6fc17186-e786-46a3-9812-4a6e367e78b9.jpg?1783946521"
    }
}
