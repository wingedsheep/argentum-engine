package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Uproot = card("Uproot") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery — Arcane"
    oracleText = "Put target land on top of its owner's library."

    spell {
        val t = target(TargetFilter.Land)
        effect = Effects.Move(t, Zone.LIBRARY, ZonePlacement.Top)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "149"
        artist = "Heather Hudson"
        flavorText = "\"We arrived at the battlefield too late. *Again*. Another error on your part, and you will have to answer to me personally.\"\n—General Takeno, letter to the imperial mapmaker"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88357572-0edd-4115-93c3-49f6f5a191b4.jpg?1783944179"
    }
}
