package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Dramatic Entrance — Shadowmoor #111
 * {3}{G}{G} · Instant
 *
 * You may put a green creature card from your hand onto the battlefield.
 *
 * Canonical printing: Shadowmoor, the card's first printing.
 *
 * Norwood Priestess's effect as an instant: `Patterns.Hand.putFromHand` with a `ChooseUpTo(1)`
 * selection is the "you may" — choosing nothing, or having no green creature card in hand, simply
 * resolves with no effect. The creature is put onto the battlefield, not cast.
 */
val DramaticEntrance = card("Dramatic Entrance") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "You may put a green creature card from your hand onto the battlefield."

    spell {
        effect = Patterns.Hand.putFromHand(
            filter = GameObjectFilter.Creature.withColor(Color.GREEN),
            count = 1,
            prompt = "Put a green creature card onto the battlefield?",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111"
        artist = "Mike Dringenberg"
        flavorText = "Some things aren't worth waiting for."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/4562a300-8777-4a47-8650-8a2bc2678def.jpg?1783942744"
    }
}
