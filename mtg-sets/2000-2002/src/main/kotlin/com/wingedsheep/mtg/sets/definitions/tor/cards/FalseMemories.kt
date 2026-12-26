package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * False Memories — Torment #37
 * {1}{U} · Instant
 *
 * Mill seven cards. At the beginning of the next end step, exile seven cards from your graveyard.
 *
 * The exiled cards are any seven in your graveyard as the delayed trigger resolves, not the seven that
 * were milled; with fewer than seven there, all of them (CR 609.3). It is the next end step of any
 * player's turn, and if this is cast during an end step, the following one (CR 603.7b).
 */
val FalseMemories = card("False Memories") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Mill seven cards. At the beginning of the next end step, exile seven cards from your graveyard."

    spell {
        effect = Patterns.Library.mill(7) then Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.Pipeline(descriptionOverride = "Exile seven cards from your graveyard") {
                val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You))
                val chosen = chooseExactly(
                    7,
                    from = graveyard,
                    prompt = "Choose seven cards to exile from your graveyard",
                    selectedLabel = "Exile",
                )
                exile(chosen)
            },
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a45ea90-03af-446e-9df3-ef64e9613f2c.jpg?1783945161"
    }
}
