package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Boompile = card("Boompile") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Flip a coin. If you win the flip, destroy all nonland permanents."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.FlipCoin(wonEffect = Effects.DestroyAll(GameObjectFilter.NonlandPermanent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Filip Burburan"
        flavorText = "\"Fuses? We have more than enough! Now . . . which one was it?\"\n—Flearan One-Eye, goblin engineer"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e27c6a13-d19f-44c5-9e68-0153a627b343.jpg?1783937081"
        ruling("2016-11-08", "If you win the flip, Boompile is destroyed along with all the other nonland permanents.")
        ruling("2016-11-08", "You flip a coin as Boompile’s ability resolves. No player may take actions between seeing the result of the flip and all nonland permanents being destroyed.")
    }
}
