package com.wingedsheep.gameserver.controller

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.registry.PrintingRegistry
import com.wingedsheep.gameserver.deck.PrimordialCardPool
import com.wingedsheep.sdk.core.DeckFormat
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.search.ParseError
import com.wingedsheep.search.SearchCard
import com.wingedsheep.search.SearchService
import com.wingedsheep.search.SearchView
import com.wingedsheep.search.Span
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CommanderEligibility
import com.wingedsheep.sdk.model.CompanionEligibility
import com.wingedsheep.sdk.model.PrintingRef
import org.springframework.http.CacheControl
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import tools.jackson.databind.json.JsonMapper
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.HexFormat
import java.util.zip.GZIPOutputStream

/**
 * Card catalog endpoints. Split out of [DecksController] so the URL hierarchy
 * matches the resource: a card list is not "a sub-resource of decks", it's its
 * own thing that the deckbuilder, the lobby picker, future tooling, and the
 * search endpoint all read from.
 *
 * - `GET /api/cards`         — metadata for every implemented card.
 * - `GET /api/cards/search`  — Scryfall-style query language over the catalog.
 *
 * The deckbuilder loads the full catalog once and filters it in the browser with
 * the same `:mtg-search` code compiled to JavaScript, so a query means the same
 * thing here and there. The search endpoint serves non-browser consumers (CLI,
 * tests, future mobile).
 */
@RestController
@RequestMapping("/api/cards")
class CardsController(
    private val cardRegistry: CardRegistry,
    private val printingRegistry: PrintingRegistry,
    private val primordialCardPool: PrimordialCardPool = PrimordialCardPool(printingRegistry),
    private val jsonMapper: JsonMapper = JacksonJsonHttpMessageConverter().mapper,
) {

    /**
     * The catalog as compressed JSON. It is tens of megabytes before compression and the registry is
     * fixed once the server is up, so it is built once rather than on every page load.
     */
    private val compressedCatalog: ByteArray by lazy {
        ByteArrayOutputStream().also { out ->
            GZIPOutputStream(out).use { jsonMapper.writeValue(it, getCards()) }
        }.toByteArray()
    }

    /** Weak, because it names the catalog's content whichever encoding a client is sent. */
    private val catalogETag: String by lazy {
        val digest = MessageDigest.getInstance("SHA-256").digest(compressedCatalog)
        "W/\"${HexFormat.of().formatHex(digest, 0, 16)}\""
    }

    /**
     * Browsers keep the catalog but check it each time (`no-cache`): an unchanged one costs an empty
     * 304, and a deploy that adds cards is picked up at once. Spring answers `If-None-Match` itself.
     */
    @GetMapping
    fun catalog(
        @RequestHeader(HttpHeaders.ACCEPT_ENCODING, required = false) acceptEncoding: String?,
    ): ResponseEntity<Any> {
        val response = ResponseEntity.ok()
            .eTag(catalogETag)
            .cacheControl(CacheControl.noCache())
            .varyBy(HttpHeaders.ACCEPT_ENCODING)
            .contentType(MediaType.APPLICATION_JSON)
        if (acceptEncoding?.contains("gzip") != true) return response.body(getCards())
        return response.header(HttpHeaders.CONTENT_ENCODING, "gzip").body(compressedCatalog)
    }

    fun getCards(): List<CardSummaryDTO> =
        cardRegistry.primaryCards()
            .filter { it.name !in TOKEN_NAMES }
            .map { it.toSummary() }
            .sortedBy { it.name }
            .toList()

    /**
     * Scryfall-flavoured search. Returns the catalog filtered by [q] plus any
     * parse errors with character spans so callers can highlight the offending
     * region of the original query. An empty / blank query returns the full
     * catalog with no errors — same shape, never special-cased.
     */
    @GetMapping("/search")
    fun search(@RequestParam(name = "q", required = false, defaultValue = "") q: String): SearchResponse {
        val all = getCards()
        val result = SearchService.parse(q)
        val cards = all.filter(result.predicate)
        return SearchResponse(
            cards = cards,
            errors = result.errors.map { it.toDto() },
        )
    }

    data class SearchResponse(
        val cards: List<CardSummaryDTO>,
        val errors: List<SearchErrorDTO>,
    )

    data class SearchErrorDTO(
        val message: String,
        val span: SpanDTO,
        val suggestion: String?,
    )

    data class SpanDTO(val start: Int, val end: Int)

    private fun ParseError.toDto(): SearchErrorDTO =
        SearchErrorDTO(message, SpanDTO(span.start, span.end), suggestion)

    private fun Span.toDto(): SpanDTO = SpanDTO(start, end)

    /**
     * The flat card projection returned by every catalog endpoint and consumed
     * by the deckbuilder. Implements [SearchCard] so [SearchService] can run
     * directly against the same DTOs we serialise to clients — no extra
     * mapping step on the search hot path.
     */
    data class CardSummaryDTO(
        override val name: String,
        override val manaCost: String,
        override val cmc: Int,
        override val colors: List<String>,
        override val colorIdentity: List<String>,
        override val cardTypes: List<String>,
        override val supertypes: List<String>,
        override val subtypes: List<String>,
        override val basicLand: Boolean,
        override val rarity: String,
        override val setCode: String?,
        override val collectorNumber: String?,
        override val oracleText: String? = null,
        override val power: String? = null,
        override val toughness: String? = null,
        /** Printed starting loyalty of a planeswalker. Drives `loy:`. */
        override val loyalty: String? = null,
        val imageUri: String? = null,
        override val keywords: List<String> = emptyList(),
        override val legalFormats: List<String> = emptyList(),
        // Kotlin generates a getter named `isDoubleFaced()` (no `get` prefix) for `Boolean` props
        // beginning with `is`. Jackson then serialises that as JSON `doubleFaced`, dropping the
        // `is`. The deckbuilder reads `card.isDoubleFaced`, so without this annotation the F-flip
        // hint never triggers because the field is missing under the expected name.
        @get:JsonProperty("isDoubleFaced")
        override val isDoubleFaced: Boolean = false,
        override val backFaceName: String? = null,
        val backFaceImageUri: String? = null,
        /**
         * The card's printed layout (e.g. `NORMAL`, `SPLIT`, `ADVENTURE`). Lets the deckbuilder
         * render split cards (Pain // Suffering, Rooms like Unholy Annex // Ritual Chamber) rotated
         * to landscape in the hover preview, since their single catalog image is printed sideways.
         */
        val layout: String = "NORMAL",
        /**
         * True when the card's front is printed sideways and the hover preview rotates it 90°:
         * split layouts and battles (CR 310). Straight from [CardDefinition.isLandscapePrint];
         * [layout] alone can't say it, since a battle's layout is `TRANSFORM`. Its back face is
         * always portrait, so a flipped preview never rotates.
         */
        @get:JsonProperty("isLandscape")
        val isLandscape: Boolean = false,
        /**
         * The printing the catalog grid renders by default. Lets the deckbuilder picker
         * highlight the row that matches the catalog thumbnail without re-deriving it from
         * `setCode + collectorNumber` on the client. Null only for cards missing both
         * `setCode` and `metadata.collectorNumber`.
         */
        val defaultPrinting: PrintingRef? = null,
        /**
         * Every set this card has a registered printing in (canonical + reprints). Drives
         * the `s:`/`set:` search matcher so a reprint surfaces under its new set code even
         * though its [setCode] still points at the original printing's set.
         */
        override val printingSetCodes: List<String> = emptyList(),
        /**
         * Printings whose printed name differs from the oracle [name] (Through the Omenpaths).
         * Feeds the name matcher via [printedNames], and carries each printing's ref + art so
         * the deckbuilder can show the printing a search matched by its printed name.
         */
        val printedNamePrintings: List<PrintedNamePrintingDTO> = emptyList(),
        /**
         * True when this card can be a commander on its own ([CommanderEligibility.isLegalCommander],
         * CR 903.3). The deckbuilder offers its crown from this rather than guessing from the type
         * line — a planeswalker only qualifies when it says it can be your commander.
         */
        val canBeCommander: Boolean = false,
        /**
         * The partner abilities this card has (CR 702.124), as their printed names — "Partner",
         * "Partner—Friends forever", "Partner with [name]", "Choose a Background",
         * "Doctor's companion". Non-empty means the deckbuilder may offer a second commander
         * beside it; whether a given pair is legal is the deck validator's call.
         */
        val partnerAbilities: List<String> = emptyList(),
        /**
         * How this commander loosens the color identity rule, or null when it doesn't: "CHOOSE_COLOR"
         * (it takes one more color) or "RELAXED" (it lets in some cards outside its colors). The builder
         * stops hiding or marking cards by identity where it can't tell; the deck validator decides.
         */
        val commanderIdentityException: String? = null,
        /**
         * The card's companion condition (CR 702.139) as it reads after "Companion — ", or null when
         * it has none. Non-null means the deckbuilder may offer to make it the deck's companion;
         * whether the deck meets the condition is the deck validator's call.
         */
        val companionCondition: String? = null,
    ) : SearchCard {
        @get:JsonIgnore
        override val printedNames: List<String> get() = printedNamePrintings.map { it.name }

        /** The matchers' working copy of the fields above; the browser builds its own. */
        @get:JsonIgnore
        override val view: SearchView get() = SearchView(this)
    }

    data class PrintedNamePrintingDTO(
        val name: String,
        val setCode: String,
        val collectorNumber: String,
        val imageUri: String?,
        val backFaceImageUri: String?,
    )

    private fun CardDefinition.toSummary(): CardSummaryDTO {
        // Prefer the most-recent printing's art and picker target so reprints (e.g. EOE/KTK)
        // surface their newest frame in the catalog grid. The `s:` filter on the frontend
        // still overrides this via setPrintingOverride when the user pins a specific set.
        val latest = printingRegistry.defaultPrinting(name)
        val latestRef = latest?.let { PrintingRef(it.setCode, it.collectorNumber) }
        return CardSummaryDTO(
            name = name,
            manaCost = printedManaCost,
            cmc = cmc,
            colors = colors.map { it.name },
            colorIdentity = colorIdentity.map { it.name },
            cardTypes = typeLine.cardTypes.map { it.name },
            supertypes = typeLine.supertypes.map { it.name },
            subtypes = typeLine.subtypes.map { it.toString() },
            basicLand = typeLine.isBasicLand,
            rarity = metadata.rarity.name,
            setCode = setCode,
            collectorNumber = metadata.collectorNumber,
            oracleText = oracleText.takeIf { it.isNotBlank() },
            // `description` is the printed form ("2", "*", "*+1"); `toString()` on these data
            // classes is "Fixed(value=2)", which no numeric search could read.
            power = creatureStats?.power?.description,
            toughness = creatureStats?.toughness?.description,
            loyalty = if (loyaltyIsX) "X" else startingLoyalty?.toString(),
            imageUri = latest?.imageUri ?: metadata.imageUri,
            keywords = keywords.map { it.name }.sorted(),
            // Primordial has no Scryfall legality: a card is in when some legal block or set prints it.
            legalFormats = (legalFormats.map { it.name } +
                listOfNotNull(DeckFormat.PRIMORDIAL.name.takeIf { primordialCardPool.isLegal(name) }))
                .distinct().sorted(),
            isDoubleFaced = isDoubleFaced,
            backFaceName = backFace?.name ?: flipSide?.name,
            backFaceImageUri = latest?.backFaceImageUri ?: backFace?.metadata?.imageUri,
            layout = layout.name,
            isLandscape = isLandscapePrint,
            defaultPrinting = latestRef ?: defaultPrintingRef,
            printingSetCodes = printingRegistry.printingsOf(name)
                .map { it.setCode }
                .distinct(),
            printedNamePrintings = printingRegistry.printingsOf(name).mapNotNull { p ->
                p.printedName?.let {
                    PrintedNamePrintingDTO(it, p.setCode, p.collectorNumber, p.imageUri, p.backFaceImageUri)
                }
            },
            canBeCommander = CommanderEligibility.isLegalCommander(this),
            partnerAbilities = CommanderEligibility.partnerKinds(this).map { it.description },
            commanderIdentityException = CommanderEligibility.identityException(this),
            companionCondition = CompanionEligibility.conditionText(this),
        )
    }

    companion object {
        // Predefined tokens are registered in the CardRegistry so the engine can resolve
        // token abilities by name (e.g., a created Treasure → its mana ability), but they
        // are not real cards and must not appear in the deckbuilder catalog.
        private val TOKEN_NAMES: Set<String> =
            PredefinedTokens.allTokens.flatMap { listOfNotNull(it.name, it.backFace?.name) }.toSet()
    }
}
