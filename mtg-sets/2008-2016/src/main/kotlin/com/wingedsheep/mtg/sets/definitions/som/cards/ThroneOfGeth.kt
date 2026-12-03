package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Throne of Geth — Scars of Mirrodin #211
 * {2} · Artifact
 *
 * {T}, Sacrifice an artifact: Proliferate.
 *
 * The Throne may sacrifice itself to pay its own cost.
 */
val ThroneOfGeth = card("Throne of Geth") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice an artifact: Proliferate. (Choose any number of permanents and/or players, " +
        "then give each another counter of each kind already there.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Artifact))
        effect = Effects.Proliferate()
        description = "{T}, Sacrifice an artifact: Proliferate."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "211"
        artist = "Jana Schirmer & Johannes Voss"
        flavorText = "At the heart of Ish Sah, Geth stokes the dark fires of Phyrexia."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/583d7386-3eb5-4f1d-8da9-f00e020a307b.jpg?1783941697"
    }
}
