package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CanopyDragon = card("Canopy Dragon") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "{1}{G}: This creature gains flying and loses trample until end of turn."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self) then
            Effects.RemoveKeyword(Keyword.TRAMPLE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "209"
        artist = "Alan Rabinowitz"
        flavorText = "\"In the Mwonvuli you must divide your attention between what hangs overhead and what lies underfoot.\"\n—Sidar Jabari"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20c5e4d6-b716-4994-b226-b1eb799bec25.jpg?1783947068"
    }
}
