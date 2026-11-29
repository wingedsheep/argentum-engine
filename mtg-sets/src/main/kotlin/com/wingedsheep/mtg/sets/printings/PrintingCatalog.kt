package com.wingedsheep.mtg.sets.printings

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/**
 * Every other paper printing of the implemented cards — Secret Lair drops, promos, showcase and
 * borderless variants, reprints in sets the corpus hasn't authored — read from the bundled
 * Scryfall printing catalog so players can pin their art in the deckbuilder.
 *
 * The hand-authored corpus only knows a card's canonical printing plus the `Printing` rows of the
 * sets we've implemented, so a card's Secret Lair or Judge-promo art had no way in. The catalog
 * fills that gap as data, generated offline by [SyncPrintingCatalogFromDump] (`just
 * sync-printing-catalog`) — no `Printing` rows to author per card.
 *
 * These printings are *supplementary*: the server registers them through
 * `PrintingRegistry.registerSupplementary`, so they are pinnable and listed by the printing picker
 * but never become a card's default art, never feed the deckbuilder's set filter, and never count
 * toward Primordial pools. A hand-authored `Printing` with the same `(setCode, collectorNumber)`
 * always wins.
 *
 * Storage: `printing-catalog.jsonl` (one [CardEntry] per line, sorted by name, so a re-sync diffs
 * card by card) and `printing-catalog-sets.json` (set code → set name, for the picker's headers on
 * sets that have no `MtgSet`). Image URLs are rebuilt from the Scryfall id rather than stored.
 */
object PrintingCatalog {

    const val PRINTINGS_RESOURCE = "printing-catalog.jsonl"
    const val SET_NAMES_RESOURCE = "printing-catalog-sets.json"

    private val json = Json { ignoreUnknownKeys = true }

    /** Every catalog printing, loaded once. Empty when the resource is absent. */
    val printings: List<Printing> by lazy {
        val text = readResource(PRINTINGS_RESOURCE) ?: return@lazy emptyList()
        text.lineSequence()
            .filter { it.isNotBlank() }
            .flatMap { json.decodeFromString(CardEntry.serializer(), it).toPrintings() }
            .toList()
    }

    private val setNames: Map<String, String> by lazy {
        val text = readResource(SET_NAMES_RESOURCE) ?: return@lazy emptyMap()
        json.decodeFromString(MapSerializer(String.serializer(), String.serializer()), text)
    }

    /** Scryfall's name for [setCode] (upper-case, as on [Printing.setCode]), or null if unknown. */
    fun setName(setCode: String): String? = setNames[setCode]

    private fun readResource(name: String): String? =
        PrintingCatalog::class.java.classLoader.getResourceAsStream(name)
            ?.use { it.readBytes().toString(Charsets.UTF_8) }

    /** Scryfall's `normal` image URL for one face (`front` / `back`) of the printing [scryfallId]. */
    fun imageUrl(scryfallId: String, face: String): String =
        "https://cards.scryfall.io/normal/$face/${scryfallId[0]}/${scryfallId[1]}/$scryfallId.jpg"

    const val DEFAULT_BORDER = "black"

    /** One catalog line: a card and every catalog printing of it. */
    @Serializable
    data class CardEntry(
        @SerialName("n") val name: String,
        @SerialName("o") val oracleId: String,
        @SerialName("p") val printings: List<Entry>,
    ) {
        fun toPrintings(): List<Printing> = printings.map { it.toPrinting(name, oracleId) }
    }

    /**
     * One printing. Short keys and omitted defaults keep the catalog compact. [front] / [back]
     * hold a full URL only when it doesn't follow the [imageUrl] pattern; [borderColor] is omitted
     * for the common black border.
     */
    @Serializable
    data class Entry(
        @SerialName("s") val setCode: String,
        @SerialName("c") val collectorNumber: String,
        @SerialName("id") val scryfallId: String,
        @SerialName("a") val artist: String? = null,
        @SerialName("d") val releaseDate: String? = null,
        @SerialName("r") val rarity: Rarity = Rarity.COMMON,
        @SerialName("bk") val hasBackFace: Boolean = false,
        @SerialName("i") val front: String? = null,
        @SerialName("bi") val back: String? = null,
        @SerialName("p") val isPromo: Boolean = false,
        @SerialName("fa") val isFullArt: Boolean = false,
        @SerialName("fe") val frameEffects: List<String> = emptyList(),
        @SerialName("bc") val borderColor: String = DEFAULT_BORDER,
        @SerialName("pn") val printedName: String? = null,
    ) {
        fun toPrinting(name: String, oracleId: String): Printing = Printing(
            oracleId = oracleId,
            name = name,
            setCode = setCode,
            collectorNumber = collectorNumber,
            scryfallId = scryfallId,
            artist = artist,
            imageUri = front ?: imageUrl(scryfallId, "front"),
            backFaceImageUri = back ?: if (hasBackFace) imageUrl(scryfallId, "back") else null,
            releaseDate = releaseDate,
            rarity = rarity,
            isPromo = isPromo,
            isFullArt = isFullArt,
            frameEffects = frameEffects,
            borderColor = borderColor,
            printedName = printedName,
            // Catalog printings are never opened from a booster: boosters read MtgSet.printings.
            inBooster = false,
        )
    }
}
