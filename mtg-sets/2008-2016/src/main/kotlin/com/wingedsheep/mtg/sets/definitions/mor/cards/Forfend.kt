package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Forfend — Morningtide #10
 * {1}{W} · Instant
 *
 * Prevent all damage that would be dealt to creatures this turn.
 *
 * A turn-long prevention shield over every creature (Blinding Fog's first half).
 */
val Forfend = card("Forfend") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent all damage that would be dealt to creatures this turn."

    spell {
        effect = Effects.PreventDamage(toGroup = GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Franz Vohwinkel"
        flavorText = "\"Suddenly there stood a fortress protecting the clachan, its walls hewn of " +
            "valor and mortared with honor.\"\n—*Clachan Tales*"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a410e333-60f2-4e19-ad0f-5259d4feab37.jpg"
    }
}
