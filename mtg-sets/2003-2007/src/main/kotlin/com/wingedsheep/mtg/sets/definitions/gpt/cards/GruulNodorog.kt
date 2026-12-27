package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GruulNodorog = card("Gruul Nodorog") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Beast"
    power = 4
    toughness = 4
    oracleText = "{R}: This creature gains menace until end of turn. (It can't be blocked except by two or more creatures.)"

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.GrantKeyword(Keyword.MENACE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Pete Venters"
        flavorText = "Petting the nodorog\n—Gruul expression meaning \"making a really big mistake\""
        imageUri = "https://cards.scryfall.io/normal/front/9/8/9855ce83-ae26-4b1d-ab7f-637cde09d679.jpg"
        ruling("2006-02-01", "Activating Gruul Nodorog's ability after blockers have been declared has no effect on the creatures already blocking it.")
        ruling("2006-02-01", "Activating Gruul Nodorog's ability a second time in the same turn has no further effect.")
    }
}
