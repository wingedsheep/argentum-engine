package com.wingedsheep.engine.registry

import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.CardNamePool

/**
 * Registry for looking up card definitions by name.
 *
 * The CardRegistry is injected into the GameInitializer to resolve card names
 * from decks into CardDefinition objects.
 *
 * ## Usage
 * ```kotlin
 * val registry = CardRegistry()
 * registry.register(PortalSet.cards)
 * val lightningBolt = registry.getCard("Lightning Bolt")
 * ```
 *
 * ## Overlays
 * Pass a [parent] to build a thin registry that resolves its own entries first and defers
 * everything else — used by replay reconstruction to stack a recorded game's archived card
 * definitions over the live corpus without copying it (see
 * `com.wingedsheep.gameserver.replay.ReplayCardPin`). Registering into a child never mutates the
 * parent.
 */
class CardRegistry(private val parent: CardRegistry? = null) {
    private val cardsByName = mutableMapOf<String, CardDefinition>()
    // Every name plus every "CardName#CollectorNumber" variant key (basic lands and the like), a
    // variant key winning over an equal name: [getCard] is asked for every permanent by every
    // battlefield scan, so it gets by with a single lookup.
    private val lookup = HashMap<String, CardDefinition>()
    // The same variants grouped by plain name, in registration order, so [getCardsByName] is a
    // lookup rather than a scan of every variant key — called once per name while the server
    // builds its printing and booster indexes, a scan made startup quadratic in the corpus size.
    private val variantsByName = mutableMapOf<String, MutableMap<String, CardDefinition>>()
    // Composite definitions of merged permanents, built on first lookup. Concurrent: the registry
    // is shared by every game the server runs, and these entries appear mid-game.
    private val mergedDefinitions = java.util.concurrent.ConcurrentHashMap<String, CardDefinition>()
    // Faces registered for gameplay lookup only. A card explicitly registered under the same
    // name always owns that name, regardless of registration order.
    private val secondaryFaceNames = mutableSetOf<String>()
    // Reverse DFC index: back face name -> front face name
    private val backFaceToFrontFace = mutableMapOf<String, String>()
    // Names of the meld cards some registered meld result is made of (CR 712.5)
    private val meldPartNames = mutableSetOf<String>()

    /**
     * Register a single card definition.
     *
     * Double-faced cards (where `card.isDoubleFaced`) are also registered under the back face's
     * name so the back face is resolvable by name (e.g., after a transform). The back face entry
     * carries no further `backFace` pointer — it stands alone as the back-face identity.
     */
    fun register(card: CardDefinition) {
        secondaryFaceNames.remove(card.name)
        registerName(card.name, card)
        // Also register by name#collectorNumber for variants.
        // When setCode is present, use "Name#SetCode-CollectorNumber" to avoid collisions
        // between sets that share collector numbers (e.g., Khans and Dominaria both use 250-269).
        val collectorNumber = card.metadata.collectorNumber
        if (collectorNumber != null) {
            val key = if (card.setCode != null) {
                "${card.name}#${card.setCode}-$collectorNumber"
            } else {
                "${card.name}#$collectorNumber"
            }
            lookup[key] = card
            variantsByName.getOrPut(card.name) { mutableMapOf() }[key] = card
        }

        // Auto-register the back face as a standalone entry so lookups by its name succeed.
        // The TransformEffectExecutor resolves face definitions via this registry.
        card.backFace?.let { backFace ->
            // Don't clobber an existing registration (e.g., if someone already registered the back face).
            if (!cardsByName.containsKey(backFace.name)) {
                registerName(backFace.name, backFace)
                secondaryFaceNames.add(backFace.name)
            }
            // Track the reverse mapping so scenario builders can find the front face.
            backFaceToFrontFace[backFace.name] = card.name
        }
        if (card.meldResult) meldPartNames += card.meldParts
        // A flip card's upside-down half (CR 710), resolvable by name once the permanent flips.
        card.flipSide?.let { flipSide ->
            if (!cardsByName.containsKey(flipSide.name)) {
                registerName(flipSide.name, flipSide)
                secondaryFaceNames.add(flipSide.name)
            }
        }
    }

    private fun registerName(name: String, card: CardDefinition) {
        cardsByName[name] = card
        if (!isVariantKey(name)) lookup[name] = card
    }

    private fun isVariantKey(name: String): Boolean =
        '#' in name && variantsByName[name.substringBeforeLast('#')]?.containsKey(name) == true

    /**
     * Register multiple card definitions.
     */
    fun register(cards: Iterable<CardDefinition>) {
        cards.forEach { register(it) }
    }

    /**
     * Look up a card by name or by name#collectorNumber.
     *
     * Supports two formats:
     * - "Lightning Bolt" - returns the card by name
     * - "Plains#196" - returns the specific variant by collector number
     *
     * @param name The card name or name#collectorNumber (case-sensitive)
     * @return The card definition, or null if not found
     */
    fun getCard(name: String): CardDefinition? {
        // An exact collector-number match, else by name; then the parent registry for an overlay.
        lookup[name]?.let { return it }
        // A merged permanent's composite id (mutate, CR 730) — built from this registry's own
        // lookups, so an overlay resolves its components the same way it resolves anything else.
        if (MergedCardDefinitions.isComposite(name)) {
            return mergedDefinitions[name]
                ?: MergedCardDefinitions.build(name, ::getCard).also { mergedDefinitions.putIfAbsent(name, it) }
        }
        return parent?.getCard(name)
    }

    /**
     * Look up a card by name, throwing if not found.
     *
     * @param name The card name or name#collectorNumber (case-sensitive)
     * @return The card definition
     * @throws IllegalArgumentException if the card is not found
     */
    fun requireCard(name: String): CardDefinition {
        return getCard(name)
            ?: throw IllegalArgumentException("Card not found in registry: $name")
    }

    /**
     * Check if a card is registered.
     */
    fun hasCard(name: String): Boolean = getCard(name) != null

    /**
     * Get all registered card names (unique names only, not variants).
     */
    fun allCardNames(): Set<String> =
        if (parent == null) cardsByName.keys.toSet() else parent.allCardNames() + cardsByName.keys

    /**
     * The card names a player may choose whose characteristics match [predicate] (CR 201.4a). Each
     * name is judged by its own half or face ([choosableFaces]), so "Dusk // Dawn" offers two names
     * and never the pair. An overlay only shadows definitions: a card the overlay redefines is read
     * from the overlay alone, every other card from the parent.
     */
    private fun namesWhere(predicate: (TypeLine) -> Boolean): Set<String> =
        effectiveDefinitions().flatMap { choosableFaces(it) }
            .filter { (_, typeLine) -> predicate(typeLine) }
            .mapTo(linkedSetOf()) { it.first }

    /** One definition per registered card, excluding lookup-only back faces and flip sides. */
    fun primaryCards(): Sequence<CardDefinition> = effectiveDefinitions(includeSecondaryFaces = false)

    private fun effectiveDefinitions(includeSecondaryFaces: Boolean = true): Sequence<CardDefinition> {
        val own = cardsByName.values.asSequence()
        val visible = if (includeSecondaryFaces) own else own.filterNot { it.name in secondaryFaceNames }
        return visible + parent?.effectiveDefinitions(includeSecondaryFaces)?.filter { it.name !in cardsByName }.orEmpty()
    }

    /**
     * Every name of [definition] a player may choose, with the type line that decides whether it
     * has the asked-for characteristics: each half of a split card but not both together (CR
     * 201.4b), a modal double-faced card's back (CR 201.4d), and the alternative name of an
     * adventurer, omen or preparation card (CR 201.4f). Transforming backs and flip halves are
     * registered as definitions of their own.
     */
    private fun choosableFaces(definition: CardDefinition): List<Pair<String, TypeLine>> {
        val faces = definition.cardFaces.map { it.name to it.typeLine }
        return if (definition.isSplit) faces else listOf(definition.name to definition.typeLine) + faces
    }

    /**
     * The names offered by an `EntersWithChoice(ChoiceType.CARD_NAME)` drawing from [pool] — the
     * single place the pool-to-registry mapping lives, so every naming path (spell resolution,
     * land drop, leyline opening) offers the same option set.
     */
    fun cardNamesIn(pool: CardNamePool): Set<String> = when (pool) {
        CardNamePool.ANY -> namesWhere { true }
        CardNamePool.LAND -> namesWhere { it.isLand }
        CardNamePool.NONLAND -> namesWhere { !it.isLand }
        CardNamePool.NONBASIC_LAND -> namesWhere { it.isLand && !it.isBasicLand }
        CardNamePool.EXCEPT_BASIC_LAND -> namesWhere { !it.isBasicLand }
        CardNamePool.ARTIFACT -> namesWhere { it.isArtifact }
        CardNamePool.NONARTIFACT_NONLAND -> namesWhere { !it.isArtifact && !it.isLand }
        CardNamePool.NONCREATURE_NONLAND -> namesWhere { !it.isCreature && !it.isLand }
        CardNamePool.CREATURE -> namesWhere { it.isCreature }
    }

    /**
     * Get all cards with a given name (useful for basic lands with multiple variants).
     *
     * @param name The card name (e.g., "Plains")
     * @return All cards with that name, including variants
     */
    fun getCardsByName(name: String): List<CardDefinition> {
        val own = variantsByName[name]?.values?.toList()
            ?: listOfNotNull(cardsByName[name])
        if (parent == null) return own
        // Overlay entries shadow the parent's variant with the same identity, but the parent may
        // hold printings this overlay never pinned — keep both, overlay first.
        val ownNumbers = own.mapNotNullTo(mutableSetOf()) { it.metadata.collectorNumber }
        return own + parent.getCardsByName(name)
            .filter { it.metadata.collectorNumber !in ownNumbers }
    }

    /**
     * Get the total number of registered unique card names.
     *
     * O(1) on a root registry. An overlay has to discount the parent names it shadows, so it is
     * O(parent names) and allocates — fine for the diagnostics this serves, not for a loop.
     */
    val size: Int get() {
        val parent = this.parent ?: return cardsByName.size
        return cardsByName.size + parent.allCardNames().count { it !in cardsByName }
    }

    /**
     * Look up the front face of a DFC given its back face name.
     * Returns null if the name is not a registered back face.
     */
    fun getFrontFace(backFaceName: String): CardDefinition? {
        val frontName = backFaceToFrontFace[backFaceName] ?: return parent?.getFrontFace(backFaceName)
        return getCard(frontName)
    }

    /**
     * Whether [name] is a meld card — one half of a registered meld result's pair (CR 712.5), such
     * as Gisela, the Broken Blade. A meld card is an ordinary card until it melds, so only its
     * result knows it; "meld cards on the battlefield can't be turned face down" (CR 713.7) asks.
     */
    fun isMeldPart(name: String): Boolean = name in meldPartNames || parent?.isMeldPart(name) == true

    /**
     * Clear all registered cards.
     */
    fun clear() {
        cardsByName.clear()
        lookup.clear()
        variantsByName.clear()
        secondaryFaceNames.clear()
        backFaceToFrontFace.clear()
        meldPartNames.clear()
    }
}
