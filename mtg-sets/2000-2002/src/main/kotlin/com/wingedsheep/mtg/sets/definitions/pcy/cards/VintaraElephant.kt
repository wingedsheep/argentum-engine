package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VintaraElephant = card("Vintara Elephant") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant"
    power = 4
    toughness = 3
    oracleText = "Trample\n" +
        "{3}: This creature loses trample until end of turn. Any player may activate this ability."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.RemoveKeyword(Keyword.TRAMPLE, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "131"
        artist = "Tony Szczudlo"
        flavorText = "Trained with the aid of rhystic magic, they become uneasy in its absence."
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f99f7aef-7398-4e10-9f4e-68e7c294c101.jpg?1783945769"
    }
}
