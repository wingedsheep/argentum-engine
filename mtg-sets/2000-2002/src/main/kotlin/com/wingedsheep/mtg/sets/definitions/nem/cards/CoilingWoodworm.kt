package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val CoilingWoodworm = card("Coiling Woodworm") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect Worm"
    oracleText = "Coiling Woodworm's power is equal to the number of Forests on the battlefield."

    toughness = 1

    dynamicPower(
        DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Land.withSubtype(Subtype.FOREST)).count()
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "103"
        artist = "David Martin"
        flavorText = "Only the elves know where the woods end and the woodworm begins."
        imageUri = "https://cards.scryfall.io/normal/front/3/4/341a70be-2dbf-4365-9c7a-e52cb62a74fa.jpg?1783945816"
    }
}
