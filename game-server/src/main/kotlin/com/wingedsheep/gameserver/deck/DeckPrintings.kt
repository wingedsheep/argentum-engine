package com.wingedsheep.gameserver.deck

import com.wingedsheep.engine.registry.PrintingRegistry
import com.wingedsheep.gameserver.protocol.DeckEntryDTO
import com.wingedsheep.sdk.model.PrintingRef

/**
 * The printings a player picked for their deck, as card name → printing, from lobby submission to
 * game start.
 *
 * Lobbies keep decks as name → count and every deck rule is checked on those names, so the chosen
 * art travels beside the list and is folded into it only when the seat is dealt, as the
 * `Name#SetCode-CollectorNumber` identifiers the game session reads. A name has one printing, the
 * deckbuilder's own model, so a card keeps its art when it is sideboarded in between games.
 */
object DeckPrintings {

    /**
     * Collect the pins of a submission. A printing is art, never a reason to refuse a deck: a
     * reference the registry doesn't know, or that belongs to another card, is dropped and the card
     * plays in its default art.
     */
    fun resolve(
        registry: PrintingRegistry,
        cardEntries: List<DeckEntryDTO>?,
        commander: String? = null,
        commanderPrinting: PrintingRef? = null,
        secondCommander: String? = null,
        secondCommanderPrinting: PrintingRef? = null,
    ): Map<String, PrintingRef> {
        val pins = mutableMapOf<String, PrintingRef>()
        cardEntries?.forEach { entry -> entry.printing?.let { pins.putIfAbsent(entry.name, it) } }
        if (commander != null && commanderPrinting != null) pins[commander] = commanderPrinting
        if (secondCommander != null && secondCommanderPrinting != null) pins[secondCommander] = secondCommanderPrinting
        return known(registry, pins)
    }

    /** [pins] without the references [registry] can't resolve to that very card. */
    fun known(registry: PrintingRegistry, pins: Map<String, PrintingRef>): Map<String, PrintingRef> =
        pins.filter { (name, ref) -> registry.getPrinting(ref)?.name == name }

    /** [deckList] with every pinned name replaced by its printing identifier. */
    fun apply(deckList: Map<String, Int>, pins: Map<String, PrintingRef>): Map<String, Int> {
        if (pins.isEmpty()) return deckList
        val result = mutableMapOf<String, Int>()
        for ((name, count) in deckList) {
            val identifier = pins[name]?.let { "$name#${it.identifier()}" } ?: name
            result.merge(identifier, count, Int::plus)
        }
        return result
    }
}
