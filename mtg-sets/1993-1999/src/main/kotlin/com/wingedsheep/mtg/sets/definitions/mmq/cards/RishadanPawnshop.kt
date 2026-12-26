package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RishadanPawnshop = card("Rishadan Pawnshop") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Shuffle target nontoken permanent you control into its owner's library."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Permanent.nontoken().youControl()))
        effect = Effects.ShuffleIntoLibrary(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "311"
        artist = "Joel Biske"
        flavorText = "Everything comes to the waterfront eventually, on the tide or on credit."
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c5fc9fc-a0f9-4f56-8368-2d7e1fec5ba0.jpg?1783945909"
    }
}
