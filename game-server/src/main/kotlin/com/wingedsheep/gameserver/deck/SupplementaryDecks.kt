package com.wingedsheep.gameserver.deck

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.gameserver.protocol.DeckEntryDTO
import com.wingedsheep.sdk.core.DeckFormat
import com.wingedsheep.sdk.model.CardEntry
import com.wingedsheep.sdk.model.StickerSheets
import kotlinx.serialization.Serializable

/** A constructed seat's auxiliary cards, independent of library and sideboard counts. */
@Serializable
data class SupplementaryDecks(
    val attractions: List<CardEntry> = emptyList(),
    val stickerSheets: List<Int> = emptyList(),
) {
    companion object {
        fun from(entries: List<DeckEntryDTO>, sheets: List<Int>) =
            SupplementaryDecks(entries.map { CardEntry(it.name, it.printing) }, sheets)
    }

    /** CR 718.2a, 123.2a. The chosen printing determines lights, so an invalid pin is a deck error. */
    fun issues(
        registry: CardRegistry,
        ordinaryCards: Collection<String>,
        format: DeckFormat? = null,
        // A scenario starts mid-game, with a partially opened deck and the revealed sheets.
        staged: Boolean = false,
    ): List<DeckValidationIssue> = buildList {
        for (name in ordinaryCards.distinct()) {
            val card = registry.getCard(name.substringBeforeLast('#')) ?: continue
            if (card.metadata.attractionFaces.isNotEmpty()) {
                add(DeckValidationIssue("SUPPLEMENTARY_CARD", "${card.name} belongs in an Attraction deck", name))
            }
        }
        if (!staged && attractions.isNotEmpty() && attractions.size < 10) {
            add(DeckValidationIssue("ATTRACTION_COUNT", "Choose at least ten different Attractions", null))
        }
        val names = mutableSetOf<String>()
        for ((name, printing) in attractions) {
            val card = registry.getCard(name)
            val faces = card?.metadata?.attractionFaces
            when {
                card == null || faces.isNullOrEmpty() || card.name != name ->
                    add(DeckValidationIssue("INVALID_ATTRACTION", "$name is not an available Attraction", name))
                !staged && !names.add(card.name) ->
                    add(DeckValidationIssue("DUPLICATE_ATTRACTION", "Choose only one printing of $name", name))
                printing != null && (!printing.setCode.equals("UNF", true) || printing.collectorNumber !in faces) ->
                    add(DeckValidationIssue("INVALID_PRINTING", "Unknown Attraction printing for $name", name))
                format != null && card.legalFormats.isNotEmpty() && format !in card.legalFormats ->
                    add(DeckValidationIssue("NOT_LEGAL_IN_FORMAT", "$name is not legal in ${format.displayName}", name))
            }
        }
        if (stickerSheets.isNotEmpty()) {
            if (staged && (stickerSheets.size > 3 || stickerSheets.distinct().size != stickerSheets.size)) {
                add(DeckValidationIssue("STICKER_SHEET_COUNT", "Choose up to three distinct revealed sheets", null))
            }
            if (!staged && (stickerSheets.size < 10 || stickerSheets.distinct().size != stickerSheets.size)) {
                add(DeckValidationIssue("STICKER_SHEET_COUNT", "Choose at least ten sticker sheets without duplicates", null))
            }
            if (stickerSheets.any { it !in StickerSheets.all }) {
                add(DeckValidationIssue("UNKNOWN_STICKER_SHEET", "Unknown sticker sheet", null))
            }
        }
    }
}
