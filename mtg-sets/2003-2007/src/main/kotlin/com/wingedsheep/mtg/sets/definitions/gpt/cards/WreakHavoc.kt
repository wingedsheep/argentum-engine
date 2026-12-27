package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WreakHavoc = card("Wreak Havoc") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Sorcery"
    oracleText = "This spell can't be countered.\n" +
        "Destroy target artifact or land."

    cantBeCountered = true

    spell {
        val permanent = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Land))
        effect = Effects.Destroy(permanent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "139"
        artist = "Wayne Reynolds"
        flavorText = "\"Crush them!\"\n—Borborygmos"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c3b44e5-0ad8-4487-a6e2-d43b123086ab.jpg"
    }
}
