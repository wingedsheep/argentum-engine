package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mayhem
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SadisticSlash = card("Sadistic Slash") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target creature gets -5/-5 until end of turn.\n" +
        "Mayhem {1}{B} (You may cast this card from your graveyard for {1}{B} if you discarded it this turn.)"

    mayhem("{1}{B}")

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-5, -5, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "666"
        artist = "Dan Brereton"
        flavorText = "\"Let's see some of that famously radioactive blood, Spider-Man!\""
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4bb1185-2ba1-42e8-908d-a249b70dcef9.jpg?1783903058"
    }
}
