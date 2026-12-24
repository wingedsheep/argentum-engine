package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Touchstone = card("Touchstone") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Tap target artifact you don't control."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Artifact.youDontControl())
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "161"
        artist = "George Pratt"
        flavorText = "\"One touch to the stone and the sidar's son turned me from stalwart to statue.\"\n—Karn, silver golem"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/923afe8a-e82c-4b93-bb42-8f5073acae13.jpg?1783946712"
    }
}
