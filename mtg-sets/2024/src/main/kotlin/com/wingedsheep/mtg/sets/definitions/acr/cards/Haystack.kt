package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Haystack = card("Haystack") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Target creature you control phases out. (Treat it and anything attached to it as though they don't exist until your next turn.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.PhaseOut(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Xabi Gaztelua"
        flavorText = "\"Search the area! He can't have gone far!\"\n—Palazzo guard"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46e791f0-297b-46bf-acd5-f62458009d76.jpg?1783910987"
    }
}
