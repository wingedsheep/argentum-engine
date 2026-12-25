package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ViashinoSandswimmer = card("Viashino Sandswimmer") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 3
    toughness = 2
    oracleText = "{R}: Flip a coin. If you win the flip, return this creature to its owner's hand. If you lose the " +
        "flip, sacrifice this creature."

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.FlipCoin(wonEffect = Effects.ReturnToHand(EffectTarget.Self), lostEffect = Effects.SacrificeTarget(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "225"
        artist = "Pete Venters"
        flavorText = "Few swim in a place of such thirst."
        imageUri = "https://cards.scryfall.io/normal/front/0/7/0790607f-51b7-40ff-80f9-4f7f5cd2d63c.jpg?1783946322"
    }
}
