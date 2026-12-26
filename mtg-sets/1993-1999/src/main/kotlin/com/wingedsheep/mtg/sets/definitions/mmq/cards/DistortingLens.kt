package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DistortingLens = card("Distorting Lens") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Target permanent becomes the color of your choice until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Permanent)
        effect = Effects.ChooseColorThen(then = Effects.ChangeColorToChosen(t), prompt = "Choose a color")
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "293"
        artist = "Glen Angus"
        flavorText = "The magistrate seems to prefer a distorted perspective of reality."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab196d8d-5d1c-4f0e-a924-37774db02821.jpg?1783945914"
    }
}
