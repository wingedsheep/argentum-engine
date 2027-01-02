package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Library Effects
// =============================================================================

/**
 * Shuffle a player's library.
 * "Shuffle your library" or "Target player shuffles their library"
 */
@SerialName("ShuffleLibrary")
@Serializable
data class ShuffleLibraryEffect(
    val target: EffectTarget = EffectTarget.Controller
) : Effect {
    override val description: String = when (target) {
        EffectTarget.Controller -> "Shuffle your library"
        else -> "${target.description.replaceFirstChar { it.uppercase() }} shuffles their library"
    }
}

/**
 * A player reorders their graveyard as they choose — "then reorder your graveyard as you choose"
 * (Fossil Find). The cards stay put (no zone change, no new objects); only their order changes.
 *
 * Graveyard order is something the game tracks only when a card in it reads that order (Nether
 * Shadow, see `CardDefinition.readsGraveyardOrder`), so the engine asks for the new order only then,
 * and only when the graveyard holds two or more cards that aren't all copies of one card — every
 * other answer leaves an indistinguishable graveyard.
 *
 * Closest neighbours: [ShuffleLibraryEffect] (reorders a zone in place, but at random) and
 * `MoveCollectionEffect` with `CardOrder.ControllerChooses` (chooses the order of cards *arriving*
 * in a zone, which would make every card a new object here).
 */
@SerialName("ReorderGraveyard")
@Serializable
data class ReorderGraveyardEffect(
    val target: EffectTarget = EffectTarget.Controller
) : Effect {
    override val description: String = when (target) {
        EffectTarget.Controller -> "Reorder your graveyard as you choose"
        else -> "${target.description.replaceFirstChar { it.uppercase() }} reorders their graveyard as they choose"
    }
}

/**
 * Emit a `ScriedEvent` after a scry pipeline finishes resolving. Appended internally
 * by [com.wingedsheep.sdk.dsl.LibraryPatterns.scry] so that "Whenever you scry"
 * triggers (`Triggers.you.scries()`) fire exactly once
 * per scry, carrying the actual number of cards looked at.
 *
 * The count is the size of the named gather collection (`"scried"` by default) at
 * resolution time — i.e. the cards `GatherCardsEffect` actually pulled, which equals
 * the scry N parameter unless the library held fewer (CR 701.22a). The count can be
 * zero when the library was empty; the event still fires, because CR 701.22d triggers
 * "whenever you scry" abilities "even if some or all of those actions were impossible."
 * Suppression of a literal "scry 0" (CR 701.22b) is handled by `scry()` omitting this
 * tail entirely, not here.
 *
 * The size of [bottomCollection] captures the number chosen for the bottom, independently
 * of any later library changes, for "that many" scry payoffs.
 *
 * Card authors should not use this directly; it is wired into the scry primitive.
 */
@SerialName("EmitScriedEvent")
@Serializable
data class EmitScriedEventEffect(
    val gatherCollection: String = "scried",
    /** Who scried — the player whose library was looked at ("Target player scries X"). */
    val player: Player = Player.You,
    /** Collection chosen for the bottom; count the choice, not the later library contents. */
    val bottomCollection: String = "toBottom"
) : Effect {
    // Intentionally blank: this is an internal pipeline tail with no player-facing text.
    override val description: String = ""
}

/**
 * Emit a `SurveiledEvent` after a surveil pipeline finishes resolving — the surveil twin of
 * [EmitScriedEventEffect]. Appended internally by [com.wingedsheep.sdk.dsl.LibraryPatterns.surveil]
 * so "Whenever you surveil" / "Whenever you scry or surveil" triggers
 * (`Triggers.you.surveils()`,
 * `Triggers.you.scriesOrSurveils()`) fire exactly once per surveil,
 * carrying the actual number of cards looked at.
 *
 * The count is the size of the named gather collection (`"surveiled"` by default) at resolution
 * time — the cards `GatherCardsEffect` actually pulled, which equals the surveil N parameter unless
 * the library held fewer (CR 701.25a). The count can be zero when the library was empty; the event
 * still fires, because CR 701.25d triggers "whenever you surveil" abilities "even if some or all of
 * those actions were impossible." Suppression of a literal "surveil 0" (CR 701.25c) is handled by
 * `surveil()` omitting this tail entirely, not here.
 *
 * Card authors should not use this directly; it is wired into the surveil primitive.
 */
@SerialName("EmitSurveiledEvent")
@Serializable
data class EmitSurveiledEventEffect(
    val gatherCollection: String = "surveiled",
    /** Collection chosen for the graveyard; its size is what the table gets to see of the choice. */
    val graveyardCollection: String = "toGraveyard"
) : Effect {
    // Intentionally blank: this is an internal pipeline tail with no player-facing text.
    override val description: String = ""
}

/**
 * Emit a `DiscoveredEvent` after a discover finishes resolving — the discover twin of
 * [EmitSurveiledEventEffect]. Appended internally by the discover executor to the tail of the
 * discover's follow-up so "Whenever you discover" triggers
 * (`Triggers.you.discovers()`) fire exactly once per discover (CR
 * 701.57), *after* the whole process — including the cast/hand decision — completes (CR 701.57b).
 *
 * Carries [value], the discover threshold N used, so the event can surface it via
 * `ContextPropertyKey.TRIGGER_DISCOVER_VALUE`. Unlike surveil (whose count is read from a pipeline
 * collection), the discover value is already a resolved integer at emit time, so it is baked in
 * directly. Card authors should not use this directly; it is wired into the discover primitive.
 */
@SerialName("EmitDiscoveredEvent")
@Serializable
data class EmitDiscoveredEventEffect(
    val value: Int
) : Effect {
    // Intentionally blank: this is an internal pipeline tail with no player-facing text.
    override val description: String = ""
}

/**
 * Emit a `ManifestedDreadEvent` after a manifest-dread pipeline finishes resolving — the
 * manifest-dread twin of [EmitScriedEventEffect]. Appended internally by
 * [com.wingedsheep.sdk.dsl.LibraryPatterns.manifestDread] so "Whenever you manifest dread"
 * triggers (`Triggers.you.manifestsDread()`) fire exactly once per
 * manifest-dread (CR 701.60), after the chosen card has been manifested and the other put into
 * the graveyard.
 *
 * The executor reads [graveyardCollection] — the named pipeline collection of cards put into the
 * graveyard this way — and carries those entity ids on the event so the resolving trigger can
 * pull "a card you put into your graveyard this way" back out (Paranormal Analyst). The collection
 * is empty when the library held fewer than two cards; the event still fires (CR 701.60b), the
 * payoff simply finds nothing to return.
 *
 * Card authors should not use this directly; it is wired into the manifest-dread primitive.
 */
@SerialName("EmitManifestedDreadEvent")
@Serializable
data class EmitManifestedDreadEventEffect(
    val graveyardCollection: String = "manifestDreadGraveyard"
) : Effect {
    // Intentionally blank: this is an internal pipeline tail with no player-facing text.
    override val description: String = ""
}

/**
 * Emit a `LibrarySearchedEvent` after a library-search pipeline finishes resolving — the search
 * twin of [EmitScriedEventEffect]. Appended internally by
 * [com.wingedsheep.sdk.dsl.LibraryPatterns.searchLibrary] /
 * [com.wingedsheep.sdk.dsl.LibraryPatterns.searchMultipleZones] /
 * [com.wingedsheep.sdk.dsl.LibraryPatterns.eachPlayerSearchesLibrary] so "Whenever a player
 * searches their library" triggers (`Triggers.you.searchesLibrary()`,
 * `Triggers.anOpponent.searchesLibrary()`) fire exactly once per
 * search (CR 701.23), after the found cards have moved and the library has shuffled.
 *
 * The searching player is the [GatherCardsEffect.searcher] of the pipeline's search gather — the
 * effect's controller by default, or the player an "its controller may search their library"
 * (Sandworm) gather names. For a per-player `ForEachPlayer` search (each player searches their own
 * library) the controller is rebound to each iterated player, so the event carries the correct
 * searcher. With no search gather before it, it falls back to the controller. Searching is the act of looking
 * through the zone (CR 701.23a) and finding a card is not required (CR 701.23b), so the event still
 * fires when no card was found.
 *
 * Card authors should not use this directly; it is wired into the search primitives.
 */
@SerialName("EmitLibrarySearchedEvent")
@Serializable
data object EmitLibrarySearchedEventEffect : Effect {
    // Intentionally blank: this is an internal pipeline tail with no player-facing text.
    override val description: String = ""
}


/**
 * "Scry [count]" (CR 701.22) as a single compact node.
 *
 * This is a *macro effect*: a serializable marker that, at execution time, expands into the
 * shared Gather → Select → Move → Move → emit pipeline built by
 * [com.wingedsheep.sdk.dsl.LibraryPatterns.scryPipeline]. The expansion reuses every atomic
 * library executor (and its choose-pause / continuation plumbing), so this node adds no new
 * gather/select/move logic — it only collapses the representation.
 *
 * Why a marker instead of the unrolled composite: a card whose effect *is* "scry 2" should
 * serialize as `{"type":"Scry","count":2}` and read in the SDK as `Effects.Scry(2)`, rather than
 * the full five-step pipeline. That keeps the `CardDefinitionSnapshotTest` goldens one line per
 * scry and stops them churning whenever the shared pipeline internals change.
 *
 * Use the [com.wingedsheep.sdk.dsl.Effects.Scry] / [com.wingedsheep.sdk.dsl.LibraryPatterns.scry]
 * facade, not this constructor.
 */
@SerialName("Scry")
@Serializable
data class ScryEffect(val count: Int) : Effect {
    override val description: String = "Scry $count"
}

/**
 * "Surveil [count]" (CR 701.25) as a single compact node — the surveil twin of [ScryEffect].
 *
 * Expands at execution time into the shared pipeline built by
 * [com.wingedsheep.sdk.dsl.LibraryPatterns.surveilPipeline]; see [ScryEffect] for the macro-effect
 * rationale. Use the [com.wingedsheep.sdk.dsl.Effects.Surveil] /
 * [com.wingedsheep.sdk.dsl.LibraryPatterns.surveil] facade, not this constructor.
 */
@SerialName("Surveil")
@Serializable
data class SurveilEffect(val count: Int) : Effect {
    override val description: String = "Surveil $count"
}

/**
 * Destination for searched cards.
 */
@Serializable
enum class SearchDestination(val description: String) {
    HAND("into your hand"),
    BATTLEFIELD("onto the battlefield"),
    GRAVEYARD("into your graveyard"),
    TOP_OF_LIBRARY("on top of your library")
}



/**
 * Take the top card from the source permanent's linked exile pile and put it
 * into the controller's hand. Used by Parallel Thoughts and similar cards that
 * exile a pile of cards and later retrieve from it.
 *
 * If the linked exile pile is empty, nothing happens.
 */
/**
 * Repeatedly exile cards from the top of a player's library until a card matching
 * [matchFilter] is found, then put that card into the player's hand. If the matched
 * card's mana value is at least [repeatIfManaValueAtLeast], repeat the process.
 * After the process completes, the source deals damage to the player equal to the
 * number of cards put into their hand this way (multiplied by [damagePerCard]).
 *
 * Land cards exiled this way remain in exile.
 *
 * Used for Demonlord Belzenlok and similar "exile-reveal-repeat" library effects.
 */
@SerialName("ExileFromTopRepeating")
@Serializable
data class ExileFromTopRepeatingEffect(
    val matchFilter: GameObjectFilter = GameObjectFilter.Nonland,
    val repeatIfManaValueAtLeast: Int = 4,
    val damagePerCard: Int = 1
) : Effect {
    override val description: String = buildString {
        append("Exile cards from the top of your library until you exile a ${matchFilter.description} card, ")
        append("then put that card into your hand. ")
        append("If the card's mana value is $repeatIfManaValueAtLeast or greater, repeat this process. ")
        if (damagePerCard > 0) {
            append("Deal $damagePerCard damage to you for each card put into your hand this way.")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newMatchFilter = matchFilter.applyTextReplacement(replacer)
        return if (newMatchFilter === matchFilter) this else copy(matchFilter = newMatchFilter)
    }
}

/**
 * Each player in [players] exiles the top card of their library face up; the one who exiled the
 * card with the **greatest mana value** wins, and their player entity id is published as the only
 * member of the pipeline collection [storeWinnerAs]. Ties repeat: the tied players — and only they
 * — exile another card each, until one of them is alone at the top (Timesifter).
 *
 * Deliberately *open* rather than owning the payoff. The effect answers "who won" and stops; the
 * card composes the reward itself off [storeWinnerAs] through
 * [com.wingedsheep.sdk.scripting.targets.EffectTarget.PipelineTarget], which keeps "take an extra
 * turn", "draws a card", or anything else out of a library primitive.
 *
 * **There may be no winner**, and the collection is then empty: a player whose library is empty
 * exiles nothing and so can never have exiled the greatest mana value, and if no contender can
 * exile at all the contest ends undecided. Guard the payoff on the collection being non-empty
 * (`Conditions.Compare(DynamicAmount.DistinctEntitiesInCollections(listOf(name)), GTE, Fixed(1))`)
 * — an unguarded `PipelineTarget` falls back to the ability's controller.
 *
 * Every card exiled by the contest — losers' and winner's alike, from every round — stays in exile
 * and is published under [storeExiledAs] for a card that wants to name them.
 *
 * Terminates: a round that exiles nothing ends the contest, so every further round shrinks at least
 * one library.
 */
@SerialName("ExileTopCardContest")
@Serializable
data class ExileTopCardContestEffect(
    val players: Player = Player.Each,
    val storeWinnerAs: String,
    val storeExiledAs: String = "contestExiledCards"
) : Effect {
    override val description: String =
        "${players.description.replaceFirstChar { it.uppercase() }} exiles the top card of their " +
            "library. The player who exiled the card with the greatest mana value wins; if two or " +
            "more players' cards are tied for greatest, the tied players repeat this process until " +
            "the tie is broken"
}

/**
 * For each matching player, exile cards from the top of their library until
 * the total mana value of cards exiled this way for that player reaches at
 * least [threshold]. All exiled card entity IDs (across every matched player)
 * are stored in the pipeline collection [storeAs] so downstream steps — e.g.
 * [GrantMayPlayFromExileEffect] + [GrantPlayWithoutPayingCostEffect] — operate
 * on them with the outer controller preserved.
 *
 * {X} in a library card's cost contributes 0 to mana value (matching rule
 * 107.3b / Dream Harvest ruling). If a player's library is exhausted before
 * the threshold is met, all of that player's remaining library is exiled.
 *
 * Used for Dream Harvest ("Each opponent exiles cards from the top of their
 * library until they have exiled cards with total mana value 5 or greater").
 */
@SerialName("ExileLibraryUntilManaValue")
@Serializable
data class ExileLibraryUntilManaValueEffect(
    val players: Player = Player.EachOpponent,
    val threshold: DynamicAmount,
    val storeAs: String
) : Effect {
    override val description: String = buildString {
        append(players.description.replaceFirstChar { it.uppercase() })
        append(" exiles cards from the top of ")
        append(players.possessive)
        append(" library until ")
        append(if (players == Player.You) "you have" else "they have")
        append(" exiled cards with total mana value ${threshold.description} or greater this way")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newThreshold = threshold.applyTextReplacement(replacer)
        return if (newThreshold === threshold) this else copy(threshold = newThreshold)
    }
}

/**
 * Cascade (CR 702.85a). Resolves the cascade ability of the triggering spell:
 * 1. Exile cards from the top of the controller's library one at a time.
 * 2. Stop when a nonland card with mana value strictly less than the triggering
 *    spell's mana value is exiled. That card becomes the "cascade card".
 * 3. The controller is asked whether to cast the cascade card without paying
 *    its mana cost. On yes the cast is synthesized immediately (still during
 *    cascade resolution); on no the cascade card stays uncast.
 * 4. Every exiled card that wasn't cast is put on the bottom of the library
 *    in a random order.
 *
 * The threshold is read at execution time from the triggering spell pointed at
 * by the engine's trigger context. If the triggering entity is missing or has
 * no mana value, the cascade trigger fizzles (does nothing). If no qualifying
 * card is found (library exhausted), no may-cast decision is offered and every
 * exiled card is put on the bottom.
 */
/**
 * Atomic "cast a card from a pipeline collection without paying its mana cost". Takes a
 * stored collection (which should be bounded to 0..1 cards by an upstream
 * [SelectFromCollectionEffect] using [SelectionMode] `ChooseUpTo(1)` or `ChooseExactly(1)`)
 * and, if non-empty, casts the first card for free.
 *
 * The executor:
 * 1. Stamps the card with `PlayWithoutPayingCostComponent` and registers a fresh
 *    `MayPlayPermission` scoped to the source's controller — the card must already be in a
 *    zone where casting is technically legal (e.g. exile after a prior `MoveCollection`).
 * 2. Synthesizes a `CastSpell` action through the normal cast machinery, so target / X /
 *    mode prompts surface to the controller during the same resolution window.
 *
 * Empty collection: no-op. Cast couldn't initiate (no legal targets, etc.): no-op — the
 * card stays in its current zone for any downstream cleanup step to handle.
 *
 * Composed with `GatherCardsEffect` → `MoveCollectionEffect`(→exile) →
 * `SelectFromCollectionEffect`(`ChooseUpTo(1)`, eligibility filter, `showAllCards = true`)
 * → `MoveCollectionEffect`(remainder → library bottom, `CardOrder.Random`) → this effect,
 * this primitive expresses Sunbird's-Invocation-shaped flows without a bespoke executor.
 *
 * **Paying the mana cost.** Set [payManaCost] to `true` for the "you may cast it" wording that
 * *doesn't* say "without paying its mana cost" (Kaervek, the Punisher — "copy it. You may cast
 * the copy."). The executor then grants only the [MayPlayPermission] that makes the card
 * castable from its current zone and lets `CastSpellHandler` charge the normal cost (so an {X}
 * spell prompts for X, Rule 601.2b). With the default `false` the card is also stamped
 * `PlayWithoutPayingCostComponent` and cast for free.
 *
 * **Gating a follow-up on whether the cast happened.** Set [storeCastTo] to publish the cast
 * card's id into that pipeline collection once the cast successfully initiates (synchronously or
 * after a target / X pause). Pair it with `Effects.IfYouDo(this, then, SuccessCriterion
 * .CollectionNonEmpty(storeCastTo))` for "you may cast … . If you do, [then]" — the follow-up is
 * skipped when the player declines or the cast can't be paid for (Kaervek's "If you do, you lose
 * 2 life"). The collection is left empty when nothing was cast.
 *
 * **Where the spell goes afterwards.** [insteadOfGraveyard] is the cast-this-way rider: the card
 * is stamped so that when the spell would leave the stack for its owner's graveyard it goes to
 * that destination instead. `EXILE` is the common "exile it instead" clause (Jetsam);
 * `BOTTOM_OF_LIBRARY` is Kylox's Voltstrider's "put it on the bottom of its owner's library
 * instead". The stamp is applied only to the card actually being cast, and only when the cast
 * initiates — a declined or impossible cast leaves nothing behind on cards still in the
 * collection.
 *
 * **Who casts it.** [caster] answers the one question a per-player iteration raises: inside
 * `ForEachPlayerEffect` the context's controller is rebound to the iterated player, so a spell
 * cast from *each opponent's* graveyard by *you* (Jetsam) needs [Chooser.SourceController] to
 * name the spell's own controller instead. The default [Chooser.Controller] is the ordinary case
 * and is what every non-iterated card wants.
 *
 * **Paying something else instead.** Set [alternativeCost] for "you may cast that card by paying
 * [cost] rather than paying its mana cost" — Amped Raptor's "an amount of {E} equal to its mana
 * value" (`Costs.additional.PayPlayerCounters(ENERGY, DynamicAmounts.sourceManaValue())`, priced off
 * the spell being cast). The mana cost is waived exactly as for the free cast (so {X} is 0, CR
 * 107.3b) and [alternativeCost] is owed as part of the total cost (CR 118.9 — it is an alternative
 * cost, so additional costs such as kicker still apply). The executor offers nothing when the
 * caster can't afford it (CR 601.2h), and the cast handler charges it like any spell cost, so it
 * can't be skipped. The cost is stamped on the card for this one cast only and removed if the cast
 * never initiates. Mutually exclusive with [payManaCost].
 *
 * **Paying other mana instead.** Set [alternativeManaCost] for "you may cast it by paying {1}
 * rather than paying its mana cost" — Jadzi, Oracle of Arcavios. The fixed mana cost replaces the
 * mana cost as an alternative cost (CR 118.9), from whatever zone the card is in (library, exile,
 * graveyard, hand): {X} in the printed cost is 0 (CR 107.3b), cost increases and reductions still
 * apply on top of it (CR 601.2f), and additional costs such as kicker may still be paid. It rides
 * the same fixed-alternative-cost stamp madness and airbend use, for this one cast only, removed
 * if the cast never initiates. A caster who can't pay simply doesn't cast it (CR 601.2h).
 * Exclusive with [payManaCost], [alternativeCost], [castUsing] and [castFaceDown], each of which
 * names a different price.
 *
 * **Paying more on top.** Set [additionalManaCost] (with [payManaCost]) for "you may cast that card
 * by paying {R}{R} in addition to its other costs" — Ogre Battlecaster. It is an additional cost
 * (CR 601.2f): added to the mana cost and to every other cost increase, stamped on the card for this
 * one cast only, and removed if the cast never initiates. A caster who can't pay the total simply
 * doesn't cast it (CR 601.2h).
 *
 * **Paying less.** Set [costReduction] (with [payManaCost] or [alternativeManaCost]) for "you may
 * cast it. It costs {4} less to cast this way" — Uvilda, Dean of Perfection's exiled instant or
 * sorcery. It is a cost reduction (CR 601.2f): taken off the total after the base and every
 * increase, generic mana only, so a colored requirement is never reduced and {X} is still chosen
 * and paid (the card's mana value doesn't change). Stamped on the card for this one cast only and
 * removed if the cast never initiates. A free cast has nothing to reduce, so it needs a price.
 *
 * **Split cards.** A split card is cast as one half (CR 709.3). If no earlier
 * [SelectionMode.ChooseSpell] picked the face, the caster is asked which half, among those that
 * could be cast; with none castable nothing is cast.
 *
 * **Casting it face down.** Set [castFaceDown] for "you may cast that card face down as a 2/2
 * creature spell without paying its mana cost" (Illusionary Mask). The spell is a face-down spell
 * exactly as a morph cast makes one (CR 708.2, 708.4: a nameless, colorless 2/2 creature spell with no
 * abilities and mana value 0), but the card needs no morph — the effect is what allows it — and
 * nothing is paid. It can be responded to and countered like any spell. Once a permanent it can
 * be turned face up only by a rule or effect that allows it: its own morph or disguise, if the
 * card has one. [turnsFaceUpInstead] adds the Mask's rider to the permanent the spell becomes:
 * until it is turned face up, if it would assign or deal damage, be dealt damage, or become
 * tapped, it is turned face up instead and then does so. Face-down casts take no targets, so the
 * free-cast-only shape is enforced: no [payManaCost], [castTransformed], [alternativeCost] or
 * [additionalManaCost].
 *
 * **Casting it using one of its own keyword costs.** Set [castUsing] (with [payManaCost]) for "you
 * may cast it by paying [its keyword] cost rather than its mana cost" — the miracle trigger's cast
 * (CR 702.94a, [com.wingedsheep.sdk.scripting.Miracle]). The cast announces that alternative cost
 * (CR 118.9), so the spell is priced exactly as a cast with it from that zone would be — the keyword
 * cost as the base, cost increases and reductions applied (CR 601.2f), {X} chosen normally — and
 * the stack remembers how it was cast. A keyword the engine can't cast with this way casts
 * nothing. Exclusive with [alternativeCost], [additionalManaCost], [castTransformed] and
 * [castFaceDown], each of which names a different price or face.
 *
 * **Spending mana of any type.** Set [withAnyManaType] for "you may cast [it], and mana of any type
 * can be spent to cast that spell" — Summon: Esper Valigarmanda's chapters II–IV. Every colored and
 * colorless pip of the cost the cast owes accepts mana of any type (CR 118.14, 609.4b — the same relaxation
 * [GrantMayPlayFromExileEffect.withAnyManaType] grants a lingering permission), for this one cast
 * only: the rider rides the one-shot cast grant and is gone with it. It only means something when
 * mana is paid, so it needs [payManaCost] or [alternativeManaCost].
 */
@SerialName("CastFromCollectionWithoutPayingCost")
@Serializable
data class CastFromCollectionWithoutPayingCostEffect(
    val from: String,
    /** When true, the controller pays the spell's normal mana cost instead of casting for free. */
    val payManaCost: Boolean = false,
    /** When set, the cast card's id is published to this pipeline collection on a successful cast. */
    val storeCastTo: String? = null,
    /**
     * Cast the card **transformed** — back face up (CR 712.8c), the way disturb casts a card from
     * the graveyard. The back face supplies the spell's characteristics: its card types, targets,
     * and the permanent it becomes. Set for "exile it, then you may cast it transformed" (CR
     * 310.12b, the Siege defeat trigger).
     *
     * A card with no back face is cast normally, so this is safe to set on a collection that may
     * hold single-faced cards.
     */
    val castTransformed: Boolean = false,
    /**
     * Where the spell goes instead of its owner's graveyard when it leaves the stack, or null
     * (the default) to leave the ordinary destination alone.
     */
    val insteadOfGraveyard: AfterResolveDestination? = null,
    /** Who casts the card. Only matters inside a per-player iteration — see the class KDoc. */
    val caster: Chooser = Chooser.Controller,
    /** The non-mana cost paid rather than the mana cost, or null — see the class KDoc. */
    val alternativeCost: AdditionalCost? = null,
    /** Mana owed on top of the mana cost, or null — see the class KDoc. */
    val additionalManaCost: ManaCost? = null,
    /** Cast the card face down as a 2/2 creature spell — see the class KDoc. */
    val castFaceDown: Boolean = false,
    /** The face-down permanent turns face up instead of dealing/being dealt damage or tapping. */
    val turnsFaceUpInstead: Boolean = false,
    /** The keyword alternative cost the cast announces, or null — see the class KDoc. */
    val castUsing: Keyword? = null,
    /** The fixed mana cost paid rather than the mana cost, or null — see the class KDoc. */
    val alternativeManaCost: ManaCost? = null,
    /** Generic mana the cast costs less ("It costs {4} less to cast this way") — see the class KDoc. */
    val costReduction: Int = 0,
    /** Mana of any type can be spent to cast the spell — see the class KDoc. */
    val withAnyManaType: Boolean = false,
    /** Restrict the destination rider to spells with one of these types on the chosen face. */
    val redirectSpellTypes: Set<com.wingedsheep.sdk.core.CardType> = emptySet(),
) : Effect {
    init {
        require(redirectSpellTypes.isEmpty() || insteadOfGraveyard != null) {
            "A spell type restriction needs a graveyard destination rider"
        }
        require(!withAnyManaType || payManaCost || alternativeManaCost != null) {
            "withAnyManaType relaxes the mana paid; a free cast needs payManaCost or alternativeManaCost"
        }
        require(costReduction >= 0) { "costReduction is an amount of generic mana; it can't be negative" }
        require(costReduction == 0 || payManaCost || alternativeManaCost != null) {
            "costReduction reduces a price; a free cast needs payManaCost or alternativeManaCost"
        }
        require(alternativeManaCost == null || (!payManaCost && alternativeCost == null && castUsing == null &&
            !castFaceDown)) {
            "alternativeManaCost replaces the mana cost; it takes no other price"
        }
        require(castUsing == null || (payManaCost && alternativeCost == null && additionalManaCost == null &&
            !castTransformed && !castFaceDown)) {
            "castUsing names the spell's whole price and face; it needs payManaCost and no other cost or face"
        }
        require(!castFaceDown || (!payManaCost && !castTransformed && alternativeCost == null && additionalManaCost == null)) {
            "A face-down cast is a free cast of the card's face-down 2/2; it takes no other cost or face"
        }
        require(!turnsFaceUpInstead || castFaceDown) {
            "turnsFaceUpInstead is a rider on a face-down cast; it needs castFaceDown"
        }
        require(alternativeCost == null || !payManaCost) {
            "An alternative cost replaces the mana cost; it can't be combined with payManaCost"
        }
        require(additionalManaCost == null || payManaCost) {
            "An additional mana cost is paid on top of the mana cost; it needs payManaCost"
        }
    }

    override val description: String = buildString {
        append("Cast that card")
        if (castTransformed) append(" transformed")
        if (castFaceDown) append(" face down as a 2/2 creature spell")
        when {
            castUsing != null -> append(" for its ${castUsing.displayName.lowercase()} cost")
            alternativeCost != null -> append(
                " by ${alternativeCost.description.replaceFirstChar { it.lowercaseChar() }.replaceFirst("pay ", "paying ")}" +
                    " rather than paying its mana cost"
            )
            alternativeManaCost != null -> append(" by paying $alternativeManaCost rather than paying its mana cost")
            !payManaCost -> append(" without paying its mana cost")
            additionalManaCost != null -> append(" by paying $additionalManaCost in addition to its other costs")
        }
        if (costReduction > 0) append(". It costs {$costReduction} less to cast this way")
        if (withAnyManaType) append(", and mana of any type can be spent to cast that spell")
        insteadOfGraveyard?.let {
            if (redirectSpellTypes.isEmpty()) append(it.riderText)
            else {
                val types = redirectSpellTypes.joinToString(" or ") { type -> type.name.lowercase() }
                append(it.riderText.replace("that spell", "the $types spell cast this way"))
            }
        }
        if (turnsFaceUpInstead) {
            append(". If the creature that spell becomes as it resolves has not been turned face up and would " +
                "assign or deal damage, be dealt damage, or become tapped, instead it's turned face up and " +
                "assigns or deals damage, is dealt damage, or becomes tapped")
        }
    }

    override fun applyTextReplacement(replacer: com.wingedsheep.sdk.scripting.text.TextReplacer): Effect {
        val newCost = alternativeCost?.applyTextReplacement(replacer)
        return if (newCost == alternativeCost) this else copy(alternativeCost = newCost)
    }
}

/**
 * Play the first card in [from] during this effect's resolution without paying its mana cost.
 * Spells use the ordinary synthesized-cast pipeline; lands are played as a special action and
 * still consume one of the controller's land plays for the turn.
 *
 * The card may sit in exile (Fight Rigging's hideaway card) or in the library (Djinn of Wishes'
 * revealed top card). A land is played only on its controller's turn with a land play left (CR
 * 305.2b, 305.3); otherwise that part of the instruction is ignored and the card stays put, so a
 * follow-up "if you don't, exile it" reads the card's zone (`filter(revealed, currentlyIn(...))`).
 */
@SerialName("PlayFromCollectionWithoutPayingCost")
@Serializable
data class PlayFromCollectionWithoutPayingCostEffect(
    val from: String,
) : Effect {
    override val description: String = "Play that card without paying its mana cost"
}

/**
 * Cast ANY NUMBER of cards from a named pipeline collection **during this effect's
 * resolution**, each without paying its mana cost, with timing restrictions based on card
 * type ignored (Rule 608.2 / "cast … while [the source] is resolving").
 *
 * The multi-cast sibling of [CastFromCollectionWithoutPayingCostEffect]. It loops: the
 * controller is repeatedly offered the cards still in the collection and may pick one to cast
 * for free (its targets / X / modes flow through the normal cast machinery), then is offered
 * the rest, until they decline. Because the casts happen synchronously while the source
 * resolves — exactly like Cascade — sorcery-speed timing does not apply, and no lingering
 * "you may play it later" permission is granted, so cards left uncast can't be cast later.
 *
 * Hand it the already-eligible set: filter the collection upstream (e.g. nonland +
 * `FilterCollection(ManaValueAtMost(...))`); this effect casts from whatever it's given and
 * leaves the rest in place.
 *
 * Models the "you may cast any number of spells with mana value X or less from among them
 * without paying their mana costs" clause (Kotis, the Fangkeeper; Villainous-Wealth-shaped
 * cards once migrated).
 *
 * **Paying the mana cost.** Set [payManaCost] to `true` for the "you may cast any number of [them]"
 * wording that *doesn't* say "without paying their mana costs" (The Tale of Tamiyo IV — "Copy them.
 * You may cast any number of the copies."). Each chosen card is then cast paying its normal cost
 * (an {X} spell prompts for X, Rule 601.2b); with the default `false` each is cast for free.
 *
 * **Capping the number of casts.** [maxCasts] bounds the loop for the "you may cast **up to N**
 * spells from among them" wording (Doom Reigns Supreme — "up to two"). It is a ceiling, never a
 * floor: the controller may still stop early, and the loop also ends when the collection runs
 * out. `null` (the default) is the uncapped "any number" form.
 * Both limits use the single-spell cast record, even across a pause for targets or modes.
 * An unsuccessful pick leaves the pool without spending either allowance.
 *
 * **Capping the total mana value.** [maxTotalManaValue] is the "any number of spells with **total
 * mana value N or less** from among them" wording (Uldaros Theorix). It is a budget, spent by the
 * mana value of each spell whose cast *initiates*: each
 * iteration offers only the cards whose mana value still fits in what is left, and the loop ends
 * once nothing fits. A free cast has X = 0 (CR 107.3b), so a card's mana value off the stack is the
 * mana value it is cast with. Like [maxCasts], it is only wired for the free form.
 *
 * @property from Name of the collection of candidate cards (in exile, a hand or a graveyard).
 * @property payManaCost When true, each chosen card is cast paying its normal mana cost.
 * @property maxCasts Maximum number of cards that may still be cast by this loop, or `null`
 *   for no cap. A value of `0` or less makes the effect a no-op. Only meaningful alongside the
 *   default `payManaCost = false` — see above.
 * **Playing lands too.** [playLands] is the "you may **play lands and cast spells** from among
 * [them]" wording (Gix, Yawgmoth Praetor). Land cards in the collection are offered alongside the
 * spells, but only while the controller could play a land right now — on their own turn, with a
 * land play left, and not locked out (CR 305.2, 305.3; Gix's ruling: "only during your own turn
 * and only if you have not yet played a land this turn"). A chosen land is *played* through the
 * normal land-play path (a special action, CR 116.2a), so it uses up that land play; it is not a
 * spell, so it spends none of a [maxCasts] / [maxTotalManaValue] budget.
 *
 * **Where the cards may be.** The candidates are cast from wherever they sit in their owner's
 * exile, hand or graveyard — usually exile (the cards were gathered and exiled upstream), but
 * Invoke Calamity gathers straight from "your graveyard and/or hand" and casts from there. A card
 * that has left those zones since it was gathered (cast, put onto the battlefield, back into a
 * library) is dropped from the pool.
 *
 * [fromLibrary] also offers cards sitting in their owner's library, for the wordings that cast
 * straight from there: ripple's "reveal the top N cards of your library … you may cast any of those
 * cards". Leave it off when the cards were moved out of the library first, so that one which has gone
 * back there is no longer castable.
 *
 * **Where the spells go.** [insteadOfGraveyard] is the cast-this-way rider "If those spells would
 * be put into your graveyard, exile them instead" (Invoke Calamity): each spell cast by this loop
 * goes there instead of its owner's graveyard — on resolution, when countered, or when it fizzles.
 * The same rider, under the same name, as [CastFromCollectionWithoutPayingCostEffect.insteadOfGraveyard].
 *
 * **Remembering what was cast.** [storeCastTo] names a pipeline collection that ends up holding
 * every card the loop actually cast, in cast order — "then each player who owns a spell you cast
 * this way loses life equal to its mana value" (Kefka, Dancing Mad). A pick whose cast never
 * initiates (no legal target, CR 601.2c; a cost the caster can't pay) is not recorded, and a land
 * played under [playLands] is not a spell, so it is not recorded either. The collection is written
 * even when nothing is cast (empty), so a later step reads "none" rather than a missing slot.
 * The same name and meaning as [CastFromCollectionWithoutPayingCostEffect.storeCastTo], widened to
 * every cast of the loop.
 *
 * @property maxTotalManaValue Remaining total-mana-value budget for the casts, or `null` for no
 *   cap. Only meaningful alongside the default `payManaCost = false`.
 * @property playLands When true, land cards in the collection may be played as lands.
 * @property insteadOfGraveyard Where each spell cast by this loop goes instead of its owner's
 *   graveyard, or `null` for the normal destination.
 * @property storeCastTo Pipeline collection the loop publishes every cast card to, or `null`.
 * @property fromLibrary When true, cards still in their owner's library may be cast from there.
 */
@SerialName("CastAnyNumberFromCollectionWithoutPayingCost")
@Serializable
data class CastAnyNumberFromCollectionWithoutPayingCostEffect(
    val from: String,
    val payManaCost: Boolean = false,
    val maxCasts: Int? = null,
    val maxTotalManaValue: Int? = null,
    val playLands: Boolean = false,
    val insteadOfGraveyard: AfterResolveDestination? = null,
    val storeCastTo: String? = null,
    /** Evaluated once, before the first choice. Each continuation carries the remaining fixed budget. */
    val dynamicManaValueBudget: DynamicAmount? = null,
    val fromLibrary: Boolean = false,
) : Effect {
    override val description: String = buildString {
        append(if (playLands) "Play lands and cast spells from among " else "Cast ")
        append(
            when {
                playLands -> "those cards"
                maxCasts == null -> "any number of those cards"
                else -> "up to $maxCasts of those cards"
            }
        )
        if (maxTotalManaValue != null) append(" with total mana value $maxTotalManaValue or less")
        dynamicManaValueBudget?.let { append(" with total mana value ${it.description} or less") }
        if (!payManaCost) append(" without paying their mana costs")
        when (insteadOfGraveyard) {
            AfterResolveDestination.EXILE -> append(". If those spells would be put into a graveyard, exile them instead")
            AfterResolveDestination.BOTTOM_OF_LIBRARY ->
                append(". If those spells would be put into a graveyard, put them on the bottom of their owners' libraries instead")
            AfterResolveDestination.HAND ->
                append(". If those spells would be put into a graveyard, put them into their owners' hands instead")
            null -> {}
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newBudget = dynamicManaValueBudget?.applyTextReplacement(replacer)
        return if (newBudget === dynamicManaValueBudget) this else copy(dynamicManaValueBudget = newBudget)
    }
}

@SerialName("Cascade")
@Serializable
data object CascadeEffect : Effect {
    override val description: String =
        "Exile cards from the top of your library until you exile a nonland card " +
            "with mana value less than this spell's. You may cast it without paying its " +
            "mana cost. Put the exiled cards on the bottom in a random order."
}

/**
 * Discover N (CR 701.57). Exile cards from the top of the controller's library
 * until a nonland card with mana value [amount] **or less** is exiled — the
 * "discovered card" (CR 701.57c). The controller may cast that card without paying
 * its mana cost; if they don't (or can't), it is put into their hand. The remaining
 * exiled cards go on the bottom of the library in a random order.
 *
 * Differs from [CascadeEffect] on three axes, which is why it's its own primitive
 * rather than a parameter on cascade:
 *  - **Threshold source**: an explicit [amount] (fixed for "Discover 4/5/10", or a
 *    [DynamicAmount] for "Discover X, where X is that spell's mana value" — Hurl into
 *    History), instead of the triggering spell's mana value.
 *  - **Comparison**: mana value *≤ N*, not strictly less-than.
 *  - **Non-cast branch**: the discovered card is kept (put into hand), never bottomed.
 *
 * @property amount The threshold N.
 * @property storeDiscoveredAs When set, the discovered card's entity id is published
 *   to this pipeline collection before [thenEffect] runs, so the follow-up can read it
 *   (e.g. its mana value via [com.wingedsheep.sdk.scripting.values.DynamicAmount.StoredCardManaValue]).
 * @property thenEffect Optional effect resolved immediately after the discover
 *   completes, and **only when a card was actually discovered** (CR 701.57c — no
 *   discovered card means no follow-up). Used for "Discover 10. If the discovered
 *   card's mana value is less than 10, create that many fewer than ten tapped Treasure
 *   tokens" (Hit the Mother Lode). Runs after the discovered card is cast / put into
 *   hand, so it may reference the discovered card via [storeDiscoveredAs].
 */
@SerialName("Discover")
@Serializable
data class DiscoverEffect(
    val amount: DynamicAmount,
    val storeDiscoveredAs: String? = null,
    val thenEffect: Effect? = null,
) : Effect {
    override val description: String = "Discover ${amount.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        val newThenEffect = thenEffect?.applyTextReplacement(replacer)
        return if (newAmount === amount && newThenEffect === thenEffect) this
        else copy(amount = newAmount, thenEffect = newThenEffect)
    }
}
