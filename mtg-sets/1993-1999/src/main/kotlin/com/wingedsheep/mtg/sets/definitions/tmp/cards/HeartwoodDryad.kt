package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockingAssumption
import com.wingedsheep.sdk.scripting.CanBlockAsThough
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HeartwoodDryad = card("Heartwood Dryad") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dryad"
    power = 2
    toughness = 1
    oracleText = "This creature can block creatures with shadow as though it had shadow."

    staticAbility {
        ability = CanBlockAsThough(
            GameObjectFilter.Creature.withKeyword(Keyword.SHADOW),
            BlockingAssumption.BlockerHas(Keyword.SHADOW)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "231"
        artist = "Rebecca Guay"
        flavorText = "To snare what lies between worlds takes the patient reach of trees."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2b9a001-2a1e-4fc4-9b84-c776f741a858.jpg?1783946617"
    }
}
