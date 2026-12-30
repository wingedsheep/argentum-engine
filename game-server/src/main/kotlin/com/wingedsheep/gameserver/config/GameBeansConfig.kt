package com.wingedsheep.gameserver.config

import com.wingedsheep.ai.engine.SealedDeckGenerator
import com.wingedsheep.ai.engine.deck.CommanderDeckGenerator
import com.wingedsheep.ai.engine.deck.ConstructedDeckGenerator
import com.wingedsheep.ai.engine.deck.RandomDeckGenerator
import com.wingedsheep.engine.limited.BoosterGenerator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.registry.PrintingRegistry
import com.wingedsheep.engine.registry.TokenArtRegistry
import com.wingedsheep.gameserver.coverage.SetCoverageService
import com.wingedsheep.gameserver.deck.PrimordialCardPool
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.mtg.sets.printings.PrintingCatalog
import com.wingedsheep.mtg.sets.basicLandsFallback
import com.wingedsheep.mtg.sets.definitions.custom.JustOneGlassToken
import com.wingedsheep.mtg.sets.definitions.custom.SekshaasEarlySleeper
import com.wingedsheep.mtg.sets.definitions.por.PortalSet
import com.wingedsheep.mtg.sets.legality.LegalityData
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class GameBeansConfig(
    private val gameProperties: GameProperties,
) {

    private fun activeSets(): List<MtgSet> =
        MtgSetCatalog.all.filter { gameProperties.sets.isEnabled(it.code) }

    @Bean
    fun activeMtgSets(): List<MtgSet> = activeSets()

    @Bean
    fun cardRegistry(): CardRegistry = CardRegistry().apply {
        register(PredefinedTokens.allTokens)
        // Register every catalogued set so the standalone deckbuilder can browse and validate
        // cards from all sets, even those gated out of sealed/draft via game.sets.disabled-by-default.
        // Booster/sealed/draft generation still respects the active-set filter via boosterGenerator.
        for (set in MtgSetCatalog.all) {
            // A set that contributes nothing has almost always shipped hollow because its
            // CARDS_PACKAGE constant has a typo — discovery scans the wrong package and silently
            // returns empty. Turn that worst-case silent failure into a named, immediate error.
            // (All-reprint sets like Eighth Edition legitimately have no own `cards`, so reprints
            // and basic lands count too.)
            check(
                set.cards.isNotEmpty() || set.printings.isNotEmpty() || set.basicLands.isNotEmpty(),
            ) {
                "Set ${set.code} (${set.displayName}) loaded no cards, printings, or basic lands — " +
                    "typo in its CARDS_PACKAGE?"
            }
            register(set.cards.stamp(set).withLegalities())
            register(set.basicLands.withLegalities())
            set.basicLandsFallback?.let { register(it.basicLands.withLegalities()) }
        }
        // Easter egg card — injected into Rick's deck at game start
        register(LegalityData.stamp(SekshaasEarlySleeper))
        register(LegalityData.stamp(JustOneGlassToken))
        // Momir Basic Vanguard avatar — placed in the command zone when the format is active.
        register(LegalityData.stamp(com.wingedsheep.mtg.sets.definitions.custom.MomirVigSimicVisionary))
    }

    /**
     * Per-printing index. Populated in three passes:
     *
     * 1. Synthesised defaults from every registered card — one printing row per
     *    `CardDefinition` derived from its `setCode` + `metadata.collectorNumber`.
     *    This covers the canonical printing of every card.
     * 2. Explicit reprint rows contributed by each [MtgSet] via `MtgSet.printings`.
     *    Reprints overwrite synthesised entries with the same `(setCode, collectorNumber)`
     *    so a hand-curated reprint always wins over auto-derivation.
     * 3. The Scryfall [PrintingCatalog] — every other paper printing of a registered card
     *    (Secret Lair, promos, showcase/borderless, unauthored sets), registered as
     *    *supplementary*: pinnable from the printing picker, but never a card's default art.
     */
    @Bean
    fun printingRegistry(cardRegistry: CardRegistry): PrintingRegistry = PrintingRegistry().apply {
        for (name in cardRegistry.allCardNames()) {
            cardRegistry.getCardsByName(name).forEach(::registerSynthesizedDefault)
        }
        for (set in MtgSetCatalog.all) {
            register(set.printings)
        }
        registerSupplementary(PrintingCatalog.printings.filter { cardRegistry.getCard(it.name) != null })
    }

    /** Primordial's per-pool printing index, shared by the deck validator and the card catalog. */
    @Bean
    fun primordialCardPool(printingRegistry: PrintingRegistry): PrimordialCardPool = PrimordialCardPool(printingRegistry)

    /**
     * Per-set token art. A token has no `CardDefinition` and no `Printing` row, so this is the
     * only place its art can be keyed to a set; the token executors consult it so a token shows
     * the art of the set the card that created it was printed in.
     */
    @Bean
    fun tokenArtRegistry(): TokenArtRegistry = TokenArtRegistry().apply {
        for (set in MtgSetCatalog.all) {
            register(set.code, TokenArtData.forSet(set), set.cards.map { it.name })
        }
    }

    @Bean
    fun boosterGenerator(
        cardRegistry: CardRegistry,
        setCoverageService: SetCoverageService,
    ): BoosterGenerator = BoosterGenerator(
        // Secret Lair's completion pool only contains rare and mythic exclusives.
        // It cannot make boosters, even with partial sets enabled.
        // Sets that aren't `sealedSupported` (or are flagged incomplete) ride along as "partial":
        // clients hide them behind a default-off toggle, but a host can still pick them. An empty
        // pool can't produce a booster, so those are the only sets excluded here — and an
        // all-reprint set's pool is resolved from its printings (see [boosterCardPool]) so it
        // isn't wrongly treated as empty.
        activeSets()
            .filterNot { it.code == "SLD" }
            .mapNotNull { set ->
                val limitedNames = setCoverageService.limitedCardNames(set.code)
                val pool = set.boosterCardPool(cardRegistry, limitedNames)
                val allExtras = if (limitedNames == null) emptyList() else {
                    set.boosterCardPool(cardRegistry, limitedCardNames = null)
                        .filterNot { limitedNames.admits(it.name) }
                        .map { it.copy(metadata = it.metadata.copy(inBooster = true)) }
                }
                val extrasByName = allExtras.associateBy { it.name }
                val extrasByProduct = setCoverageService.limitedProducts(set.code)
                    .mapValues { (_, names) -> names.mapNotNull(extrasByName::get) }
                    .filterValues { it.isNotEmpty() }
                if (pool.isEmpty()) {
                    null
                } else {
                    val guests = set.boosterGuestPool(cardRegistry)
                    set.code to set.toBoosterSetConfig(pool + guests, extrasByProduct, guests.mapTo(hashSetOf()) { it.name })
                }
            }
            .toMap()
    )

    @Bean
    fun sealedDeckGenerator(boosterGenerator: BoosterGenerator): SealedDeckGenerator =
        SealedDeckGenerator(boosterGenerator)

    /**
     * Builds format-legal 60-card decks for the AI seat. Needs the registry as well as the booster
     * generator: a set's reprints are name-only [com.wingedsheep.sdk.model.Printing] rows whose
     * canonical definition lives in an earlier set.
     */
    @Bean
    fun constructedDeckGenerator(
        boosterGenerator: BoosterGenerator,
        cardRegistry: CardRegistry,
    ): ConstructedDeckGenerator = ConstructedDeckGenerator(boosterGenerator, cardRegistry)

    /**
     * Builds legal Commander / Brawl decks for the AI seat — the singleton shape
     * [constructedDeckGenerator] refuses, with a designated commander picked first.
     */
    @Bean
    fun commanderDeckGenerator(
        boosterGenerator: BoosterGenerator,
        cardRegistry: CardRegistry,
    ): CommanderDeckGenerator = CommanderDeckGenerator(boosterGenerator, cardRegistry)

    @Bean
    fun randomDeckGenerator(): RandomDeckGenerator {
        val active = activeSets()
        return RandomDeckGenerator(
            cardPool = active.flatMap { it.cards },
            basicLandVariants = PortalSet.basicLands,
            setCodes = active.map { it.code },
        )
    }
}

/**
 * Stamp each card with its [set]'s identity that the bare `CardDefinition` doesn't carry:
 * `setCode` (so the deckbuilder can resolve a default printing) and `metadata.releaseDate`
 * (so the synthesised default printing dates from the set, not `null`).
 *
 * The release-date stamp is what keeps the deckbuilder defaulting to the *plain* frame: a set's
 * showcase/borderless variant printings ship explicit release dates, but the canonical printing
 * is synthesised from this metadata. Without the stamp it dates to `null` and sorts *after* the
 * dated variants, so the catalog defaults to a showcase/borderless art. Stamping the set date
 * ties the canonical printing with its variants, letting the `isAlternateFrame` tiebreaker in
 * `PrintingRegistry.defaultPrinting` pick the plain one. Only fills gaps — never overwrites a
 * value a card already declares.
 */
private fun List<CardDefinition>.stamp(set: MtgSet): List<CardDefinition> =
    map { card ->
        val withSet = if (card.setCode == null) card.copy(setCode = set.code) else card
        if (withSet.metadata.releaseDate == null && set.releaseDate != null) {
            withSet.copy(metadata = withSet.metadata.copy(releaseDate = set.releaseDate))
        } else {
            withSet
        }
    }

private fun List<CardDefinition>.withLegalities(): List<CardDefinition> =
    map { LegalityData.stamp(it) }

/**
 * Whether a set's Scryfall booster-name list admits [cardName]. The list names a split card by its
 * first half ("Carnival"), where the engine names it by both halves ("Carnival // Carnage").
 */
private fun Set<String>.admits(cardName: String): Boolean =
    cardName in this || cardName.substringBefore(" // ") in this

/**
 * The card pool a set contributes to booster / sealed / draft generation.
 *
 * A set contributes both its own [MtgSet.cards] and every distinct reprinted card in
 * [MtgSet.printings]. Each reprint is resolved to the canonical [CardDefinition] via [registry],
 * then overlaid with its set-specific presentation and rarity. Reprints whose canonical isn't
 * implemented anywhere are skipped.
 *
 * A card with both an own definition and one or more additional printings in the same set remains
 * one booster-pool entry. Likewise, multiple treatments of the same reprint do not weight that
 * oracle card more heavily; alternate frames are handled separately by the variant slot.
 *
 * This union is needed for both all-reprint sets (such as Eighth Edition) and mixed sets (such as
 * Foundations). Returning early when [MtgSet.cards] was non-empty silently omitted every reprint
 * from mixed-set boosters.
 *
 * The set's own pack-only basics — its [MtgSet.basicLands] that a Limited player can't add freely,
 * such as Oath of the Gatewatch's two Wastes — join the pool too, one entry per printing (so its two
 * Wastes open twice as often as any other common). They keep their own `inBooster` flag rather than
 * the Scryfall list's override: a basic snow land that opts out (Ice Age's) stays out.
 */
private fun MtgSet.boosterCardPool(
    registry: CardRegistry,
    limitedCardNames: Set<String>?,
): List<CardDefinition> {
    val eligibleOwnCards = cards.stamp(this)
        .asSequence()
        .filter { limitedCardNames == null || limitedCardNames.admits(it.name) }
        .map { card ->
            if (limitedCardNames == null) card
            else card.copy(metadata = card.metadata.copy(inBooster = true))
        }
        .toList()
    val packOnlyBasics = basicLands.stamp(this)
        .filter { !it.typeLine.isFreelyAddedBasicLand && it.metadata.inBooster }
        .filter { limitedCardNames == null || limitedCardNames.admits(it.name) }
    val ownNames = (eligibleOwnCards + packOnlyBasics).asSequence().map { it.name }.toHashSet()
    val resolvedReprints = printings
        .asSequence()
        .filter { limitedCardNames == null || limitedCardNames.admits(it.name) }
        .filter { it.name !in ownNames }
        .groupBy { it.name }
        .mapNotNull { (_, treatments) ->
            val printing = treatments.firstOrNull { !it.isAlternateFrame && !it.isPromo }
                ?: treatments.first()
            registry.getCardsByName(printing.name).firstOrNull()?.let { canonical ->
                val withArt = canonical.withPrinting(printing)
                withArt.copy(
                    metadata = withArt.metadata.copy(
                        rarity = printing.rarity,
                        inBooster = limitedCardNames != null || (withArt.metadata.inBooster && printing.inBooster),
                    ),
                )
            }
        }
    return (eligibleOwnCards + packOnlyBasics + resolvedReprints).sortedBy { it.name }
}

/**
 * The [MtgSet.boosterGuestCards] this set's packs open: each resolved from its source set's own
 * booster pool, so it carries that set's art and rarity, and stamped `inBooster` — it is in this
 * set's pack even where the source set's flag would say otherwise. A guest whose source set or
 * card isn't implemented is skipped, like an unimplemented reprint.
 */
private fun MtgSet.boosterGuestPool(registry: CardRegistry): List<CardDefinition> =
    boosterGuestCards.entries
        .groupBy({ it.value }, { it.key })
        .flatMap { (sourceCode, names) ->
            val source = MtgSetCatalog.byCode(sourceCode) ?: return@flatMap emptyList()
            source.boosterCardPool(registry, limitedCardNames = null)
                .filter { it.name in names }
                .map { it.copy(metadata = it.metadata.copy(inBooster = true)) }
        }

private fun MtgSet.toBoosterSetConfig(
    cards: List<CardDefinition>,
    extraCardsByProduct: Map<String, List<CardDefinition>>,
    guestCardNames: Set<String>,
): BoosterGenerator.SetConfig {
    val defaultPoolNames = cards.mapTo(hashSetOf()) { it.name }
    return BoosterGenerator.SetConfig(
        setCode = code,
        setName = displayName,
        cards = cards,
        extraCardsByProduct = extraCardsByProduct,
        basicLands = (basicLandsFallback ?: this).basicLands,
        incomplete = incomplete,
        sealedSupported = sealedSupported,
        extensionSet = extensionSet,
        block = block,
        releaseDate = releaseDate,
        boosterStrategy = boosterStrategy,
        // Printing rows also drive the set-picker count. Keep only treatments for cards in the
        // default booster pool; optional product printings are counted in their product rows.
        printings = printings.filter { it.name in defaultPoolNames },
        variantChance = boosterVariantChance,
        guestCardNames = guestCardNames,
    )
}
