package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BeaconOfTomorrows = card("Beacon of Tomorrows") {
    manaCost = "{6}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player takes an extra turn after this one. Shuffle Beacon of Tomorrows into its owner's " +
        "library."

    spell {
        val player = target(Targets.Player)
        effect = Effects.TakeExtraTurn(target = player)
        selfShuffleIntoLibrary()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Jeremy Jarvis"
        flavorText = "To look into its light is to meet the gaze of history."
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3ab166c9-af3e-4e65-88ed-9766b046c95b.jpg?1783944406"
        ruling("2007-07-15", "If a Beacon is countered or doesn’t resolve, it’s put into its owner’s graveyard, not shuffled into the library.")
    }
}
