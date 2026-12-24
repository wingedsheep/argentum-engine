package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WreckingBall = card("Wrecking Ball") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Instant"
    oracleText = "Destroy target creature or land."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature or GameObjectFilter.Land))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "139"
        artist = "Ron Spears"
        flavorText = "Rakdos festivals almost leave enough rubble in their wake to hide the bodies."
        imageUri = "https://cards.scryfall.io/normal/front/1/1/1182e0cf-475e-4cb9-a00a-c9a4032f51e4.jpg?1783943391"
    }
}
