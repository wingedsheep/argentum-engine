package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Raze = card("Raze") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice a land.\n" +
        "Destroy target land."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Land))

    spell {
        val t = target(TargetFilter.Land)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "207"
        artist = "Mike Raabe"
        flavorText = "The viashino believe that the oldest mountains hate everyone equally."
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56d51b3c-24e9-41b6-b7cd-c70329e498ca.jpg?1783946326"
    }
}
