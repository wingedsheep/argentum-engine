package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MyrLandshaper = card("Myr Landshaper") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Myr"
    power = 1
    toughness = 1
    oracleText = "{T}: Target land becomes an artifact in addition to its other types until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Land)
        effect = Effects.AddCardType("ARTIFACT", t, Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "131"
        artist = "Greg Staples"
        flavorText = "One thing the myr can't do is enjoy the scenery."
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fb654ac-9bb0-465e-8878-5456c154274f.jpg?1783944421"
        ruling("2004-12-01", "The land keeps all its other types, subtypes, and supertypes: If it was a basic land, it’s still basic. If it was a Forest, it’s still a Forest.")
    }
}
