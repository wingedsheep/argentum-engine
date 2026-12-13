package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Scout's Warning
 * {W}
 * Instant
 *
 * The next creature card you play this turn can be played as though it had flash.
 * Draw a card.
 *
 * "Play", not "cast": a land creature (Dryad Arbor) counts too, on your own turn with a land play
 * left. The first creature card you cast or play spends the permission, even at a time you could
 * have played it anyway; suspending one uses the permission without spending it.
 */
val ScoutsWarning = card("Scout's Warning") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "The next creature card you play this turn can be played as though it had flash.\nDraw a card."

    spell {
        effect = Effects.GrantFlashToNextCardPlayed(GameObjectFilter.Creature) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "\"There is no tactic I enjoy more than ambushing the ambushers.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6639e3d-b0c4-4c08-83d5-f3fc58fac9b2.jpg?1783943127"
    }
}
