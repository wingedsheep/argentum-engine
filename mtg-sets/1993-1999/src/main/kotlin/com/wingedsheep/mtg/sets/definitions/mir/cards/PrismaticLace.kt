package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PrismaticLace = card("Prismatic Lace") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target permanent becomes the color or colors of your choice. (This effect lasts indefinitely.)"

    spell {
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.ChooseColorsThen(Effects.ChangeColorToChosen(permanent, Duration.Permanent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "David O'Connor"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1129585-6d59-4217-9404-747a100f1e8c.jpg?1783947104"
    }
}
