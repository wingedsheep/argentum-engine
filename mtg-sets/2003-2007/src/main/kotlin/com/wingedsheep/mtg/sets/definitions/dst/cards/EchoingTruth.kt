package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EchoingTruth = card("Echoing Truth") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return target nonland permanent and all other permanents with the same name as that permanent to " +
        "their owners' hands."

    spell {
        val t = target(TargetFilter.NonlandPermanent)
        effect = Patterns.Group.returnAllToHand(GroupFilter(GameObjectFilter.Permanent.sharingNameWith(t)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "21"
        artist = "Greg Staples"
        flavorText = "A single lie unleashes a tide of disbelief."
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4aefedd7-1bf5-4148-9084-d7d8f1138140.jpg?1783944450"
    }
}
