package com.wingedsheep.ai.draftsim

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyProfile
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import org.slf4j.LoggerFactory
import java.text.Normalizer
import java.util.concurrent.ConcurrentHashMap

private val logger = LoggerFactory.getLogger(DraftsimData::class.java)

/** One archetype tag on a card: `{archetype, role}` where role ∈ enabler|payoff|member. */
@Serializable
data class DraftsimArchetypeTag(val archetype: String, val role: String)

/** Per-card archetype record (`iA()` output): tags + fixing colors + splashable flag. */
@Serializable
data class DraftsimArchetypeRecord(
    val archetypes: List<DraftsimArchetypeTag> = emptyList(),
    val fixing: List<String> = emptyList(),
    val splashable: Boolean = false,
)

/**
 * The three lookup tables the scorer/builder consume for a pool, already joined and keyed.
 *
 *  - [ratings]: `nameKey → rating` (0–5). Empty for sets we have no file for — the scorer then
 *    falls back to the rarity ladder (`SPEC_scoring.md` §3 `ratingFallback`/`ratingOrDefault`).
 *  - [removal]: lowercased card names curated as removal (plus split front-face aliases). Membership
 *    is tested with `card.name.lowercase()` — a plain lowercase, **not** [nameKey] (bundle quirk).
 *  - [archetypes]: `nameKey → record`. Non-empty only for the sets whose upstream table ships
 *    archetype columns — whichever files exist under `draftai/archetypes/`, since the set of tagged
 *    sets moves with every data refresh; drives the `jm` path.
 *  - [axes]: `nameKey → structural synergy reading` ([SynergyAxes]), filled by [withSynergyAxes]
 *    from the pool's card definitions rather than loaded from a file. Empty means synergy-off: every
 *    score matches the ported bundle exactly.
 */
data class DraftsimSetTables(
    val ratings: Map<String, Double>,
    val removal: Set<String>,
    val archetypes: Map<String, DraftsimArchetypeRecord>,
    val axes: Map<String, SynergyProfile> = emptyMap(),
)

/**
 * Loads and joins the vendored Draftsim tables (`ai/src/main/resources/draftai/`). Tables are
 * loaded once per set and cached; a multi-set pool (Chaos/Commander mixing several sets) gets the
 * union of all its sets' tables.
 *
 * Ported pieces: `gt` (nameKey), the removal resolver `j$`/`WU` (lowercase + split-card alias +
 * `_overrides.json` merge), and the ratings/archetype loaders (`oA`/`iA`).
 *
 * **Provenance.** Most tables are vendored from the Draftsim bundle, but not all of them are:
 * Draftsim's simulator never covered the pre-2004 sets or original Dominaria, so `ATQ`, `SCG`,
 * `LGN`, `POR`, `DOM`, `MRD`, `DST`, `5DN`, `ONS`, `JUD`, `TOR`, `INV`, `PLS`, `APC` and `ODY` are **first-party**, hand-curated on the same 0–5
 * scale. So are `CNS`, `CN2`, `BBD`, `MH1`, `MH2`, `KHM`, `ZNR`, `M21`, `ELD`, `LRW`, `GPT`, `RAV`, `CHK`, `JMP`, `J22`, `LEA`, `LEB`, `LEG`, `ARN`, `DRK`,
 * `FEM`, `PTK`, `P02`, `S99`, `RIX`, `HOU`, `XLN`, `AKH`, `KLD`, `AER`, `EMN`, `SOI`, `OGW`, `BFZ`, `ORI`, `FRF`, `DTK`, `M15`, `JOU`, `THS`, `DGM`, `M14`, `GTC`, `M13`, `RTR`, `DKA`, `ISD`, `M12`, `NPH`, `MBS`, `SOM`, `M11`, `ROE`, `ZEN`, `M10`, `ARB`, `CON`, `ALA`, `EVE`, `SHM`, `MOR`, `8ED`, `10E`, `PLC`, `FUT`, `TSP`, `CSP`, `DIS`, `MMQ`, `PCY`, `UDS`, `NEM`, `ULG`, `USG`, `EXO`, `STH`, `TMP`, `WTH`, `VIS`, `MIR`, `ALL`, `HML` and `ICE`, which the vendored bundle
 * doesn't ship (`LEA`/`LEB` are almost entirely carried from `30A`), and `STX`, `MAT` and the Commander, duel-deck
 * and treasure-chest products `PIP`, `BLC`, `NCC`, `NEC`, `C15`, `C17`, `CMD`, `DDQ` and `PZ2`. Those
 * last nine aren't drafted; they rate only the cards our registry implements, on the same limited scale,
 * so the constructed and Commander deck generators get a card-quality prior. In every first-party table a card already
 * rated in some other set's table carries that value, and the rest were rated for their own limited
 * environment against the vendored sets' distributions (median ≈2.2–2.6, bombs ≥3.9, unplayables
 * ≈0.7–1.0), because the scorer's cutoffs (`QJ = 2`, `BOMB = 3.9`) are absolute rather than
 * per-set. `BIG` is an extension set whose 30 cards are copied from `OTJ.json`, where the bundle
 * already rated them. Their format is identical and nothing reads the difference; the distinction
 * matters only when judging how much to trust a number, and when refreshing from upstream — a data
 * refresh must not clobber them. When the bundle starts covering a first-party set, its vendored
 * table replaces ours (as `FRA`'s did).
 *
 * The vendored tables are regenerated from Draftsim's live bundle by `just draftsim-refresh`
 * (`scripts/draftsim/`), which never writes the first-party files above, `archetypes/FDN.json`, or
 * the hand-maintained `removal/_overrides.json`.
 */
object DraftsimData {

    private val json = Json { ignoreUnknownKeys = true }

    private val perSet = ConcurrentHashMap<String, DraftsimSetTables>()
    private val mergedByKey = ConcurrentHashMap<String, DraftsimSetTables>()

    /**
     * `nameKey(name)` (`gt`): substring before `//`, NFD-normalize, strip combining diacritics
     * (U+0300–U+036F), `_`→space, trim, lowercase. Every ratings/archetype lookup uses this.
     */
    fun nameKey(name: String): String {
        val front = name.substringBefore("//")
        val nfd = Normalizer.normalize(front, Normalizer.Form.NFD)
        val noDiacritics = nfd.replace(DIACRITICS, "")
        return noDiacritics.replace('_', ' ').trim().lowercase()
    }

    /**
     * Every set code we ship a ratings table for, from `/draftai/ratings/_manifest.json`.
     *
     * Cube tables (the `_cube.json` files) are deliberately absent from the manifest: they rate cards for a
     * powered cube, not for a set's limited environment, so merging them into a general card-quality
     * prior would price a Moxen-adjacent card as if every deck could cast it. They stay loadable by
     * explicit [tablesFor] call, they are just not part of "all sets".
     */
    fun ratedSetCodes(): List<String> = manifest

    private val manifest: List<String> by lazy {
        val text = readResource("/draftai/ratings/_manifest.json") ?: return@lazy emptyList()
        json.decodeFromString<List<String>>(text)
    }

    /** Joined tables for a pool spanning [setCodes]. Order-independent; cached by the set of codes. */
    fun tablesFor(setCodes: List<String>): DraftsimSetTables {
        val codes = setCodes.map { it.uppercase() }.filter { it.isNotBlank() }.toSortedSet()
        if (codes.isEmpty()) return EMPTY
        val cacheKey = codes.joinToString(",")
        return mergedByKey.getOrPut(cacheKey) {
            if (codes.size == 1) loadSet(codes.first()) else mergeSets(codes.map { loadSet(it) })
        }
    }

    private fun mergeSets(tables: List<DraftsimSetTables>): DraftsimSetTables {
        // First-set-wins for ratings/archetypes (sorted order ⇒ deterministic); removal is a union.
        val ratings = LinkedHashMap<String, Double>()
        val archetypes = LinkedHashMap<String, DraftsimArchetypeRecord>()
        val removal = LinkedHashSet<String>()
        for (t in tables) {
            t.ratings.forEach { (k, v) -> ratings.putIfAbsent(k, v) }
            t.archetypes.forEach { (k, v) -> archetypes.putIfAbsent(k, v) }
            removal += t.removal
        }
        return DraftsimSetTables(ratings, removal, archetypes)
    }

    private fun loadSet(code: String): DraftsimSetTables = perSet.getOrPut(code) {
        val tables = DraftsimSetTables(
            ratings = loadRatings(code),
            removal = loadRemoval(code),
            archetypes = loadArchetypes(code),
        )
        // A set with no ratings file means we never shipped a table for this code (typically a
        // misspelled/unsupported set). The scorer still works via the rarity-ladder fallback, but
        // every card is then rated off rarity alone with no removal/archetype awareness — warn so a
        // typo'd set code isn't mistaken for "this set legitimately has no data".
        if (tables.ratings.isEmpty()) {
            logger.warn("Draftsim: no ratings table for set '{}' — scoring falls back to the rarity ladder", code)
        }
        tables
    }

    private fun loadRatings(code: String): Map<String, Double> {
        val text = readResource("/draftai/ratings/$code.json") ?: return emptyMap()
        // Keys are already in nameKey form; re-key defensively so any stray "//" name still resolves.
        val ratings = json.decodeFromString<Map<String, Double>>(text)
            .mapKeys { (k, _) -> nameKey(k) }
        return if (code == "UNF") unfinityAliases(ratings) else ratings
    }

    /**
     * Draftsim splits Attraction light patterns into lettered printings, uses a wider blank
     * for sticker names, and omits the quotation marks on "Lifetime" Pass Holder. Keep the
     * vendored keys and supply the Oracle names too. The digital Goblin uses its paper rating.
     */
    private fun unfinityAliases(ratings: Map<String, Double>): Map<String, Double> = buildMap {
        putAll(ratings)
        val printing = Regex(" [a-f]$")
        val blank = Regex(" {8,}")
        for ((name, rating) in ratings) {
            if (blank.containsMatchIn(name)) putIfAbsent(nameKey(name.replace(blank, " _____ ")), rating)
        }
        ratings.filterKeys { printing.containsMatchIn(it) }
            .entries.groupBy({ it.key.replace(printing, "") }, { it.value })
            .forEach { (name, variants) -> putIfAbsent(name, variants.average()) }
        ratings["lifetime pass holder"]?.let { putIfAbsent("\"lifetime\" pass holder", it) }
        ratings["goblin"]?.let { putIfAbsent("\"name sticker\" goblin", it) }
    }

    private fun loadArchetypes(code: String): Map<String, DraftsimArchetypeRecord> {
        val text = readResource("/draftai/archetypes/$code.json") ?: return emptyMap()
        return json.decodeFromString<Map<String, DraftsimArchetypeRecord>>(text)
            .mapKeys { (k, _) -> nameKey(k) }
    }

    private fun loadRemoval(code: String): Set<String> {
        val out = LinkedHashSet<String>()
        readResource("/draftai/removal/$code.json")?.let { text ->
            json.decodeFromString<Map<String, List<String>>>(text).keys.forEach { addRemovalName(out, it) }
        }
        overridesFor(code).forEach { addRemovalName(out, it) }
        return out
    }

    /** `WU`: lowercase the name; also alias the front face of a `"A // B"` split card. */
    private fun addRemovalName(out: MutableSet<String>, name: String) {
        out += name.lowercase()
        if ("//" in name) out += name.substringBefore("//").trim().lowercase()
    }

    /** Raw override card names for a set, from `removal/_overrides.json` (`P$`/`cB`). */
    private fun overridesFor(code: String): List<String> = overrides[code].orEmpty()

    private val overrides: Map<String, List<String>> by lazy {
        val text = readResource("/draftai/removal/_overrides.json") ?: return@lazy emptyMap()
        val root: JsonObject = json.parseToJsonElement(text).jsonObject
        root.entries
            .filter { it.key != "_comment" && it.value is JsonObject }
            .associate { (set, value) -> set.uppercase() to value.jsonObject.keys.toList() }
    }

    private fun readResource(path: String): String? =
        DraftsimData::class.java.getResourceAsStream(path)?.bufferedReader()?.use { it.readText() }

    private val DIACRITICS = Regex("[\\u0300-\\u036F]")
    private val EMPTY = DraftsimSetTables(emptyMap(), emptySet(), emptyMap())
}
