package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Viridescent Wisps
 * {G}
 * Instant
 * Target creature becomes green and gets +1/+0 until end of turn.
 * Draw a card.
 */
val ViridescentWisps = card("Viridescent Wisps") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature becomes green and gets +1/+0 until end of turn.\nDraw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ChangeColor(t, setOf(Color.GREEN)) then
            Effects.ModifyStats(1, 0, t) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "132"
        artist = "Jim Nelson"
        flavorText = "In the wisps that night, the once timid boggart saw all the terrible, bloody things he was capable of. And it was glorious."
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c33871f-0e6a-4616-b484-e79b1945255f.jpg?1783942739"
        ruling(
            "2008-05-01",
            "An effect that changes a permanent's colors overwrites all its old colors unless it specifically says \"in addition to its other colors.\" For example, after Cerulean Wisps resolves, the affected creature will just be blue. It doesn't matter what colors it used to be (even if, for example, it used to be blue and black)."
        )
        ruling(
            "2008-05-01",
            "Changing a permanent's color won't change its text. If you turn Wilt-Leaf Liege blue, it will still affect green creatures and white creatures."
        )
        ruling("2008-05-01", "Colorless is not a color.")
    }
}
