package com.wingedsheep.mtg.sets.definitions.oana.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FeralRoar = card("Feral Roar") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Target creature gets +4/+4 until end of turn."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(4, 4, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Jonathan Kuo"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae085c66-9235-4636-a86f-fca7e6ed7c62.jpg?1783934405"
    }
}
