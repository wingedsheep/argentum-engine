package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Plaguemaw Beast
 * {3}{G}{G}
 * Creature — Phyrexian Beast
 * 4/3
 * {T}, Sacrifice a creature: Proliferate.
 */
val PlaguemawBeast = card("Plaguemaw Beast") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Beast"
    power = 4
    toughness = 3
    oracleText = "{T}, Sacrifice a creature: Proliferate. (Choose any number of permanents and/or players, " +
        "then give each another counter of each kind already there.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.Proliferate()
        description = "{T}, Sacrifice a creature: Proliferate."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "87"
        artist = "Whit Brachna"
        flavorText = "Phyrexia's spiral of consumption grows ever wider and darker."
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52341830-8cea-421f-b901-9229004f2d45.jpg"
    }
}
