package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ApocalypseChime = card("Apocalypse Chime") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice this artifact: Destroy all nontoken permanents with a name originally printed " +
        "in the Homelands expansion. They can't be regenerated."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.DestroyAll(
            GameObjectFilter.Permanent.nontoken().originallyPrintedInSet("HML"),
            noRegenerate = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Mark Poole"
        flavorText = "\"One day, or another, perhaps I shall ring my pretty chime . . . loudly, so that all may hear.\"\n—Grandmother Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/cef20d8f-6e80-4fca-b6a7-541981f6a112.jpg?1783947276"
    }
}
