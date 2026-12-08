package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Lapse of Certainty — Conflux #9 (canonical printing)
 * {2}{W} · Instant
 *
 * Counter target spell. If that spell is countered this way, put it on top of its owner's library
 * instead of into that player's graveyard.
 *
 * A real counter into the library (`CounterDestination.Library`), like Hinder with the top as the
 * only position: an uncounterable spell is untouched.
 */
val LapseOfCertainty = card("Lapse of Certainty") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Counter target spell. If that spell is countered this way, put it on top of its " +
        "owner's library instead of into that player's graveyard."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpellToLibrary(LibraryChoicePosition.Top)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "Anthony Francisco"
        flavorText = "Without a connection of mind and body, magic is just an idea stuck in the head, " +
            "a word on the tip of a tongue."
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec609036-dfbf-47de-9a3a-762aea4196d4.jpg?1783942493"
    }
}
