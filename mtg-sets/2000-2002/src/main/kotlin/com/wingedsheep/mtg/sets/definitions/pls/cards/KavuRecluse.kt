package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KavuRecluse = card("Kavu Recluse") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Kavu"
    power = 2
    toughness = 2
    oracleText = "{T}: Target land becomes a Forest until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val land = target(TargetFilter.Land)
        effect = Effects.SetLandType("Forest", land)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "64"
        artist = "Aaron Boyd"
        flavorText = "Few ever see this particular breed of kavu, which hides in forests of its own making."
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f04ac02-3eff-4a66-8320-ee7b4357522f.jpg?1783945616"
    }
}
