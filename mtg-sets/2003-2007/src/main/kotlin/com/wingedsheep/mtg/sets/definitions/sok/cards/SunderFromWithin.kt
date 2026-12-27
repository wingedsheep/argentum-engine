package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SunderFromWithin = card("Sunder from Within") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery — Arcane"
    oracleText = "Destroy target artifact or land."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Land))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "117"
        artist = "Jeff Miracola"
        flavorText = "Trapped for eons within the sacred gong, the kami boomed and clanged to a deafening tempo as they destroyed their erstwhile prison."
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46783ba7-6e23-43d0-b5aa-9a0ea75cfb67.jpg?1783944142"
    }
}
