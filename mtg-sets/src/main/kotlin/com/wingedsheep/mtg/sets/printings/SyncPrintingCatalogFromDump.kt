package com.wingedsheep.mtg.sets.printings

import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.model.PrintingRef
import com.wingedsheep.sdk.model.Rarity
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.DecodeSequenceMode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeToSequence
import java.nio.file.Files
import java.nio.file.Paths
import java.util.zip.GZIPInputStream

/**
 * Offline sync of [PrintingCatalog] from a Scryfall bulk-data dump ("Default Cards" — one row per
 * printing; `.json`, `.jsonl` or either gzipped). Keeps every paper printing of every card the
 * corpus implements that the corpus doesn't already author (canonical printings and `MtgSet`
 * printing rows are skipped — they already carry their own data and always win).
 *
 * Run: `just sync-printing-catalog` (downloads the dump), or
 * `./gradlew :mtg-sets:syncPrintingCatalogFromDump --args="/path/to/default-cards.jsonl.gz"`.
 *
 * Re-run after a batch of new cards so their alternate printings become pickable too; a card the
 * catalog doesn't know yet still has its authored printings.
 */
@OptIn(ExperimentalSerializationApi::class)
fun main(args: Array<String>) {
    val dumpPath = Paths.get(args.firstOrNull() ?: error("Usage: syncPrintingCatalogFromDump <scryfall-default-cards dump>"))
    require(Files.exists(dumpPath)) { "Dump not found: $dumpPath" }
    val outDir = Paths.get("mtg-sets/src/main/resources")

    // The implemented cards' names — the engine's identity (a split card's "A // B", a DFC's front
    // face). Canonical definitions carry no oracle id, so the dump is matched by name.
    val implemented = mutableSetOf<String>()
    val authored = mutableSetOf<PrintingRef>()
    for (set in MtgSetCatalog.all) {
        for (card in set.cards + set.basicLands) {
            implemented += card.name
            // Discovered definitions aren't always stamped with their set code; the set they're
            // listed under is where they're printed.
            card.metadata.collectorNumber?.let { authored += PrintingRef(card.setCode ?: set.code, it).normalized() }
        }
        set.printings.forEach { authored += it.ref.normalized() }
    }
    println("Corpus: ${implemented.size} cards, ${authored.size} authored printings.")

    val parser = Json { ignoreUnknownKeys = true }
    // name → (oracle id, its catalog printings)
    val byName = sortedMapOf<String, Pair<String, MutableList<PrintingCatalog.Entry>>>()
    val setNames = sortedMapOf<String, String>()
    var scanned = 0
    val raw = Files.newInputStream(dumpPath)
    val stream = if (dumpPath.toString().endsWith(".gz")) GZIPInputStream(raw) else raw
    stream.buffered().use { input ->
        for (row in parser.decodeToSequence(input, ScryfallPrintingRow.serializer(), DecodeSequenceMode.AUTO_DETECT)) {
            scanned++
            val oracleId = row.oracleId ?: row.cardFaces.firstOrNull()?.oracleId ?: continue
            val name = row.name.takeIf { it in implemented }
                ?: row.name.substringBefore(" // ").takeIf { it in implemented }
                ?: continue
            if (!row.isPickable()) continue
            val setCode = row.set.uppercase()
            if (PrintingRef(setCode, row.collectorNumber).normalized() in authored) continue
            val entry = row.toEntry(name, setCode) ?: continue
            byName.getOrPut(name) { oracleId to mutableListOf() }.second += entry
            setNames[setCode] = row.setName
        }
    }
    val cards = byName.map { (name, value) ->
        val (oracleId, printings) = value
        PrintingCatalog.CardEntry(
            name = name,
            oracleId = oracleId,
            printings = printings.sortedWith(
                compareBy<PrintingCatalog.Entry> { it.releaseDate ?: "" }
                    .thenBy { it.setCode }
                    .thenBy { it.collectorNumber },
            ),
        )
    }

    val lineJson = Json { encodeDefaults = false; explicitNulls = false }
    Files.writeString(
        outDir.resolve(PrintingCatalog.PRINTINGS_RESOURCE),
        cards.joinToString("\n", postfix = "\n") { lineJson.encodeToString(PrintingCatalog.CardEntry.serializer(), it) },
    )
    Files.writeString(
        outDir.resolve(PrintingCatalog.SET_NAMES_RESOURCE),
        Json { prettyPrint = true; prettyPrintIndent = "  " }
            .encodeToString(MapSerializer(String.serializer(), String.serializer()), setNames) + "\n",
    )
    println("Scanned $scanned printings → ${cards.sumOf { it.printings.size }} catalog printings of " +
        "${cards.size} cards across ${setNames.size} sets.")
}

/** Set codes are compared case-insensitively — the corpus writes them upper-case, Scryfall lower. */
private fun PrintingRef.normalized() = PrintingRef(setCode.uppercase(), collectorNumber)

/** Set types that print card-shaped things that aren't playable printings of the card. */
private val excludedSetTypes = setOf("token", "memorabilia", "minigame", "vanguard")
private val excludedLayouts = setOf("art_series", "token", "double_faced_token", "emblem", "vanguard", "planar", "scheme")

private fun ScryfallPrintingRow.isPickable(): Boolean =
    !digital && "paper" in games && !oversized &&
        setType !in excludedSetTypes && layout !in excludedLayouts &&
        imageStatus != "missing" && imageStatus != "placeholder"

private fun ScryfallPrintingRow.toEntry(name: String, setCode: String): PrintingCatalog.Entry? {
    // Scryfall appends a cache-busting `?<timestamp>`; the bare URL serves the same image, and
    // dropping it lets the catalog rebuild URLs from the id alone.
    val front = (imageUris?.normal ?: cardFaces.firstOrNull()?.imageUris?.normal)?.substringBefore('?') ?: return null
    val back = if (imageUris == null) cardFaces.getOrNull(1)?.imageUris?.normal?.substringBefore('?') else null
    return PrintingCatalog.Entry(
        setCode = setCode,
        collectorNumber = collectorNumber,
        scryfallId = id,
        artist = artist,
        releaseDate = releasedAt,
        rarity = Rarity.entries.firstOrNull { it.name.equals(rarity, ignoreCase = true) } ?: Rarity.SPECIAL,
        hasBackFace = back != null,
        front = front.takeIf { it != PrintingCatalog.imageUrl(id, "front") },
        back = back?.takeIf { it != PrintingCatalog.imageUrl(id, "back") },
        isPromo = promo,
        isFullArt = fullArt,
        frameEffects = frameEffects,
        borderColor = borderColor ?: PrintingCatalog.DEFAULT_BORDER,
        // Only English printed names (Through the Omenpaths-style renames); a Japanese-only
        // printing keeps the oracle name rather than surfacing its localized one.
        printedName = printedName?.takeIf { lang == "en" && it != name && it != this.name },
    )
}

@Serializable
private data class ScryfallImageUris(val normal: String? = null)

@Serializable
private data class ScryfallFace(
    @SerialName("oracle_id") val oracleId: String? = null,
    @SerialName("image_uris") val imageUris: ScryfallImageUris? = null,
)

@Serializable
private data class ScryfallPrintingRow(
    val id: String,
    val name: String,
    val set: String,
    @SerialName("set_name") val setName: String,
    @SerialName("set_type") val setType: String? = null,
    @SerialName("collector_number") val collectorNumber: String,
    @SerialName("oracle_id") val oracleId: String? = null,
    val layout: String? = null,
    val lang: String = "en",
    val artist: String? = null,
    @SerialName("released_at") val releasedAt: String? = null,
    val rarity: String? = null,
    val digital: Boolean = false,
    val oversized: Boolean = false,
    val games: List<String> = emptyList(),
    val promo: Boolean = false,
    @SerialName("full_art") val fullArt: Boolean = false,
    @SerialName("frame_effects") val frameEffects: List<String> = emptyList(),
    @SerialName("border_color") val borderColor: String? = null,
    @SerialName("printed_name") val printedName: String? = null,
    @SerialName("image_status") val imageStatus: String? = null,
    @SerialName("image_uris") val imageUris: ScryfallImageUris? = null,
    @SerialName("card_faces") val cardFaces: List<ScryfallFace> = emptyList(),
)
