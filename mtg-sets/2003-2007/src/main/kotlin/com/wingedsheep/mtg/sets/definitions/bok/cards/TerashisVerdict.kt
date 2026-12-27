package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TerashisVerdict = card("Terashi's Verdict") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant — Arcane"
    oracleText = "Destroy target attacking creature with power 3 or less."

    spell {
        val t = target(TargetFilter.AttackingCreature.powerAtMost(3))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "27"
        artist = "Ron Spears"
        flavorText = "It was as though the sky opened its eyes and found what it saw displeasing."
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc5fa34b-95c6-4e02-9e15-3f595f744741.jpg?1783944209"
    }
}
