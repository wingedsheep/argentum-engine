package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cerulean Wisps
 * {U}
 * Instant
 * Target creature becomes blue until end of turn. Untap that creature.
 * Draw a card.
 */
val CeruleanWisps = card("Cerulean Wisps") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target creature becomes blue until end of turn. Untap that creature.\nDraw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ChangeColor(t, setOf(Color.BLUE)) then
            Effects.Untap(t) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "31"
        artist = "Jim Nelson"
        flavorText = "\"If you see ghostly lights by the river, eat three twigs of marshroot to ward off kelpies.\"\n—Kithkin superstition"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0dca4f46-0aad-484f-b4ea-ed61a4fc1a89.jpg?1783942763"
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
