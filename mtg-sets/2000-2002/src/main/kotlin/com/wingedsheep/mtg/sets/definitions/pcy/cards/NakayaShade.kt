package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NakayaShade = card("Nakaya Shade") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Shade"
    power = 1
    toughness = 1
    oracleText = "{B}: This creature gets +1/+1 until end of turn unless any player pays {2}."

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.UnlessAnyPlayerPays(Costs.pay.Mana("{2}"), Effects.ModifyStats(1, 1, EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "69"
        artist = "Ray Lago"
        flavorText = "Made strong by reckless magic. Made horrid by reckless strife."
        imageUri = "https://cards.scryfall.io/normal/front/e/e/eefd9315-9b7c-4c6b-8a15-a6af873dab6f.jpg?1783945783"
        ruling("2004-10-04", "Each player gets the option to pay when the ability resolves.")
    }
}
