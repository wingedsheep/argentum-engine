package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.haunt
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AbsolverThrull = card("Absolver Thrull") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Thrull Cleric"
    power = 2
    toughness = 3
    oracleText = "Haunt (When this creature dies, exile it haunting target creature.)\n" +
        "When this creature enters or the creature it haunts dies, destroy target enchantment."

    haunt {
        effect = Effects.Destroy(target(TargetFilter.Enchantment))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "1"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/711979c3-e70b-4973-a4f1-020db534fc73.jpg"
    }
}
