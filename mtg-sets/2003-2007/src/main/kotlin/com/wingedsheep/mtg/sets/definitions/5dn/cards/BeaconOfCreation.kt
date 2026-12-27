package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val BeaconOfCreation = card("Beacon of Creation") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Create a 1/1 green Insect creature token for each Forest you control. Shuffle Beacon of Creation " +
        "into its owner's library."

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land.withSubtype(Subtype.FOREST)),
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Insect")
        )
        selfShuffleIntoLibrary()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Mark Tedin"
        flavorText = "A chorus of life heralds the arrival of Mirrodin's final sun."
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5bc629de-18a3-4780-9df6-28ee54a34b81.jpg?1783944392"
        ruling("2007-07-15", "If a Beacon is countered or doesn’t resolve, it’s put into its owner’s graveyard, not shuffled into the library.")
    }
}
