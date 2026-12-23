package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.RedirectZoneChange

val GravebaneZombie = card("Gravebane Zombie") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 2
    oracleText = "If this creature would die, put it on top of its owner's library instead."

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.LIBRARY,
            appliesTo = EventPattern.ZoneChangeEvent(from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD),
            selfOnly = true
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Gary Leach"
        flavorText = "\"A zombie's bed must be a lumpy one or he wouldn't leave it so often.\"\n—Rana, Suq'Ata market fool"
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6e16f8bc-3200-4a0a-b298-c7e7b4e8376c.jpg?1783947091"
    }
}
