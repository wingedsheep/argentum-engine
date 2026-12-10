package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Niveous Wisps
 * {W}
 * Instant
 * Target creature becomes white until end of turn. Tap that creature.
 * Draw a card.
 */
val NiveousWisps = card("Niveous Wisps") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target creature becomes white until end of turn. Tap that creature.\nDraw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ChangeColor(t, setOf(Color.WHITE)) then
            Effects.Tap(t) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "Jim Nelson"
        flavorText = "In a world devoid of sun, illumination comes from cheerless fires or the wandering spirits of the dead."
        imageUri = "https://cards.scryfall.io/normal/front/b/e/bea1e2c4-1671-4322-b8ba-e4e1a879cf37.jpg?1783942767"
        ruling(
            "2008-05-01",
            "An effect that changes a permanent's colors overwrites all its old colors unless it specifically says \"in addition to its other colors.\" For example, after Cerulean Wisps resolves, the affected creature will just be blue. It doesn't matter what colors it used to be (even if, for example, it used to be blue and black)."
        )
        ruling(
            "2008-05-01",
            "Changing a permanent's color won't change its text. If you turn Wilt-Leaf Liege blue, it will still affect green creatures and white creatures."
        )
    }
}
