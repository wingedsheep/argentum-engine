package com.wingedsheep.gameserver.protocol

import com.wingedsheep.sdk.model.PrintingRef
import kotlinx.serialization.Serializable

/**
 * Wire-format entry for a single deck slot, optionally pinned to a specific printing.
 *
 * Decks travel between client and server as either a flat `deckList: Map<String, Int>`
 * (name + count) or as `cardEntries: List<DeckEntryDTO>` (one row per card, optional
 * [PrintingRef]). Deck validation requests read the entries over the flat map. Lobby and game
 * submissions deal the flat map and take only each card's art from the entries (see
 * `DeckPrintings`). When [printing] is null the card shows its default printing.
 */
@Serializable
data class DeckEntryDTO(
    val name: String,
    val printing: PrintingRef? = null,
)
