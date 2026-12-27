package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Granulate = card("Granulate") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy each nonland artifact with mana value 4 or less."

    spell {
        effect = Effects.DestroyAll(
            GameObjectFilter.Artifact.manaValueAtMost(4) and GameObjectFilter.Nonland
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Brian Snõddy"
        flavorText = "There aren't *that* many ways to destroy a solid steel weapon, but somehow the goblins keep finding new ones."
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e13798b8-689e-4f19-af10-b72d3fe19f3c.jpg?1783944395"
    }
}
