package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.text.replaceTypeWords
import com.wingedsheep.sdk.scripting.util.numberToWord
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Pipeline Vocabulary Types
// =============================================================================

/** "basic land cards", but a bare filter reads "cards" — never "card cards". */
private fun cardsPhrase(filter: GameObjectFilter): String =
    filter.description.let { if (it == "card") "cards" else "$it cards" }

/**
 * Where to gather cards from.
 */
/**
 * "the top card of your library" / "the top 3 cards of …" / "the top X cards of …" — or, when
 * the count is a phrase rather than a number ("the number of attacking creatures you control"), Oracle's
 * "a number of cards from the top of … library equal to …", since the phrase can't stand
 * between "top" and "cards".
 */
internal fun libraryEndDescription(end: String, count: DynamicAmount, player: Player): String {
    if (count == DynamicAmount.Fixed(1)) return "the $end card of ${player.possessive} library"
    val amount = count.description
    return if (count is DynamicAmount.Fixed || amount.none { it.isWhitespace() }) {
        "the $end $amount cards of ${player.possessive} library"
    } else {
        "a number of cards from the $end of ${player.possessive} library equal to $amount"
    }
}

@Serializable
sealed interface CardSource {
    val description: String

    /**
     * The source with its filter read through a text-changing effect (CR 612) — "destroy all green
     * creatures" under Swirl the Mists naming red destroys the red ones. Sources without a
     * [GameObjectFilter] or a count have no words to change.
     */
    fun applyTextReplacement(replacer: TextReplacer): CardSource {
        fun GameObjectFilter.changed() = applyTextReplacement(replacer).takeIf { it !== this }
        return when (this) {
            is TopOfLibrary -> count.applyTextReplacement(replacer).takeIf { it !== count }?.let { copy(count = it) }
            is BottomOfLibrary -> count.applyTextReplacement(replacer).takeIf { it !== count }?.let { copy(count = it) }
            is FromZone -> filter.changed()?.let { copy(filter = it) }
            is FromMultipleZones -> filter.changed()?.let { copy(filter = it) }
            is ControlledPermanents -> filter.changed()?.let { copy(filter = it) }
            is BattlefieldMatching -> group.applyTextReplacement(replacer).takeIf { it !== group }?.let { copy(group = it) }
            is AttachedTo -> filter.changed()?.let { copy(filter = it) }
            else -> null
        } ?: this
    }

    /** Still-current battlefield objects recorded by this source's original battlefield visit. */
    @SerialName("SourceLinkedBattlefield")
    @Serializable
    data class SourceLinkedBattlefield(
        val key: String,
    ) : CardSource {
        override val description: String = "permanents recorded by this source"
    }

    /**
     * Top N cards of a player's library.
     *
     * [isMill] marks this gather as the library half of a *mill* (top N → graveyard), so the
     * count site applies mill `ModifyKeywordActionAmount` replacement effects (CR 701.17 "mill that many plus
     * four instead"). Only the `Patterns.Library.mill(...)` pipeline sets this; other top-N
     * gathers (scry, surveil, exile-top, look-at-top) leave it `false` so they are never affected
     * by mill-amount replacements.
     *
     * [isScry] is the scry twin (CR 701.22): set only by the scry pipeline
     * (`Patterns.Library.scryPipeline`), it makes the count site apply scry `ModifyKeywordActionAmount`
     * replacement effects ("scry that many cards plus one instead").
     *
     * [isSurveil] is the surveil twin (CR 701.25): set only by the surveil pipeline
     * (`Patterns.Library.surveilPipeline`), it makes the count site apply surveil `ModifyKeywordActionAmount`
     * replacement effects ("look at an additional two cards each time you surveil"). At most one of
     * the three is set.
     */
    @SerialName("TopOfLibrary")
    @Serializable
    data class TopOfLibrary(
        val count: DynamicAmount,
        val player: Player = Player.You,
        val isMill: Boolean = false,
        val isScry: Boolean = false,
        val isSurveil: Boolean = false
    ) : CardSource {
        init {
            require(listOf(isMill, isScry, isSurveil).count { it } <= 1) {
                "TopOfLibrary can be at most one of a mill, a scry and a surveil"
            }
        }

        /** The top [count] cards — a constant count ("look at the top three cards"). */
        constructor(count: Int, player: Player = Player.You, isMill: Boolean = false) :
            this(DynamicAmount.Fixed(count), player, isMill)

        override val description: String = libraryEndDescription("top", count, player)
    }

    /**
     * Bottom N cards of a player's library — "puts the bottom card of their library into their
     * graveyard" (Cellar Door). Gathered in library order (the bottommost card last).
     *
     * Moving a card off the bottom is not a mill (CR 701.17a mills from the top), so unlike
     * [TopOfLibrary] there is no `isMill` axis and mill replacements never apply.
     */
    @SerialName("BottomOfLibrary")
    @Serializable
    data class BottomOfLibrary(
        val count: DynamicAmount,
        val player: Player = Player.You
    ) : CardSource {
        /** The bottom [count] cards — a constant count ("the bottom card of their library"). */
        constructor(count: Int, player: Player = Player.You) : this(DynamicAmount.Fixed(count), player)

        override val description: String = libraryEndDescription("bottom", count, player)
    }

    /**
     * Cards from a specific zone matching an optional filter.
     *
     * [player] may be a multi-player reference ([Player.Each], [Player.ActivePlayerFirst],
     * [Player.EachOpponent]) to gather from every relevant player's copy of the zone at once
     * (e.g. "all creature cards in each player's graveyard"). Single-player references gather
     * from just that player's zone.
     *
     * When [excludeSacrificedThisWay] is set, cards whose entity IDs appear in
     * `EffectContext.sacrificedPermanents` are dropped from the result. This models the
     * "return **another** permanent card …" wording on edict-then-reanimate spells
     * (Rise of the Witch-king, LTR), where a player may not return the very permanent they
     * just sacrificed to the same spell.
     */
    @SerialName("FromZone")
    @Serializable
    data class FromZone(
        val zone: Zone,
        val player: Player = Player.You,
        val filter: GameObjectFilter = GameObjectFilter.Companion.Any,
        val excludeSacrificedThisWay: Boolean = false,
        /** Restrict a stack gather to spells (true) or activated and triggered abilities (false). */
        val stackSpells: Boolean? = null,
        /** For a stack gather, "all **other** …": leaves out the spell or ability that is resolving (Ulalek). */
        val excludeResolving: Boolean = false
    ) : CardSource {
        override val description: String = buildString {
            // The battlefield is not anyone's zone: its cards are permanents a player controls.
            val scope = if (zone == Zone.BATTLEFIELD) controlScope(player) else null
            if (scope != null) append(filter.permanentNounPhrase(plural = true, scope))
            else append("${cardsPhrase(filter)} in ${player.possessive} ${zone.noun}")
            if (excludeSacrificedThisWay) append(" other than one sacrificed this way")
            if (excludeResolving) append(" other than this")
        }
    }

    /**
     * Cards from multiple zones matching an optional filter.
     * Used for "search your graveyard, hand, and/or library" effects.
     *
     * Like [FromZone], [player] may be a multi-player reference ([Player.Each],
     * [Player.ActivePlayerFirst], [Player.EachOpponent]) to gather the listed zones across
     * every relevant player at once.
     */
    @SerialName("FromMultipleZones")
    @Serializable
    data class FromMultipleZones(
        val zones: List<Zone>,
        val player: Player = Player.You,
        val filter: GameObjectFilter = GameObjectFilter.Companion.Any
    ) : CardSource {
        override val description: String = "${cardsPhrase(filter)} in ${player.possessive} ${zones.map { it.noun }.let { nouns ->
            if (nouns.size <= 2) nouns.joinToString(" or ") else nouns.dropLast(1).joinToString(", ") + ", or " + nouns.last()
        }}"
    }

    /**
     * Read cards from a previously stored collection variable.
     */
    @SerialName("FromVariable")
    @Serializable
    data class FromVariable(val variableName: String) : CardSource {
        override val description: String = "the $variableName cards"
    }

    /**
     * Permanents controlled by a player (uses projected state to respect control-changing effects).
     */
    @SerialName("ControlledPermanents")
    @Serializable
    data class ControlledPermanents(
        val player: Player = Player.You,
        val filter: GameObjectFilter = GameObjectFilter.Companion.Any,
        /** Omit permanents that can't be sacrificed before asking for a mandatory selection. */
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val forSacrifice: Boolean = false
    ) : CardSource {
        override val description: String = "permanents ${player.possessive} control"
    }

    /**
     * All permanents on the battlefield matching a filter (any controller by default).
     * Uses projected state for type/color/keyword checks to correctly handle continuous effects.
     *
     * When [player] is [Player.Each], gathers from all players' battlefields.
     * When [player] is a specific player, gathers only permanents that player controls (projected).
     */
    @SerialName("BattlefieldMatching")
    @Serializable
    data class BattlefieldMatching(
        val group: GroupFilter,
        val player: Player = Player.Each,
        val includeAttachments: Boolean = false,
        /** Exclude every chosen target (Avatar's Wrath), while group.otherThanTarget() excludes slot zero. */
        val excludeChosenTargets: Boolean = false
    ) : CardSource {
        constructor(
            filter: GameObjectFilter = GameObjectFilter.Any,
            player: Player = Player.Each,
            excludeSelf: Boolean = false,
            includeAttachments: Boolean = false,
            excludeTriggering: Boolean = false,
            excludeChosenTargets: Boolean = false
        ) : this(
            GroupFilter(filter, excludeSelf = excludeSelf, excludeTriggeringEntity = excludeTriggering),
            player, includeAttachments, excludeChosenTargets
        )

        val filter: GameObjectFilter get() = group.baseFilter
        val excludeSelf: Boolean get() = group.excludeSelf

        override val description: String = buildString {
            if (group.scope == Scope.Battlefield) {
                // A bare predicate ("of the chosen color") needs the explicit permanent noun.
                append("all ")
                if (group.excludesOthers || excludeChosenTargets) append("other ")
                append("${filter.description} permanents on the battlefield")
            } else {
                append(group.description)
            }
            if (includeAttachments) append(" and all permanents attached to them")
            if (player != Player.Each) {
                append(" ${player.possessive} control")
            }
        }
    }

    /**
     * Permanents attached to a host entity (resolved from an [EffectTarget]) that match
     * [filter]. Reads the host's `AttachmentsComponent` and keeps the attached permanents
     * that match the filter under projected state.
     *
     * The non-targeted counterpart of putting "the Equipment attached to that creature" into a
     * pipeline — e.g. "destroy up to one Equipment attached to that creature" gathers the
     * equipment here, then a [SelectionMode.ChooseUpTo]`(1)` select + a destroying move pick
     * and destroy at most one. The host typically comes from a spell's own target
     * ([EffectTarget.ContextTarget]); any [EffectTarget] that resolves to a permanent works
     * (Self, TriggeringEntity, …), and so does one that resolves to a **player** — the Auras
     * enchanting them: "destroy all Curses attached to you" (Witchbane Orb) is
     * `AttachedTo(EffectTarget.Controller, Enchantment.withSubtype(CURSE))`. Yields nothing when
     * the host has left play or has no matching attachments.
     *
     * [zone] names where the gathered objects are *now*. The default, [Zone.BATTLEFIELD], is the
     * attached permanents above. Any other zone reads the last-known attachments of a host that
     * has left the battlefield ([EffectTarget.TriggeringEntity] on a dies / leaves trigger) and
     * keeps the cards that followed it out of play into **your** [zone] — "return any number of
     * Aura cards that were attached to it from your graveyard" (Cass, Hand of Vengeance). A card
     * qualifies only while it is still the object that left the battlefield attached to that host:
     * once it changes zones again it is a new object (CR 400.7) and is no longer gathered.
     */
    @SerialName("AttachedToTarget")
    @Serializable
    data class AttachedTo(
        val host: EffectTarget,
        val filter: GameObjectFilter = GameObjectFilter.Companion.Any,
        val zone: Zone = Zone.BATTLEFIELD
    ) : CardSource {
        override val description: String =
            if (zone == Zone.BATTLEFIELD) "${filter.description} attached to ${host.description}"
            else "${cardsPhrase(filter)} that were attached to ${host.description} in your ${zone.noun}"
    }

    /**
     * Permanents that were tapped as part of the ability's activation cost.
     * Reads from `EffectContext.tappedPermanents`, populated at cost-payment time.
     *
     * Use with [GatherSubtypesEffect] to extract the tapped creatures' subtypes
     * for filtering (e.g., Cryptic Gateway).
     */
    @SerialName("TappedAsCost")
    @Serializable
    data object TappedAsCost : CardSource {
        override val description: String = "creatures tapped this way"
    }

    /**
     * The cards exiled to pay the ability's *activation cost* — the exile counterpart of
     * [TappedAsCost], read from `EffectContext.exiledAsCostCards`, which the activation records at
     * cost-payment time (CR 601.2h/602.2b: the cost is paid on activation, long before the ability
     * resolves).
     *
     * This is what "those exiled cards" refers to in an ability whose *cost* did the exiling —
     * Baron Helmut Zemo's "Exile any number of black cards from your graveyard …: **Copy those
     * exiled cards.**" The cards are already in exile by resolution, and each activation sees only
     * its own selection.
     *
     * **Not [FromLinkedExile]**, which is the accumulated pile a permanent has exiled over its
     * lifetime: on a second activation that source would hand back the first activation's cards
     * too. This gather is scoped to the one payment that put the ability on the stack.
     */
    @SerialName("ExiledAsCost")
    @Serializable
    data object ExiledAsCost : CardSource {
        override val description: String = "those exiled cards"
    }

    /**
     * The cards the permanents sacrificed "this way" became, in whatever public zone each went to — read from the
     * same `EffectContext.sacrificedPermanents` snapshots that
     * [com.wingedsheep.sdk.scripting.values.DynamicAmount.TotalPowerSacrificedThisWay] sums, so it
     * covers both a sacrifice *cost* (recorded at activation, CR 602.2b) and a sacrifice effect
     * earlier in the same resolution. The source of a self-sacrifice cost isn't one of them; name
     * it with [Self].
     *
     * "Those creature cards" in Sword of the Ages's "{T}, Sacrifice this artifact and any number of
     * creatures you control: … then exile this artifact and those creature cards." The sacrifice
     * counterpart of [ExiledAsCost] and [TappedAsCost].
     *
     * A card qualifies only while it is still the very object the sacrifice made, in the zone it
     * went to — its owner's graveyard, or exile when a replacement sent it there instead (Rescue
     * from the Underworld: "the sacrificed card" returns from the zone it went to).
     * A token has ceased to exist (CR 704.5d), a card that has since moved on again is a new object
     * (CR 400.7), and a card put into a hidden zone can't be followed, so none of those is gathered.
     */
    @SerialName("SacrificedThisWay")
    @Serializable
    data object SacrificedThisWay : CardSource {
        override val description: String = "the cards sacrificed this way"
    }

    /**
     * Cards from the source permanent's linked exile (LinkedExileComponent).
     * Returns the entity IDs stored in the component, filtered to only those
     * currently in exile.
     *
     * @property count When set, only gather the first [count] cards from the ordered pile.
     *   When null (default), gather all linked exile cards.
     */
    /**
     * The spell or ability's resolved targets, taken from [EffectContext.targets].
     *
     * Yields the entity ids of every [ChosenTarget] whose underlying object is a
     * permanent / card / spell on the stack (Player targets are skipped — they aren't
     * cards). The cards are NOT moved or modified; the gather only references them so
     * subsequent pipeline steps (Capture, Move, …) can operate on the set.
     *
     * Pair with [CaptureControllersEffect] before any move-out-of-battlefield step
     * when downstream logic needs to know who controlled each card before it left,
     * since `ControllerComponent` is stripped on the way to the graveyard.
     */
    @SerialName("ChosenTargets")
    @Serializable
    data object ChosenTargets : CardSource {
        override val description: String = "the targets"
    }

    @SerialName("FromLinkedExile")
    @Serializable
    data class FromLinkedExile(
        val count: Int? = null
    ) : CardSource {
        override val description: String = when (count) {
            null -> "cards exiled by this permanent"
            1 -> "the top card exiled by this permanent"
            else -> "the top $count cards exiled by this permanent"
        }
    }

    /**
     * The cards exiled to Craft the source permanent (its
     * [com.wingedsheep.engine.state.components.battlefield.CraftedFromExiledComponent]), filtered
     * to those still in exile. The gather counterpart of `DonorCards.CRAFT_MATERIALS` (which the
     * back-face CDAs read): where that feeds ability grants and dynamic amounts, this feeds a
     * gather → select → move pipeline.
     *
     * Backs The Grim Captain's attack trigger — "put an exiled creature card used to craft The Grim
     * Captain onto the battlefield tapped and attacking": `GatherCards(CraftedMaterials)` →
     * `SelectFromCollection(ChooseUpTo 1, filter = Creature)` →
     * `MoveCollection(BATTLEFIELD, ZonePlacement.TappedAndAttacking)`. Mirrors [FromLinkedExile]
     * but reads the crafted-materials component rather than the linked-exile one.
     */
    @SerialName("CraftedMaterials")
    @Serializable
    data object CraftedMaterials : CardSource {
        override val description: String = "cards used to craft this permanent"
    }

    /**
     * A single entity named by an [EffectTarget.SingleEntity] reference, resolved at resolution
     * time — the gatherable counterpart of that reference. Yields a one-element collection while
     * the named entity still exists (in any zone), otherwise nothing.
     *
     *  - `Entity(EffectTarget.Self)` — the ability's own source card, wherever it is: the suspend
     *    countdown feeding the exiled card to [CastFromCollectionWithoutPayingCostEffect].
     *  - `Entity(EffectTarget.TriggeringEntity)` — "it", the creature or permanent the trigger
     *    names (Norin, Swift Survivalist: exile the just-blocked creature).
     *  - `Entity(EffectTarget.EnchantedCreature)` — the Aura's host, falling back to the host it
     *    last had if the Aura has left (Infinite Authority's "the first creature").
     *
     * Gathering the reference freezes *which object* it named: a later step, or a delayed trigger
     * that carries the collection (`carryCollections`), still means that object even after
     * "enchanted creature" or "it" would read differently.
     */
    @SerialName("Entity")
    @Serializable
    data class Entity(val entity: EffectTarget.SingleEntity) : CardSource {
        override val description: String = when (entity) {
            EffectTarget.Self -> "this card"
            EffectTarget.TriggeringEntity -> "it"
            else -> entity.description
        }
    }

    /**
     * The creatures that were blocking, or blocked by, the effect's source at the moment the
     * source last left the battlefield (CR 509 combat pairing, captured as last-known
     * information). Resolves to those creatures that are still on the battlefield.
     *
     * This is the gatherable backing "destroy all creatures blocking or blocked by it" on a
     * dies trigger (Abu Ja'far): by resolution the engine has already torn the combat
     * cross-references down, so the pairing must come from the last-known snapshot carried on
     * the leaves-battlefield event rather than from live combat components.
     *
     * Outside a trigger the same read serves an activated ability (CR 608.2h): while the source
     * is still on the battlefield the pairing is read live, and once it has left — before or
     * during resolution — from the last-known snapshot the source carries in its new zone. Gather
     * this *before* moving the source itself: "Put this creature and each creature blocking or
     * blocked by it on top of their owners' libraries" (Vortex Elemental, whose ruling keeps the
     * pairing even if the Elemental left before the ability resolved).
     */
    @SerialName("LastKnownCombatPairedWithSource")
    @Serializable
    data object LastKnownCombatPairedWithSource : CardSource {
        override val description: String = "creatures blocking or blocked by it"
    }

    /**
     * The creatures that crewed (CR 702.122) or saddled (CR 702.171c) the effect's source this
     * turn — the union of every creature tapped to pay a Crew or Saddle cost on it, read off the
     * source's `CrewSaddleContributorsComponent`. A permanent is a Vehicle or a Mount, so one record
     * serves both. Restricted to creatures still on the battlefield, since a contributor that has
     * since left can't be affected. The record is last-known information about the source: it
     * survives the source leaving the battlefield (cleared at cleanup, or when the card re-enters
     * as a new object).
     *
     * Backs "exile … up to one creature that saddled it this turn" (Fortune, Loyal Steed) and
     * "exile each creature that crewed it this turn" (Golden Argosy).
     */
    @SerialName("CreaturesThatCrewedOrSaddledSource")
    @Serializable
    data object CreaturesThatCrewedOrSaddledSource : CardSource {
        override val description: String = "creatures that crewed or saddled it this turn"
    }

    /**
     * Each creature that convoked the resolving spell (CR 702.51c), in the order they were tapped
     * — **including any that has since left the battlefield**. Unlike the
     * `GameObjectFilter.thatConvokedSource()` group, which can only see convokers still on the
     * battlefield, this names every creature the spell's convoke record holds, because some
     * instructions apply to a convoker that is gone: "each creature that convoked this spell
     * connives" (Lethal Scheme) — a convoker the spell itself destroyed still connives, by its last
     * known information (CR 701.50b).
     *
     * A departed convoker is gathered by its id — the card it became, or nothing at all for a
     * token — so only pair this with an instruction that reads last-known information for a
     * convoker that is gone, as `Effects.Connive` does; anything else wants the battlefield-only
     * group. Empty when the spell wasn't convoked.
     */
    @SerialName("CreaturesThatConvokedSource")
    @Serializable
    data object CreaturesThatConvokedSource : CardSource {
        override val description: String = "creatures that convoked it"
    }

    /**
     * Every permanent that was put onto the battlefield by *this* resolving spell or ability, read
     * off the `EnteredViaAbilityComponent(sourceId == context.sourceId)` stamp left by a
     * [MoveCollectionEffect] with `markEnteredViaSourceAbility = true`. Restricted to permanents
     * still on the battlefield.
     *
     * Unlike accumulating into a pipeline collection, this reads *live battlefield state*, so it
     * survives the pauses a multi-step resolution makes (e.g. a manifest-dread pick) and a
     * `RepeatDynamicTimes` body — every iteration's permanent carries the same stamp. Backs
     * "manifest dread X times, then put X +1/+1 counters on each of *those* creatures"
     * (Valgavoth's Onslaught): `RepeatDynamicTimes(X, manifestDread(markEntered = true))` →
     * `GatherCards(EnteredViaThisResolution)` → `AddCountersToCollection(...)`.
     */
    @SerialName("EnteredViaThisResolution")
    @Serializable
    data object EnteredViaThisResolution : CardSource {
        override val description: String = "permanents put onto the battlefield this way"
    }

    /**
     * The Equipment that was attached to the effect's source the moment a self-sacrifice / self-exile
     * cost moved it off the battlefield (CR 113.7a last-known information). Read off
     * [com.wingedsheep.engine.handlers.EffectContext.lastKnownSourceAttachments] — the source's
     * attachment list captured before the cost was paid — and restricted to permanents that are
     * *still on the battlefield and still Equipment*, since an Equipment that has since left (or
     * stopped being Equipment) can't be attached. The host has already gone, so the live attachment
     * index is empty by resolution; only the captured snapshot identifies them.
     *
     * Backs "attach an Equipment that was attached to it to that creature" (Zack Fair): gather the
     * Equipment, [SelectFromCollectionEffect] picks one when more than one qualifies, then
     * [com.wingedsheep.sdk.scripting.effects.AttachTargetEquipmentToCreatureEffect] re-attaches it.
     */
    @SerialName("LastKnownEquipmentAttachedToSource")
    @Serializable
    data object LastKnownEquipmentAttachedToSource : CardSource {
        override val description: String = "an Equipment that was attached to it"
    }
}

/**
 * Where to move cards to.
 */
@Serializable
sealed interface CardDestination {
    val description: String

    /**
     * Move cards to a specific zone.
     */
    @SerialName("ToZone")
    @Serializable
    data class ToZone(
        val zone: Zone,
        val player: Player = Player.You,
        val placement: ZonePlacement = ZonePlacement.Default
    ) : CardDestination {
        override val description: String = buildString {
            append(zone.displayName)
            if (placement != ZonePlacement.Default) {
                append(" (${placement.name.lowercase()})")
            }
        }
    }

    /**
     * Each card goes back to **the zone it was exiled from** — the "return it to its previous zone"
     * half of an exile-until (CR 610.3: "A second one-shot effect is created immediately after the
     * specified event. This second one-shot effect returns the object to its previous zone").
     *
     * Unlike [ToZone] the destination is *per card*, read from the `ExiledFromZoneComponent` the
     * engine stamps as an object enters the exile zone. That makes it the right destination for a
     * linked exile that can reach more than one zone, where a single printed return ability has to
     * put each card back where it belongs. ("Until this leaves the battlefield" returns cards to
     * their previous zones by itself: [MoveUntilSourceLeavesEffect].)
     *
     * Semantics worth stating, because they aren't obvious:
     *  - A card returning to the battlefield returns as a **new object** (CR 400.7) under its
     *    **owner's** control (CR 610.3c) — pair with `underOwnersControl = true`, which
     *    [com.wingedsheep.sdk.dsl.Effects.ReturnLinkedExileToZoneExiledFrom] does.
     *  - Cards that have left exile since (cast, blinked, exiled again) are already dropped by
     *    `CardSource.FromLinkedExile`, and a token exiled from the battlefield has ceased to exist
     *    (CR 111.7, swept by the CR 704.5d state-based action), so neither ever reaches this
     *    destination.
     *  - Every zone an object can be exiled from and returned to is honoured as recorded:
     *    BATTLEFIELD, HAND, GRAVEYARD, LIBRARY, COMMAND and SIDEBOARD. Two recorded values are
     *    special-cased: a card exiled from the **stack** takes [fallback] (there is no stack object
     *    to go back to), and a card exiled **from exile** (CR 406.7 — "it doesn't change zones")
     *    simply stays in exile, un-moved and with no event.
     *  - **[fallback] is load-bearing, not a corner case.** The stamp is written by
     *    `ZoneTransitionService` and by the direct-`addToZone` exile sites that opt in; an exile
     *    path that does neither leaves no origin, and every such card lands on [fallback]. Set it
     *    deliberately for the exile half your card actually performs.
     *  - A card returning to a **library** lands at the default placement, not at the index it was
     *    exiled from. CR 610.3 fixes only the zone, not a position.
     *
     * @property fallback Where a card whose origin zone is unknown or un-returnable goes. Defaults
     *   to the battlefield, matching plain `ReturnLinkedExile`.
     */
    @SerialName("ToZoneExiledFrom")
    @Serializable
    data class ToZoneExiledFrom(
        val fallback: Zone = Zone.BATTLEFIELD
    ) : CardDestination {
        override val description: String = "the zone it was exiled from"
    }
}

/**
 * How cards are selected from a collection.
 */
@Serializable
sealed interface SelectionMode : TextReplaceable<SelectionMode> {
    val description: String

    /**
     * Choose a spell from the collection, testing the filter against each face that could be cast
     * (an Adventure, a split half, a modal back face) rather than the card's current characteristics.
     *
     * [required] is "cast it if able" (Omen Machine, Spelltwine): the chooser must pick one, and only
     * faces that could actually be cast right now — every required target slot has a legal target,
     * no cast prohibition stops it — are offered. A lone card with a lone castable face is selected
     * without asking; a card with no castable face is not selected (it "remains where it is").
     * Castability is judged for the chooser making a plain resolution-time cast (feed it to a bare
     * `CastFromCollectionWithoutPayingCost`, as both cards do); it does not see a modal spell's
     * per-mode targets or an additional cost, which the cast itself checks.
     * Without it (the default) the choice is "you may cast": zero or one spell, any matching face.
     */
    @SerialName("ChooseSpell")
    @Serializable
    data class ChooseSpell(val required: Boolean = false) : SelectionMode {
        override val description: String = if (required) "choose a spell" else "choose up to one spell"
    }

    /**
     * Player must choose exactly N cards.
     *
     * **N is a ceiling, not a contract.** When the collection holds fewer than N eligible cards the
     * executor clamps to what is there and selects them all, rather than failing — which is right
     * for "discard two cards" with one card in hand, and wrong for a card whose text is
     * all-or-nothing. If "if you can't, …" is printed on the card (Frankenstein's Monster: "exile X
     * creature cards from your graveyard. If you can't, put this creature into its owner's
     * graveyard instead"), gate the whole selection on a `Conditions.CompareAmounts` count of the
     * source zone *before* anything moves and put the failure in the else branch; leaving it to
     * this mode silently builds the smaller outcome instead of none.
     */
    @SerialName("ChooseExactly")
    @Serializable
    data class ChooseExactly(val count: DynamicAmount) : SelectionMode {
        override val description: String = "choose exactly ${count.description}"

        override fun applyTextReplacement(replacer: TextReplacer): SelectionMode {
            val newCount = count.applyTextReplacement(replacer)
            return if (newCount !== count) copy(count = newCount) else this
        }
    }

    /**
     * Player may choose up to N cards.
     */
    @SerialName("ChooseUpTo")
    @Serializable
    data class ChooseUpTo(val count: DynamicAmount) : SelectionMode {
        override val description: String = "choose up to ${count.description}"

        override fun applyTextReplacement(replacer: TextReplacer): SelectionMode {
            val newCount = count.applyTextReplacement(replacer)
            return if (newCount !== count) copy(count = newCount) else this
        }
    }

    /**
     * Select all cards (no choice needed).
     */
    @SerialName("SelectAll")
    @Serializable
    data object All : SelectionMode {
        override val description: String = "all"
    }

    /**
     * Randomly select N cards (no player choice — engine picks randomly).
     * Used for "discard X cards at random" effects.
     */
    @SerialName("Random")
    @Serializable
    data class Random(val count: DynamicAmount) : SelectionMode {
        override val description: String = "random ${count.description}"

        override fun applyTextReplacement(replacer: TextReplacer): SelectionMode {
            val newCount = count.applyTextReplacement(replacer)
            return if (newCount !== count) copy(count = newCount) else this
        }
    }

    /**
     * Player may select any number of cards (0 to the full collection size).
     * Used for "put any number of cards" effects like Tempting Wurm.
     */
    @SerialName("ChooseAnyNumber")
    @Serializable
    data object ChooseAnyNumber : SelectionMode {
        override val description: String = "any number"
    }
}

/**
 * Additional constraint on a selection beyond what [SelectionMode] expresses.
 *
 * Restrictions compose with the base selection mode: the mode sets the bounds
 * (e.g., "up to 9") and restrictions narrow what combinations are valid
 * (e.g., "at most one of each card type"). The executor uses restrictions to
 * tighten the selection's maximum and normalize the player's response on
 * resolution so no invalid combination is accepted.
 *
 * This is a sealed interface so new restrictions (e.g., "distinct mana values",
 * "no two cards of the same color") can be added without touching the mode.
 */
@Serializable
sealed interface SelectionRestriction : TextReplaceable<SelectionRestriction> {
    val description: String

    /**
     * At most one card of each card type may be selected. The natural upper
     * bound is the number of distinct card types present in the source
     * collection (nine in practice — artifact, battle, creature, enchantment,
     * instant, kindred, land, planeswalker, sorcery). Used for "for each card
     * type, you may ..." effects like Portent of Calamity.
     *
     * The executor enforces the constraint server-side: if the player's
     * response names multiple cards sharing a card type, only the first such
     * card (in response order) is kept for each type.
     */
    @SerialName("OnePerCardType")
    @Serializable
    data object OnePerCardType : SelectionRestriction {
        override val description: String = "at most one card of each card type"
    }

    /**
     * At most one card of each colour may be selected. Colourless cards do not
     * consume any colour and are always selectable (subject to the base
     * [SelectionMode] cap).
     *
     * When [matchControllerPermanentColors] is true, eligibility is also
     * narrowed to cards whose colours intersect the colours of permanents the
     * chooser controls — this captures the "for each of those colours [the
     * colours among permanents you control], you may exile a card of that
     * colour" wording used by Lorwyn Eclipsed's Vivid mechanic (Sanar,
     * Innovative First-Year). With this flag, colourless cards are never
     * eligible (they share no colour with the controller's permanents).
     *
     * The executor enforces this server-side: if the player's response names
     * multiple cards sharing a colour, only the first such card (in response
     * order) is kept per colour.
     */
    @SerialName("OnePerColor")
    @Serializable
    data class OnePerColor(
        val matchControllerPermanentColors: Boolean = false
    ) : SelectionRestriction {
        override val description: String = buildString {
            append("at most one card of each colour")
            if (matchControllerPermanentColors) {
                append(", and only colours of permanents you control")
            }
        }
    }

    /**
     * At most one card of each name may be selected. Cards with the same name
     * are treated as interchangeable; only the first such card (in response order)
     * is kept.
     *
     * Used for "creature cards with different names" effects like Behold the Sinister Six!.
     */
    @SerialName("OnePerCardName")
    @Serializable
    data object OnePerCardName : SelectionRestriction {
        override val description: String = "at most one card of each name"
    }

    /**
     * At most one card of each power may be selected. Use projected power for permanents
     * and the card's power in its current zone elsewhere. Objects without a power are ineligible.
     *
     * Used for "creature and/or Vehicle cards with different powers from among them"
     * wording (Rip, Spawn Hunter).
     *
     * The executor enforces this server-side: if the player's response names multiple
     * cards sharing a power, only the first such card (in response order) is kept; the
     * rest fall through into the remainder collection.
     */
    @SerialName("OnePerPower")
    @Serializable
    data object OnePerPower : SelectionRestriction {
        override val description: String = "at most one card of each power"
    }

    /**
     * At most one card of each mana value may be selected — "any number of cards with
     * different mana values" (Seasons Past). The non-targeting sibling of
     * `TargetObject.differentNumericProperty = MANA_VALUE` (Long Rest), and it reads a
     * card's mana value the same way (a face-down card is 0; {X} counts 0 off the stack,
     * CR 202.3e), so every card has one and can be kept unless its value is claimed.
     *
     * The executor enforces this server-side: if the player's response names multiple
     * cards sharing a mana value, only the first such card (in response order) is kept;
     * the rest fall through into the remainder collection.
     */
    @SerialName("OnePerManaValue")
    @Serializable
    data object OnePerManaValue : SelectionRestriction {
        override val description: String = "at most one card of each mana value"
    }

    /**
     * The sum of selected cards' mana values must not exceed the cap. {X} contributes 0
     * (per CR 202.3e for cards not on the stack). Used for "with total mana value N or
     * less" wording like Scout for Survivors.
     *
     * The cap is normally the fixed [max]. When [maxAmount] is non-null it supplies a
     * *dynamic* cap instead (e.g. `DynamicAmount.XValue` for "with total mana value X or
     * less", where X is the amount just paid) — the executor resolves it against the
     * resolution context before building the decision and re-wraps this restriction with
     * the concrete [max], so every downstream consumer (decision, continuation, response
     * normalization) only ever sees a fixed integer.
     *
     * The executor enforces this server-side: any selection whose total exceeds the cap
     * has cards trimmed (in response order) until the cap is met.
     */
    @SerialName("TotalManaValueAtMost")
    @Serializable
    data class TotalManaValueAtMost(
        val max: Int = 0,
        val maxAmount: DynamicAmount? = null
    ) : SelectionRestriction {
        override val description: String =
            "with total mana value ${maxAmount?.description ?: max} or less"

        override fun applyTextReplacement(replacer: TextReplacer): SelectionRestriction {
            val newMaxAmount = maxAmount?.applyTextReplacement(replacer)
            return if (newMaxAmount !== maxAmount) copy(maxAmount = newMaxAmount) else this
        }
    }

    /**
     * The sum of selected creatures' **projected** power must not exceed [max]. Power is
     * read from projected state (CR 613-layer P/T after all continuous effects), not the
     * printed value, so a pumped or shrunk creature counts at its current power. A creature
     * whose power is undefined (`*` with no battlefield value) contributes 0. Used for
     * "any number of creatures … with total power N or less" wording (Destined Confrontation).
     *
     * The executor enforces this server-side: any selection whose running total exceeds
     * [max] has cards trimmed (in response order) until the cap is met. Mirrors
     * [TotalManaValueAtMost] but over power instead of mana value.
     */
    @SerialName("TotalPowerAtMost")
    @Serializable
    data class TotalPowerAtMost(
        val max: Int = 0,
        val maxAmount: DynamicAmount? = null
    ) : SelectionRestriction {
        override val description: String = "with total power ${maxAmount?.description ?: max} or less"

        override fun applyTextReplacement(replacer: TextReplacer): SelectionRestriction {
            val newMaxAmount = maxAmount?.applyTextReplacement(replacer)
            return if (newMaxAmount !== maxAmount) copy(maxAmount = newMaxAmount) else this
        }
    }

    /**
     * The union of the selected cards' types must reach [min], unless the player declines.
     * [OnePerCardType] instead limits repeats, while [TotalPowerAtLeast] sums a number.
     */
    @SerialName("DistinctCardTypesAtLeast")
    @Serializable
    data class DistinctCardTypesAtLeast(val min: Int) : SelectionRestriction {
        override val description: String = "with at least $min card types among them"
    }

    /** A nonempty selection must reach this much projected power. Selecting nothing declines. */
    @SerialName("TotalPowerAtLeast")
    @Serializable
    data class TotalPowerAtLeast(val min: Int) : SelectionRestriction {
        override val description: String = "with total power $min or greater"
    }

    /**
     * At most one land of each basic land type (Plains/Island/Swamp/Mountain/Forest)
     * may be selected. A selected land claims *every* basic land type it has, so a dual
     * land that is both a Plains and an Island consumes both slots.
     *
     * Unlike [OnePerColor] — where a colourless card is unconstrained and always
     * selectable — a land with **no** basic land type can't be kept at all: "chooses
     * ... a land of each basic land type" only lets you keep typed lands, so a typeless
     * land falls into the remainder. The executor enforces this server-side: a selection
     * naming a typeless land, or a second land sharing an already-claimed basic type, is
     * rejected (in response order) and falls through to the remainder collection.
     *
     * Use this for optional selections such as Yasharn’s library search. For mandatory choices
     * where one land can answer multiple categories, use [ChooseOnePerCategoryEffect].
     */
    @SerialName("OnePerBasicLandType")
    @Serializable
    data object OnePerBasicLandType : SelectionRestriction {
        override val description: String = "at most one land of each basic land type"
    }

    /**
     * Allows a selection to satisfy a lower minimum when the chosen cards include
     * [requiredMatches] cards matching [filter]. This models "discard two cards unless
     * you discard a creature card" as a single selection: normally two cards are
     * required, but one selected creature card is enough.
     *
     * The executor computes the matching option IDs when it creates the decision;
     * SubmitDecision validation then rejects a response that uses the lower count
     * without including enough matching cards.
     */
    @SerialName("ReducedMinimumIfMatches")
    @Serializable
    data class ReducedMinimumIfMatches(
        val reducedMinimum: Int,
        val filter: GameObjectFilter,
        val requiredMatches: Int = 1
    ) : SelectionRestriction {
        override val description: String =
            "may select as few as $reducedMinimum if selecting $requiredMatches ${filter.description} card(s)"

        override fun applyTextReplacement(replacer: TextReplacer): SelectionRestriction {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * The selection is capped at the number of cards [payer] can afford to pay
     * [manaPerSelected] generic mana for: `floor(availableMana / manaPerSelected)`,
     * where available mana counts floating mana plus untapped sources. Pair it with
     * a downstream payment at the same rate (a `Gate.MayPay` over
     * [PayDynamicManaCostEffect]) so the player can never select a set whose total
     * cost is unpayable — without the cap, an over-selection would skip the whole
     * payment and silently forfeit the payoff ("pay {4} for each creature chosen
     * this way" — Magnetic Mountain).
     *
     * [lifePerSelected] is the life axis of the same cap: `floor(payer's life / lifePerSelected)`
     * (CR 119.4 — life can be paid down to exactly 0), or 0 when the payer can't pay life at all
     * (CR 119.8). Pair it with one `PayLife(lifePerSelected)` per selected card ("for each of those
     * cards, pay 4 life or put the card on top of your library" — Sylvan Library). When both rates
     * are set, the smaller cap wins.
     *
     * A cap every player can see is zero suppresses the selection prompt (nothing is selected). A payer
     * holding any card might have a mana ability in hand, so they are asked, with nothing to pick.
     * Unlike the per-card restrictions above, this one needs no response-order
     * trimming: the cap is folded into the decision's `maxSelections` at
     * decision-build time and enforced by response validation, and game state can't
     * change while the decision is pending.
     */
    @SerialName("MaxAffordablePayment")
    @Serializable
    data class MaxAffordablePayment(
        val manaPerSelected: Int = 0,
        val payer: Player = Player.You,
        val lifePerSelected: Int = 0
    ) : SelectionRestriction {
        override val description: String = when {
            lifePerSelected > 0 && manaPerSelected > 0 ->
                "at most as many as can be paid {$manaPerSelected} and $lifePerSelected life for"
            lifePerSelected > 0 -> "at most as many as can be paid $lifePerSelected life for"
            else -> "at most as many as can be paid {$manaPerSelected} for"
        }
    }
}

/**
 * Who makes the selection decision.
 */
@Serializable
enum class Chooser {
    /** The controller of the spell/ability decides */
    Controller,
    /**
     * An opponent decides — *one* opponent, chosen by the controller of the spell or ability.
     * The engine asks the controller which opponent decides whenever there is more than one
     * (CR 601.7a / 602.3a, and rulings like Curator of Destinies' "You decide which opponent
     * chooses the pile"); with a sole opponent the choice is forced and nothing is prompted, so
     * two-player games never see the extra step. Each "an opponent chooses" step in a resolution
     * gets its own pick.
     */
    Opponent,

    /**
     * The opponent already *chosen* for this source decides — the durable pick a preceding
     * [ChooseOpponentForSourceEffect] wrote into the source's `OPPONENT` cast-choices slot, the
     * decision-side twin of [com.wingedsheep.sdk.scripting.references.Player.ChosenOpponent].
     *
     * Distinct from [Opponent] in exactly the way clash (CR 701.30b) needs: [Opponent] picks *an*
     * opponent afresh at each step, so a mechanic that first reads one opponent's library and then
     * asks that same opponent to decide could split across two different players in a multiplayer
     * game. This resolves to the one already named, so the reveal and the decision stay paired.
     * Unresolvable when no choice has been made — a card using it must run
     * [ChooseOpponentForSourceEffect] first.
     */
    ChosenOpponent,
    /** The target player decides (resolved from context.targets[0]) */
    TargetPlayer,
    /** The triggering player decides (resolved from trigger context) */
    TriggeringPlayer,
    /**
     * The controller of the source spell/ability decides, regardless of any per-iteration
     * controller swap (e.g., inside [ForEachPlayerEffect] which sets the iterated player as
     * the current controller). Resolves through `context.sourceId` -> projected controller.
     * Use this for cards like Winnowing where the spell's caster makes a choice for each
     * player during a per-player iteration.
     */
    SourceController,
    /**
     * The controller of the cards being selected from (the `from` collection) decides.
     * When every gathered card shares a single controller — e.g. "two target creatures
     * controlled by the same player" — this resolves to that player, who may be the
     * spell's controller or an opponent. Resolves through the projected controller of the
     * first card in the source collection. Used by Barrin's Spite ("their controller
     * chooses and sacrifices one of them").
     */
    ControllerOfSelection,

    /**
     * The controller of the targeted permanent (`context.targets[0]`) decides — distinct
     * from [TargetPlayer], which treats the target itself as the deciding player. Resolves
     * through the target's `ControllerComponent`, falling back to its owner when the
     * permanent has already left the battlefield (e.g. it was destroyed earlier in the same
     * resolution). Used by "destroy target permanent. Its controller searches their
     * library…"-style effects (Magmatic Hellkite), where the destroyed permanent's
     * controller performs a follow-up search/choice.
     */
    ControllerOfTarget,

    /**
     * The controller of the triggering object decides — read as last-known information once it
     * has left the battlefield (CR 608.2h), the decision-side twin of
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.ControllerOfTriggeringEntity]. For a
     * "when enchanted creature dies, that creature's controller chooses …" trigger (Takklemaggot)
     * this is whoever controlled the creature as it died, not the Aura's controller.
     */
    ControllerOfTriggeringEntity,

    /**
     * The defending player (CR 802.2a) decides — the player, or the controller/protector of the
     * planeswalker or battle, that the source of the ability is attacking. For an attack trigger
     * whose payoff acts on that player's own cards, they are the one who chooses: "defending player
     * discards three cards" (Mindstab Thrull) is their choice from their own hand, not the
     * attacker's.
     *
     * Resolves through the same combat read as [com.wingedsheep.sdk.scripting.references.Player]
     * `.DefendingPlayer`, including its removed-from-combat leg — so it still answers after an
     * ability has sacrificed its own attacking source on the way to the choice.
     */
    DefendingPlayer
}

/**
 * Who privately sees a non-public library "look" performed by [GatherCardsEffect].
 *
 * Only meaningful when [GatherCardsEffect.revealed] is `false` and the source is a library
 * (a public reveal — `revealed = true` — always shows the cards to every player and ignores
 * this). Scry / Surveil / look-at-top-N use [Controller]; "an opponent looks at the top N of
 * your library" (e.g. Sauron's Ransom) uses [None] so the cards stay hidden from the caster and
 * are seen only by the opponent through their own pending decision; [Opponent] additionally
 * persists that knowledge to the opponent(s).
 */
@Serializable
enum class LookAudience {
    /** The cards are revealed to the controller of the spell/ability (the default look). */
    Controller,
    /** The cards are revealed to the controller's opponent(s). */
    Opponent,
    /**
     * No player is automatically shown the cards. A downstream decision (e.g. an opponent's
     * [SelectFromCollectionEffect]) is the only window into them, so only that decider sees them.
     */
    None
}

/**
 * How to order cards when moving a collection.
 */
@Serializable
enum class CardOrder {
    /** Controller chooses the order (prompts if > 1 card) */
    ControllerChooses,
    /**
     * The player whose library receives the cards chooses the order (prompts like
     * [ControllerChooses]) — "target player scries X": that player puts the rest back in any order.
     */
    OwnerChooses,
    /** Random order */
    Random,
    /** Preserve the existing order */
    Preserve
}

// =============================================================================
// Pipeline Effect Types
// =============================================================================

/**
 * Gather cards from a source and store them in a named collection.
 *
 * This is the first step in a pipeline: it reads cards from a source (library top,
 * zone, or variable) and stores them for subsequent Select/Move steps.
 *
 * @property source Where to get the cards from
 * @property storeAs Name of the collection to store the cards in
 * @property revealed Whether the gathered cards are revealed to all players
 * @property lookAudience For a non-public library look (`revealed = false`), who privately sees
 *   the cards. Defaults to [LookAudience.Controller] (Scry / Surveil / look-at-top-N). Ignored
 *   when [revealed] is `true` (a public reveal shows everyone) or for non-library sources. Whoever
 *   looks may keep looking at a card the pipeline then exiles face down (CR 406.3), so an exile
 *   that gives no look ("You can't look at it", Necropotence) gathers with [LookAudience.None].
 * @property search This gather *is* a search of a library (CR 701.23) — the "search your library
 *   for …" step, not a bulk move of a whole library (Jace, the Mind Sculptor's −12) or a look at
 *   its top. A gather is the only place a search can be told apart from those, so the flag rides
 *   here: library cards the [searcher] is forbidden to search ([CantSearchLibrariesEffect], or a
 *   [com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries] static) are left out of the
 *   gathered collection.
 * @property searcher Who performs the search when [search] is set. Defaults to [Player.You], the
 *   effect's controller ("search your library", and "search target player's library" — Cranial
 *   Extraction, where *you* search). A different player searches their own library in
 *   "its controller may search their library" (Sandworm) or "target player … searches their
 *   library" (Restorative Technique): name that player here, matching the source's player. The
 *   can't-search check reads it, and the pipeline's [EmitLibrarySearchedEventEffect] tail reports
 *   the search as this player's. Ignored when [search] is `false`.
 */
@SerialName("GatherCards")
@Serializable
data class GatherCardsEffect(
    val source: CardSource,
    val storeAs: String,
    val revealed: Boolean = false,
    val lookAudience: LookAudience = LookAudience.Controller,
    val search: Boolean = false,
    val searcher: Player = Player.You,
) : Effect {
    override val description: String = buildString {
        val zones = when (source) {
            is CardSource.FromZone -> listOf(source.zone)
            is CardSource.FromMultipleZones -> source.zones
            else -> emptyList()
        }
        val filter = (source as? CardSource.FromZone)?.filter ?: (source as? CardSource.FromMultipleZones)?.filter
        val player = (source as? CardSource.FromZone)?.player ?: (source as? CardSource.FromMultipleZones)?.player
        when {
            search && filter != null && player != null ->
                append("Search ${SearchText.zones(player, zones)} for ${SearchText.noun(filter, plural = true)}")
            revealed -> append("Reveal ${source.description}")
            // Permanents on the battlefield are public: there is nothing to "look at".
            zones == listOf(Zone.BATTLEFIELD) -> append("Find ${source.description}")
            else -> append("Look at ${source.description}")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSource = source.applyTextReplacement(replacer)
        return if (newSource !== source) copy(source = newSource) else this
    }
}

/**
 * Snapshot the current controller of each entity in a stored collection, writing the
 * controller ids to `storedCollections[storeAs]` as a parallel list (entry _i_ in
 * `storeAs` is the controller of entry _i_ in `from`).
 *
 * Lives in the pipeline because `ControllerComponent` is stripped when a permanent
 * leaves the battlefield, so any "this way"-style downstream step (Builder's Bane:
 * "deals damage to each player equal to the number of artifacts they controlled that
 * were put into a graveyard this way") must capture the controller before the move.
 *
 * Pair with [CardSource.ChosenTargets] → [MoveCollectionEffect] (Destroy) → a
 * controller-aware consumer like [ForEachCapturedControllerEffect].
 *
 * Entries whose entity has no `ControllerComponent` (already off the battlefield)
 * fall back to the card's owner; permanents always have an owner, so the captured
 * list is the same length as [from] and indices line up 1:1.
 *
 * [asLastBlockedBy] swaps "its controller now" for "the player who controlled it the last time it
 * became blocked by [asLastBlockedBy] this turn" (Glyph of Reincarnation) — read off the creature's
 * turn-scoped block record, so a later control change doesn't move it. An entry that creature
 * never blocked this turn falls back to the current-controller ladder.
 *
 * @property from Stored collection whose entities' controllers to capture.
 * @property storeAs Stored collection key under which the parallel controller list lives.
 * @property asLastBlockedBy When set, capture each entity's controller as of its last block by this creature.
 */
@SerialName("CaptureControllers")
@Serializable
data class CaptureControllersEffect(
    val from: String,
    val storeAs: String,
    val asLastBlockedBy: EffectTarget? = null,
    /** Freeze each permanent's projected power alongside its controller to sum after movement. */
    val capturePower: Boolean = false,
) : Effect {
    override val description: String =
        if (asLastBlockedBy == null) "Capture the controllers of those cards"
        else "Capture who controlled each of those cards the last time ${asLastBlockedBy.description} blocked it"
}

/**
 * Iterate the unique controllers captured by [CaptureControllersEffect] for cards that
 * appear in a follow-on collection (e.g. cards that actually died after a destroy),
 * running [effects] once per controller with:
 *
 *   - `context.controllerId` set to the iterating controller, so `Player.You` and
 *     `EffectTarget.Controller` resolve to that player inside the sub-effects.
 *   - `context.pipeline.storedNumbers[countVariable]` set to the tally for that
 *     controller, so sub-effects can scale via `DynamicAmount.VariableReference`.
 *   - The outer pipeline collections preserved (unlike [ForEachPlayerEffect], which
 *     deliberately wipes them) so sub-effects can still reference the dead pile,
 *     the captured snapshot, etc.
 *
 * Cross-references three pipeline lists:
 *   - [collection]: cards that survived the move-out step (e.g. `storeMovedAs` output).
 *     Only these contribute to per-controller tallies.
 *   - [originalCollection]: the gather-time list; the index space for [controllerSnapshot].
 *   - [controllerSnapshot]: parallel controller-id list aligned with [originalCollection].
 *
 * Order: iterates in turn order, starting from the active player, so deterministic
 * sequencing of any sub-effects that mutate shared state (life loss, damage, draws).
 *
 * General enough for any "for each player, do X scaled by how many of their permanents
 * went this way" payoff — Builder's Bane (deal damage), `lose life`, `discard a card
 * for each`, `mill`, etc.
 *
 * @property collection Post-action collection (e.g. "destroyed" cards) that gates the tally.
 * @property originalCollection Pre-action collection; defines the index space.
 * @property controllerSnapshot Parallel controller-id list (same length as [originalCollection]).
 * @property countVariable Variable name under which per-iteration count is stored in
 *   `storedNumbers`. Defaults to `"iterationCount"`.
 * @property effects Sub-effects executed once per controller.
 */
@SerialName("ForEachCapturedController")
@Serializable
data class ForEachCapturedControllerEffect(
    val collection: String,
    val originalCollection: String,
    val controllerSnapshot: String,
    val countVariable: String = "iterationCount",
    val effects: List<Effect>,
    val includeEmpty: Boolean = false,
    /** Body-local collections to concatenate in controller order before taking a shared action. */
    val collectCollections: Map<String, String> = emptyMap(),
) : Effect {
    override val description: String = buildString {
        append(if (includeEmpty) "For each player, " else "For each player who controlled at least one of those cards, ")
        append(effects.joinToString(". ") { it.description.replaceFirstChar { c -> c.lowercase() } })
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newEffects = effects.applyTextReplacement(replacer)
        return if (newEffects !== effects) copy(effects = newEffects) else this
    }
}

/**
 * Extract the subtypes of each entity in a stored collection and save the result
 * as a list of subtype sets in `storedSubtypeGroups[storeAs]`.
 *
 * Pair with [CardPredicate.HasSubtypeInEachStoredGroup] to implement "shares a
 * creature type with each of" semantics. Example pipeline (Cryptic Gateway):
 *
 * ```
 * GatherCards(TappedAsCost, storeAs = "tapped")          // → storedCollections
 * GatherSubtypes(from = "tapped", storeAs = "tappedTypes") // → storedSubtypeGroups
 * GatherCards(Hand, Creature.withSubtypeInEachStoredGroup("tappedTypes"), ...)
 * ```
 *
 * @property from Name of the stored collection whose entities' subtypes to extract
 * @property storeAs Key under which the `List<Set<String>>` is stored
 */
@SerialName("GatherSubtypes")
@Serializable
data class GatherSubtypesEffect(
    val from: String,
    val storeAs: String
) : Effect {
    override val description: String = "note the creature types of those cards"
}

/**
 * Walk a player's library top-down until [count] cards matching [filter] have been
 * revealed (or the library runs out). Stores the matches (0..count cards) and all
 * revealed cards (including any matches) as named collections.
 *
 * Does **not** emit a reveal event — pair with [RevealCollectionEffect] for that.
 *
 * @property player Whose library to walk. A multi-player reference ([Player.Each],
 *   [Player.EachOpponent], [Player.ActivePlayerFirst]) walks every such player's library in turn —
 *   [count] matches *per library* — accumulating into the same two collections (Etali, Primal Conqueror)
 * @property filter The predicate that counts toward stopping when matched
 * @property storeMatch Collection name for the matching cards (empty if no matches found)
 * @property storeRevealed Collection name for ALL cards seen (including any matches)
 * @property count How many matches to gather before stopping (defaults to 1)
 */
@SerialName("GatherUntilMatch")
@Serializable
data class GatherUntilMatchEffect(
    val player: Player = Player.You,
    val filter: GameObjectFilter,
    val storeMatch: String,
    val storeRevealed: String,
    val count: DynamicAmount = DynamicAmount.Fixed(1),
    /** Optional per-library limit on all cards seen, including matches. */
    val maxCards: DynamicAmount? = null
) : Effect {
    override val description: String = buildString {
        append("Reveal cards from the top of ")
        append(player.possessive)
        append(" library until you reveal ${count.description} ${filter.description} card(s)")
        if (maxCards != null) append(" or reveal ${maxCards.description} cards")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newCount = count.applyTextReplacement(replacer)
        val newMax = maxCards?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newCount !== count || newMax !== maxCards) {
            copy(filter = newFilter, count = newCount, maxCards = newMax)
        } else this
    }
}

/**
 * Emit a [com.wingedsheep.engine.core.CardsRevealedEvent] for all cards in the
 * named stored collection. Does not move any cards, and changes none unless [turnFaceUp].
 *
 * @property from Name of the stored collection to reveal
 * @property revealToSelf When false, the revealing player does not see the reveal
 *   overlay (they already know — e.g., they just chose the card themselves while
 *   searching their library). Defaults to true so opponents and bystanders still
 *   get the reveal.
 * @property fromZone Optional source zone the revealed cards came from. When both
 *   [fromZone] and [toZone] are set, the client treats this as a zone-transition
 *   reveal and shows every revealed card in the overlay — even ones that landed on
 *   the battlefield in the same update (e.g., Polymorph's matching creature).
 *   Without this, public-info cards would be hidden from the overlay and shown only
 *   as a behold-pulse on the permanent.
 * @property toZone Optional destination zone for the reveal context. See [fromZone].
 * @property turnFaceUp "Turn face up all cards exiled with …" (Pyxis of Pandemonium, Grimoire
 *   Thief): every card of the collection that sits face down in exile is turned face up *where it
 *   is* and stays face up — the same object, no zone change, so it is still "exiled with" its
 *   source and later steps (a type filter, a move) read its real characteristics. Cards that are
 *   already face up, or not in exile, are only revealed. The only step that changes cards.
 */
@SerialName("RevealCollection")
@Serializable
data class RevealCollectionEffect(
    val from: String,
    val revealToSelf: Boolean = true,
    val fromZone: com.wingedsheep.sdk.core.Zone? = null,
    val toZone: com.wingedsheep.sdk.core.Zone? = null,
    val turnFaceUp: Boolean = false
) : Effect {
    override val description: String =
        if (turnFaceUp) "Turn those cards face up" else "Reveal those cards"
}

/**
 * Select cards from a named collection, splitting into selected and remainder.
 *
 * This is the middle step in a pipeline: it presents a choice to the player
 * (or auto-selects) and splits the collection into two named groups.
 *
 * @property from Name of the collection to select from
 * @property selection How many cards are selected (exactly N, up to N, all)
 * @property chooser Who makes the selection (controller or opponent)
 * @property filter Optional filter for which cards can be selected
 * @property storeSelected Name to store the selected cards under
 * @property storeRemainder Name to store the non-selected cards under (null = discard remainder info)
 */
@SerialName("SelectFromCollection")
@Serializable
data class SelectFromCollectionEffect(
    val from: String,
    val selection: SelectionMode,
    val chooser: Chooser = Chooser.Controller,
    val filter: GameObjectFilter = GameObjectFilter.Companion.Any,
    val storeSelected: String,
    val storeRemainder: String? = null,
    /**
     * When true, additionally filter eligible cards to only those with the
     * creature type stored in the effect context's chosenCreatureType.
     * Used for "creature card of the chosen type" patterns.
     */
    val matchChosenCreatureType: Boolean = false,
    /**
     * Custom prompt for the selection decision. If null, a generic prompt is generated. Inside an
     * `IterationSpace.CounterKindsAmong` loop, `{counter}` is replaced by the visited kind's
     * printed name ("Choose a token to get a {counter} counter" — Exotic Pets).
     */
    val prompt: String? = null,
    /** Label describing where selected cards go (e.g., "Put on bottom"). Shown in the UI. */
    val selectedLabel: String? = null,
    /** Label describing where non-selected cards go (e.g., "Put on top"). Shown in the UI. */
    val remainderLabel: String? = null,
    /** If true, use the targeting UI (click on battlefield) instead of modal overlay. */
    val useTargetingUI: Boolean = false,
    /**
     * When true, all cards in the collection are shown to the player (even non-eligible ones).
     * Non-eligible cards are displayed but not selectable. Used for "look at" effects like
     * Adventurous Impulse where the player sees all cards but can only choose matching ones.
     */
    val showAllCards: Boolean = false,
    /**
     * Additional constraints applied on top of [selection]. The executor tightens the
     * effective maximum using these and normalizes the player's response so invalid
     * combinations are rejected. Defaults to empty (no extra constraints).
     */
    val restrictions: List<SelectionRestriction> = emptyList(),
    /**
     * When true, always present the selection decision to the chooser even if the
     * eligible set has exactly [selection]'s requested count (i.e., the choice is
     * forced). Used by reveal-then-discard flows where the caster is picking from
     * another player's zone — auto-selecting the one eligible card feels abrupt
     * and players want to see and confirm the pick.
     *
     * The engine already behaves as if this were set whenever which cards are eligible
     * depends on cards some player can't see (a search, a filtered look at a hand or
     * library): every player sees whether a question is pending, so it is never skipped
     * on hidden cards (#3340). Cards need this only for public pools.
     */
    val alwaysPrompt: Boolean = false,
    /** Marks a random discard instruction, distinct from merely selecting a random card. */
    val randomDiscard: Boolean = false,
    /** The partition itself forms piles, even if nobody later chooses one. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val asPile: Boolean = false,
) : Effect {
    /**
     * "Choose two of those cards" / "An opponent chooses one of those cards" — Oracle's wording,
     * naming the chooser when it isn't you (never "Choose exactly 2", and never an imperative that
     * reads as though the controller picks when another player does).
     */
    override val description: String = buildString {
        val subject = when (chooser) {
            Chooser.Controller, Chooser.SourceController -> null
            Chooser.Opponent -> "An opponent"
            Chooser.ChosenOpponent -> "The chosen player"
            Chooser.TargetPlayer, Chooser.TriggeringPlayer -> "That player"
            Chooser.ControllerOfSelection -> "Their controller"
            Chooser.ControllerOfTarget, Chooser.ControllerOfTriggeringEntity -> "Its controller"
            Chooser.DefendingPlayer -> "Defending player"
        }
        fun amount(count: DynamicAmount): String =
            (count as? DynamicAmount.Fixed)?.amount?.let { if (it in 1..10) numberToWord(it) else "$it" }
                ?: count.description
        val what = when (val s = selection) {
            is SelectionMode.ChooseExactly -> "${amount(s.count)} of those cards"
            is SelectionMode.ChooseUpTo -> "up to ${amount(s.count)} of those cards"
            is SelectionMode.Random -> "${amount(s.count)} of those cards at random"
            SelectionMode.ChooseAnyNumber -> "any number of those cards"
            SelectionMode.All -> "all of those cards"
            is SelectionMode.ChooseSpell -> if (s.required) "a spell" else "up to one spell"
        }
        append(if (subject == null) "Choose $what" else "$subject chooses $what")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newSelection = selection.applyTextReplacement(replacer)
        val newRestrictions = restrictions.applyTextReplacement(replacer)
        return if (newFilter !== filter || newSelection !== selection || newRestrictions !== restrictions)
            copy(filter = newFilter, selection = newSelection, restrictions = newRestrictions) else this
    }
}

/**
 * Present a binary choice between two named collections (piles) and route them
 * to caller-specified destination collections. Used after a partition step like
 * [SelectFromCollectionEffect] to ask a (typically different) player which
 * pile is which.
 *
 * Concrete example — Fact or Fiction (CR 700.3):
 *  1. Reveal top 5.
 *  2. Opponent partitions them into [pileA] and [pileB] via SelectFromCollection.
 *  3. **Caster** picks which pile is the "keep" pile via ChoosePile — the chosen
 *     pile goes into [storeChosenAs], the other into [storeOtherAs].
 *  4. Subsequent MoveCollection effects route each named collection to its zone.
 *
 * Empty piles are legal — the chooser still gets to assign the empty pile to
 * either side.
 *
 * **More than two piles.** [additionalPiles] (labelled by [additionalPileLabels]) extends the
 * choice past two — "separates all permanents they control into three piles" (Whims of the
 * Fates) is `pileA`, `pileB` plus one additional pile. The chosen pile goes to [storeChosenAs];
 * every other pile, merged, goes to [storeOtherAs].
 *
 * **At random.** [atRandom] is "chooses one of their piles at random": the engine, not a player,
 * draws one pile uniformly with the game's seeded RNG (each pile, empty or not, has an equal
 * chance — Whims of the Fates' ruling), presents no decision and announces nothing; the pick is
 * revealed by whatever the pipeline then does with it. [chooser] is ignored.
 *
 * @property pileA Name of the first pre-existing collection (e.g. "pileA")
 * @property pileB Name of the second pre-existing collection (e.g. "pileB")
 * @property pileALabel Display label for pile A (defaults to "Pile 1")
 * @property pileBLabel Display label for pile B (defaults to "Pile 2")
 * @property chooser Who picks (defaults to the controller of the source spell/ability)
 * @property storeChosenAs Collection name to store the picked pile under
 * @property storeOtherAs Collection name to store the non-picked pile(s) under
 * @property prompt Custom prompt for the decision; defaults to a generic one
 * @property additionalPiles Names of further piles after [pileA] and [pileB], in display order
 * @property additionalPileLabels Display labels for [additionalPiles] (defaults to "Pile 3", …)
 * @property atRandom The engine picks a pile uniformly at random instead of a player choosing
 */
@SerialName("ChoosePile")
@Serializable
data class ChoosePileEffect(
    val pileA: String,
    val pileB: String,
    val pileALabel: String = "Pile 1",
    val pileBLabel: String = "Pile 2",
    val chooser: Chooser = Chooser.Controller,
    val storeChosenAs: String,
    val storeOtherAs: String,
    val prompt: String? = null,
    val additionalPiles: List<String> = emptyList(),
    val additionalPileLabels: List<String> = additionalPiles.indices.map { "Pile ${it + 3}" },
    val atRandom: Boolean = false,
    /** Only pile sizes are public to the player choosing a face-down pile. */
    val faceDown: Boolean = false,
) : Effect {
    init {
        require(additionalPileLabels.size == additionalPiles.size) {
            "ChoosePile: one label per additional pile (${additionalPiles.size} piles, ${additionalPileLabels.size} labels)"
        }
    }

    /** Every pile in display order: [pileA], [pileB], then [additionalPiles]. */
    val piles: List<String> get() = listOf(pileA, pileB) + additionalPiles

    /** The display label of each of [piles], in the same order. */
    val pileLabels: List<String> get() = listOf(pileALabel, pileBLabel) + additionalPileLabels

    override val description: String =
        if (atRandom) "Choose one of ${piles.size} piles at random"
        else "Choose one pile: ${pileLabels.joinToString(" or ")}"
}

/**
 * Move all cards in a named collection to a destination zone.
 *
 * This is the final step in a pipeline: it takes a named collection and
 * moves all cards in it to the specified destination.
 *
 * @property from Name of the collection to move
 * @property destination Where to move the cards
 * @property order How to order the cards at the destination
 */
/**
 * How the move should be categorized for event emission.
 */
@Serializable
enum class MoveType {
    /** Standard zone change — emits only ZoneChangeEvent */
    Default,
    /** Discard — also emits CardsDiscardedEvent */
    Discard,
    /**
     * Sacrifice — emits PermanentsSacrificedEvent in addition to ZoneChangeEvent.
     * Cards are routed to their owner's graveyard (not necessarily the destination player),
     * matching MTG rule 701.21a: sacrificed permanents go to their owner's graveyard.
     */
    Sacrifice,
    /**
     * Destroy — respects indestructible (skips those permanents) and regeneration shields.
     * Cards are routed to their owner's graveyard.
     * Destination should be Graveyard; the executor enforces owner routing.
     */
    Destroy
}

@SerialName("MoveCollection")
@Serializable
data class MoveCollectionEffect(
    val from: String,
    val destination: CardDestination,
    val order: CardOrder = CardOrder.Preserve,
    val revealed: Boolean = false,
    /**
     * Whether the reveal overlay is shown to the player who performed the move.
     * Defaults to true. Set to false when the controller chose the cards themselves
     * (they already know what's being "revealed") — only opponents see the overlay.
     * Ignored when [revealed] is false.
     */
    val revealToSelf: Boolean = true,
    val moveType: MoveType = MoveType.Default,
    val linkToSource: Boolean = false,
    val unlinkFromSource: Boolean = false,
    /**
     * When non-null, each moved card enters face down: to the battlefield as a 2/2 creature
     * (morph/manifest — see [FaceDownMode]) or, for [FaceDownMode.HIDDEN], face down in exile.
     */
    val faceDown: FaceDownMode? = null,
    /**
     * "You may look at that card for as long as it remains exiled." (Jacob Hauken, Inspector;
     * Hauken's Insight; Gonti, Lord of Luxury.)
     *
     * A **look** grant and nothing more: it lets the effect's controller see under a card this
     * move puts face down in exile, and says nothing about whether they may ever play it. That
     * separation is the whole point — CR 708.5 gives exile no controller baseline ("You can't look
     * at face-down cards in any other zone"), so before this flag the only ways to see a
     * face-down exiled card were foretell and an active may-play permission. Jacob Hauken's front
     * face grants neither: it exiles a card from your hand face down and lets you look at it,
     * with the permission to play arriving only once the card transforms.
     *
     * The grantee is the effect's controller, matching every printed instance of the clause.
     * Ignored unless the card actually lands in exile face down; the grant ends when the card
     * leaves exile, which is what "for as long as it remains exiled" says.
     */
    val lookableInExile: Boolean = false,
    val noRegenerate: Boolean = false,
    val storeMovedAs: String? = null,
    val underOwnersControl: Boolean = false,
    /** Each card enters the battlefield with one counter, honoring placement replacements/prevention;
     * other destinations annotate the arriving card. Redirected/failed moves get no counter. */
    val addCounterType: CounterType? = null,
    /**
     * When true, each card moved to the battlefield is stamped with an
     * `EnteredViaAbilityComponent` referencing the resolving ability's source
     * permanent. Enables "if it wasn't put onto the battlefield with this ability"
     * anti-loop guards (Kodama of the East Tree). Ignored when the destination is
     * not the battlefield.
     */
    val markEnteredViaSourceAbility: Boolean = false,
    /**
     * When non-null, only cards in the [from] collection matching this filter are moved;
     * the rest stay where they are. Lets a single gathered/revealed pile be split by type —
     * e.g. revealed lands → battlefield, the rest → graveyard (Sméagol, The Ring Goes South).
     */
    val filter: GameObjectFilter? = null,
    /**
     * For a move onto the battlefield: the permanent every **Aura, Equipment and Fortification**
     * card in the collection enters attached to — "put that Aura card onto the battlefield attached
     * to it" (Auratouched Mage), "return the other cards exiled this way … attached to that
     * creature" (Flickerform), "an Aura or Equipment card … attached to Danitha". The effect names
     * the host, so no enchant choice is offered (CR 303.4f). An Aura that host can't legally carry —
     * or every Aura, when the host is no longer on the battlefield — can't enter and stays in its
     * current zone (CR 303.4i); an Equipment or Fortification that can't be attached enters
     * unattached (CR 301.5e). Pair with a `CardPredicate.CouldAttachTo` [filter] when the unattachable ones stay
     * behind instead (Mantle of the Ancients). Other cards move normally. Null (the default) leaves
     * each Aura's host to the player's choice.
     */
    val attachTo: EffectTarget? = null,
    /**
     * For a move onto the battlefield without [attachTo]: narrows the host each Aura card's
     * controller chooses as it enters (CR 303.4f) to permanents that also match this filter, "you"
     * being the effect's controller — "return any number of Aura cards … attached to creatures you
     * control" (Storm Herald), "only creatures can be enchanted this way" (Retether). Each Aura still
     * needs a host its own enchant ability allows; one with no host in the intersection stays where
     * it is (CR 303.4g). Null (the default) offers every host the Aura's enchant ability allows.
     */
    val auraHostFilter: GameObjectFilter? = null,
    /**
     * What each card put onto the battlefield [ZonePlacement.TappedAndAttacking] attacks. The
     * default, [EnteringAttackDefender.JOIN_SOURCE], joins a defending player already in this
     * combat; [EnteringAttackDefender.CONTROLLER_CHOOSES] is a bare "tapped and attacking" as
     * printed (CR 508.4) — the controller picks a defending player, a planeswalker one controls or
     * a battle one protects for each card, before any of them moves (Minion of the Mighty).
     */
    val attackDefender: EnteringAttackDefender = EnteringAttackDefender.JOIN_SOURCE,
    /**
     * With [EnteringAttackDefender.CONTROLLER_CHOOSES], narrows the choice to this player and the
     * planeswalkers they control: "tapped and attacking that player or a planeswalker they control"
     * (Hans Eriksson, Zara). Null leaves every defender open.
     */
    val attackedPlayer: EffectTarget? = null,
    /** Of the cards put onto the battlefield, only those matching this enter tapped ("lands return tapped", Silver Surfer). */
    val tappedIf: GameObjectFilter? = null,
    /**
     * Characteristics each card moved to the battlefield has as it enters — "they enter as 5/5
     * creatures in addition to their other types" (Dance of the Manse). See [EntersWithCharacteristics].
     */
    val entersWith: EntersWithCharacteristics? = null,
    /** Explicit grouping into a pile, even when no subsequent pile choice occurs. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val asPile: Boolean = false,
) : Effect {
    init {
        require(attackDefender != EnteringAttackDefender.RETURNED_ATTACKER) {
            "MoveCollectionEffect has no returned attacker; use JOIN_SOURCE or CONTROLLER_CHOOSES"
        }
        require(
            attackDefender == EnteringAttackDefender.JOIN_SOURCE ||
                (destination as? CardDestination.ToZone)?.placement == ZonePlacement.TappedAndAttacking
        ) { "attackDefender needs a ToZone destination with placement = TappedAndAttacking" }
        require(attackedPlayer == null || attackDefender == EnteringAttackDefender.CONTROLLER_CHOOSES) {
            "attackedPlayer narrows the controller's choice; set attackDefender = CONTROLLER_CHOOSES"
        }
        require(tappedIf == null || (destination as? CardDestination.ToZone)?.let {
            it.zone == Zone.BATTLEFIELD && it.placement == ZonePlacement.Default
        } == true) { "tappedIf needs a plain battlefield destination" }
        require(auraHostFilter == null || attachTo == null) {
            "auraHostFilter narrows a chosen host; attachTo names the host outright — set one, not both"
        }
        require(faceDown == null || entersWith?.onlyIf == null) {
            "a face-down entry's characteristics are what the effect specifies (CR 708.2a); they take no onlyIf"
        }
    }

    override val description: String = buildString {
        val discardingPlayer = (destination as? CardDestination.ToZone)
            ?.takeIf { moveType == MoveType.Discard && it.zone == Zone.GRAVEYARD && !revealed }?.player
        if (discardingPlayer != null) {
            // A discard is the hand's owner discarding, never "Put those cards into a graveyard".
            if (discardingPlayer == Player.You) append("Discard those cards")
            else append("${discardingPlayer.description.replaceFirstChar { it.uppercase() }} discards those cards")
            return@buildString
        }
        if (revealed) append("Reveal and put ") else append("Put ")
        append("those cards ")
        // `from` is an internal pipeline-collection key — never surface it to players.
        append(if ((destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD) "onto " else "into ")
        append(destination.description)
        // Manifest / cloak: the card arrives as a face-down 2/2, which is the whole point of the move.
        if (faceDown != null) append(" face down")
        // "under its owner's control" is a printed clause on every card that sets this flag
        // (Safe Haven, Oblivion Ring's cousins). Dropping it from the generated text loses the
        // one detail that distinguishes it from a plain return to the battlefield.
        if (underOwnersControl) append(" under its owner's control")
        auraHostFilter?.let { append(" attached to ${it.description}") }
        if (lookableInExile) append(". You may look at those cards for as long as they remain exiled")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val cards = filter?.applyTextReplacement(replacer)
        val hosts = auraHostFilter?.applyTextReplacement(replacer)
        val entry = entersWith?.applyTextReplacement(replacer)
        val newTappedIf = tappedIf?.applyTextReplacement(replacer)
        return if (cards === filter && hosts === auraHostFilter && entry === entersWith &&
            newTappedIf === tappedIf) this
        else copy(filter = cards, auraHostFilter = hosts, entersWith = entry, tappedIf = newTappedIf)
    }
}

/**
 * Reveal cards from the top of a player's library until a card matching
 * the filter is found. The matching card is stored in [storeMatch] and
 * ALL revealed cards (including the match) are stored in [storeRevealed].
 *
 * If no matching card is found (entire library is revealed), [storeMatch] will
 * be empty and [storeRevealed] will contain all revealed cards.
 *
 * Choose a creature type. Stores the chosen type in the effect context
 * for use by subsequent pipeline steps (e.g., GatherUntilMatchEffect with
 * a `withSubtypeFromVariable("chosenCreatureType")` filter).
 *
 * This is a pipeline step that pauses for player input.
 */
@SerialName("ChooseCreatureType")
@Serializable
data object ChooseCreatureTypeEffect : Effect {
    override val description: String = "Choose a creature type"
}

/**
 * The type of option to choose from in a ChooseOptionEffect.
 */
@Serializable
enum class OptionType {
    /** Choose from all creature types */
    CREATURE_TYPE,
    /** Choose from the five Magic colors */
    COLOR,
    /** Choose from the five basic land types (Plains, Island, Swamp, Mountain, Forest) */
    BASIC_LAND_TYPE,
    /** Choose any land subtype, including nonbasic land types. */
    LAND_TYPE,
    /**
     * Choose a card type (CR 205.2a) — the types listed in
     * [com.wingedsheep.sdk.core.CardType.CHOOSABLE_TYPE_NAMES]. Pair the stored type with
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.CardTypeEqualsChosen] to match cards
     * by it ("choose a card type, then reveal … put all cards of the chosen type" — Alrund, God of
     * the Cosmos).
     */
    CARD_TYPE,
    /**
     * Name a card. Options are every card name the engine knows about (the registry),
     * sorted alphabetically, so the player searches/filters a list rather than typing
     * free text. Pair the stored name with [com.wingedsheep.sdk.scripting.predicates.CardPredicate.NameEqualsChosen]
     * to match cards by it. Used by "name a card" effects (Desperate Research, etc.).
     */
    CARD_NAME;

    /**
     * The durable cast-choices slot a choice of this type is recorded under when
     * [ChooseOptionEffect.recordOnSource] is set — the slot the matching `EntersWithChoice` writes.
     */
    val recordSlot: ChoiceSlot
        get() = when (this) {
            CREATURE_TYPE -> ChoiceSlot.CREATURE_TYPE
            COLOR -> ChoiceSlot.COLOR
            BASIC_LAND_TYPE, LAND_TYPE -> ChoiceSlot.LAND_TYPE
            CARD_TYPE -> ChoiceSlot.CARD_TYPE
            CARD_NAME -> ChoiceSlot.CARD_NAME
        }
}

/**
 * Generic pipeline step that presents a choice from a set of options and stores
 * the result in a named variable (via EffectContext.chosenValues).
 *
 * This is the generic replacement for type-specific choice effects. Downstream
 * pipeline effects can read the chosen value from chosenValues[storeAs].
 *
 * @property optionType What kind of options to present (creature types, colors, etc.)
 * @property storeAs Key under which the chosen value is stored in EffectContext.chosenValues
 * @property prompt Custom prompt text. If null, a default is generated from the option type.
 * @property excludedOptions Options to exclude from the presented list
 * @property cardNamePool For [OptionType.CARD_NAME], which registered names are offered —
 *   every name ([CardNamePool.ANY], "choose a card name"), or only nonland / land names
 *   ("choose a nonland card name" — Cranial Extraction). Ignored for every other option type.
 * @property chooser Who makes the choice — the controller by default, or another player the text
 *   names: "target player chooses a card name" (Petra Sphinx) is [Chooser.TargetPlayer].
 * @property recordOnSource Also record the choice **durably on the source permanent**, under the
 *   option type's [ChoiceSlot] ([OptionType.recordSlot]) in its cast-choices bag — the same slot the
 *   as-enters `EntersWithChoice` writes, replacing any prior value. For a choice made by a resolving
 *   ability that a *later* resolution reads back ("II — Choose a card name. III — When you cast a
 *   spell with the chosen name …", Medomai's Prophecy): read it with
 *   `GameObjectFilter.namedFromChosenComponent()` / `.ofChosenCardTypeComponent()`. With no source
 *   permanent on the battlefield nothing is recorded; the pipeline variable is stored either way.
 */
@SerialName("ChooseOption")
@Serializable
data class ChooseOptionEffect(
    val optionType: OptionType,
    val storeAs: String = "chosenOption",
    val prompt: String? = null,
    val excludedOptions: List<String> = emptyList(),
    val cardNamePool: CardNamePool = CardNamePool.ANY,
    val chooser: Chooser = Chooser.Controller,
    val recordOnSource: Boolean = false,
    val sourceSlot: ChoiceSlot? = null,
    /** Offer only names from this list not already chosen for this object, and remember the choice. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val unusedCardNames: List<String> = emptyList()
) : Effect {
    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newExcluded = when (optionType) {
            // The printed words name the allowed types ("a Plains or an Island"), not the exclusions.
            OptionType.BASIC_LAND_TYPE -> {
                val types = com.wingedsheep.sdk.core.Subtype.ALL_BASIC_LAND_TYPES
                val allowed = types.filterNot { type -> excludedOptions.any { it.equals(type, ignoreCase = true) } }
                val changed = allowed.map { replacer.replaceSubtype(com.wingedsheep.sdk.core.Subtype(it)).value }
                if (excludedOptions.isEmpty() || changed == allowed) excludedOptions else types.filterNot { it in changed }
            }
            // "A creature type other than Wall" names the exclusion itself.
            OptionType.CREATURE_TYPE, OptionType.LAND_TYPE -> excludedOptions.replaceTypeWords(replacer)
            OptionType.COLOR -> excludedOptions.map { name ->
                Color.entries.find { it.displayName.equals(name, ignoreCase = true) }?.let(replacer::replaceColor)?.displayName ?: name
            }
            OptionType.CARD_TYPE, OptionType.CARD_NAME -> excludedOptions
        }
        return if (newExcluded == excludedOptions) this else copy(excludedOptions = newExcluded)
    }

    override val description: String = buildString {
        append("Choose ")
        append(when (optionType) {
            OptionType.CREATURE_TYPE -> "a creature type"
            OptionType.COLOR -> "a color"
            OptionType.BASIC_LAND_TYPE -> "a basic land type"
            OptionType.LAND_TYPE -> "a land type"
            OptionType.CARD_TYPE -> "a card type"
            OptionType.CARD_NAME -> if (unusedCardNames.isEmpty()) cardNamePool.nounPhrase
                else "a card name that hasn't been chosen from among ${unusedCardNames.joinToString()}"
        })
    }
}

/**
 * "Note a creature type that hasn't been noted for this <source>." (LTR — Long List of the Ents)
 *
 * Prompts the controller to pick a creature type, with the source's *current* set of already-noted
 * types automatically excluded from the options. On resolution:
 *  - the chosen type is appended to the source's `NotedCreatureTypesComponent` (created on demand),
 *    so subsequent activations on the same source can't re-pick it; and
 *  - the chosen type is stored under `EffectContext.chosenValues[storeAs]` for any downstream
 *    pipeline step (e.g., the delayed trigger that fires "when you next cast a creature spell of
 *    that type this turn").
 *
 * Sibling of [ChooseOptionEffect] — the difference is the dynamic, source-state-driven exclusion
 * list and the side-effect of writing the choice back to the source. Use `ChooseOptionEffect`
 * directly for "choose a creature type" with no persistence / dedup; use `NoteCreatureTypeEffect`
 * when the choice must accumulate on the permanent.
 *
 * The source permanent's `NotedCreatureTypesComponent` is permanent-scoped state, so it disappears
 * with the permanent when it leaves play — no explicit cleanup needed.
 *
 * **Secret notes.** With [secret] set the note is hidden information: only the player who made it
 * may see it, and only they may later reveal it with
 * [com.wingedsheep.sdk.scripting.costs.CostAtom.RevealNotedCreatureType]. This is the
 * hidden-agenda shape (CR 702.106a-b — "secretly choose", noted on a piece of paper kept with the
 * object) applied to a permanent: A Killer Among Us's "Then secretly choose Human, Merfolk, or
 * Goblin". The secrecy rides the *note*, not the permanent, so a change of control does not hand
 * the new controller the answer — and, per that card's ruling, does not let them reveal it either.
 *
 * @property storeAs Key under which the chosen type is stored in `EffectContext.chosenValues`.
 *   Default `"notedType"`.
 * @property prompt Custom prompt text. Defaults to `"Note a creature type"`.
 * @property options The creature types offered. Empty (the default) offers every creature type;
 *   a non-empty list narrows the choice to exactly those ("secretly choose Human, Merfolk, or
 *   Goblin"). Already-noted types are excluded from whichever set this names.
 * @property secret Hide the note from every player but the one who made it, and restrict the
 *   reveal cost to that player. Default false — an ordinary note is public information.
 */
@SerialName("NoteCreatureType")
@Serializable
data class NoteCreatureTypeEffect(
    val storeAs: String = "notedType",
    val prompt: String? = null,
    val options: List<String> = emptyList(),
    val secret: Boolean = false,
    /** Restrict the choice to the creature types on a particular spell or permanent. */
    val amongTypesOf: EffectTarget.SingleEntity? = null,
) : Effect {
    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newOptions = options.replaceTypeWords(replacer)
        return if (newOptions === options) this else copy(options = newOptions)
    }

    override val description: String = when {
        options.isEmpty() && !secret -> "Note a creature type"
        options.isEmpty() -> "Secretly choose a creature type"
        else -> {
            val verb = if (secret) "Secretly choose " else "Note "
            verb + when (options.size) {
                1 -> options.single()
                2 -> "${options[0]} or ${options[1]}"
                else -> options.dropLast(1).joinToString(", ") + ", or " + options.last()
            }
        }
    }
}

/**
 * Each player (in APNAP order) chooses a creature type.
 * All chosen types are accumulated and stored as a List<String> under [storeAs]
 * in the effect context's storedStringLists.
 *
 * Used for cards like Harsh Mercy and similar "each player chooses a creature type" effects.
 *
 * @property storeAs Key under which the accumulated list of chosen types is stored
 */
@SerialName("EachPlayerChoosesCreatureType")
@Serializable
data class EachPlayerChoosesCreatureTypeEffect(
    val storeAs: String
) : Effect {
    override val description: String = "Each player chooses a creature type"
}

/**
 * Select a target during effect resolution (mid-pipeline targeting).
 *
 * Unlike cast-time targeting (TargetRequirement on spells/abilities), this step
 * selects targets at resolution time as part of a pipeline. The selected target
 * entity IDs are stored in [storedCollections][storeAs] for use by subsequent
 * pipeline effects via [com.wingedsheep.sdk.scripting.targets.EffectTarget.PipelineTarget].
 *
 * **Important:** This is for non-targeting choices ("choose a creature") or for
 * targets that depend on earlier pipeline results. Do NOT use this for cards whose
 * oracle text says "target" — those must use cast-time targeting so the target is
 * declared when the spell/ability goes on the stack, giving opponents a chance to
 * respond with knowledge of what is being targeted. Mid-resolution selection happens
 * after priority has passed and cannot be responded to.
 *
 * @property requirement The target requirement (reuses all existing TargetRequirement types)
 * @property storeAs Name of the collection to store the selected target IDs in
 * @property prompt Optional player-facing prompt overriding the derived "Choose <requirement>"
 * @property atRandom The engine picks one legal candidate uniformly at random instead of a player
 */
@SerialName("SelectTarget")
@Serializable
data class SelectTargetEffect(
    val requirement: TargetRequirement,
    val storeAs: String = "pipelineTarget",
    /**
     * `true` for a plain *choice* that isn't targeting at all ("choose a player" — Spectral
     * Searchlight): hexproof and shroud don't limit it, since only targeting is restricted by them
     * (CR 702.11b / 702.18a). The requirement's other filters still apply.
     */
    val nonTargeting: Boolean = false,
    /**
     * What the player is shown when the choice pauses for a decision, replacing the default
     * "Choose <requirement>". Set it when the choice is only meaningful alongside the rest of the
     * card — Crush Underfoot's Giant is picked on resolution, *after* its "target creature" was
     * declared at cast, so the prompt has to say what the Giant is for rather than read like a
     * second target. `null` keeps the derived prompt.
     */
    val prompt: String? = null,
    /**
     * Pipeline collections whose members are not offered — "choose a second player", "then
     * choose a third player" where every pick must differ from the earlier ones (Gluntch, the
     * Bestower). Each key names a collection an earlier step of the same resolution stored
     * (typically another [SelectTargetEffect]); anything in them is removed from the legal set
     * before the choice is offered or auto-picked. A missing collection excludes nothing. Empty
     * leaves the choice unrestricted, as before.
     */
    val excluding: List<String> = emptyList(),
    /**
     * `true` for "choose … at random" (Vial Smasher the Fierce's "choose an opponent at random"):
     * the engine, not a player, picks uniformly among the legal candidates with the game's seeded
     * RNG, presents no decision, and stores the pick in [storeAs] exactly like a chosen one — an
     * empty collection when there is no candidate. Only a single, mandatory pick can be random, so
     * the requirement must ask for exactly one target. Usually paired with [nonTargeting].
     */
    val atRandom: Boolean = false,
    /** Choose from damage sources, including spells and departed objects mentioned on the stack. */
    val damageSource: Boolean = false
) : Effect {
    init {
        require(!damageSource || (nonTargeting && !atRandom && excluding.isEmpty() &&
            requirement is com.wingedsheep.sdk.scripting.targets.TargetObject && requirement.requiresExactlyOneTarget)) {
            "A damage source choice is one non-targeted object"
        }
        require(!atRandom || requirement.requiresExactlyOneTarget) {
            "atRandom picks exactly one candidate: ${requirement.description} must ask for exactly one, not optional"
        }
    }

    override val description: String =
        prompt ?: if (atRandom) "Choose ${requirement.description} at random" else "Choose ${requirement.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newRequirement = requirement.applyTextReplacement(replacer)
        return if (newRequirement !== requirement) copy(requirement = newRequirement) else this
    }
}

/**
 * Grant "may play from exile" permission to all cards in a named collection.
 * The cards must already be in exile. The engine registers a MayPlayPermission
 * on the game state, allowing the controller to play them as if they were in
 * hand until end of turn (or the configured expiry).
 *
 * Does NOT waive the mana cost — pair with [GrantPlayWithoutPayingCostEffect]
 * to also make them free. Used by impulse-draw effects (Chandra, Act on Impulse, etc.).
 *
 * @property from Name of the collection containing the exiled card(s)
 */
@SerialName("GrantMayPlayFromExile")
@Serializable
data class GrantMayPlayFromExileEffect(
    /** A snapshot collection, omitted when only the live exile filter supplies cards. */
    val from: String? = null,
    val expiry: MayPlayExpiry = MayPlayExpiry.EndOfTurn,
    /**
     * When true, mana of any type may be spent to cast the granted cards. Used by
     * "and mana of any type can be spent to cast that spell" clauses (Taster of Wares,
     * Cruelclaw's Heist).
     */
    val withAnyManaType: Boolean = false,
    /**
     * When true, mana may be spent **as though it were mana of any color** to cast the granted
     * cards (CR 609.4b) — "and you may spend mana as though it were mana of any color to cast
     * those spells" (Stolen Strategy, Curse of Hospitality). Every colored pip is relaxed to
     * generic, but unlike [withAnyManaType] a `{C}` pip still needs colorless mana: colorless is a
     * type of mana, not a color (CR 106.1, 118.14).
     */
    val withAnyManaColor: Boolean = false,
    /**
     * Which mana may be spent **as though it were mana of any color** to cast the granted cards
     * (CR 609.4b), when only some may — [ManaSpentAsAnyColor.COLORLESS] for "and you may spend
     * colorless mana as though it were mana of any color to cast that spell" (Abstruse
     * Appropriation). Narrower than [withAnyManaColor]: the cost is not rewritten, every colored
     * pip simply also accepts that mana, and `{C}` still needs colorless.
     */
    val spendAsAnyColor: ManaSpentAsAnyColor? = null,
    /**
     * Optional gate evaluated each time the play permission is checked. Used for cards
     * that grant a conditional may-play, e.g. Possibility Technician's "you may play it
     * if you control a Kavu" — the permission persists with the card in exile, but is
     * only honored while the condition holds. Re-evaluated on every legal-action query.
     */
    val condition: Condition? = null,
    /**
     * Which cards played through this permission enter the battlefield tapped — a land played
     * or a permanent spell cast this way, when the card matches. [GameObjectFilter.Land] for
     * "each land played this way enters tapped" (Lightstall Inquisitor), [GameObjectFilter.Any]
     * for "you may play target snow permanent card … If you do, it enters tapped" (Kaldring, the
     * Rimestaff). The rule is imposed by the grant, not the played card's own script, so it only
     * binds a play that has to go through a rider-bearing permission. `null` for no such rider.
     */
    val entersTapped: GameObjectFilter? = null,
    /**
     * Optional "When you play a card this way, …" rider. When set, playing (casting or
     * playing as a land) any card granted by this permission puts this effect on the stack
     * as a triggered ability of the granting source. The engine registers a linked
     * event-based delayed triggered ability alongside the permission and emits a
     * `CardPlayedFromPermissionEvent` at the play site. Used by impulse effects whose grant
     * carries a payoff — e.g. Fires of Mount Doom ("…When you play a card this way, Fires of
     * Mount Doom deals 2 damage to each player.").
     */
    val onPlayRider: Effect? = null,
    /**
     * When true, the play permission for each exiled card is granted to that card's *owner*
     * rather than the effect's controller, and any turn-keyed [expiry] is keyed to each owner's
     * own turns. Cards are grouped by owner into one permission per owner. Use for "its owner may
     * play it" wording where the exiled cards may belong to different players (Suspend Aggression:
     * "Exile target nonland permanent and the top card of your library. For each of those cards,
     * its owner may play it until the end of their next turn."). Defaults to controller-controls,
     * matching impulse-draw effects where you exile and play cards you own.
     *
     * Per-*card* routing, so it can't be expressed as a single [recipient]; when set it wins over
     * [recipient].
     */
    val ownerControls: Boolean = false,
    /**
     * Which player gets the play permission, when it isn't the effect's controller. Resolved
     * against the resolving context, so a trigger can hand the permission to a player named by
     * the trigger rather than by the source — Gonti, Night Minister ("Whenever a creature deals
     * combat damage to one of your opponents, **its controller** … may play that card") grants to
     * [EffectTarget.ControllerOfTriggeringEntity], the controller of the damaging creature, which
     * is a player Gonti's controller has no other handle on.
     *
     * Turn-keyed [expiry] windows still follow the *activating* player, matching the existing
     * Memory Vessel rebinding: the grant's duration is a property of the effect, not of who may
     * use it. For per-card owner routing use [ownerControls] instead — it takes precedence here.
     */
    val recipient: EffectTarget = EffectTarget.Controller,
    /**
     * The cast-this-way destination rider: when non-null, each granted card is stamped so that, if
     * a spell cast from this permission would be put into a graveyard (on resolution, when
     * countered, or when it fizzles), it goes to this [AfterResolveDestination] instead. Models
     * "If that spell would be put into a graveyard, exile it instead" on cards that let you cast a
     * card you don't own out of exile (Nita, Forum Conciliator) — the same
     * `AfterResolveDestinationComponent` mechanism behind [GrantFreeCastTargetFromExileEffect.insteadOfGraveyard]
     * and [CastFromCollectionWithoutPayingCostEffect.insteadOfGraveyard]. Defaults to null
     * (impulse-draw cards leave the card to go to its owner's graveyard normally).
     */
    val insteadOfGraveyard: AfterResolveDestination? = null,
    /**
     * When non-null, each granted card may be cast for this *fixed* mana cost **instead of** its
     * printed mana cost, for as long as it stays exiled. Unlike [GrantPlayWithCostIncreaseEffect]
     * (which adds generic mana on top of the printed cost) this *replaces* the cost entirely — a
     * 6-drop and a 2-drop both become this cost. Models the Airbend keyword (Avatar: The Last
     * Airbender): "Exile it. While it's exiled, its owner may cast it for {2} rather than its mana
     * cost." Pair with [ownerControls] = true for the "its owner may cast" wording. The engine
     * stamps a `PlayWithFixedAlternativeManaCostComponent` honored by the cast enumerator and
     * the cast handler's cost calculation.
     */
    val fixedAlternativeManaCost: ManaCost? = null,
    /**
     * When true, the fixed alternative cost for each granted card is `{its mana value}` generic,
     * computed per-card at grant time (a 6-drop becomes `{6}`, a 2-drop `{2}`). Mutually exclusive
     * with a literal [fixedAlternativeManaCost]. Models "cast the exiled card … rather than paying
     * its mana cost, where X is its mana value" (Hama, the Bloodbender). Pair with [waterbend] for
     * the "by waterbending {X}" wording.
     */
    val fixedAlternativeCostIsManaValue: Boolean = false,
    /**
     * When true, the fixed alternative cost is paid as a **waterbend** cost (CR 701.67): its whole
     * generic amount may be paid by tapping untapped artifacts/creatures (each {1}) in addition to
     * mana. Only meaningful alongside [fixedAlternativeManaCost] or [fixedAlternativeCostIsManaValue];
     * stamped onto `PlayWithFixedAlternativeManaCostComponent.waterbend`. Models Hama, the
     * Bloodbender's "by waterbending {X}".
     */
    val waterbend: Boolean = false,
    /**
     * When true, the granted cards may be cast at instant speed — "as though they had flash"
     * (CR 702.8 / 601.3e) — regardless of their card type. A sorcery or creature card exiled
     * this way becomes castable whenever the grantee has priority (subject to [condition]),
     * not only during their main phase with an empty stack. Pair with [condition] = `IsYourTurn`
     * for the "During your turn, you may cast … as though they had flash" wording (Azula, Cunning
     * Usurper). The timing rider is honored by both the from-exile cast enumerator and the
     * authoritative cast handler; it does not waive any cost.
     */
    val asThoughFlash: Boolean = false,
    /**
     * When true, the permission covers casting spells only — a land card among the granted
     * cards can never be played through it. Models "you may **cast** that card" wording (Ragavan,
     * Nimble Pilferer) as distinct from "you may **play** those cards" (Light Up the Stage):
     * "cast" never applies to a land (CR 305.1 — playing a land is a special action, not a cast),
     * so the granting effect exiles the card regardless of type but the permission itself excludes
     * lands. Read by the from-exile enumerator, which otherwise offers a `PlayLand` action for any
     * exiled land under an active permission.
     */
    val nonLandOnly: Boolean = false,
    /**
     * When set, the permission authorizes casting the card's **alternative face** at this index
     * (`CardDefinition.cardFaces[castFaceIndex]`) rather than its primary characteristics — the
     * face's mana cost, type line, timing, cast restrictions, target requirements, and spell
     * script all apply, and the emitted `CastSpell` carries the same `faceIndex`.
     *
     * Models "you may cast it … as an Adventure" (CR 715.3, Mosswood Dreadknight: "When this
     * creature dies, you may cast it from your graveyard as an Adventure until the end of your
     * next turn") — index 0 is the Adventure face of an `ADVENTURE`-layout card. The permission
     * grants *only* that face: the creature side stays uncastable from the graveyard, exactly as
     * the oracle text says. The Adventure's own resolution then exiles the card and grants the
     * usual cast-the-creature-from-exile permission (CR 715.3d), so the two halves chain without
     * any card-specific wiring.
     *
     * Read by the from-exile/graveyard cast enumerator and enforced by the authoritative cast
     * handler, which rejects a hand-constructed `faceIndex` no permission authorizes. Left null,
     * the grant covers every face the card can be cast as — an Adventure (CR 715.3), either face of
     * a modal DFC (CR 712.11b).
     */
    val castFaceIndex: Int? = null,
    /**
     * When set, the permission authorizes casting only spells of this **color**, checked against
     * the face actually being cast rather than the card in exile. Models "You may cast red spells
     * from among them this turn" (Chandra, Dressed to Kill's −7) as distinct from "if it's red,
     * you may cast it" (her +1), which tests the *exiled card's* characteristics and is expressed
     * upstream with a `FilterCollection(MatchesFilter(...withColor(RED)))` instead. Her ruling
     * pins the difference: a modal double-faced card that is red in exile still can't have its
     * blue back face cast through the −7.
     */
    val castColorRestriction: com.wingedsheep.sdk.core.Color? = null,
    /**
     * When set, the permission authorizes casting only spells with exactly this many **colors**,
     * checked — like [castColorRestriction] — against the face actually being cast. Models "You
     * may cast spells with exactly three colors from among them this turn" (Meeting of the Five).
     * Pair with `nonLandOnly = true`: the count is a cast-time check, it does not stop a land play.
     */
    val castColorCount: Int? = null,
    /**
     * When set, the permission authorizes casting only spells that have at least one of these
     * **card types**, checked — like [castColorRestriction] — against the face actually being cast
     * rather than the card in exile. Models "you may cast it if it's a creature spell" (Vivien,
     * Champion of the Wilds −2: an exiled Adventurer card's instant or sorcery Adventure is not a
     * creature spell, so only its creature half is castable) and "an instant or sorcery spell"
     * wording. A cast-time check only: it never stops a land play, so pair it with
     * `nonLandOnly = true` for "cast" wording. Distinct from a `FilterCollection` over the exiled
     * cards, which decides which cards get a permission at all.
     */
    val castSpellTypes: Set<com.wingedsheep.sdk.core.CardType>? = null,
    /** Extra affinity on a spell cast via this permission, in addition to any printed instances. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val affinityFor: com.wingedsheep.sdk.core.CardType? = null,
    val genericCostReduction: Int = 0,
    /** Durnan grants undaunted until the card leaves exile. Count opponents when casting. */
    val grantsUndaunted: Boolean = false,
    /**
     * Caps how many plays the permission over the whole collection authorises; null (the default)
     * is unlimited. Each cast (or land play) of a granted card spends one, and the last one revokes
     * the grant for every card still in the group. `1` models "you may cast **an** instant or sorcery
     * spell from among those cards" (Chandra, Hope's Beacon's +1); `2` models "you may play **up to
     * two** of those cards" (March of Reckless Joy) — as distinct from the default, where a
     * multi-card grant keeps authorising the remaining cards after each cast (Light Up the Stage's
     * "you may play those cards"). A play is spent as the spell is cast, so a spell that is later
     * countered back into exile cannot be recast through it; a card that leaves exile any other way
     * spends nothing. Honoured by the cast path and the land-play path alike. With [ownerControls]
     * the cap applies to each owner's grant separately.
     */
    val maxPlays: Int? = null,
    /** Each spell consumes a distinct nonland card type within this permission. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val onePerCardType: Boolean = false,
    /** The face-down card becomes foretold with its mana cost reduced by this much generic mana. */
    val foretellCostReduction: Int? = null,
    /** An optional free cast with its own budget, independent of an overlapping paid permission. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val withoutPayingManaCost: Boolean = false,
    /** Extend the play window to matching cards in exile, including cards exiled later. Use ownedByYou() to limit ownership. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val includeMatchingExiledCards: GameObjectFilter? = null,
) : Effect {
    init {
        require(from != null || includeMatchingExiledCards != null) { "Name a collection or a live exile filter" }
        require(includeMatchingExiledCards == null || (!ownerControls && !onePerCardType &&
            onPlayRider == null && insteadOfGraveyard == null && foretellCostReduction == null &&
            fixedAlternativeManaCost == null && !fixedAlternativeCostIsManaValue &&
            affinityFor == null && genericCostReduction == 0 && !grantsUndaunted)) {
            "A live exile pool needs one recipient and no per-card riders, discounts or fixed alternative costs"
        }
        require(!(withAnyManaColor && spendAsAnyColor != null)) {
            "withAnyManaColor already lets all mana stand in for a color; spendAsAnyColor narrows it — set one"
        }
        require(foretellCostReduction == null ||
            (foretellCostReduction >= 0 && nonLandOnly && expiry == MayPlayExpiry.Permanent &&
                fixedAlternativeManaCost == null && !fixedAlternativeCostIsManaValue))
        require(!withoutPayingManaCost || (nonLandOnly && fixedAlternativeManaCost == null &&
            !fixedAlternativeCostIsManaValue && foretellCostReduction == null)) {
            "A free cast requires a cast-only permission with no other alternative cost"
        }
        require(!onePerCardType || nonLandOnly) { "A per-type spell limit requires a cast-only permission" }
        require(maxPlays == null || maxPlays >= 1) { "maxPlays must be at least 1, or null for unlimited" }
        require(castSpellTypes == null || castSpellTypes.isNotEmpty()) { "castSpellTypes must name a type, or be null for any spell" }
    }

    override val description: String = buildString {
        val who = when {
            ownerControls -> "its owner"
            recipient != EffectTarget.Controller -> recipient.description
            else -> "you"
        }
        if (foretellCostReduction != null) {
            append("It becomes foretold. Its foretell cost is its mana cost reduced by {$foretellCostReduction}.")
            return@buildString
        }
        val verb = if (nonLandOnly) "cast" else "play"
        val what = when {
            from == null && includeMatchingExiledCards != null ->
                (if (maxPlays == 1) "a " else "") + includeMatchingExiledCards.description
            castColorRestriction != null && maxPlays == 1 -> "a ${castColorRestriction.name.lowercase()} spell from among them"
            castColorRestriction != null -> "${castColorRestriction.name.lowercase()} spells among them"
            castColorCount != null -> "spells with exactly $castColorCount colors from among them"
            onePerCardType -> "a spell of each nonland card type from among those cards"
            maxPlays == 1 && nonLandOnly -> "a spell from among those cards"
            maxPlays == 1 -> "one of those cards"
            maxPlays != null && nonLandOnly -> "up to ${numberToWord(maxPlays)} spells from among those cards"
            maxPlays != null -> "up to ${numberToWord(maxPlays)} of those cards"
            nonLandOnly -> "that card"
            else -> "those cards"
        }
        append("${expiry.description.replaceFirstChar { it.uppercase() }}, $who may $verb $what from exile")
        if (castSpellTypes != null) {
            val types = castSpellTypes.joinToString(" or ") { it.displayName.lowercase() }
            append(" if it's ${if (types.first() in "aeiou") "an" else "a"} $types spell")
        }
        if (castFaceIndex != null) append(" as its alternative face")
        if (withoutPayingManaCost) append(" without paying its mana cost")
        if (fixedAlternativeCostIsManaValue) {
            append(if (waterbend) " by waterbending {X} rather than paying their mana cost, where X is their mana value"
                   else " for their mana value rather than their mana cost")
        }
        if (fixedAlternativeManaCost != null) append(" for $fixedAlternativeManaCost rather than their mana cost")
        if (condition != null) {
            append(" ")
            append(condition.description)
        }
        if (asThoughFlash) append(", as though they had flash")
        if (withAnyManaType) append(", and mana of any type can be spent to cast them")
        if (withAnyManaColor) append(", and you may spend mana as though it were mana of any color to cast them")
        spendAsAnyColor?.let { append(", and you may spend ${it.description} as though it were mana of any color to cast them") }
        entersTapped?.let {
            append(if (it == GameObjectFilter.Any) ". If you do, it enters tapped" else ". Each ${it.description} played this way enters tapped")
        }
        insteadOfGraveyard?.let { append(it.riderText) }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCondition = condition?.applyTextReplacement(replacer)
        val newEntersTapped = entersTapped?.applyTextReplacement(replacer)
        val newOnPlayRider = onPlayRider?.applyTextReplacement(replacer)
        val newCastColorRestriction = castColorRestriction?.let(replacer::replaceColor)
        val newIncluded = includeMatchingExiledCards?.applyTextReplacement(replacer)
        return if (newCondition === condition && newEntersTapped === entersTapped && newOnPlayRider === onPlayRider &&
            newCastColorRestriction == castColorRestriction && newIncluded === includeMatchingExiledCards) this
        else copy(condition = newCondition, entersTapped = newEntersTapped, onPlayRider = newOnPlayRider,
            castColorRestriction = newCastColorRestriction, includeMatchingExiledCards = newIncluded)
    }
}

/**
 * Make every card in a named collection *plotted* (CR 718, Outlaws of Thunder Junction).
 * The cards must already be in exile (chain after a [MoveCollectionEffect] to `Zone.EXILE`).
 *
 * For each card this stamps the plotted designation and grants a permanent "cast as a sorcery
 * without paying its mana cost on a later turn" permission — the same state the Plot keyword's
 * special action produces, expressed as an effect so cards like Make Your Own Luck ("you may
 * exile a nonland card … it becomes plotted") can plot a card without the plot ability. Emits a
 * `CardPlottedEvent` per card so "when this card becomes plotted" triggers fire.
 *
 * Unlike the Plot keyword, the source card need not itself have plot, and there is no plot cost
 * to pay — the exile + selection is performed by the preceding pipeline steps.
 *
 * @property from Name of the collection containing the already-exiled card(s) to plot.
 * @property ownerControls When true, the free-cast permission is granted to each card's *owner*
 *   rather than the effect's controller. Use this for "exile target spell, it becomes plotted"
 *   (Aven Interrupter), where the plotted card's owner — not the player who plotted it — may
 *   later cast it (the card's own reminder text: "Its owner may cast it as a sorcery on a later
 *   turn without paying its mana cost"). Defaults to controller-controls, matching the Plot
 *   keyword and effects like Make Your Own Luck where you plot a card you own.
 */
@SerialName("MakePlotted")
@Serializable
data class MakePlottedEffect(
    val from: String,
    val ownerControls: Boolean = false
) : Effect {
    override val description: String = "Those cards become plotted"
}

/**
 * Conditionally execute an effect based on the size of a named collection.
 *
 * Used for "if you do" effects where a subsequent action depends on whether
 * a previous pipeline step actually moved/selected any cards. Defaults to
 * "non-empty" semantics ([minSize] = 1) but accepts a higher threshold for
 * "if 4 or more" style checks like Portent of Calamity.
 *
 * @property collection Name of the collection to check
 * @property ifNotEmpty Effect to execute if the collection has at least [minSize] cards
 * @property ifEmpty Effect to execute otherwise (optional)
 * @property minSize Inclusive minimum collection size required to run [ifNotEmpty]
 */
@SerialName("ConditionalOnCollection")
@Serializable
data class ConditionalOnCollectionEffect(
    val collection: String,
    val ifNotEmpty: Effect,
    val ifEmpty: Effect? = null,
    val minSize: Int = 1,
    /** When true, [minSize] is compared against the count of distinct card types across all
     *  cards in the collection rather than the raw collection size. An Artifact Creature in
     *  the collection contributes both Artifact and Creature to the count. */
    val countDistinctCardTypes: Boolean = false,
    /** Restrict the collection to cards matching this filter before measuring against
     *  [minSize]. Used for "if the discarded card is a nonland" style guards. Defaults to
     *  [GameObjectFilter.Any] (no restriction). Ignored when [countDistinctCardTypes] is true. */
    val filter: GameObjectFilter = GameObjectFilter.Companion.Any
) : Effect {
    override val description: String = buildString {
        val restrict = if (filter == GameObjectFilter.Companion.Any) "" else " ${filter.description}"
        if (minSize <= 1) {
            append("If those cards include a$restrict card, ")
        } else if (countDistinctCardTypes) {
            append("If those cards cover at least $minSize card types, ")
        } else {
            append("If those cards include at least $minSize$restrict cards, ")
        }
        append(ifNotEmpty.description.replaceFirstChar { it.lowercase() })
        if (ifEmpty != null && ifEmpty.description.isNotBlank()) {
            append(". Otherwise, ")
            append(ifEmpty.description.replaceFirstChar { it.lowercase() })
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newIfNotEmpty = ifNotEmpty.applyTextReplacement(replacer)
        val newIfEmpty = ifEmpty?.applyTextReplacement(replacer)
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newIfNotEmpty !== ifNotEmpty || newIfEmpty !== ifEmpty || newFilter !== filter)
            copy(ifNotEmpty = newIfNotEmpty, ifEmpty = newIfEmpty, filter = newFilter) else this
    }
}

/**
 * Grant "play without paying mana cost" permission to all cards in a named
 * collection. Adds a PlayWithoutPayingCostComponent.
 *
 * The card must still be in a playable zone (hand, or exile with
 * [GrantMayPlayFromExileEffect]). Used by Mind's Desire, Cascade, etc.
 *
 * @property from Name of the collection containing the card(s)
 * @property expiry How long the waiver lasts. Defaults to this turn; give it the same expiry as the
 *   paired [GrantMayPlayFromExileEffect] when the free play outlasts the turn — "until the end of
 *   your next turn, you may play those cards … without paying their mana costs" (Ignite the
 *   Future). A non-turn-keyed expiry ([MayPlayExpiry.Permanent], the source-keyed ones) never
 *   expires at cleanup: the paired permission's own revocation is what ends the play.
 * @property ownerControls When true, each card's waiver belongs to its *owner* rather than the
 *   effect's controller (a turn-keyed [expiry] then follows that owner's turns) — "its owner may
 *   cast it without paying its mana cost" (Release to the Wind). Pair with a
 *   [GrantMayPlayFromExileEffect] that also sets `ownerControls`.
 */
@SerialName("GrantPlayWithoutPayingCost")
@Serializable
data class GrantPlayWithoutPayingCostEffect(
    val from: String,
    val expiry: MayPlayExpiry = MayPlayExpiry.EndOfTurn,
    val ownerControls: Boolean = false,
    /**
     * The one card in [from] is played from where it is, on top of your library: "Until end of turn,
     * for as long as that card remains on top of your library, play with the top card of your library
     * revealed and you may play that card without paying its mana cost" (Temporal Aperture). Reveals
     * the top card and gives the permission too, so no separate play grant is needed. It ends for
     * good the first time another card is on top or the library is shuffled, and it is only printed
     * for a turn, so [expiry] must be [MayPlayExpiry.EndOfTurn].
     */
    val fromLibraryTop: Boolean = false
) : Effect {
    init {
        require(!fromLibraryTop || (expiry == MayPlayExpiry.EndOfTurn && !ownerControls)) {
            "A free play from the top of the library lasts until end of turn and belongs to the effect's controller"
        }
    }

    override val description: String = when {
        fromLibraryTop -> "Until end of turn, for as long as that card remains on top of your library, play with " +
            "the top card of your library revealed and you may play that card without paying its mana cost"
        ownerControls && expiry == MayPlayExpiry.EndOfTurn ->
            "Until end of turn, its owner may play that card without paying its mana cost"
        ownerControls -> "Its owner may play that card without paying its mana cost ${expiry.description}"
        expiry == MayPlayExpiry.EndOfTurn -> "Until end of turn, you may play those cards without paying their mana costs"
        else -> "You may play those cards without paying their mana costs ${expiry.description}"
    }
}

/**
 * Grant "play with an additional cost" to all cards in a named collection.
 * Used with [GrantMayPlayFromExileEffect] + [GrantPlayWithoutPayingCostEffect]
 * to model "may cast by paying [cost] rather than its mana cost" — the mana is
 * waived by PlayWithoutPayingCost, while this adds a runtime additional cost.
 *
 * Used by The Infamous Cruelclaw ("You may cast that card by discarding a card
 * rather than paying its mana cost").
 *
 * @property from Name of the collection containing the card(s)
 * @property additionalCost The additional cost that must be paid when casting
 */
@SerialName("GrantPlayWithAdditionalCost")
@Serializable
data class GrantPlayWithAdditionalCostEffect(
    val from: String,
    val additionalCost: AdditionalCost
) : Effect {
    override val description: String =
        "Until end of turn, casting those cards requires: ${additionalCost.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAdditionalCost = additionalCost.applyTextReplacement(replacer)
        return if (newAdditionalCost === additionalCost) this
        else copy(additionalCost = newAdditionalCost)
    }
}

/**
 * Add a generic-mana tax to every card in a named collection so that when the
 * effect controller later casts one of them, the spell costs [amount] more to
 * cast. Stamps PlayWithCostIncreaseComponent on each card in the collection,
 * which CastSpellHandler reads at cast time.
 *
 * Pair with [GrantMayPlayFromExileEffect] to grant a permission *and* tax the
 * cast — used by Lightstall Inquisitor ("Each spell cast this way costs {1}
 * more to cast"), where each opponent exiles a card from their own hand and
 * may play it with this tax.
 *
 * When the controller already holds a may-play permission over a card from this same source (the
 * grant this effect is paired with), the tax is tied to that permission — "it costs {8} more to
 * cast **this way**": it lapses with the permission and isn't owed by a flashback/escape/… cast of
 * the same card, which is a different way of casting it.
 *
 * @property from Name of the collection containing the card(s)
 * @property amount Generic mana added to each card's cost when the controller casts it
 * @property unlessTargets Waives the tax when any of the spell's chosen targets matches this
 *   filter — "if that spell doesn't target a creature you control, it costs {8} more to cast this
 *   way" (Mavinda, Students' Advocate). The negated counterpart of the spell-side
 *   [com.wingedsheep.sdk.scripting.CostModification.IncreaseGenericIfAnyTargetMatches]; a spell
 *   with no targets always pays it. Null (the default) taxes every cast.
 */
@SerialName("GrantPlayWithCostIncrease")
@Serializable
data class GrantPlayWithCostIncreaseEffect(
    val from: String,
    val amount: Int,
    val unlessTargets: GameObjectFilter? = null,
) : Effect {
    override val description: String =
        if (unlessTargets == null) "Each of those spells costs {$amount} more to cast"
        else "If that spell doesn't target ${unlessTargets.description}, it costs {$amount} more to cast this way"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = unlessTargets?.applyTextReplacement(replacer)
        return if (newFilter !== unlessTargets) copy(unlessTargets = newFilter) else this
    }
}

/**
 * Grant a single target entity in exile permission to be cast without paying
 * its mana cost. The engine registers a MayPlayPermission and stamps
 * PlayWithoutPayingCostComponent on the target. Optionally marks the spell
 * with AfterResolveDestinationComponent so it goes to [insteadOfGraveyard] rather than a
 * graveyard after resolving, being countered, or fizzling.
 *
 * Unlike the collection-based [GrantMayPlayFromExileEffect] + [GrantPlayWithoutPayingCostEffect],
 * this works on a single targeted entity referenced by [EffectTarget].
 *
 * @property target The entity in exile to grant free cast permission to
 * @property insteadOfGraveyard The cast-this-way destination rider, or null for the ordinary
 *   graveyard. `EXILE` is "exile it instead" (Daring Waverider); `BOTTOM_OF_LIBRARY` is "put it
 *   on the bottom of its owner's library instead" (Quintorius, Loremaster).
 */
@SerialName("GrantFreeCastTargetFromExile")
@Serializable
data class GrantFreeCastTargetFromExileEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val insteadOfGraveyard: AfterResolveDestination? = null
) : Effect {
    override val description: String = buildString {
        append("You may cast ${target.description} without paying its mana cost")
        insteadOfGraveyard?.let { append(it.riderText) }
    }
}

// =============================================================================
// Collection Filtering
// =============================================================================

/**
 * The collection-relative half of [FilterCollectionEffect]: a keep-rule whose answer for one card
 * depends on something beyond that card's own characteristics — the rest of the collection ("the
 * creature with the greatest power among them"), another collection, or a value the resolution
 * captured. Anything a single object can answer about itself is a [GameObjectFilter] and goes in
 * [FilterCollectionEffect.filter] instead.
 */
@Serializable
sealed interface CollectionFilter {
    /**
     * Keep only entities that share at least one subtype with the sacrificed creature.
     * Reads subtypes from context.sacrificedPermanents[].subtypes (snapshotted at sacrifice time).
     */
    @SerialName("SharesSubtypeWithSacrificed")
    @Serializable
    data object SharesSubtypeWithSacrificed : CollectionFilter

    /**
     * Keep only creatures with the greatest power in the collection.
     * Uses projected state to determine power (respects continuous effects).
     * If multiple creatures are tied for the greatest power, all of them are kept.
     *
     * Used for Crackling Doom and similar "sacrifice the creature with the greatest power" effects.
     */
    @SerialName("GreatestPower")
    @Serializable
    data object GreatestPower : CollectionFilter

    /**
     * Keep only creatures with the least toughness in the collection.
     * Uses projected state to determine toughness (respects continuous effects).
     * If multiple creatures are tied for the least toughness, all of them are kept
     * (so a downstream "exactly one" consumer lets the controller break the tie).
     *
     * Used for the Bolster keyword action (CR 701.36): "Choose a creature with the least
     * toughness among creatures you control and put N +1/+1 counters on it."
     */
    @SerialName("LeastToughness")
    @Serializable
    data object LeastToughness : CollectionFilter

    /**
     * Keep only the cards with the greatest mana value in the collection. If multiple cards are
     * tied for the greatest mana value, all of them are kept (so a downstream "exactly one" consumer
     * can detect a tie).
     *
     * Used by reveal-and-compare effects like Psychic Battle ("the player who revealed the card with
     * the greatest mana value …").
     */
    @SerialName("GreatestManaValue")
    @Serializable
    data object GreatestManaValue : CollectionFilter

    /** Keep all ties for the lowest mana value among the eligible members (Stronghold Gambit). */
    @SerialName("LeastManaValue")
    @Serializable
    data object LeastManaValue : CollectionFilter

    /**
     * Exclude the entity referenced by [entity] from the collection.
     * Used for "another" constraints (e.g., "return another creature card").
     *
     * @property entity The entity reference to exclude
     */
    @SerialName("ExcludeEntity")
    @Serializable
    data class ExcludeEntity(val entity: EffectTarget.SingleEntity) : CollectionFilter

    /**
     * Exclude all entities present in another stored collection — i.e., set difference.
     * Used when one collection is a superset of another and you need the remainder
     * (e.g., GatherUntilMatch stores the match in both `storeMatch` and `storeRevealed`;
     * use this to compute "the rest of the revealed cards").
     *
     * @property otherCollectionName Name of the collection whose entities should be excluded
     */
    @SerialName("ExcludeOtherCollection")
    @Serializable
    data class ExcludeOtherCollection(val otherCollectionName: String) : CollectionFilter

    /**
     * Keep only the entry added to the collection last; an empty collection keeps nothing. A
     * collection holds its entries in the order they were recorded, and a loop's aggregate grows in
     * pass order, so over the cards a [RepeatWhileEffect] collected this is "the last chosen card"
     * (Shrouded Lore) even when the final pass had nothing left to choose.
     */
    @SerialName("LastAdded")
    @Serializable
    data object LastAdded : CollectionFilter

    /**
     * Keep only the entry added to the collection first; an empty collection keeps nothing. The
     * other end of [LastAdded]: over a gathered graveyard this is its bottom card (Phyrexian Furnace).
     */
    @SerialName("FirstAdded")
    @Serializable
    data object FirstAdded : CollectionFilter

    /** Keep lands that can make any mana type the referenced land could produce. */
    @SerialName("SharesManaTypeWith")
    @Serializable
    data class SharesManaTypeWith(val land: EffectTarget.SingleEntity) : CollectionFilter
}

/**
 * Filter a named collection, splitting it into matching and non-matching subsets.
 *
 * This is a purely automatic filter (no player choice). A card is kept when it matches [filter] —
 * an ordinary [GameObjectFilter], evaluated per card with the resolving context (so a dynamic
 * `manaValueAtMostDynamic(…)` reads the pipeline's stored numbers, and `currentlyIn(zone)` keeps
 * only the cards still where they were gathered) — and then, among those, the collection-relative
 * [collectionFilter] when one is given ("the greatest power among them"). The matching entities
 * are stored in [storeMatching]; the rest in [storeNonMatching] if provided.
 *
 * @property from Name of the collection to filter
 * @property filter The per-card test
 * @property collectionFilter Optional collection-relative keep-rule applied after [filter]
 * @property storeMatching Name of the collection to store entities that pass the filter
 * @property storeNonMatching Optional name to store entities that fail the filter
 */
@SerialName("FilterCollection")
@Serializable
data class FilterCollectionEffect(
    val from: String,
    val filter: GameObjectFilter = GameObjectFilter.Any,
    val collectionFilter: CollectionFilter? = null,
    val storeMatching: String,
    val storeNonMatching: String? = null
) : Effect {
    override val description: String = "Filter those cards"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val changed = filter.applyTextReplacement(replacer)
        return if (changed === filter) this else copy(filter = changed)
    }
}

/**
 * "…chooses a \<permanent of each category\> they control…" — each permanent's **controller** picks
 * one member of [from] for every filter in [categories], and all the picks land in [storeAs].
 *
 * The choosers are the distinct controllers of the permanents in [from], asked in APNAP order
 * (CR 101.4) so the active player picks first and each later player chooses knowing what came
 * before. Per chooser, the categories are offered in list order over just the members of [from]
 * they control: a category they control nothing of is skipped, a category with a single candidate
 * resolves itself without a prompt, and **one permanent may be the pick for several categories** —
 * an artifact creature can be spared as both the artifact and the creature, which is why this is a
 * sequence of one-of-each choices rather than a single restricted selection
 * ([SelectionRestriction.OnePerCardType] would let that permanent claim only one of its types).
 *
 * This step only *chooses*; it moves nothing. Pair it with
 * [CollectionFilter.ExcludeOtherCollection] to get "the rest", then any move step to decide their
 * fate — which is what makes the whole family authorable from atoms:
 *
 * ```kotlin
 * // Liliana, Dreadhorde General −9: "…and sacrifices the rest"
 * Effects.Pipeline {
 *     val atRisk = gather(GameObjectFilter.Permanent.controlledByOpponent())
 *     val kept = chooseOnePerCategory(atRisk, Filters.PermanentTypes)
 *     sacrifice(exclude(atRisk, kept))
 * }
 * ```
 *
 * Swapping the last step gives Consuming Tide ("returns the rest to their hands"); swapping the
 * category list gives Cataclysm and Divine Reckoning.
 *
 * The picks can also be the ones that suffer: a per-category edict ("each opponent sacrifices an
 * artifact creature and a nonartifact creature" — Perilous Predicament) sets [purpose] to
 * [CategoryPickPurpose.SACRIFICE] and feeds the picks themselves to the move step, so every pick is
 * sacrificed at once rather than one edict after another. Give a SACRIFICE step **disjoint**
 * categories: the picks are deduplicated (so a keep can spare one permanent as several types), so
 * overlapping categories would let a single permanent answer two of them — unless [distinctPicks]
 * is set.
 *
 * [distinctPicks] is the overlapping-category edict: "each player sacrifices an artifact, a creature,
 * an enchantment, a land, and a planeswalker of their choice" (Release). There one permanent answers
 * **one** category only (an artifact creature is the artifact *or* the creature), and the chooser must
 * end up with as many picks as their board allows (Release's ruling: with an artifact creature and a
 * nonartifact creature, the artifact creature must be the artifact). The executor enforces both: a
 * permanent already picked is no longer a candidate, and each prompt offers only the candidates that
 * still leave a maximum set of distinct picks reachable for the remaining categories (a bipartite
 * matching over the chooser's own permanents), so no sequence of choices strands a category.
 *
 * @property from Collection to choose from — every candidate, across all affected players.
 * @property categories One filter per choice each controller makes, in the order they are offered.
 * @property storeAs Collection receiving every player's picks (deduplicated).
 * @property purpose What the picks are for — what the chooser is asked ("… to keep" / "… to
 *   sacrifice"), and so which end of their board an AI chooser reaches for. The step itself still
 *   moves nothing.
 * @property distinctPicks Each permanent may answer only one category, and the chooser must pick as
 *   many distinct permanents as possible (Release). Default false: one permanent may cover several.
 */
@SerialName("ChooseOnePerCategory")
@Serializable
data class ChooseOnePerCategoryEffect(
    val from: String,
    val categories: List<GameObjectFilter>,
    val storeAs: String,
    val purpose: CategoryPickPurpose = CategoryPickPurpose.KEEP,
    val distinctPicks: Boolean = false,
    /** Each pick may be declined: "choose up to one each of Cleric, Rogue, Warrior, and Wizard" (Stick Together). */
    val optional: Boolean = false,
    /** A single player choosing from the entire pool, instead of each controller choosing from their share. */
    val chooser: Player? = null
) : Effect {
    init {
        require(categories.isNotEmpty()) {
            "ChooseOnePerCategoryEffect needs at least one category; with none it chooses nothing."
        }
    }

    override val description: String = if (chooser != null) {
        "${chooser.description} chooses ${categories.joinToString(", ") { it.description }}"
    } else when (purpose) {
        CategoryPickPurpose.DESTROY ->
            "choose ${categories.joinToString(" and ") { "${it.indefiniteArticle} ${it.description}" }} to destroy"
        CategoryPickPurpose.KEEP ->
            "each player chooses ${categories.joinToString(", ") { it.description }} they control"
        CategoryPickPurpose.SACRIFICE ->
            "each player chooses ${categories.joinToString(" and ") { "${it.indefiniteArticle} ${it.description}" }} " +
                "they control to sacrifice"
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCategories = categories.applyTextReplacement(replacer)
        return if (newCategories !== categories) copy(categories = newCategories) else this
    }
}

/**
 * What the picks of a [ChooseOnePerCategoryEffect] are for: the ones the chooser **keeps** while
 * "the rest" suffer (Liliana, Dreadhorde General's −9), or the ones they **sacrifice** (Perilous
 * Predicament's per-category edict). Sets the question the chooser is asked.
 */
@Serializable
enum class CategoryPickPurpose(val verb: String) {
    KEEP("keep"),
    SACRIFICE("sacrifice"),
    DESTROY("destroy")
}

/**
 * Evaluate a [DynamicAmount] once and store it in pipeline `storedNumbers` under [name].
 * Subsequent effects in the same composite can read it via
 * [DynamicAmount.VariableReference] so the value does not drift when earlier sub-effects
 * mutate projected state.
 *
 * Used when an X-value must be computed from the current state once and then reused
 * across multiple sub-effects (draw, pump, etc.) that would otherwise see a re-projected
 * state with their own prior modifications already applied.
 */
@SerialName("StoreNumber")
@Serializable
data class StoreNumberEffect(
    val name: String,
    val amount: DynamicAmount
) : Effect {
    override val description: String = "Note ${amount.description}"
    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount !== amount) copy(amount = newAmount) else this
    }
}

/**
 * Append the player [player] resolves to onto the pipeline collection [storeAs] — the player-side
 * sibling of [StoreNumberEffect]. Players are entities, so a collection of them is an ordinary
 * `storedCollections` entry; [com.wingedsheep.sdk.scripting.references.Player.InCollection] reads it
 * back as "those players" for a later `ForEachPlayer`.
 *
 * Its use is recording *who did something* inside a per-player iteration, where [Player.You] is the
 * iterated player: `ForEachPlayerCollecting(EachOpponent, May(StorePlayer("did")), "did" to "all")`
 * collects every opponent who said yes — the tempting-offer tally — and
 * `If(<no creature>, StorePlayer("cant"))` snapshots each player who can't sacrifice before anyone
 * does (Plaguecrafter's "each player who can't").
 *
 * [times] turns the record into a **tally**. Unset (the default) records the player at most once —
 * the collection is a set of players, and recording one already in it is a no-op. Set, it appends
 * the player [times] times (none when it evaluates to 0 or less), duplicates kept, so the collection
 * becomes a multiset counting *how much* each player did; read a player's count back with
 * [com.wingedsheep.sdk.scripting.values.DynamicAmount.TallyInCollection]. Loop aggregates
 * (`ForEachEffect` / `RepeatWhileEffect.collectCollections`) append, so a tally survives every pass:
 * Plague of Vermin's "each player creates a Rat for each 1 life they paid this way" records the payer
 * once per life paid in every round, then counts each player's entries.
 */
@SerialName("StorePlayer")
@Serializable
data class StorePlayerEffect(
    val storeAs: String,
    val player: Player = Player.You,
    val times: DynamicAmount? = null
) : Effect {
    override val description: String =
        if (times == null) "Note ${player.description}" else "Note ${player.description} ${times.description} times"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newTimes = times?.applyTextReplacement(replacer)
        return if (newTimes !== times) copy(times = newTimes) else this
    }
}

/**
 * "one of those [spellFilter] spells [caster] cast this turn" — the controller chooses one of the
 * spells the player [caster] resolves to has cast this turn that match [spellFilter], and the
 * damage that spell dealt this turn is stored under [storeDamageDealtAs] in pipeline
 * `storedNumbers`, for a later step to read through
 * [com.wingedsheep.sdk.scripting.values.DynamicAmount.VariableReference]. Backdraft: "deals damage
 * to that player equal to half the damage dealt by one of those sorcery spells this turn, rounded
 * down".
 *
 * The cast history is the per-turn cast record, so a spell still counts after it resolved, was
 * countered or left the stack; the damage is the total the spell dealt as its own source while it
 * was a spell (a copy is never cast, so it is not one of "those spells"). When the matching spells
 * all dealt the same damage the choice is immaterial and made without a prompt; with no matching
 * spell the stored number is 0.
 *
 * Closest neighbours: [StoreNumberEffect] stores a [DynamicAmount] but can't let a player pick
 * among the spells, and [ChooseOptionEffect] picks from a fixed option family into `chosenValues`
 * strings, not from a player's cast history into a number.
 */
@SerialName("ChooseSpellCastThisTurn")
@Serializable
data class ChooseSpellCastThisTurnEffect(
    val caster: EffectTarget,
    val spellFilter: GameObjectFilter,
    val storeDamageDealtAs: String,
) : Effect {
    override val description: String =
        "Choose one of the ${spellFilter.description} spells ${caster.description} cast this turn"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSpellFilter = spellFilter.applyTextReplacement(replacer)
        return if (newSpellFilter === spellFilter) this else copy(spellFilter = newSpellFilter)
    }
}

/**
 * Read the name of the first card in a stored collection and store it under [storeAs] in
 * pipeline `chosenValues`. Subsequent effects can match cards against it via
 * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.NameEqualsChosen] (e.g.
 * `GameObjectFilter.namedFromVariable(storeAs)`).
 *
 * This is the "capture a card's name" counterpart to [ChooseOptionEffect] with
 * [OptionType.CARD_NAME]: instead of the player naming a card, the name is taken from a
 * card they selected. Used by Lobotomy ("you choose a card … search for all cards with
 * the same name"). A no-op when [from] is empty or missing.
 *
 * @property from Stored collection whose first card's name to capture.
 * @property storeAs Key under which the captured name is stored in `chosenValues`.
 */
@SerialName("StoreCardName")
@Serializable
data class StoreCardNameEffect(
    val from: String,
    val storeAs: String = "chosenCardName",
    /** A name already noted when a card entered face down, bound when the ability triggers. */
    val notedName: String? = null,
) : Effect {
    override val description: String = "Note the name of that card"
}

/**
 * "Exile it and the top card of your library **in a face-down pile, shuffle that pile**, then
 * manifest those cards" (Jeskai Infiltrator): put the cards of every collection in [from] together
 * into one pile, in a random order, stored under [storeAs].
 *
 * The shuffle is what hides which card is which, so every card of the pile that is face down
 * outside the library (CR 406.3 — a card exiled face down) is given a fresh object identity as the
 * pile is shuffled: an opponent who watched one of them go into the pile can't follow it out. Face-up
 * cards keep theirs, since anyone can tell them apart anyway. Duplicates across [from] count once.
 *
 * Closest types: [MoveCollectionEffect] with `order = CardOrder.Random` orders cards as it moves
 * them, but reads one collection and keeps each card's identity, so a face-down pile it builds is
 * still traceable; [FilterCollectionEffect] / `CollectionFilter.ExcludeOtherCollection` narrow or
 * subtract collections but never join them.
 *
 * @property from The collections making up the pile, in any order.
 * @property storeAs Key under which the shuffled pile is stored.
 */
@SerialName("ShufflePile")
@Serializable
data class ShufflePileEffect(
    val from: List<String>,
    val storeAs: String
) : Effect {
    override val description: String = "Shuffle those cards together into a pile"
}

/** Append the current battlefield objects in a pipeline collection to a source-local history slot. */
@SerialName("RecordSourceObjects")
@Serializable
data class RecordSourceObjectsEffect(
    val from: String,
    val key: String,
    /** Store on this object's current visit instead of the original source (e.g. a card just exiled). */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val on: EffectTarget.SingleEntity? = null,
) : Effect {
    override val description: String = "record those permanents for this source"
}
