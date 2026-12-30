package com.wingedsheep.gameserver.protocol

import com.wingedsheep.gameserver.deck.DeckValidationIssue
import com.wingedsheep.gameserver.deck.DeckValidationResult
import com.wingedsheep.sdk.model.CardEntry
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.PrintingRef

/**
 * Builds an SDK [Deck] from the wire format. Two paths:
 *
 * 1. Rich entries (`cardEntries: List<DeckEntryDTO>`). When non-null/empty this is
 *    authoritative; the legacy [deckList] map is ignored. Per-card [PrintingRef]s pin
 *    specific printings; the engine resolves them at game-init.
 *
 * 2. Legacy flat map (`deckList: Map<String, Int>`). Names + counts only; no per-card
 *    printing pinning. Each `(name, count)` pair fans out to `count` library entries.
 *
 * For commander-shape formats, [commander] names the commander card and
 * [commanderPrinting] optionally pins its printing; a partner pair (CR 702.124) adds
 * `secondCommander` / `secondCommanderPrinting`. The commanders do not appear in the
 * library entries — engine `GameInitializer` puts them in the command zone separately.
 *
 * A [companion] (CR 702.139) names a sideboard card the deck reveals before the game. It is a card
 * outside the game, so it rides on the sideboard: when the submitted sideboard doesn't list it
 * (a Commander deck has no other sideboard, CR 903.5e) one copy is added.
 */
object DeckRequestConverter {

    /** Bound untrusted counts before expanding them to card lists, matching the replay import limit. */
    const val MAX_CARDS = 500

    fun countError(
        deckList: Map<String, Int>,
        sideboard: Map<String, Int> = emptyMap(),
        entries: List<DeckEntryDTO>? = null,
    ): DeckValidationResult? {
        // The validator ignores non-positive quantities. They must not offset the other counts.
        fun size(counts: Map<String, Int>) = counts.values.sumOf { it.coerceAtLeast(0).toLong() }
        val cards = if (entries.isNullOrEmpty()) size(deckList) else entries.size.toLong()
        if (cards + size(sideboard) <= MAX_CARDS) return null
        val error = DeckValidationIssue(
            "TOO_MANY_CARDS", "The deck and sideboard support at most $MAX_CARDS cards together", null,
        )
        return DeckValidationResult(false, cards.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(), listOf(error), emptyList())
    }

    fun toDeck(
        deckList: Map<String, Int>,
        cardEntries: List<DeckEntryDTO>? = null,
        commander: String? = null,
        commanderPrinting: PrintingRef? = null,
        sideboard: Map<String, Int> = emptyMap(),
        secondCommander: String? = null,
        secondCommanderPrinting: PrintingRef? = null,
        companion: String? = null,
        attractions: List<DeckEntryDTO> = emptyList(),
        stickerSheets: List<Int> = emptyList(),
    ): Deck {
        require(countError(deckList, sideboard, cardEntries) == null) { "Deck exceeds the supported size" }
        // Sideboard cards ("outside the game", CR 100.4) are name-only here — wish fetches don't
        // depend on printing, and the engine seeds the SIDEBOARD zone from these names.
        val companionName = companion?.takeIf { it.isNotBlank() }
        val withCompanion = if (companionName == null || (sideboard[companionName] ?: 0) > 0) sideboard
        else sideboard + (companionName to 1)
        val sideboardEntries = withCompanion.flatMap { (name, count) -> List(count.coerceAtLeast(0)) { CardEntry(name) } }
        val rich = cardEntries.takeUnless { it.isNullOrEmpty() }
        val second = secondCommander.takeIf { commander != null }
        val entries = rich?.map { CardEntry(it.name, it.printing) }.orEmpty()
        return Deck(
            cards = if (rich == null) deckList.flatMap { (name, count) -> List(count.coerceAtLeast(0)) { name } }
                else entries.map { it.name },
            cardEntries = entries,
            commander = commander,
            commanderPrinting = commanderPrinting,
            sideboard = sideboardEntries,
            secondCommander = second,
            secondCommanderPrinting = secondCommanderPrinting.takeIf { second != null },
            companion = companionName,
            attractions = attractions.map { CardEntry(it.name, it.printing) },
            stickerSheets = stickerSheets,
        )
    }

    /**
     * A commander-shaped submission in the wire convention — [deckList] counts each commander once,
     * the way the deck picker emits the merged deck — turned into a [Deck] whose library excludes
     * the commanders (the engine's and the validator's convention).
     */
    fun toCommanderDeck(
        deckList: Map<String, Int>,
        commander: String,
        secondCommander: String? = null,
        sideboard: Map<String, Int> = emptyMap(),
        companion: String? = null,
        attractions: List<DeckEntryDTO> = emptyList(),
        stickerSheets: List<Int> = emptyList(),
    ): Deck = toDeck(
        deckList = stripCommanders(deckList, listOfNotNull(commander, secondCommander)),
        commander = commander,
        sideboard = sideboard,
        secondCommander = secondCommander,
        companion = companion,
        attractions = attractions,
        stickerSheets = stickerSheets,
    )

    /**
     * Subtract one copy of each of [commanders] from [deckList]. The wire format and lobby state
     * keep the commanders counted in the deck list; the engine's `Deck.cards` excludes them.
     * Mirrors the web client's `stripCommanderFromCards`. Idempotent for a commander that isn't
     * present.
     */
    fun stripCommanders(deckList: Map<String, Int>, commanders: List<String>): Map<String, Int> {
        if (commanders.none { it in deckList }) return deckList
        val next = deckList.toMutableMap()
        for (commander in commanders) {
            val current = next[commander] ?: continue
            if (current <= 1) next.remove(commander) else next[commander] = current - 1
        }
        return next
    }

    /**
     * Inverse of [stripCommanders]: put each of [commanders] back that [deckList] doesn't list. A
     * game without Commander rules has no command zone to hold them, so there they are ordinary
     * cards of the deck.
     */
    fun mergeCommanders(deckList: Map<String, Int>, commanders: List<String>): Map<String, Int> =
        deckList + commanders.filterNot { (deckList[it] ?: 0) > 0 }.associateWith { 1 }
}
