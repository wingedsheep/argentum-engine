package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.conditions.CollectionContainsMatch
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CaptureControllersEffect
import com.wingedsheep.sdk.scripting.effects.ShufflePileEffect
import com.wingedsheep.sdk.scripting.effects.CategoryPickPurpose
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ChooseOnePerCategoryEffect
import com.wingedsheep.sdk.scripting.effects.ChooseOptionEffect
import com.wingedsheep.sdk.scripting.effects.ChoosePileEffect
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.ConditionalOnCollectionEffect
import com.wingedsheep.sdk.scripting.effects.CopyCardIntoCollectionEffect
import com.wingedsheep.sdk.scripting.effects.CopyCollectionIntoCollectionEffect
import com.wingedsheep.sdk.scripting.effects.EachPlayerChoosesCreatureTypeEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.FilterCollectionEffect
import com.wingedsheep.sdk.scripting.effects.FlipOntoBattlefieldEffect
import com.wingedsheep.sdk.scripting.effects.ForEachCapturedControllerEffect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.effects.keepNounPhrase
import com.wingedsheep.sdk.scripting.effects.GatherSubtypesEffect
import com.wingedsheep.sdk.scripting.effects.GatherUntilMatchEffect
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.NoteCreatureTypeEffect
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.effects.PairWithSourceEffect
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.effects.RepeatWhileEffect
import com.wingedsheep.sdk.scripting.effects.RevealCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectTargetEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.effects.StoreCardNameEffect
import com.wingedsheep.sdk.scripting.effects.StoreNumberEffect
import com.wingedsheep.sdk.scripting.effects.StorePlayerEffect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.values.DynamicAmount

// =============================================================================
// Typed slot handles
// =============================================================================
//
// One handle type per pipeline variable namespace (mirroring CardLinter.Space).
// A handle is only obtainable from a builder step that *wrote* the slot, so a
// read-without-write cannot be expressed at the Kotlin authoring layer. The
// handle is a thin wrapper over the generated key string — the serialized tree
// is exactly the same string-keyed CompositeEffect the engine already executes.

/** Handle to a named entry in `EffectContext.storedCollections` (a list of entity ids). */
@JvmInline
value class CollectionSlot(val key: String) {
    /** Read this collection back as a [CardSource] for a downstream [PipelineBuilder.gather]. */
    val asSource: CardSource get() = CardSource.FromVariable(key)

    /**
     * The number of entities in this collection, as a [DynamicAmount] — "that many", "for each
     * card exiled this way". Evaluated when read (the engine resolves a `"<key>_count"`
     * [DynamicAmount.VariableReference] to the stored collection's current size), so this is the
     * one spelling of that suffix convention.
     */
    val count: DynamicAmount get() = DynamicAmount.VariableReference("${key}_count")

    /** The first entity in this collection as an [EffectTarget] ([EffectTarget.PipelineTarget]). */
    val asTarget: EffectTarget.PipelineTarget get() = EffectTarget.PipelineTarget(key)

    /** The entity at [index] in this collection as an [EffectTarget]. */
    fun asTarget(index: Int): EffectTarget.PipelineTarget = EffectTarget.PipelineTarget(key, index)

    /** The controller of the entity at [index] in this collection ([EffectTarget.ControllerOfPipelineTarget]). */
    fun controllerOf(index: Int = 0): EffectTarget = EffectTarget.ControllerOfPipelineTarget(key, index)

    /**
     * The players recorded in it (by [PipelineBuilder.storePlayer]) as a plural [Player] —
     * "each player who …" — for `Effects.ForEachPlayer(slot.asPlayers, …)`.
     */
    val asPlayers: Player get() = Player.InCollection(key)

    companion object {
        /**
         * The tokens the most recent token-creating effect in this resolution made — the "they" of
         * "create two 1/1 tokens. They gain haste until end of turn."
         */
        val CreatedTokens: CollectionSlot = CollectionSlot(com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS)

        /**
         * The objects a batch trigger captured when it fired — "them" / "those creatures"
         * ([IterationSpace.TRIGGER_CAPTURED_COLLECTION]). Inside `Effects.Pipeline { }` the same
         * slot is `triggerCaptured`.
         */
        val TriggerCaptured: CollectionSlot = CollectionSlot(IterationSpace.TRIGGER_CAPTURED_COLLECTION)
    }
}

/** Handle to a named entry in `EffectContext.storedNumbers`. */
@JvmInline
value class NumberSlot(val key: String) {
    /** Read this number as a [DynamicAmount] (`DynamicAmount.VariableReference`). */
    val amount: DynamicAmount get() = DynamicAmount.VariableReference(key)

    /** Stage the value read by the repeat condition and the next pass of repeatProcess. */
    fun nextIteration(value: DynamicAmount): Effect =
        StoreNumberEffect(name = RepeatWhileEffect.nextValueKey(key), amount = value)
}

/**
 * The permanent an instruction of this pipeline sacrificed ([PipelineBuilder.sacrificing]), or nothing
 * when it sacrificed none. [paid] is how many were sacrificed to cast the spell, listed ahead of it.
 */
class SacrificedHere internal constructor(paid: NumberSlot) {
    /** Its place in the list, by how many were sacrificed to cast the spell. */
    private val places = (0..MAX_PAID).map { place ->
        Conditions.CompareAmounts(paid.amount, ComparisonOperator.EQ, place) to place
    }

    /** A value read of it as it last existed: `amount { DynamicAmounts.manaValueOf(it) }`. 0 when nothing was sacrificed. */
    fun amount(read: (EffectTarget.SacrificedAsCost) -> DynamicAmount): DynamicAmount =
        places.foldRight(DynamicAmounts.fixed(0)) { (here, place), otherwise ->
            DynamicAmounts.conditional(here, read(EffectTarget.SacrificedAsCost(place)), otherwise)
        }

    /** "If a Goblin is sacrificed this way" ([Conditions.SacrificedPermanentMatches]). False when nothing was sacrificed. */
    fun matches(filter: GameObjectFilter): Condition = Conditions.Any(
        *places.map { (here, place) ->
            Conditions.All(here, Conditions.SacrificedPermanentMatches(filter, place))
        }.toTypedArray()
    )

    private companion object {
        /** A casualty creature and a Swamp to each of two Droughts, for the one black symbol these spells have. */
        const val MAX_PAID = 3
    }
}

/** Handle to a named entry in `EffectContext.chosenValues` (a chosen name/type/color). */
@JvmInline
value class ChosenSlot(val key: String)

/** Handle to a named entry in `EffectContext.storedSubtypeGroups` (`List<Set<String>>`). */
@JvmInline
value class SubtypeGroupsSlot(val key: String)

/** Handle to a named entry in `EffectContext.storedStringLists` (e.g. every player's chosen creature type). */
@JvmInline
value class StringListSlot(val key: String)

/** Match only objects in the collection captured in [slot]. */
fun GameObjectFilter.inCollection(slot: CollectionSlot): GameObjectFilter =
    withStatePredicate(com.wingedsheep.sdk.scripting.predicates.StatePredicate.InStoredCollection(slot.key))

/** Match objects with a subtype in the list stored in [slot]. */
fun GameObjectFilter.withSubtypeInStoredList(slot: StringListSlot): GameObjectFilter = withSubtypeInStoredList(slot.key)

/** Match objects with no subtype in the list stored in [slot] ("…that aren't of a type chosen this way"). */
fun GameObjectFilter.withoutSubtypeInStoredList(slot: StringListSlot): GameObjectFilter =
    withoutSubtypeInStoredList(slot.key)

/** Match cards with the card type chosen into [slot] (`chooseOption(OptionType.CARD_TYPE)`). */
fun GameObjectFilter.ofChosenCardTypeFromVariable(slot: ChosenSlot): GameObjectFilter =
    ofChosenCardTypeFromVariable(slot.key)

/** Match cards whose name equals the name captured in [slot] (cross-namespace handle overload). */
fun GameObjectFilter.namedFromVariable(slot: ChosenSlot): GameObjectFilter = namedFromVariable(slot.key)

/** Remember the entering card's name for this face-down permanent's triggers. */
fun EntersWithCharacteristics.notingNameAs(slot: ChosenSlot): EntersWithCharacteristics = copy(noteNameAs = slot.key)

/**
 * Match cards whose name is **not** the name captured in [slot] — "a nonland card with a different
 * name than that spell" (Tibalt's Trickery). Nothing captured matches every card.
 */
fun GameObjectFilter.notNamedFromVariable(slot: ChosenSlot): GameObjectFilter =
    withCardPredicate(CardPredicate.Not(CardPredicate.NameEqualsChosen(slot.key)))

/** All creatures of the creature type chosen into [slot] ([GroupFilter.ChosenSubtypeCreatures]). */
fun GroupFilter.Companion.ChosenSubtypeCreatures(slot: ChosenSlot, excludeSelf: Boolean = false): GroupFilter =
    ChosenSubtypeCreatures(slot.key, excludeSelf)

/** Narrow this group to the objects having the creature type chosen into [slot]. */
fun GroupFilter.withChosenSubtype(slot: ChosenSlot): GroupFilter = copy(chosenSubtypeKey = slot.key)

/** Match objects with the subtype chosen into [slot] (e.g. by [PipelineBuilder.chooseOption]). */
fun GameObjectFilter.withSubtypeFromVariable(slot: ChosenSlot): GameObjectFilter = withSubtypeFromVariable(slot.key)

/** Match objects *without* the subtype chosen into [slot] ("creatures that aren't of the chosen type"). */
fun GameObjectFilter.withoutSubtypeFromVariable(slot: ChosenSlot): GameObjectFilter =
    withCardPredicate(com.wingedsheep.sdk.scripting.predicates.CardPredicate.Not(
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtypeFromVariable(slot.key)
    ))

/** Match objects sharing a subtype with every group in [slot] ([PipelineBuilder.gatherSubtypes]). */
fun GameObjectFilter.withSubtypeInEachStoredGroup(slot: SubtypeGroupsSlot): GameObjectFilter =
    withSubtypeInEachStoredGroup(slot.key)

/** Shares no creature type with any object whose types were gathered into [slot] (Everything Comes to Dust). */
fun GameObjectFilter.sharingNoSubtypeWithStoredGroups(slot: SubtypeGroupsSlot): GameObjectFilter =
    sharingNoSubtypeWithStoredGroups(slot.key)

/** Selected + remainder pair returned by the `*Split` selection verbs. */
data class SelectionSlots(val selected: CollectionSlot, val remainder: CollectionSlot)

/** Matching + rest pair returned by [PipelineBuilder.filterSplit]. */
data class FilterSlots(val matching: CollectionSlot, val rest: CollectionSlot)

/** Match + all-revealed pair returned by [PipelineBuilder.gatherUntilMatch]. */
data class UntilMatchSlots(val match: CollectionSlot, val revealed: CollectionSlot)

/** Chosen + other pile pair returned by [PipelineBuilder.choosePile]. */
data class PileSlots(val chosen: CollectionSlot, val other: CollectionSlot)

@DslMarker
annotation class PipelineDsl

// =============================================================================
// Builder
// =============================================================================

/**
 * Inline pipeline builder — the one way a card file composes a Gather → Select →
 * Move pipeline. Card code never spells a slot key: the raw string-keyed step
 * constructors are SDK-internal, and `FacadeBoundaryTest` rejects them in cards.
 *
 * Each step verb serializes to the existing pipeline step `Effect` (one verb per
 * step type — the vocabulary grows with step types, never with cards) and returns
 * a typed slot handle. Keys are auto-generated deterministically per pipeline
 * (`"<verb><stepIndex>"`, e.g. `gathered0`, `selected1`), so renaming a Kotlin
 * `val` never churns the serialized JSON. A producing step's `name =` override
 * exists only for a key something *outside* the pipeline's lexical scope must
 * read (an `Effects.IfYouDo` success criterion that is a sibling of the pipeline);
 * everything inside reads the handle.
 *
 * Entry point: [Effects.Pipeline]. Example (the spec's Drop of Honey shape):
 *
 * ```kotlin
 * effect = Effects.Pipeline {
 *     val tied = gather(GameObjectFilter.Creature.hasLeastPowerAmongAllCreatures())
 *     val pick = chooseExactly(1, from = tied,
 *         prompt = "Choose a creature with the least power to destroy",
 *         useTargetingUI = true)
 *     destroy(pick, noRegenerate = true)
 * }
 * ```
 *
 * Non-pipeline effects interleave via [run]; branch scopes ([ifNotEmpty]/[orElse],
 * [forEachCaptured]) share the outer scope's handles by lexical capture, matching
 * the engine's actual `EffectContext` scoping (branches don't start fresh scopes).
 */
@PipelineDsl
class PipelineBuilder private constructor(private val shared: Shared) {

    private val steps = mutableListOf<Effect>()

    /** Key counter + name registry, shared across nested branch scopes so keys stay unique. */
    private class Shared {
        var stepIndex = 0
        val usedKeys = mutableSetOf<String>()
    }

    private fun nextIndex(): Int = shared.stepIndex++

    private fun slotKey(verb: String, index: Int, name: String?): String {
        val key = name ?: "$verb$index"
        require(shared.usedKeys.add(key)) {
            "Duplicate pipeline slot name '$key' — explicit name= overrides must be unique within one pipeline { }"
        }
        return key
    }

    /** A nested body keeps a single step bare and wraps several steps in a [CompositeEffect]. */
    private fun asBody(label: String): Effect {
        require(steps.isNotEmpty()) { "$label must add at least one step" }
        return steps.singleOrNull() ?: CompositeEffect(steps.toList())
    }

    private fun nestedAsEffect(block: PipelineBuilder.() -> Unit): Effect =
        PipelineBuilder(shared).apply(block).asBody("Pipeline branch block")

    // =========================================================================
    // Gather
    // =========================================================================

    /**
     * The collection a batch trigger already seeded for this resolution — the objects that caused
     * it to fire, i.e. printed "them" / "those creatures" / "that many". Produced by the engine
     * rather than by a step in this pipeline, so it takes no slot index and can be read straight
     * away:
     *
     * ```kotlin
     * val creatureCards = filter(triggerCaptured, GameObjectFilter.Creature)
     * ```
     *
     * Empty when the trigger captured nothing, which every downstream step treats as "no cards".
     */
    val triggerCaptured: CollectionSlot get() = CollectionSlot.TriggerCaptured

    /** Gather cards from [source] into a new collection ([GatherCardsEffect]). */
    fun gather(
        source: CardSource,
        revealed: Boolean = false,
        name: String? = null,
        search: Boolean = false,
        lookAudience: LookAudience = LookAudience.Controller,
        searcher: Player = Player.You
    ): CollectionSlot {
        val slot = CollectionSlot(slotKey("gathered", nextIndex(), name))
        steps += GatherCardsEffect(
            source = source,
            storeAs = slot.key,
            revealed = revealed,
            lookAudience = lookAudience,
            search = search,
            searcher = searcher
        )
        return slot
    }

    /** Gather matching cards from a zone. The source player does not determine who chooses. */
    fun gather(
        zone: Zone,
        player: Player = Player.You,
        filter: GameObjectFilter = GameObjectFilter.Any,
        name: String? = null
    ): CollectionSlot = gather(CardSource.FromZone(zone, player, filter), name = name)

    /**
     * For each listed keyword present on one or more [cards], run a counter-kind
     * iteration. Each distinct hexproof variant counts as its own kind.
     */
    fun collectForEachKeywordCounter(
        cards: CollectionSlot,
        keywords: List<com.wingedsheep.sdk.core.Keyword>,
        block: PipelineBuilder.() -> CollectionSlot,
    ): CollectionSlot = collecting("collectForEachKeywordCounter", { listOf(block()) }) { body, outputs, _ ->
        ForEachEffect(IterationSpace.KeywordCounterKinds(cards.key, keywords), body, outputs)
    }.single()

    /** Gather the same group a for-each loop would visit, including its scope and exclusions. */
    fun gather(
        group: GroupFilter,
        player: Player = Player.Each,
        includeAttachments: Boolean = false,
        excludeChosenTargets: Boolean = false,
        revealed: Boolean = false,
        name: String? = null
    ): CollectionSlot = gather(
        source = CardSource.BattlefieldMatching(group, player, includeAttachments, excludeChosenTargets),
        revealed = revealed,
        name = name
    )

    /** Gather battlefield permanents matching [filter] ([CardSource.BattlefieldMatching] shorthand). */
    fun gather(
        filter: GameObjectFilter,
        player: Player = Player.Each,
        excludeSelf: Boolean = false,
        includeAttachments: Boolean = false,
        excludeTriggering: Boolean = false,
        revealed: Boolean = false,
        name: String? = null
    ): CollectionSlot = gather(
        source = CardSource.BattlefieldMatching(
            filter = filter,
            player = player,
            excludeSelf = excludeSelf,
            includeAttachments = includeAttachments,
            excludeTriggering = excludeTriggering
        ),
        revealed = revealed,
        name = name
    )

    /**
     * Flip this card onto the battlefield and collect the permanents matching [filter] it touches
     * ([FlipOntoBattlefieldEffect]) — Chaos Orb. Empty unless the card turned over completely.
     */
    fun flipOntoBattlefield(filter: GameObjectFilter = GameObjectFilter.Permanent, name: String? = null): CollectionSlot {
        val slot = CollectionSlot(slotKey("touched", nextIndex(), name))
        steps += FlipOntoBattlefieldEffect(storeTouchedAs = slot.key, filter = filter)
        return slot
    }

    /**
     * Exile the top [count] cards of [player]'s library and let that player play them until [expiry].
     * For multiple recipients use `forEachPlayer(players) { impulse(...) }`.
     */
    fun impulse(
        count: Int = 1,
        expiry: MayPlayExpiry = MayPlayExpiry.EndOfTurn,
        player: Player = Player.You,
        name: String? = null,
    ): CollectionSlot = impulse(DynamicAmount.Fixed(count), expiry, player, name)

    /** Dynamic impulse draw. The returned collection can feed a rider on those same cards. */
    fun impulse(
        count: DynamicAmount,
        expiry: MayPlayExpiry = MayPlayExpiry.EndOfTurn,
        player: Player = Player.You,
        name: String? = null,
    ): CollectionSlot {
        require(!player.isPlural) {
            "Impulse draw needs one recipient. Use forEachPlayer(players) { impulse(...) } for separate grants."
        }
        val cards = gather(CardSource.TopOfLibrary(count, player), name = name)
        exile(cards)
        val recipient = if (player == Player.You) EffectTarget.Controller else EffectTarget.PlayerRef(player)
        run(Effects.GrantMayPlayFromExile(cards, expiry, recipient = recipient))
        return cards
    }

    /**
     * Mill [count] cards from [player]'s library (CR 701.17) and return the milled cards —
     * "mill three cards, then … a creature card milled this way".
     */
    fun mill(count: DynamicAmount, player: Player = Player.You): CollectionSlot = mill(count, player, name = null)

    internal fun mill(count: DynamicAmount, player: Player, name: String?): CollectionSlot {
        val milled = gather(CardSource.TopOfLibrary(count, player, isMill = true), name = name)
        move(milled, CardDestination.ToZone(Zone.GRAVEYARD, player))
        return milled
    }

    /** Mill [count] cards from [player]'s library and return the milled cards. */
    fun mill(count: Int, player: Player = Player.You): CollectionSlot = mill(DynamicAmount.Fixed(count), player)

    /**
     * Walk [player]'s library top-down until [count] cards matching [filter] are found
     * ([GatherUntilMatchEffect]). Returns both the matches and everything revealed along
     * the way (including the matches). Does not emit a reveal event — pair with [reveal].
     */
    fun gatherUntilMatch(
        filter: GameObjectFilter,
        player: Player = Player.You,
        count: DynamicAmount = DynamicAmount.Fixed(1),
        matchName: String? = null,
        revealedName: String? = null,
        maxCards: DynamicAmount? = null
    ): UntilMatchSlots {
        val index = nextIndex()
        val match = CollectionSlot(slotKey("matched", index, matchName))
        val revealed = CollectionSlot(slotKey("revealed", index, revealedName))
        steps += GatherUntilMatchEffect(
            player = player,
            filter = filter,
            storeMatch = match.key,
            storeRevealed = revealed.key,
            count = count,
            maxCards = maxCards
        )
        return UntilMatchSlots(match, revealed)
    }

    /** Extract each gathered entity's subtypes into a [SubtypeGroupsSlot] ([GatherSubtypesEffect]). */
    fun gatherSubtypes(from: CollectionSlot, name: String? = null): SubtypeGroupsSlot {
        val slot = SubtypeGroupsSlot(slotKey("subtypes", nextIndex(), name))
        steps += GatherSubtypesEffect(from = from.key, storeAs = slot.key)
        return slot
    }

    // =========================================================================
    // Select
    // =========================================================================

    private fun select(
        mode: SelectionMode,
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        restrictions: List<SelectionRestriction> = emptyList(),
        alwaysPrompt: Boolean = false,
        matchChosenCreatureType: Boolean = false,
        name: String? = null,
        remainderName: String? = null,
        withRemainder: Boolean = false,
        asPile: Boolean = false,
    ): SelectFromCollectionEffect {
        val index = nextIndex()
        val selected = slotKey("selected", index, name)
        val remainder = if (withRemainder) slotKey("remainder", index, remainderName) else null
        return SelectFromCollectionEffect(
            from = from.key,
            selection = mode,
            chooser = chooser,
            filter = filter,
            storeSelected = selected,
            storeRemainder = remainder,
            matchChosenCreatureType = matchChosenCreatureType,
            prompt = prompt,
            selectedLabel = selectedLabel,
            remainderLabel = remainderLabel,
            useTargetingUI = useTargetingUI,
            showAllCards = showAllCards,
            restrictions = restrictions,
            alwaysPrompt = alwaysPrompt,
            asPile = asPile,
        ).also { steps += it }
    }

    private val SelectFromCollectionEffect.selectedSlot get() = CollectionSlot(storeSelected)

    private fun SelectFromCollectionEffect.splitSlots() =
        SelectionSlots(selectedSlot, CollectionSlot(checkNotNull(storeRemainder)))

    /** Shared choice for searches and wishes. A mandatory pick still clamps to the available cards. */
    internal fun chooseCount(
        from: CollectionSlot,
        count: DynamicAmount,
        optional: Boolean,
        name: String,
        prompt: String? = null,
        selectedLabel: String? = null
    ): CollectionSlot = select(
        if (optional) SelectionMode.ChooseUpTo(count) else SelectionMode.ChooseExactly(count),
        from, name = name, prompt = prompt, selectedLabel = selectedLabel
    ).selectedSlot

    /** A pattern that takes a selection mode as data still gets typed handles for both halves. */
    internal fun chooseSplit(
        mode: SelectionMode,
        from: CollectionSlot,
        filter: GameObjectFilter,
        prompt: String,
        name: String,
        remainderName: String,
        showAllCards: Boolean
    ): SelectionSlots = select(
        mode, from, filter = filter, prompt = prompt, name = name, remainderName = remainderName,
        showAllCards = showAllCards, withRemainder = true
    ).splitSlots()

    /** Player chooses exactly [count] cards from [from] ([SelectFromCollectionEffect]). */
    fun chooseExactly(
        count: DynamicAmount,
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        restrictions: List<SelectionRestriction> = emptyList(),
        alwaysPrompt: Boolean = false,
        matchChosenCreatureType: Boolean = false,
        name: String? = null
    ): CollectionSlot = select(
        SelectionMode.ChooseExactly(count), from, chooser, filter, prompt, selectedLabel, remainderLabel,
        useTargetingUI, showAllCards, restrictions, alwaysPrompt, matchChosenCreatureType,
        name
    ).selectedSlot

    /** Player chooses exactly [count] cards from [from]. */
    fun chooseExactly(
        count: Int,
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        restrictions: List<SelectionRestriction> = emptyList(),
        alwaysPrompt: Boolean = false,
        matchChosenCreatureType: Boolean = false,
        name: String? = null
    ): CollectionSlot = chooseExactly(
        DynamicAmount.Fixed(count), from, chooser, filter, prompt, selectedLabel, remainderLabel,
        useTargetingUI, showAllCards, restrictions, alwaysPrompt, matchChosenCreatureType, name
    )

    /** Like [chooseExactly], but also keeps the non-selected cards as a remainder slot. */
    fun chooseExactlySplit(
        count: Int,
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        restrictions: List<SelectionRestriction> = emptyList(),
        alwaysPrompt: Boolean = false,
        matchChosenCreatureType: Boolean = false,
        name: String? = null,
        remainderName: String? = null
    ): SelectionSlots = chooseExactlySplit(
        DynamicAmount.Fixed(count), from, chooser, filter, prompt, selectedLabel, remainderLabel,
        useTargetingUI, showAllCards, restrictions, alwaysPrompt, matchChosenCreatureType, name, remainderName
    )

    /** Player may choose up to [count] cards from [from]. */
    fun chooseUpTo(
        count: DynamicAmount,
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        restrictions: List<SelectionRestriction> = emptyList(),
        alwaysPrompt: Boolean = false,
        matchChosenCreatureType: Boolean = false,
        name: String? = null
    ): CollectionSlot = select(
        SelectionMode.ChooseUpTo(count), from, chooser, filter, prompt, selectedLabel, remainderLabel,
        useTargetingUI, showAllCards, restrictions, alwaysPrompt, matchChosenCreatureType,
        name
    ).selectedSlot

    /** Player may choose up to [count] cards from [from]. */
    fun chooseUpTo(
        count: Int,
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        restrictions: List<SelectionRestriction> = emptyList(),
        alwaysPrompt: Boolean = false,
        matchChosenCreatureType: Boolean = false,
        name: String? = null
    ): CollectionSlot = chooseUpTo(
        DynamicAmount.Fixed(count), from, chooser, filter, prompt, selectedLabel, remainderLabel,
        useTargetingUI, showAllCards, restrictions, alwaysPrompt, matchChosenCreatureType, name
    )

    /** Like [chooseUpTo], but also keeps the non-selected cards as a remainder slot. */
    fun chooseUpToSplit(
        count: Int,
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        restrictions: List<SelectionRestriction> = emptyList(),
        alwaysPrompt: Boolean = false,
        matchChosenCreatureType: Boolean = false,
        name: String? = null,
        remainderName: String? = null
    ): SelectionSlots = chooseUpToSplit(
        DynamicAmount.Fixed(count), from, chooser, filter, prompt, selectedLabel, remainderLabel,
        useTargetingUI, showAllCards, restrictions, alwaysPrompt, matchChosenCreatureType, name, remainderName
    )

    /** Player may select any number of cards (0..all) from [from] ([SelectionMode.ChooseAnyNumber]). */
    fun chooseAnyNumber(
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        restrictions: List<SelectionRestriction> = emptyList(),
        alwaysPrompt: Boolean = false,
        matchChosenCreatureType: Boolean = false,
        name: String? = null
    ): CollectionSlot = select(
        SelectionMode.ChooseAnyNumber, from, chooser, filter, prompt, selectedLabel, remainderLabel,
        useTargetingUI, showAllCards, restrictions, alwaysPrompt, matchChosenCreatureType,
        name
    ).selectedSlot

    /** Like [chooseAnyNumber], but also keeps the non-selected cards as a remainder slot. */
    fun chooseAnyNumberSplit(
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        restrictions: List<SelectionRestriction> = emptyList(),
        alwaysPrompt: Boolean = false,
        matchChosenCreatureType: Boolean = false,
        name: String? = null,
        remainderName: String? = null,
        asPile: Boolean = false,
    ): SelectionSlots = select(
        SelectionMode.ChooseAnyNumber, from, chooser, filter, prompt, selectedLabel, remainderLabel,
        useTargetingUI, showAllCards, restrictions, alwaysPrompt, matchChosenCreatureType,
        name, remainderName, withRemainder = true, asPile = asPile
    ).splitSlots()

    /** Like [chooseExactly] with a dynamic count, also keeping the non-selected cards as a remainder slot. */
    fun chooseExactlySplit(
        count: DynamicAmount,
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        restrictions: List<SelectionRestriction> = emptyList(),
        alwaysPrompt: Boolean = false,
        matchChosenCreatureType: Boolean = false,
        name: String? = null,
        remainderName: String? = null
    ): SelectionSlots = select(
        SelectionMode.ChooseExactly(count), from, chooser, filter, prompt,
        selectedLabel, remainderLabel, useTargetingUI, showAllCards, restrictions, alwaysPrompt,
        matchChosenCreatureType, name, remainderName, withRemainder = true
    ).splitSlots()

    /** Like [chooseUpTo] with a dynamic count, also keeping the non-selected cards as a remainder slot. */
    fun chooseUpToSplit(
        count: DynamicAmount,
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        restrictions: List<SelectionRestriction> = emptyList(),
        alwaysPrompt: Boolean = false,
        matchChosenCreatureType: Boolean = false,
        name: String? = null,
        remainderName: String? = null
    ): SelectionSlots = select(
        SelectionMode.ChooseUpTo(count), from, chooser, filter, prompt,
        selectedLabel, remainderLabel, useTargetingUI, showAllCards, restrictions, alwaysPrompt,
        matchChosenCreatureType, name, remainderName, withRemainder = true
    ).splitSlots()

    /**
     * Choose a castable face and cast it without paying its mana cost during resolution.
     * [caster] makes both the card and face choices. Set [required] for “cast it if able”.
     * Both steps resolve [caster] independently. For “an opponent”, run [Effects.ChooseOpponent]
     * first and pass [Chooser.ChosenOpponent]. Use [chooseSpell] directly for a different payment.
     */
    fun castOneForFree(
        from: CollectionSlot,
        filter: GameObjectFilter = GameObjectFilter.Any,
        caster: Chooser = Chooser.Controller,
        required: Boolean = false,
        showAllCards: Boolean = false,
        prompt: String? = null,
        selectedLabel: String? = if (required) null else "Cast for free",
        remainderLabel: String? = null,
    ) {
        require(caster != Chooser.Opponent && caster != Chooser.ControllerOfSelection) {
            "castOneForFree needs a caster who stays the same across selection and casting. " +
                "For an opponent, run Effects.ChooseOpponent first and use Chooser.ChosenOpponent."
        }
        val spell = chooseSpell(
            from, chooser = caster, filter = filter, required = required, showAllCards = showAllCards,
            prompt = prompt, selectedLabel = selectedLabel, remainderLabel = remainderLabel,
        )
        run(Effects.CastFromCollectionWithoutPayingCost(spell, caster = caster))
    }

    /** Offer spells from [from] one at a time for free. Either or both limits may be omitted. */
    fun castSpellsForFree(
        from: CollectionSlot,
        maxCasts: Int? = null,
        maxTotalManaValue: Int? = null,
        insteadOfGraveyard: AfterResolveDestination? = null,
    ) = run(Effects.castSpellsForFree(from.key, maxCasts, maxTotalManaValue, insteadOfGraveyard))

    /**
     * Like [castSpellsForFree], returning just the spells cast this way, in cast order. [fromLibrary]
     * lets cards be cast that are still in the library (revealed from the top of it, not exiled).
     */
    fun castSpellsForFreeTracked(
        from: CollectionSlot,
        maxCasts: Int? = null,
        maxTotalManaValue: Int? = null,
        insteadOfGraveyard: AfterResolveDestination? = null,
        fromLibrary: Boolean = false,
    ): CollectionSlot = runStoringCollection { key ->
        Effects.castSpellsForFree(
            from.key, maxCasts, maxTotalManaValue, insteadOfGraveyard, storeCastTo = key, fromLibrary = fromLibrary,
        )
    }

    /**
     * Player may choose up to one *spell* from [from] ([SelectionMode.ChooseSpell]) — [filter] is
     * tested against the face that would be cast rather than the card's current characteristics.
     * [required] is "cast it if able": one castable face must be chosen (see [SelectionMode.ChooseSpell]).
     */
    fun chooseSpell(
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        alwaysPrompt: Boolean = false,
        name: String? = null,
        required: Boolean = false
    ): CollectionSlot = select(
        SelectionMode.ChooseSpell(required), from, chooser, filter, prompt, selectedLabel, remainderLabel,
        useTargetingUI, showAllCards, alwaysPrompt = alwaysPrompt, name = name
    ).selectedSlot

    /** Like [chooseSpell], retaining all unchosen cards, including those without a castable face. */
    fun chooseSpellSplit(
        from: CollectionSlot,
        chooser: Chooser = Chooser.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        prompt: String? = null,
        selectedLabel: String? = null,
        remainderLabel: String? = null,
        useTargetingUI: Boolean = false,
        showAllCards: Boolean = false,
        alwaysPrompt: Boolean = false,
        name: String? = null,
        remainderName: String? = null,
        required: Boolean = false
    ): SelectionSlots = select(
        SelectionMode.ChooseSpell(required), from, chooser, filter, prompt, selectedLabel, remainderLabel,
        useTargetingUI, showAllCards, alwaysPrompt = alwaysPrompt, name = name,
        remainderName = remainderName, withRemainder = true
    ).splitSlots()

    /** The engine draws the cards. Pass [chooser] when another player makes the random choice. */
    fun chooseRandom(
        count: DynamicAmount,
        from: CollectionSlot,
        filter: GameObjectFilter = GameObjectFilter.Any,
        name: String? = null,
        chooser: Chooser = Chooser.Controller,
    ): CollectionSlot = select(
        SelectionMode.Random(count), from, chooser = chooser, filter = filter, name = name
    ).selectedSlot

    /** Like [chooseRandom], also keeping the cards not picked as a remainder slot. */
    fun chooseRandomSplit(
        count: DynamicAmount,
        from: CollectionSlot,
        filter: GameObjectFilter = GameObjectFilter.Any,
        name: String? = null,
        remainderName: String? = null
    ): SelectionSlots = select(
        SelectionMode.Random(count), from, filter = filter, name = name,
        remainderName = remainderName, withRemainder = true
    ).splitSlots()

    fun chooseRandomSplit(
        count: Int,
        from: CollectionSlot,
        filter: GameObjectFilter = GameObjectFilter.Any,
        name: String? = null,
        remainderName: String? = null
    ): SelectionSlots = chooseRandomSplit(DynamicAmount.Fixed(count), from, filter, name, remainderName)

    /** Engine picks [count] cards at random — no player choice. */
    fun chooseRandom(
        count: Int,
        from: CollectionSlot,
        filter: GameObjectFilter = GameObjectFilter.Any,
        name: String? = null,
        chooser: Chooser = Chooser.Controller,
    ): CollectionSlot = chooseRandom(DynamicAmount.Fixed(count), from, filter, name, chooser)

    /** Select every card in [from] (no choice — [SelectionMode.All]), optionally narrowed by [filter]. */
    fun selectAll(
        from: CollectionSlot,
        filter: GameObjectFilter = GameObjectFilter.Any,
        matchChosenCreatureType: Boolean = false,
        name: String? = null
    ): CollectionSlot = select(
        SelectionMode.All, from, filter = filter, matchChosenCreatureType = matchChosenCreatureType,
        name = name
    ).selectedSlot

    /** Like [selectAll], also keeping the cards that did not match as a remainder slot. */
    fun selectAllSplit(
        from: CollectionSlot,
        filter: GameObjectFilter = GameObjectFilter.Any,
        matchChosenCreatureType: Boolean = false,
        name: String? = null,
        remainderName: String? = null
    ): SelectionSlots = select(
        SelectionMode.All, from, filter = filter, matchChosenCreatureType = matchChosenCreatureType,
        name = name, remainderName = remainderName, withRemainder = true
    ).splitSlots()

    /**
     * Each controller of a permanent in [from] picks one of their own for every filter in
     * [categories] ([ChooseOnePerCategoryEffect]) — "chooses a permanent they control of each
     * permanent type". Choosers are asked in APNAP order and one permanent may cover several
     * categories. Returns the collection of everyone's picks; feed it to [exclude] for "the rest",
     * or — with [purpose] [CategoryPickPurpose.SACRIFICE] — straight to [sacrifice] for a
     * per-category edict ("sacrifices an artifact creature and a nonartifact creature").
     * [distinctPicks] makes each permanent answer only one category and forces as many picks as the
     * board allows — the overlapping-category edict ("sacrifices an artifact, a creature, an
     * enchantment, a land, and a planeswalker", Release). [optional] makes each pick "up to one".
     */
    fun chooseOnePerCategory(
        from: CollectionSlot,
        categories: List<GameObjectFilter>,
        name: String? = null,
        purpose: CategoryPickPurpose = CategoryPickPurpose.KEEP,
        distinctPicks: Boolean = false,
        optional: Boolean = false,
        chooser: Player? = null
    ): CollectionSlot {
        val slot = CollectionSlot(slotKey(if (purpose == CategoryPickPurpose.KEEP) "kept" else "picked", nextIndex(), name))
        steps += ChooseOnePerCategoryEffect(
            from = from.key,
            categories = categories,
            storeAs = slot.key,
            purpose = purpose,
            distinctPicks = distinctPicks,
            optional = optional,
            chooser = chooser
        )
        return slot
    }

    // =========================================================================
    // Filter / partition (no player choice)
    // =========================================================================

    private fun filterStep(
        from: CollectionSlot,
        matching: GameObjectFilter,
        relative: CollectionFilter?,
        name: String?,
        split: Boolean = false,
        restName: String? = null,
    ): FilterCollectionEffect {
        val index = nextIndex()
        return FilterCollectionEffect(
            from = from.key,
            filter = matching,
            collectionFilter = relative,
            storeMatching = slotKey("matching", index, name),
            storeNonMatching = if (split) slotKey("rest", index, restName) else null,
        ).also { steps += it }
    }

    private val FilterCollectionEffect.matchingSlot get() = CollectionSlot(storeMatching)

    private fun FilterCollectionEffect.splitSlots() =
        FilterSlots(matchingSlot, CollectionSlot(checkNotNull(storeNonMatching)))

    /** Keep only the cards in [from] matching [filter]. */
    fun filter(from: CollectionSlot, filter: GameObjectFilter, name: String? = null): CollectionSlot =
        filterStep(from, filter, null, name).matchingSlot

    /** Apply [filter] among the cards passing [matching], e.g. the greatest power among creatures. */
    fun filter(
        from: CollectionSlot,
        filter: CollectionFilter,
        matching: GameObjectFilter = GameObjectFilter.Any,
        name: String? = null
    ): CollectionSlot = filterStep(from, matching, filter, name).matchingSlot

    /** Partition [from] by [filter]. Cards outside [matching] also go into the rest. */
    fun filterSplit(
        from: CollectionSlot,
        filter: CollectionFilter,
        name: String? = null,
        restName: String? = null,
        matching: GameObjectFilter = GameObjectFilter.Any,
    ): FilterSlots = filterStep(from, matching, filter, name, split = true, restName = restName).splitSlots()

    /** Partition [from] by a [GameObjectFilter] into matching and non-matching slots. */
    fun filterSplit(
        from: CollectionSlot,
        filter: GameObjectFilter,
        name: String? = null,
        restName: String? = null
    ): FilterSlots = filterStep(from, filter, null, name, split = true, restName = restName).splitSlots()

    /**
     * Set difference: the members of [from] that are **not** in [minus]
     * ([CollectionFilter.ExcludeOtherCollection]). The "…and \<does something to\> the rest"
     * half of a choose-then-punish pipeline — pair with [chooseOnePerCategory] or a select step.
     */
    fun exclude(from: CollectionSlot, minus: CollectionSlot, name: String? = null): CollectionSlot =
        filter(from, CollectionFilter.ExcludeOtherCollection(minus.key), name = name)

    /**
     * Put the cards of every collection in [from] together into one pile and shuffle it
     * ([ShufflePileEffect]) — "exile it and the top card of your library in a face-down pile,
     * shuffle that pile". Face-down cards in the pile get fresh identities, so nobody can tell
     * afterwards which one went in where.
     */
    fun shufflePile(from: List<CollectionSlot>, name: String? = null): CollectionSlot {
        require(from.isNotEmpty()) { "shufflePile needs at least one collection" }
        val slot = CollectionSlot(slotKey("pile", nextIndex(), name))
        steps += ShufflePileEffect(from = from.map { it.key }, storeAs = slot.key)
        return slot
    }

    // =========================================================================
    // Capture / store
    // =========================================================================

    /** Snapshot the controller of each card in [from] as a parallel list ([CaptureControllersEffect]). */
    fun captureControllers(
        from: CollectionSlot,
        name: String? = null,
        asLastBlockedBy: EffectTarget? = null,
        capturePower: Boolean = false,
    ): CollectionSlot {
        val slot = CollectionSlot(slotKey("controllers", nextIndex(), name))
        steps += CaptureControllersEffect(from = from.key, storeAs = slot.key, asLastBlockedBy = asLastBlockedBy,
            capturePower = capturePower)
        return slot
    }

    /** Capture the name of the first card in [from] ([StoreCardNameEffect]). */
    fun storeCardName(from: CollectionSlot, name: String? = null): ChosenSlot {
        val slot = ChosenSlot(slotKey("cardName", nextIndex(), name))
        steps += StoreCardNameEffect(from = from.key, storeAs = slot.key)
        return slot
    }

    /**
     * Record [player] (default: the player this step resolves for — the iterated player inside
     * [forEachPlayerCollecting]) in a collection ([StorePlayerEffect]); read it back with
     * [CollectionSlot.asPlayers]. With [onlyIf], the player is recorded only when the condition
     * holds at that moment — "each player who can't …" snapshotted before anyone acts. With
     * [times], the player is recorded that many times — a tally read back per player with
     * [DynamicAmounts.tallyIn] ("for each 1 life they paid this way").
     */
    fun storePlayer(
        player: Player = Player.You,
        onlyIf: Condition? = null,
        name: String? = null,
        times: DynamicAmount? = null
    ): CollectionSlot {
        val slot = CollectionSlot(slotKey("players", nextIndex(), name))
        val store = StorePlayerEffect(storeAs = slot.key, player = player, times = times)
        steps += if (onlyIf == null) store else Effects.If(onlyIf, store)
        return slot
    }

    /**
     * Record [entity] (default: the object the enclosing [forEachInGroupCollecting] is visiting) in
     * a collection ([GatherCardsEffect] over [CardSource.Entity]) — [storePlayer]'s object twin.
     * With [onlyIf], it is recorded only when the condition holds at that moment, so a loop body
     * can sort its members: "flip a coin for each creature … destroy each creature whose coin comes
     * up tails" records a member only on a lost flip.
     */
    fun storeEntity(
        entity: EffectTarget.SingleEntity = EffectTarget.IterationEntity,
        onlyIf: Condition? = null,
        name: String? = null
    ): CollectionSlot {
        val slot = CollectionSlot(slotKey("entities", nextIndex(), name))
        val store = GatherCardsEffect(source = CardSource.Entity(entity), storeAs = slot.key)
        steps += if (onlyIf == null) store else Effects.If(onlyIf, store)
        return slot
    }

    /** Evaluate [amount] once and store it for later [NumberSlot.amount] reads ([StoreNumberEffect]). */
    fun storeNumber(amount: DynamicAmount, name: String? = null): NumberSlot {
        val slot = NumberSlot(slotKey("number", nextIndex(), name))
        steps += StoreNumberEffect(name = slot.key, amount = amount)
        return slot
    }

    /**
     * Run [sacrifice] — an instruction to sacrifice one permanent — and return what it sacrificed:
     * "Sacrifice a creature. … that creature …", "if a Goblin is sacrificed this way". Permanents
     * sacrificed to cast the spell are listed first, so a creature sacrificed for casualty would
     * otherwise be read in its place.
     *
     * For a spell, with up to three permanents sacrificed to cast it (casualty, Drought); past that it
     * reads nothing. Not for an ability: the count would include what was sacrificed to cast its source.
     * Give the pipeline a `descriptionOverride`; the choice of index doesn't read as a sentence.
     */
    fun sacrificing(sacrifice: Effect): SacrificedHere {
        val paid = storeNumber(DynamicAmounts.permanentsSacrificedThisWay())
        run(sacrifice)
        return SacrificedHere(paid)
    }

    /**
     * Player names a card ([ChooseOptionEffect] over [OptionType.CARD_NAME]); with
     * [excludeBasicLandNames], "choose a card name other than a basic land card name"; with
     * [pool] = [CardNamePool.NONLAND], "choose a nonland card name"; with [chooser] =
     * [Chooser.TargetPlayer], "target player chooses a card name" (Petra Sphinx). With
     * [recordOnSource], the name is also recorded durably on the source permanent for a later
     * resolution to read through `namedFromChosenComponent()` (Medomai's Prophecy). [sourceSlot]
     * records it under that slot instead, so one permanent can remember several names (Day of the Moon).
     */
    fun chooseCardName(
        prompt: String? = null,
        excludeBasicLandNames: Boolean = false,
        pool: CardNamePool = CardNamePool.ANY,
        chooser: Chooser = Chooser.Controller,
        recordOnSource: Boolean = false,
        name: String? = null,
        sourceSlot: ChoiceSlot? = null,
    ): ChosenSlot {
        val slot = ChosenSlot(slotKey("cardName", nextIndex(), name))
        steps += Effects.ChooseCardName(slot.key, prompt, excludeBasicLandNames, pool, chooser, recordOnSource, sourceSlot)
        return slot
    }

    /** Player chooses an option (creature type / color / card name / …) ([ChooseOptionEffect]). */
    fun chooseOption(
        optionType: OptionType,
        prompt: String? = null,
        excludedOptions: List<String> = emptyList(),
        recordOnSource: Boolean = false,
        name: String? = null
    ): ChosenSlot {
        val slot = ChosenSlot(slotKey("chosen", nextIndex(), name))
        steps += ChooseOptionEffect(
            optionType = optionType,
            storeAs = slot.key,
            prompt = prompt,
            excludedOptions = excludedOptions,
            recordOnSource = recordOnSource
        )
        return slot
    }

    /** Choose and remember a name for this permanent. No choice is made once the list is exhausted. */
    fun chooseUnusedCardName(names: List<String>, name: String? = null): ChosenSlot {
        require(names.isNotEmpty())
        val slot = ChosenSlot(slotKey("chosen", nextIndex(), name))
        steps += ChooseOptionEffect(
            optionType = OptionType.CARD_NAME,
            storeAs = slot.key,
            prompt = "Choose a card name that hasn't been chosen",
            unusedCardNames = names.distinct()
        )
        return slot
    }

    /** Each player chooses a creature type; the choices are stored as a list ([EachPlayerChoosesCreatureTypeEffect]). */
    fun eachPlayerChoosesCreatureType(name: String? = null): StringListSlot {
        val slot = StringListSlot(slotKey("chosenTypes", nextIndex(), name))
        steps += EachPlayerChoosesCreatureTypeEffect(storeAs = slot.key)
        return slot
    }

    /** Note a creature type not yet noted on the source ([NoteCreatureTypeEffect]). */
    fun noteCreatureType(prompt: String? = null, name: String? = null): ChosenSlot {
        val slot = ChosenSlot(slotKey("noted", nextIndex(), name))
        steps += NoteCreatureTypeEffect(storeAs = slot.key, prompt = prompt)
        return slot
    }

    /**
     * Select a target mid-resolution and store the chosen entity ids ([SelectTargetEffect]).
     * Only for non-targeting choices or choices that depend on earlier pipeline results —
     * printed "target" wording must use cast-time targeting instead. [prompt] replaces the
     * derived "Choose <requirement>" the player sees when the choice needs context to make sense.
     * [excluding] drops whatever earlier slots already hold, so "choose a second player … then a
     * third player" picks someone different each time (Gluntch, the Bestower). [atRandom] has the
     * engine pick one legal candidate uniformly at random with no decision — "choose an opponent at
     * random" (Vial Smasher the Fierce); the requirement must ask for exactly one.
     */
    fun selectTarget(
        requirement: TargetRequirement,
        nonTargeting: Boolean = false,
        name: String? = null,
        prompt: String? = null,
        excluding: List<CollectionSlot> = emptyList(),
        atRandom: Boolean = false
    ): CollectionSlot {
        val slot = CollectionSlot(slotKey("target", nextIndex(), name))
        steps += SelectTargetEffect(
            requirement = requirement,
            storeAs = slot.key,
            nonTargeting = nonTargeting,
            prompt = prompt,
            excluding = excluding.map { it.key },
            atRandom = atRandom
        )
        return slot
    }

    /** Select a source before another instruction determines how to change its damage. */
    fun chooseDamageSource(filter: GameObjectFilter = GameObjectFilter.Any): CollectionSlot {
        val slot = CollectionSlot(slotKey("damageSource", nextIndex(), null))
        steps += SelectTargetEffect(
            requirement = com.wingedsheep.sdk.scripting.targets.TargetObject(
                filter = com.wingedsheep.sdk.scripting.filters.unified.TargetFilter(filter)
            ),
            storeAs = slot.key,
            nonTargeting = true,
            damageSource = true,
            prompt = "Choose a source of damage"
        )
        return slot
    }

    /**
     * Create a copy of the card [source] refers to (CR 707.12) and store the copy
     * ([CopyCardIntoCollectionEffect]) — pair with a cast-from-collection effect.
     */
    fun copyCard(source: EffectTarget, name: String? = null): CollectionSlot {
        val slot = CollectionSlot(slotKey("copy", nextIndex(), name))
        steps += CopyCardIntoCollectionEffect(source = source, storeAs = slot.key)
        return slot
    }

    /** Copy [spell] on the stack, keeping its targets, and store the copy ([CopyTargetSpellEffect.storeCopiesAs]). */
    fun copySpell(spell: EffectTarget, name: String? = null): CollectionSlot {
        val slot = CollectionSlot(slotKey("spellCopy", nextIndex(), name))
        steps += Effects.CopyTargetSpell(spell, mayChooseNewTargets = false, storeCopiesAs = slot.key)
        return slot
    }

    /** Create the named card's copy outside the game (CR 707.13), ready to cast. */
    fun copyCardNamed(choice: ChosenSlot, name: String? = null): CollectionSlot {
        val slot = CollectionSlot(slotKey("copy", nextIndex(), name))
        steps += CopyCardIntoCollectionEffect(source = EffectTarget.Self, namedBy = choice.key, storeAs = slot.key)
        return slot
    }

    /** Create a copy of each card in [from] and store the copies ([CopyCollectionIntoCollectionEffect]). */
    fun copyCards(from: CollectionSlot, name: String? = null): CollectionSlot {
        val slot = CollectionSlot(slotKey("copies", nextIndex(), name))
        steps += CopyCollectionIntoCollectionEffect(from = from.key, storeAs = slot.key)
        return slot
    }

    // =========================================================================
    // Reveal / pile choice
    // =========================================================================

    /** Reveal the cards in [from] to all players ([RevealCollectionEffect]). */
    fun reveal(
        from: CollectionSlot,
        revealToSelf: Boolean = true,
        fromZone: Zone? = null,
        toZone: Zone? = null
    ) {
        nextIndex()
        steps += RevealCollectionEffect(from = from.key, revealToSelf = revealToSelf, fromZone = fromZone, toZone = toZone)
    }

    /**
     * Turn every face-down exiled card in [from] face up where it is, revealing it to all players
     * ([RevealCollectionEffect.turnFaceUp]) — "turn face up all cards exiled with ~".
     */
    fun turnFaceUp(from: CollectionSlot) {
        nextIndex()
        steps += RevealCollectionEffect(from = from.key, turnFaceUp = true)
    }

    /**
     * A player picks one of two (or, with [additionalPiles], more) piles; the pick is re-stored as
     * chosen and every other pile, merged, as other ([ChoosePileEffect]). [atRandom] has the engine
     * pick uniformly instead — "chooses one of their piles at random".
     */
    fun choosePile(
        pileA: CollectionSlot,
        pileB: CollectionSlot,
        pileALabel: String = "Pile 1",
        pileBLabel: String = "Pile 2",
        chooser: Chooser = Chooser.Controller,
        prompt: String? = null,
        chosenName: String? = null,
        otherName: String? = null,
        additionalPiles: List<CollectionSlot> = emptyList(),
        additionalPileLabels: List<String> = additionalPiles.indices.map { "Pile ${it + 3}" },
        atRandom: Boolean = false,
        faceDown: Boolean = false,
    ): PileSlots {
        val index = nextIndex()
        val chosen = CollectionSlot(slotKey("chosenPile", index, chosenName))
        val other = CollectionSlot(slotKey("otherPile", index, otherName))
        steps += ChoosePileEffect(
            pileA = pileA.key,
            pileB = pileB.key,
            pileALabel = pileALabel,
            pileBLabel = pileBLabel,
            chooser = chooser,
            storeChosenAs = chosen.key,
            storeOtherAs = other.key,
            prompt = prompt,
            additionalPiles = additionalPiles.map { it.key },
            additionalPileLabels = additionalPileLabels,
            atRandom = atRandom,
            faceDown = faceDown,
        )
        return PileSlots(chosen, other)
    }

    // =========================================================================
    // Move
    // =========================================================================

    /**
     * Move the cards in [from] to [destination] ([MoveCollectionEffect]). Prefer the named
     * shortcuts below ([destroy], [sacrifice], [discard], [exile], [toHand], [toGraveyard],
     * [toLibraryTop], [toLibraryBottom]) when one fits.
     *
     * @param filter only the cards in [from] matching this move; the rest stay where they are.
     * @param lookableInExile the controller may keep looking at face-down exiled cards.
     * @param attachTo the permanent an Aura/Equipment entering the battlefield attaches to.
     * @param auraHostFilter narrows the host each entering Aura's controller chooses.
     * @param storeMovedAs write the actual moves into an existing slot, replacing its contents.
     *   Prefer [moveTracked] for a fresh result that leaves the input intact.
     * @param attackDefender what each card put onto the battlefield tapped and attacking attacks.
     */
    fun move(
        from: CollectionSlot,
        destination: CardDestination,
        order: CardOrder = CardOrder.Preserve,
        revealed: Boolean = false,
        revealToSelf: Boolean = true,
        moveType: MoveType = MoveType.Default,
        linkToSource: Boolean = false,
        unlinkFromSource: Boolean = false,
        faceDown: FaceDownMode? = null,
        lookableInExile: Boolean = false,
        noRegenerate: Boolean = false,
        underOwnersControl: Boolean = false,
        addCounterType: CounterType? = null,
        markEnteredViaSourceAbility: Boolean = false,
        filter: GameObjectFilter? = null,
        attachTo: EffectTarget? = null,
        auraHostFilter: GameObjectFilter? = null,
        attackDefender: EnteringAttackDefender = EnteringAttackDefender.JOIN_SOURCE,
        entersWith: EntersWithCharacteristics? = null,
        storeMovedAs: CollectionSlot? = null,
        attackedPlayer: EffectTarget? = null,
        tappedIf: GameObjectFilter? = null,
        asPile: Boolean = false
    ) {
        nextIndex()
        steps += MoveCollectionEffect(
            from = from.key,
            storeMovedAs = storeMovedAs?.key,
            destination = destination,
            order = order,
            revealed = revealed,
            revealToSelf = revealToSelf,
            moveType = moveType,
            linkToSource = linkToSource,
            unlinkFromSource = unlinkFromSource,
            faceDown = faceDown,
            lookableInExile = lookableInExile,
            noRegenerate = noRegenerate,
            underOwnersControl = underOwnersControl,
            addCounterType = addCounterType,
            markEnteredViaSourceAbility = markEnteredViaSourceAbility,
            filter = filter,
            attachTo = attachTo,
            auraHostFilter = auraHostFilter,
            attackDefender = attackDefender,
            attackedPlayer = attackedPlayer,
            tappedIf = tappedIf,
            asPile = asPile,
            entersWith = entersWith
        )
    }

    /** Goad [target] and record it for "each creature goaded this way". */
    fun goad(target: EffectTarget, name: String? = null): CollectionSlot {
        val slot = CollectionSlot(slotKey("goaded", nextIndex(), name))
        steps += com.wingedsheep.sdk.scripting.effects.GoadEffect(target, storeGoadedAs = slot.key)
        return slot
    }

    /**
     * Like [move], but also records which cards actually moved ([MoveCollectionEffect.storeMovedAs])
     * — "exile … then return the cards exiled this way", where a replacement or a card that left
     * first can make the moved set smaller than [from].
     */
    fun moveTracked(
        from: CollectionSlot,
        destination: CardDestination,
        order: CardOrder = CardOrder.Preserve,
        revealed: Boolean = false,
        revealToSelf: Boolean = true,
        moveType: MoveType = MoveType.Default,
        linkToSource: Boolean = false,
        unlinkFromSource: Boolean = false,
        faceDown: FaceDownMode? = null,
        lookableInExile: Boolean = false,
        noRegenerate: Boolean = false,
        underOwnersControl: Boolean = false,
        addCounterType: CounterType? = null,
        markEnteredViaSourceAbility: Boolean = false,
        filter: GameObjectFilter? = null,
        attachTo: EffectTarget? = null,
        auraHostFilter: GameObjectFilter? = null,
        entersWith: EntersWithCharacteristics? = null,
        name: String? = null,
        attackDefender: EnteringAttackDefender = EnteringAttackDefender.JOIN_SOURCE,
        attackedPlayer: EffectTarget? = null,
        asPile: Boolean = false
    ): CollectionSlot {
        // Reserve this step's output. The move itself advances the index once.
        val slot = CollectionSlot(slotKey("moved", shared.stepIndex, name))
        move(
            from, destination, order = order, revealed = revealed, revealToSelf = revealToSelf,
            moveType = moveType, linkToSource = linkToSource, unlinkFromSource = unlinkFromSource,
            faceDown = faceDown, lookableInExile = lookableInExile, noRegenerate = noRegenerate,
            underOwnersControl = underOwnersControl, addCounterType = addCounterType,
            markEnteredViaSourceAbility = markEnteredViaSourceAbility, filter = filter,
            attachTo = attachTo, auraHostFilter = auraHostFilter, attackDefender = attackDefender,
            entersWith = entersWith, storeMovedAs = slot, attackedPlayer = attackedPlayer, asPile = asPile
        )
        return slot
    }

    /** Destroy the permanents in [from] (move to owners' graveyards with [MoveType.Destroy]). */
    fun destroy(from: CollectionSlot, noRegenerate: Boolean = false) =
        move(from, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy, noRegenerate = noRegenerate)

    /** Sacrifice the permanents in [from] (owners' graveyards, [MoveType.Sacrifice]). */
    fun sacrifice(from: CollectionSlot) =
        move(from, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Sacrifice)

    /**
     * Discard the cards in [from] ([MoveType.Discard]) — they go to their owner's graveyard and
     * fire discard triggers. [player] names whose hand they leave ("that player discards …").
     */
    fun discard(from: CollectionSlot, player: Player = Player.You) {
        val selection = steps.lastOrNull() as? SelectFromCollectionEffect
        if (selection?.storeSelected == from.key && selection.selection is SelectionMode.Random) {
            steps[steps.lastIndex] = selection.copy(randomDiscard = true)
        }
        move(from, CardDestination.ToZone(Zone.GRAVEYARD, player), moveType = MoveType.Discard)
    }

    /**
     * Soulbond-pair the creature in [from] with the pipeline's source (CR 702.95a). An empty
     * [from] is a no-op, so this is also the landing spot for a declined "you may pair".
     */
    fun pairWithSource(from: CollectionSlot) {
        steps += PairWithSourceEffect(from = from.key)
    }

    /** Exile the cards in [from]. */
    fun exile(
        from: CollectionSlot,
        owner: Player = Player.You,
        faceDown: FaceDownMode? = null,
        linkToSource: Boolean = false,
        asPile: Boolean = false
    ) = move(
        from, CardDestination.ToZone(Zone.EXILE, owner),
        faceDown = faceDown, linkToSource = linkToSource, asPile = asPile
    )

    /** Put the cards in [from] into [player]'s hand. */
    fun toHand(from: CollectionSlot, player: Player = Player.You, revealed: Boolean = false) =
        move(from, CardDestination.ToZone(Zone.HAND, player), revealed = revealed)

    /** Put the cards in [from] into [player]'s graveyard. */
    fun toGraveyard(from: CollectionSlot, player: Player = Player.You) =
        move(from, CardDestination.ToZone(Zone.GRAVEYARD, player))

    /** Put the cards in [from] on top of [player]'s library. */
    fun toLibraryTop(
        from: CollectionSlot,
        player: Player = Player.You,
        order: CardOrder = CardOrder.ControllerChooses
    ) = move(from, CardDestination.ToZone(Zone.LIBRARY, player, ZonePlacement.Top), order = order)

    /** Put the cards in [from] on the bottom of [player]'s library. */
    fun toLibraryBottom(
        from: CollectionSlot,
        player: Player = Player.You,
        order: CardOrder = CardOrder.ControllerChooses
    ) = move(from, CardDestination.ToZone(Zone.LIBRARY, player, ZonePlacement.Bottom), order = order)

    // =========================================================================
    // Branching / iteration
    // =========================================================================

    /**
     * Run [block] only if [collection] holds at least [minSize] cards (optionally narrowed by
     * [filter]) — serializes to [ConditionalOnCollectionEffect]. Chain `orElse { }` for the
     * empty branch. Handles from the outer scope are visible inside the branch (the engine's
     * `EffectContext` branches share the surrounding scope).
     */
    fun ifNotEmpty(
        collection: CollectionSlot,
        filter: GameObjectFilter = GameObjectFilter.Any,
        minSize: Int = 1,
        countDistinctCardTypes: Boolean = false,
        block: PipelineBuilder.() -> Unit
    ): ConditionalHandle {
        nextIndex()
        val stepPosition = steps.size
        steps += ConditionalOnCollectionEffect(
            collection = collection.key,
            ifNotEmpty = nestedAsEffect(block),
            minSize = minSize,
            countDistinctCardTypes = countDistinctCardTypes,
            filter = filter
        )
        return ConditionalHandle(stepPosition)
    }

    /** Continuation handle returned by [ifNotEmpty] so the else-branch can be chained. */
    inner class ConditionalHandle internal constructor(private val stepPosition: Int) {
        /** The branch to run when the collection check fails. */
        infix fun orElse(block: PipelineBuilder.() -> Unit) {
            val conditional = steps[stepPosition] as ConditionalOnCollectionEffect
            require(conditional.ifEmpty == null) { "orElse { } may only be chained once" }
            steps[stepPosition] = conditional.copy(ifEmpty = nestedAsEffect(block))
        }
    }

    /**
     * Iterate the unique controllers captured by [captureControllers] for cards that appear in
     * [collection], running [block] once per controller ([ForEachCapturedControllerEffect]).
     * The block receives the per-controller tally as a [NumberSlot].
     */
    fun forEachCaptured(
        collection: CollectionSlot,
        original: CollectionSlot,
        controllers: CollectionSlot,
        countName: String? = null,
        includeEmpty: Boolean = false,
        block: PipelineBuilder.(count: NumberSlot) -> Unit
    ) {
        val count = NumberSlot(slotKey("count", nextIndex(), countName))
        steps += ForEachCapturedControllerEffect(
            collection = collection.key,
            originalCollection = original.key,
            controllerSnapshot = controllers.key,
            countVariable = count.key,
            includeEmpty = includeEmpty,
            effects = PipelineBuilder(shared).apply { block(count) }.steps.toList()
        )
    }

    /**
     * Like [forEachCaptured], collecting one or more lists in controller order. All choices
     * finish before a subsequent move acts on the cards together.
     */
    fun forEachCapturedCollecting(
        collection: CollectionSlot,
        original: CollectionSlot,
        controllers: CollectionSlot,
        block: PipelineBuilder.(count: NumberSlot) -> List<CollectionSlot>
    ): List<CollectionSlot> {
        val count = NumberSlot(slotKey("count", nextIndex(), null))
        return collecting("forEachCapturedCollecting", { block(count) }) { body, outputs, _ ->
            ForEachCapturedControllerEffect(
                collection = collection.key,
                originalCollection = original.key,
                controllerSnapshot = controllers.key,
                countVariable = count.key,
                effects = listOf(body),
                collectCollections = outputs,
            )
        }
    }

    /**
     * Run [block] once per kind of counter among the permanents matching [filter]
     * ([com.wingedsheep.sdk.scripting.effects.IterationSpace.CounterKindsAmong]). Inside, the
     * visited kind is what `Effects.AddCountersOfChosenKind(kindFrom = CounterKindSource.ITERATION)`
     * places and what a `{counter}` placeholder in a selection prompt names; collections made
     * before the loop stay readable — "then for each kind of counter among creatures you control,
     * put a counter of that kind on either of those tokens" (Exotic Pets).
     */
    fun forEachCounterKindAmong(filter: GroupFilter, block: PipelineBuilder.() -> Unit) {
        steps += com.wingedsheep.sdk.scripting.effects.ForEachCounterKindAmongEffect(filter, nestedAsEffect(block))
    }

    /**
     * Run [block] once per player matching [players], the iterated player being `Player.You` inside
     * ([com.wingedsheep.sdk.scripting.effects.IterationSpace.Players]). Unlike a bare
     * `Effects.ForEachPlayer`, every collection this pipeline made **before** the loop stays readable
     * in each iteration (`readsCollections`), as it stood at loop start; whatever the body itself
     * gathers is still per-player. "Each player creates a 1/1 black Rat … for each 1 life they paid
     * this way" (Plague of Vermin) reads the tally kept before the loop:
     * `forEachPlayer(EachStartingWithYou) { run(CreateToken(count = DynamicAmounts.tallyIn(lifePaid), …)) }`.
     */
    fun forEachPlayer(players: Player, block: PipelineBuilder.() -> Unit) {
        val before = shared.usedKeys.toList()
        nextIndex()
        val inner = PipelineBuilder(shared)
        inner.block()
        val body = inner.asBody("forEachPlayer { }")
        steps += ForEachEffect(
            space = IterationSpace.Players(players, readsCollections = before),
            body = body
        )
    }

    /**
     * Collect one result per iteration into a single slot. Inside [block], `Player.You` is the
     * current player. Each iteration starts with fresh collections. Gather what you need inside
     * the block. Use [forEachPlayerCollecting] when several results must stay separate.
     *
     *     val discards = collectFrom(Player.ActivePlayerFirst) {
     *         chooseExactly(1, gather(Zone.HAND), prompt = "Choose a card to discard")
     *     }
     *     discard(discards)
     */
    fun collectFrom(players: Player, block: PipelineBuilder.() -> CollectionSlot): CollectionSlot =
        forEachPlayerCollecting(players) { listOf(block()) }.single()

    /** Visit the same starting seat either way around the table. */
    fun collectFrom(
        players: Player,
        direction: SeatDirection,
        block: PipelineBuilder.() -> CollectionSlot,
    ): CollectionSlot = collecting("collectFrom", { listOf(block()) }) { body, outputs, _ ->
        ForEachEffect(IterationSpace.Players(players, direction = direction), body, outputs)
    }.single()

    /** Standalone patterns can retain a published name for the combined result. */
    internal fun collectFrom(
        players: Player,
        name: String?,
        block: PipelineBuilder.() -> CollectionSlot
    ): CollectionSlot = collectPlayers(players, name) { listOf(block()) }.single()

    /**
     * For each player, the spell or ability's controller may choose a different permanent.
     * Return two parallel collections, omitting players for whom nothing was chosen. No
     * permanent changes zones or taps while the choices are being made.
     */
    fun chooseOnePerPlayer(
        players: Player, candidates: CollectionSlot, prompt: String
    ): Pair<CollectionSlot, CollectionSlot> {
        val selected = CollectionSlot(slotKey("chosen", nextIndex(), null))
        val paired = CollectionSlot(slotKey("players", nextIndex(), null))
        val inner = PipelineBuilder(shared)
        val choice = inner.chooseUpTo(
            1, inner.exclude(candidates, selected), chooser = Chooser.SourceController,
            prompt = prompt, useTargetingUI = true
        )
        val player = inner.storePlayer(onlyIf = inner.whenMatches(choice))
        steps += ForEachEffect(
            IterationSpace.Players(players, readsCollections = listOf(candidates.key, selected.key)),
            inner.asBody("chooseOnePerPlayer"),
            mapOf(choice.key to selected.key, player.key to paired.key)
        )
        return selected to paired
    }

    /** Bind each chosen permanent and its associated player to an independent reflexive trigger. */
    fun forEachPair(objects: CollectionSlot, players: CollectionSlot, effect: Effect) {
        nextIndex()
        steps += ForEachEffect(IterationSpace.Collection(objects.key, players.key), effect)
    }

    /** As for players, with each matching permanent bound to [EffectTarget.IterationEntity]. */
    fun collectFrom(group: GroupFilter, block: PipelineBuilder.() -> CollectionSlot): CollectionSlot =
        forEachInGroupCollecting(group) { listOf(block()) }.single()

    /** Snapshot players satisfying [condition], which may read earlier slots, with `Player.You` bound to each. */
    fun filter(players: Player, condition: Condition): CollectionSlot =
        forEachPlayerAccumulating(players) { storePlayer(onlyIf = condition) }

    /**
     * Run [block] once per player matching [players] (the iterated player is `Player.You` inside,
     * with a fresh collection scope per iteration) and return, for each collection handle [block]
     * returns, the union of that collection across every iteration
     * ([com.wingedsheep.sdk.scripting.effects.ForEachPlayerCollectingEffect]) — "each player
     * chooses …; then destroy everything nobody chose".
     */
    fun forEachPlayerCollecting(
        players: Player,
        block: PipelineBuilder.() -> List<CollectionSlot>
    ): List<CollectionSlot> = collectPlayers(players, null, block)

    private fun collectPlayers(
        players: Player,
        outputName: String?,
        block: PipelineBuilder.() -> List<CollectionSlot>
    ): List<CollectionSlot> = collecting("forEachPlayerCollecting", block, outputName) { body, outputs, _ ->
        ForEachEffect(IterationSpace.Players(players), body, outputs)
    }

    /**
     * Each player in [players] privately chooses [count] cards from their own hand, then
     * all choices are discarded together. Use the returned slot for "discarded this way".
     */
    fun discardTogether(players: Player, count: Int = 1): CollectionSlot =
        discardTogether(players, DynamicAmount.Fixed(count))

    /** Evaluate [count] for each player before moving any cards. */
    fun discardTogether(players: Player, count: DynamicAmount): CollectionSlot =
        discardTogether(if (players == Player.Each) Player.ActivePlayerFirst else players, null) {
            val prompt = if (count is DynamicAmount.Fixed) HandPatterns.choosePrompt(count.amount, "discard")
                else "Choose cards to discard"
            chooseExactly(count, gather(Zone.HAND), prompt = prompt)
        }

    /** Standalone patterns can preserve published slot names or choose any number. */
    internal fun discardTogether(
        players: Player,
        name: String?,
        choose: PipelineBuilder.() -> CollectionSlot
    ): CollectionSlot {
        val cards = collectFrom(players, name, choose)
        discard(cards)
        return cards
    }

    /**
     * Each player keeps [count] matching permanents they control, or all if they have fewer.
     * Everyone chooses in turn order before a single sacrifice of the combined remainder.
     * A dynamic count is evaluated for the choosing player against the still-intact battlefield.
     */
    fun eachPlayerKeepsAndSacrificesRest(count: DynamicAmount, filter: GameObjectFilter = GameObjectFilter.Permanent) {
        val (_, unkept) = forEachPlayerCollecting(Player.ActivePlayerFirst) {
            val pool = gather(CardSource.ControlledPermanents(Player.You, filter))
            val (kept, rest) = chooseExactlySplit(
                count, from = pool,
                selectedLabel = "Keep",
                remainderLabel = "Sacrifice",
                prompt = "Choose ${filter.keepNounPhrase(count, "you control")} to keep. Sacrifice the rest.",
                useTargetingUI = true
            )
            // Collect the public picks so later players can see them while choosing.
            listOf(kept, rest)
        }
        sacrifice(unkept)
    }

    /** Fixed-count version of [eachPlayerKeepsAndSacrificesRest]. */
    fun eachPlayerKeepsAndSacrificesRest(count: Int, filter: GameObjectFilter = GameObjectFilter.Permanent) =
        eachPlayerKeepsAndSacrificesRest(DynamicAmount.Fixed(count), filter)

    /**
     * Run [block] once per battlefield entity matching [filter] (snapshotted first; the visited
     * entity is `EffectTarget.IterationEntity` inside) and return, for each collection handle
     * [block] returns, the union of that collection across every iteration
     * ([com.wingedsheep.sdk.scripting.effects.ForEachInGroupCollectingEffect]) — the group twin of
     * [forEachPlayerCollecting]. The follow-up then acts on all of them at once: Rakdos, the
     * Showstopper's `forEachInGroupCollecting(…) { val heads = runStoringNumber { FlipCoins(1, it) };
     * listOf(storeEntity(onlyIf = heads is 0)) }` then `destroy(tails)`.
     */
    fun forEachInGroupCollecting(
        filter: GroupFilter,
        block: PipelineBuilder.() -> List<CollectionSlot>
    ): List<CollectionSlot> = collecting("forEachInGroupCollecting", block) { body, outputs, _ ->
        ForEachEffect(IterationSpace.Group(filter), body, outputs)
    }

    /**
     * [forEachInGroupCollecting] for one collection whose **running union is visible to the body**:
     * [block] receives `soFar` — everything earlier iterations recorded — and returns this
     * iteration's handle, which is appended to it. The body can then exclude what earlier
     * members already found, so repeated finds stay distinct. "For each creature you control, you
     * may search your library for a creature card with the same name as that creature. Put those
     * cards onto the battlefield" (Doubling Chant): two Grizzly Bears find two different Bears —
     * `gather(library, SharesNameWith(IterationEntity))` then `exclude(it, soFar)` before choosing.
     * Same engine effect ([com.wingedsheep.sdk.scripting.effects.ForEachInGroupCollectingEffect]):
     * the loop already publishes the aggregate to the outer scope after each iteration.
     */
    fun forEachInGroupAccumulating(
        filter: GroupFilter,
        block: PipelineBuilder.(soFar: CollectionSlot) -> CollectionSlot
    ): CollectionSlot = forEachAccumulating(IterationSpace.Group(filter), "forEachInGroupAccumulating", block)

    /**
     * [forEachInGroupAccumulating] over the members of a pipeline [collection] (snapshotted when the
     * loop starts) instead of a battlefield group — for "choose N permanents you control. For each
     * of those permanents, you may search your library for a card with the same name as that
     * permanent" (Clarion Ultimatum): `chooseExactly(5, …)` first, then this loop with the same
     * `exclude(same, soFar)` body, so two chosen same-named permanents find two different cards.
     * Lowers to [com.wingedsheep.sdk.scripting.effects.ForEachEffect] over
     * [IterationSpace.Collection] with the same `collectCollections` reducer.
     */
    fun forEachInCollectionAccumulating(
        collection: CollectionSlot,
        block: PipelineBuilder.(soFar: CollectionSlot) -> CollectionSlot
    ): CollectionSlot =
        forEachAccumulating(IterationSpace.Collection(collection.key), "forEachInCollectionAccumulating", block)

    /** Each player sees both the outer collections and earlier players' picks, then adds their own. */
    fun forEachPlayerAccumulating(
        players: Player,
        block: PipelineBuilder.(soFar: CollectionSlot) -> CollectionSlot
    ): CollectionSlot = forEachAccumulating(IterationSpace.Players(players), "forEachPlayerAccumulating", block)

    private fun forEachAccumulating(
        space: IterationSpace,
        verb: String,
        block: PipelineBuilder.(soFar: CollectionSlot) -> CollectionSlot
    ): CollectionSlot {
        nextIndex()
        val aggregate = CollectionSlot(slotKey("collected", nextIndex(), null))
        val readable = if (space is IterationSpace.Players) shared.usedKeys.toList() else emptyList()
        val inner = PipelineBuilder(shared)
        val each = inner.block(aggregate)
        val body = inner.asBody("$verb { }")
        require(each.key != aggregate.key) { "$verb { } must return this iteration's slot, not soFar" }
        steps += ForEachEffect(
            space = if (space is IterationSpace.Players) space.copy(readsCollections = readable) else space,
            body = body,
            collectCollections = mapOf(each.key to aggregate.key)
        )
        return aggregate
    }

    /**
     * Run [block] as the body of a do-while loop ([com.wingedsheep.sdk.scripting.effects.RepeatWhileEffect])
     * — once, then again while [repeatCondition] holds — and return, for each collection handle
     * [block] returns, the union of that collection across every pass. Each pass starts from a
     * fresh collection scope, so the body re-gathers what it needs; only the returned handles
     * outlive it. "…then you exile a card from it. Repeat this process until all cards in that
     * hand have been exiled. That player returns the cards they exiled this way to their hand"
     * (Struggle for Sanity).
     */
    fun repeatCollecting(
        repeatCondition: RepeatCondition,
        block: PipelineBuilder.() -> List<CollectionSlot>
    ): List<CollectionSlot> = repeatCollecting(repeatWhile = { repeatCondition }, block = block)

    /**
     * [repeatCollecting] whose repeat condition is built from the collections [block] returns, so it
     * can test what the pass just produced — the condition reads each handle as *that pass's* value,
     * the returned aggregates hold every pass. "Starting with you, each player may pay any amount of
     * life. Repeat this process until no one pays life" (Plague of Vermin) repeats while the pass's
     * payers are non-empty: `repeatCollecting(repeatWhile = { (paid) -> WhileCondition(
     * CollectionContainsMatch(paid)) }) { listOf(collectFrom(…) { … }) }`.
     */
    fun repeatCollecting(
        repeatWhile: (List<CollectionSlot>) -> RepeatCondition,
        block: PipelineBuilder.() -> List<CollectionSlot>
    ): List<CollectionSlot> = collecting("repeatCollecting", block) { body, outputs, pass ->
        RepeatWhileEffect(body, repeatWhile(pass), outputs)
    }

    /**
     * [repeatCollecting] for one collection whose **running union is visible to the body**: [block]
     * receives `soFar`, everything earlier passes recorded (empty in the first pass), and returns
     * this pass's handle together with the condition for another pass. The do-while twin of
     * [forEachInGroupAccumulating]. "Target opponent chooses a card in your graveyard. You may pay
     * {B}. If you do, repeat this process except that opponent can't choose a card already chosen"
     * (Shrouded Lore): `chooseExactly(1, exclude(graveyard, soFar), …)`, then
     * `filter(chosen, CollectionFilter.LastAdded)` on the returned union for "the last chosen card".
     * The condition reads this pass's slots only, never `soFar`.
     */
    fun repeatAccumulating(
        block: PipelineBuilder.(soFar: CollectionSlot) -> Pair<CollectionSlot, RepeatCondition>
    ): CollectionSlot {
        nextIndex()
        val aggregate = CollectionSlot(slotKey("collected", nextIndex(), null))
        val inner = PipelineBuilder(shared)
        val (pass, repeatCondition) = inner.block(aggregate)
        val body = inner.asBody("repeatAccumulating { }")
        require(pass.key != aggregate.key) { "repeatAccumulating { } must return this pass's slot, not soFar" }
        steps += RepeatWhileEffect(body, repeatCondition, mapOf(pass.key to aggregate.key))
        return aggregate
    }

    /** Allocate outputs in return order, after the body, so nested loops keep stable slot names. */
    private fun collecting(
        verb: String,
        block: PipelineBuilder.() -> List<CollectionSlot>,
        outputName: String? = null,
        loop: (Effect, Map<String, String>, List<CollectionSlot>) -> Effect
    ): List<CollectionSlot> {
        nextIndex()
        val inner = PipelineBuilder(shared)
        val local = inner.block()
        val body = inner.asBody("$verb { }")
        require(local.distinct().size == local.size) { "$verb { } must return distinct collection slots" }
        val outputs = local.associate { it.key to slotKey("collected", nextIndex(), outputName) }
        steps += loop(body, outputs, local)
        return outputs.values.map(::CollectionSlot)
    }

    /**
     * Run [block] as the body of a do-while loop ([com.wingedsheep.sdk.scripting.effects.RepeatWhileEffect])
     * whose [RepeatCondition] [block] returns — so the condition can read the slots the body just
     * filled, which a condition fixed up front cannot name. "Roll a d20. … 15—20 | Create one of
     * those tokens. You may roll again." (Delina, Wild Mage) returns a
     * [RepeatCondition.PlayerChooses] whose `onlyIf` compares the pass's roll. Each pass starts from a
     * fresh collection scope; nothing the body stores outlives the loop.
     */
    fun repeatProcess(block: PipelineBuilder.() -> RepeatCondition) {
        nextIndex()
        val inner = PipelineBuilder(shared)
        val repeatCondition = inner.block()
        val body = inner.asBody("repeatProcess { }")
        steps += RepeatWhileEffect(
            body = body,
            repeatCondition = repeatCondition,
        )
    }

    // =========================================================================
    // Escape hatches
    // =========================================================================

    /** Append any non-pipeline [Effect] verbatim (a draw, a damage, a shuffle, …). */
    fun run(effect: Effect) {
        nextIndex()
        steps += effect
    }

    /**
     * Wrap a nested pipeline in [wrap] and return the collection it writes when that branch runs.
     * The nested step allocates its own slot, so no second key is needed to collect the result.
     * For example, `runCollecting({ Effects.May(it) }) { storePlayer() }` records only players
     * who accept the choice inside [collectFrom].
     */
    fun runCollecting(
        wrap: (Effect) -> Effect,
        block: PipelineBuilder.() -> CollectionSlot
    ): CollectionSlot {
        val inner = PipelineBuilder(shared)
        val output = inner.block()
        steps += wrap(inner.asBody("runCollecting { }"))
        return output
    }

    /**
     * Run an effect that is not a pipeline step but *writes* a collection under a key it is
     * handed — `Effects.DestroyAll(filter, storeDestroyedAs = it)`, `Patterns.Exile.impulse(…,
     * storeAs = it)` — and return a typed handle to what it wrote. The key is generated, so the
     * producer and every reader stay linked by the handle rather than by a spelled-out string.
     */
    fun runStoringCollection(effect: (key: String) -> Effect): CollectionSlot =
        runStoringCollection(null, effect)

    /** Standalone patterns can keep the published name of a collection written by another effect. */
    internal fun runStoringCollection(name: String?, effect: (key: String) -> Effect): CollectionSlot {
        val slot = CollectionSlot(slotKey("stored", nextIndex(), name))
        steps += effect(slot.key)
        return slot
    }

    /**
     * Roll once. Return handles for [resultSets] in input order, then for [parities].
     * Test parity on final values, including those outside the die's natural range.
     * All slots are fresh, so separate rolls cannot accidentally share a tally.
     */
    fun rollDice(
        count: DynamicAmount = DynamicAmount.Fixed(1),
        sides: Int = 6,
        player: EffectTarget = EffectTarget.Controller,
        resultSets: List<Set<Int>> = emptyList(),
        parities: List<com.wingedsheep.sdk.scripting.Parity> = emptyList(),
    ): List<NumberSlot> {
        val slots = List(resultSets.size + parities.size) { NumberSlot(slotKey("diceCount", nextIndex(), null)) }
        steps += Effects.RollDice(
            count, sides, player,
            resultCounts = resultSets.indices.associate { slots[it].key to resultSets[it] },
            parityCounts = parities.indices.associate { slots[it + resultSets.size].key to parities[it] }
        )
        return slots
    }

    /**
     * "Starting with you, each player votes for [choices]" ([Effects.Vote]). Returns one numeric
     * handle per choice, in input order, holding how many votes that choice received:
     * `val (wild, free) = vote("wild", "free")`.
     */
    fun vote(vararg choices: String): List<NumberSlot> {
        val slots = choices.map { NumberSlot(slotKey("votes", nextIndex(), null)) }
        steps += Effects.Vote(choices.toList(), slots.zip(choices).associate { (slot, choice) -> slot.key to choice })
        return slots
    }

    /** Public vote retaining every voter (in voting order, including duplicates) for each choice. */
    fun recordVotes(vararg choices: String): List<CollectionSlot> {
        val slots = choices.map { CollectionSlot(slotKey("voters", nextIndex(), null)) }
        steps += Effects.Vote(choices.toList(), storeVoters = slots.zip(choices).associate { (slot, choice) -> slot.key to choice })
        return slots
    }

    /** Public object vote, returning every object with the most votes. */
    fun vote(from: CollectionSlot): CollectionSlot = runStoringCollection { Effects.Vote(from, it) }

    /** Every ballot, including repeated votes for the same object. */
    fun secretVote(from: CollectionSlot, excludeVoter: Boolean = false): CollectionSlot =
        runStoringCollection { Effects.SecretVote(from, it, excludeVoter) }

    /** Call to the Void. Each player chooses from each nonempty group before anyone reveals. */
    fun secretlyChooseControlledAndOther(from: CollectionSlot): CollectionSlot =
        runStoringCollection { output ->
            Effects.SecretChoice(
                com.wingedsheep.sdk.scripting.effects.SecretChoice.Entity(
                    from.key, optional = false, storeChosen = output, onePerControlGroup = true,
                )
            )
        }

    /**
     * "Each opponent secretly chooses A or B, then the choices are revealed." Returns one collection
     * per choice holding the players who chose it. This isn't a vote; see [secretVote] for one.
     */
    fun opponentsSecretlyChoose(vararg choices: String): List<CollectionSlot> {
        val slots = choices.map { CollectionSlot(slotKey("choosers", nextIndex(), null)) }
        steps += Effects.SecretChoice(
            com.wingedsheep.sdk.scripting.effects.SecretChoice.Word(
                choices.toList(), slots.zip(choices).associate { (slot, choice) -> slot.key to choice }
            ),
            participants = listOf(Player.EachOpponent),
        )
        return slots
    }

    /** One collection per choice containing everyone who voted for it, once per vote. */
    fun secretVote(vararg choices: String): List<CollectionSlot> {
        val slots = choices.map { CollectionSlot(slotKey("voters", nextIndex(), null)) }
        steps += Effects.SecretVote(choices.toList(), slots.zip(choices).associate { (slot, choice) -> slot.key to choice })
        return slots
    }

    /**
     * Roll two dice as one event and let the controller choose which result to use first.
     * Both branches see the same pair of kept results, even with additional dice.
     */
    fun rollTwoAndChoose(
        sides: Int,
        first: String,
        second: String,
        payoff: (DynamicAmount, DynamicAmount) -> Effect,
    ) {
        val a = NumberSlot(slotKey("die", nextIndex(), null))
        val b = NumberSlot(slotKey("die", nextIndex(), null))
        steps += Effects.RollDice(
            count = DynamicAmount.Fixed(2), sides = sides, storeResultsAs = listOf(a.key, b.key)
        )
        fun choice(x: NumberSlot, y: NumberSlot) = com.wingedsheep.sdk.scripting.effects.EffectChoice(
            label = "$first {number:${x.key}}, $second {number:${y.key}}",
            effect = payoff(x.amount, y.amount)
        )
        steps += Effects.ChooseAction(listOf(choice(a, b), choice(b, a)))
    }

    /**
     * Roll one batch and return a numeric handle to its *result* — the sum of every kept die's
     * natural result plus [modifier] (CR 706.2), summed over every roller when [player] names
     * several. For one die rolled by one player that is the die's result, which a
     * results table reads with `Conditions.CompareAmounts` (CR 706.3a); a negative [modifier] is
     * "roll a d20 and subtract X" and may push the result to zero or below.
     */
    fun rollDiceResult(
        count: DynamicAmount = DynamicAmount.Fixed(1),
        sides: Int = 6,
        player: EffectTarget = EffectTarget.Controller,
        modifier: DynamicAmount = DynamicAmount.Fixed(0),
        keepHighestOnly: Boolean = false,
    ): NumberSlot {
        val slot = NumberSlot(slotKey("diceResult", nextIndex(), null))
        steps += Effects.RollDice(
            count, sides, player, modifier = modifier, storeTotalAs = slot.key, keepHighestOnly = keepHighestOnly
        )
        return slot
    }

    /**
     * Run [block] only if [condition] holds at this point of the pipeline ([Effects.If]). Handles
     * from the outer scope — a [rollDiceResult] result, a gathered collection — are visible inside.
     */
    fun ifThen(condition: Condition, block: PipelineBuilder.() -> Unit) {
        nextIndex()
        steps += Effects.If(condition, nestedAsEffect(block))
    }

    /** Like [runStoringCollection], for an effect that records a number (`storeHeadsAs = it`). */
    fun runStoringNumber(effect: (key: String) -> Effect): NumberSlot {
        val slot = NumberSlot(slotKey("storedNumber", nextIndex(), null))
        steps += effect(slot.key)
        return slot
    }

    /** Like [runStoringCollection], for an effect that records a chosen value (a name, a type). */
    fun runStoringChoice(effect: (key: String) -> Effect): ChosenSlot {
        val slot = ChosenSlot(slotKey("storedChoice", nextIndex(), null))
        steps += effect(slot.key)
        return slot
    }

    /** Condition that [collection] currently holds a card matching [filter] ([CollectionContainsMatch]). */
    fun whenMatches(collection: CollectionSlot, filter: GameObjectFilter = GameObjectFilter.Any): Condition =
        CollectionContainsMatch(collection.key, filter)

    companion object {
        /** Key namespaces of the pipelines currently being built on this thread, innermost last. */
        private val building: ThreadLocal<ArrayDeque<Shared>> = ThreadLocal.withInitial { ArrayDeque() }

        /**
         * A reusable SDK pattern has fixed slot names consumed by existing effects and events.
         * Expanding it must not consume indices or reserve names in the caller's pipeline.
         * Only the builder namespace is local. The engine still sees the same named collections.
         */
        internal fun namedPattern(
            descriptionOverride: String? = null,
            block: PipelineBuilder.() -> Unit
        ): CompositeEffect = build(Shared(), false, descriptionOverride, emptyList(), block)

        // Ordinary nested pipelines share their caller's counter so generated names never collide.
        internal fun build(
            stopOnError: Boolean,
            descriptionOverride: String?,
            descriptionAmounts: List<DynamicAmount>,
            block: PipelineBuilder.() -> Unit
        ): CompositeEffect = build(
            building.get().lastOrNull() ?: Shared(), stopOnError, descriptionOverride, descriptionAmounts, block
        )

        private fun build(
            shared: Shared,
            stopOnError: Boolean,
            descriptionOverride: String?,
            descriptionAmounts: List<DynamicAmount>,
            block: PipelineBuilder.() -> Unit
        ): CompositeEffect {
            building.get().addLast(shared)
            val builder = try {
                PipelineBuilder(shared).apply(block)
            } finally {
                building.get().removeLast()
            }
            require(builder.steps.isNotEmpty()) { "pipeline { } must add at least one step" }
            return CompositeEffect(
                effects = builder.steps.toList(),
                stopOnError = stopOnError,
                descriptionOverride = descriptionOverride,
                descriptionAmounts = descriptionAmounts
            )
        }
    }
}
