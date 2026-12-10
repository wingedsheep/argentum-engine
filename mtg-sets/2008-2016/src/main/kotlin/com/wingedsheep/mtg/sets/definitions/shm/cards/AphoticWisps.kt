package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Aphotic Wisps
 * {B}
 * Instant
 * Target creature becomes black and gains fear until end of turn.
 * Draw a card.
 */
val AphoticWisps = card("Aphotic Wisps") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target creature becomes black and gains fear until end of turn. (It can't be blocked except by artifact creatures and/or black creatures.)\nDraw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ChangeColor(t, setOf(Color.BLACK)) then
            Effects.GrantKeyword(Keyword.FEAR, t) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Jim Nelson"
        flavorText = "Merrows skulk the silty bogs around the Wanderbrine, their very thoughts stained with evil."
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52fd47e7-02c5-4f91-bb3b-697c4c53232a.jpg?1783942757"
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
