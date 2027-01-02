package com.wingedsheep.engine.handlers

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/**
 * State carried through pipeline effect execution (Gather → Select → Move).
 *
 * This groups the fields that are only relevant during pipeline effect chains,
 * keeping [EffectContext] focused on core effect execution concerns.
 */
@Serializable
data class PipelineState(
    /** Named card collections for pipeline effects (GatherCards → SelectFromCollection → MoveCollection) */
    val storedCollections: Map<String, List<EntityId>> = emptyMap(),
    /** Named targets map for BoundVariable resolution (target name -> chosen target) */
    val namedTargets: Map<String, ChosenTarget> = emptyMap(),
    /** Declaration roots remain known when a target is illegal or an optional slot is empty. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val declaredTargetNames: Set<String> = emptySet(),
    /**
     * Named targets that became illegal on resolution (CR 608.2b) but are still the very object
     * that was chosen (no zone change since, CR 400.7). [namedTargets] leaves those slots unmapped,
     * so nothing *affects* them; this view lets an effect that only *refers* to the object still
     * read it ("another target creature blocks it" when "it" became illegal, Feral Contest). Read
     * only through [EffectContext.resolveReferencedTarget].
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val referenceOnlyTargets: Map<String, ChosenTarget> = emptyMap(),
    /** Named values chosen by the player during pipeline execution (e.g., creature type, color). */
    val chosenValues: Map<String, String> = emptyMap(),
    /** Named numeric values stored by pipeline effects (e.g., cards not drawn). */
    val storedNumbers: Map<String, Int> = emptyMap(),
    /** Named string lists stored by pipeline effects (e.g., chosen creature types). */
    val storedStringLists: Map<String, List<String>> = emptyMap(),
    /**
     * Named lists of subtype sets produced by `GatherSubtypesEffect`. Each entry is
     * `List<Set<String>>` — one subtype set per source entity in the order they were
     * gathered. Consumed by `CardPredicate.HasSubtypeInEachStoredGroup`.
     */
    val storedSubtypeGroups: Map<String, List<Set<String>>> = emptyMap(),
    /** The mana spent on the latest mana cost paid during this resolution, for "spent this way". */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val manaPaid: com.wingedsheep.engine.mechanics.mana.SpentMana? = null,
    /**
     * Which objects a delayed trigger's carried collections named when it triggered, so that as it
     * resolves the ones that have since changed zones can be left out (CR 603.7c).
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val carriedObjects: List<com.wingedsheep.engine.state.ObjectRef> = emptyList(),
) {
    companion object {
        val EMPTY = PipelineState()

        /** Reserved metadata published by ChooseSpell alongside its selected card collection. */
        fun spellFaceKey(collection: String): String = "$collection:spellFace"

        /**
         * Reserved metadata collection published by a SelectFromCollection decision alongside its
         * remainder: the remainder cards that decision displayed to [playerId]. A later move that
         * would pause only so that player can *look* at those cards (a one-card "put back on top")
         * reads it to skip a prompt showing a card they just saw — scry 1 / surveil 1.
         */
        fun shownKey(collection: String, playerId: EntityId): String = "__shown:${playerId.value}:$collection"

        /**
         * Reserved metadata collection published by a library-searching gather
         * (`GatherCardsEffect.search`) alongside [collection]: the player who searched, present
         * even when the search found nothing. A SelectFromCollection over [collection] reads it to
         * mark its decision as a library search
         * ([com.wingedsheep.engine.core.SelectCardsDecision.librarySearch]), whose empty answer is
         * "fail to find". Empty when a later non-search gather reused the name.
         */
        fun searchedKey(collection: String): String = "__searched:$collection"

        /**
         * Reserved metadata collection published by a library-searching gather beside [collection]
         * when another player controls the searcher during the search
         * ([com.wingedsheep.sdk.scripting.ControlOpponentsLibrarySearches], Opposition Agent): a
         * single entry, that player. The pick over [collection] goes to them. See
         * [com.wingedsheep.engine.handlers.effects.library.LibrarySearchControl].
         */
        fun searchControllerKey(collection: String): String = "__searchController:$collection"

        /**
         * Reserved metadata collections, one per player who controlled a search in this pipeline
         * (`$SEARCH_CONTROLLED_POOL_PREFIX<player id>`): the cards those searches could find. A
         * MoveCollection exiles each of these it would move — the found cards — and lets that
         * player play them.
         */
        fun searchControlledPoolKey(controllerId: EntityId): String = "$SEARCH_CONTROLLED_POOL_PREFIX${controllerId.value}"

        const val SEARCH_CONTROLLED_POOL_PREFIX = "__searchControlledPool:"

        /**
         * Reserved metadata collection published by a mill gather (`CardSource.TopOfLibrary` with
         * `isMill`) alongside [collection]: the cards that mill took. The MoveCollection over
         * [collection] reads it to report the move as a mill ([com.wingedsheep.engine.core.CardsMilledEvent]).
         * Empty when a later non-mill gather reused the name.
         */
        fun milledKey(collection: String): String = "__milled:$collection"

        /**
         * Reserved metadata collection published alongside [collection] when which cards it holds
         * was decided by cards some player can't see — a filtered gather over a hand or library, a
         * filter step or a selection over hidden cards. Holds the players whose hidden cards decided it; empty (or
         * absent) when the pool is public. A step over [collection] then asks its question rather
         * than skipping it or answering it itself (#3340). See
         * [com.wingedsheep.engine.handlers.effects.library.HiddenPools].
         */
        fun hiddenPoolKey(collection: String): String = "__hiddenPool:$collection"

        /**
         * Reserved metadata collection published alongside [collection] when it was filled by going
         * through a library until a match: the matches, so revealing it can tell what was looked for.
         */
        fun soughtKey(collection: String): String = "__sought:$collection"

        /**
         * Reserved metadata collection: every card this pipeline has revealed to all players
         * (`RevealCollectionEffect`). A reveal is only an event, so [com.wingedsheep.engine.view.Visibility]
         * still calls those cards hidden; steps after it read this to know every player has seen them.
         */
        const val REVEALED_KEY = "__revealed"

        /**
         * Reserved metadata collection, one per player: every library card this pipeline has
         * instructed [playerId] to look at (a look or a search). A MoveCollection that exiles one
         * of them face down lets that player keep looking at it (CR 406.3); everyone else's older
         * knowledge of the card ends with the move.
         */
        fun lookedAtKey(playerId: EntityId): String = LOOKED_AT_PREFIX + playerId.value

        const val LOOKED_AT_PREFIX = "__lookedAt:"

        /**
         * Reserved metadata collection published by a library-searching gather
         * (`GatherCardsEffect.search`): a single entry, the player who searched
         * (`GatherCardsEffect.searcher`, resolved). The pipeline's `EmitLibrarySearchedEventEffect`
         * tail reads it so the searched event names the player who actually searched — the
         * destroyed land's controller for Sandworm, not Sandworm's controller.
         */
        const val SEARCHER_KEY = "__searcher"

        /**
         * Reserved metadata collection published beside [SEARCHER_KEY]: the searcher when every
         * library the search looked through was forbidden to them
         * ([com.wingedsheep.engine.handlers.effects.library.LibrarySearchRestrictions]), else
         * empty. A forbidden search is no search, so `EmitLibrarySearchedEventEffect` emits nothing.
         */
        const val SEARCH_FORBIDDEN_KEY = "__searchForbidden"

        /**
         * Reserved metadata collection published beside [SEARCHER_KEY]: the players whose
         * libraries the search looked through (minus any forbidden to the searcher). The
         * `EmitLibrarySearchedEventEffect` tail reads it to tell "searched their own library"
         * (Archive Trap's per-turn tracker) from a search of another player's library.
         */
        const val SEARCHED_LIBRARY_OWNERS_KEY = "__searchedLibraryOwners"

        /**
         * Reserved metadata collection published by a search gather once its searcher has had the
         * chance to cast "while you're searching your library" cards: that player. Later gathers of
         * the same search (CR 701.23h) then don't offer it again — such a cast comes before anything
         * is found. The `EmitLibrarySearchedEventEffect` tail empties it, so the next search offers.
         * See [com.wingedsheep.engine.handlers.effects.library.LibrarySearchCasts].
         */
        const val SEARCH_CASTS_OFFERED_KEY = "__searchCastsOffered"

        /**
         * Pipeline collection name under which a batch trigger seeds the entities it captured
         * (the matching permanents in a `PermanentsEnteredEvent` batch). Aliases the SDK-side
         * contract [com.wingedsheep.sdk.scripting.effects.IterationSpace.TRIGGER_CAPTURED_COLLECTION]
         * so card definitions (which only see the SDK) and the engine name the same collection.
         */
        const val TRIGGER_CAPTURED_COLLECTION =
            com.wingedsheep.sdk.scripting.effects.IterationSpace.TRIGGER_CAPTURED_COLLECTION
    }
}
