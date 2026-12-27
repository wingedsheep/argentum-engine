package com.wingedsheep.sdk.scripting.conditions

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Source Conditions
//
// "The source permanent matches [filter]" lives in the unified [EntityMatches]
// condition (EntityMatchesCondition.kt) as `EntityMatches(EffectTarget.Self, filter)`,
// reached through the `Conditions.SourceMatches` / `Conditions.SourceIs*` facade helpers.
// =============================================================================

/**
 * Condition: the effect's source dealt damage of [damageType] to [player], this turn or (with [thisTurnOnly] false) ever —
 * [DamageType.Any] (the default) for combat or noncombat alike, [DamageType.Combat] /
 * [DamageType.NonCombat] for one kind. Reads the source's per-recipient damage memory, so it
 * answers for the source *as the current object*: a permanent that left the battlefield and
 * returned has dealt damage to nobody (CR 400.7), while an ability that outlives it — including
 * one whose cost sacrificed it — reads its last known record.
 *
 * As a player-target restriction ([player] = `Player.Candidate`, via
 * `Conditions.candidateWasDealtDamageBySourceThisTurn()`) it backs "target player dealt damage by
 * this creature this turn" (Wicked Akuba) and, with [DamageType.Combat], "target player who was
 * dealt combat damage by this creature this turn" (Hope of Ghirapur).
 */
// The wire name predates [SourceDealtDamageToPlayer.thisTurnOnly]; saved games and goldens carry it.
@SerialName("SourceDealtDamageToPlayerThisTurn")
@Serializable
data class SourceDealtDamageToPlayer(
    val player: Player,
    val damageType: DamageType = DamageType.Any,
    /** False tests the current object's entire damage history (Diseased Vermin). */
    val thisTurnOnly: Boolean = true,
    val creatureName: String? = null
) : Condition {
    init {
        require(creatureName == null || (!thisTurnOnly && damageType == DamageType.Combat))
    }
    override val description: String = if (creatureName != null)
        "if a creature named $creatureName dealt combat damage to ${player.description} this game"
    else
        "if this dealt ${damageType.description.let { if (it.isEmpty()) "" else "$it " }}damage to ${player.description}" +
            if (thisTurnOnly) " this turn" else " this game"
}

/**
 * Condition: the effect's source — a creature — was declared attacking [player] this turn
 * (CR 508.1). Only a player chosen directly as the defender counts: attacking a planeswalker or
 * battle doesn't attack its controller or protector. The record belongs to the creature as the
 * current object and survives it leaving combat; a returned creature has attacked nobody
 * (CR 400.7), while an ability that outlives the creature reads its last known record (CR 608.2h).
 *
 * Inside `ForEachPlayer(Player.Each)`, `SourceAttackedPlayer(Player.You)` asks the
 * question of each player in turn — "each player this creature attacked this turn loses the
 * game" (Angel of Destiny).
 */
@SerialName("SourceAttackedPlayer")
@Serializable
data class SourceAttackedPlayer(
    val player: Player,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val lastCombatOf: Player? = null,
) : Condition {
    override val description: String = "if this attacked ${player.description} " +
        if (lastCombatOf == null) "this turn" else "during ${lastCombatOf.possessive} last combat"
}

/**
 * Condition: "it's [threshold] or less of the controller's turn of the game".
 *
 * True when the controller (resolved through context) has taken at most
 * [threshold] turns so far — i.e. `PlayerTurnsTakenComponent.count <= threshold`.
 * Note the counter is incremented at turn start, so during the controller's
 * first turn it reads 1, not 0.
 *
 * Used by cards like Starting Town: "this land enters tapped unless it's your
 * first, second, or third turn of the game" — that's
 * `ControllerTurnsTakenAtMost(3)`.
 */
@SerialName("ControllerTurnsTakenAtMost")
@Serializable
data class ControllerTurnsTakenAtMost(val threshold: Int) : Condition {
    init {
        require(threshold >= 1) {
            "ControllerTurnsTakenAtMost threshold must be >= 1 (turns are 1-indexed)"
        }
    }
    override val description: String = "it's your ${turnsOrdinal(threshold)} turn of the game"

    companion object {
        private fun turnsOrdinal(n: Int): String = when (n) {
            1 -> "first"
            2 -> "first or second"
            3 -> "first, second, or third"
            4 -> "first, second, third, or fourth"
            5 -> "first, second, third, fourth, or fifth"
            // Above 5 the printed phrasings switch to "first through Nth" wording —
            // accept any int and fall back to that compact form.
            else -> "first through ${n}${ordinalSuffix(n)}"
        }

        private fun ordinalSuffix(n: Int): String {
            val mod100 = n % 100
            if (mod100 in 11..13) return "th"
            return when (n % 10) {
                1 -> "st"
                2 -> "nd"
                3 -> "rd"
                else -> "th"
            }
        }
    }
}

/**
 * Condition: "if this creature is your Ring-bearer" (CR 701.54e).
 *
 * True when the source permanent is on the battlefield under the ability's controller and has the
 * Ring-bearer designation for that player. Used by cards whose effects key off "your Ring-bearer".
 */
@SerialName("SourceIsRingBearer")
@Serializable
data object SourceIsRingBearer : Condition {
    override val description: String = "if this creature is your Ring-bearer"
}

/**
 * Condition: "if you chose a creature other than this as your Ring-bearer" (CR 701.54a).
 *
 * Pairs with `Triggers.you.isTemptedByTheRing()` as an intervening-if on cards whose payoff fires only when
 * the player picked someone other than the source — Aragorn (Company Leader), Faramir (Field
 * Commander), Gandalf (Friend of the Shire), Galadriel of Lothlórien. True when the ability's
 * controller currently has a Ring-bearer AND that Ring-bearer isn't the source permanent. If the
 * controller had no creatures to choose from (no bearer exists), the condition is false — they
 * didn't choose any creature, so they didn't choose one other than the source.
 */
@SerialName("YouChoseOtherCreatureAsRingBearer")
@Serializable
data object YouChoseOtherCreatureAsRingBearer : Condition {
    override val description: String = "if you chose a creature other than this as your Ring-bearer"
}

/**
 * Condition: "As long as this permanent is modified"
 *
 * Per CR 700.9, a permanent is modified if it has one or more counters on it, one or more
 * Equipment attached, or is enchanted by one or more Auras its controller controls. Kept
 * as a dedicated condition because the controller-of-source / controller-of-Aura match
 * isn't expressible via the generic `SourceMatches` filter machinery. Once the source has
 * left the battlefield it reads last-known information (CR 608.2h) — Ian the Reckless.
 */
@SerialName("SourceIsModified")
@Serializable
data object SourceIsModified : Condition {
    override val description: String = "this permanent is modified"
}

/**
 * Condition: the source was cast — "if it was cast", "if you cast it from your hand", "if this spell
 * was cast from a graveyard". False for a permanent put onto the battlefield by another effect
 * (reanimation, a token) and for a copy of a spell (CR 707.10).
 *
 * The three axes are independent, because printed text combines them freely:
 *  - [zone] is where it was cast from; null accepts anywhere.
 *  - [caster] is who cast it. [Player.You] is the printed "if **you** cast it" (Phage the
 *    Untouchable, Sunderflock): "you" is the source's controller (CR 109.5), so a player who took the
 *    spell on the stack didn't cast it. Null accepts anyone's cast (The Tarrasque's "as long as it
 *    was cast").
 *  - [zoneOwner] is whose [zone] it was. [Player.You] is the printed "from **your** hand" (Approach
 *    of the Second Sun), which a card cast from an opponent's hand (Sen Triplets) doesn't satisfy.
 *    Null is "from **a** graveyard". A hand, graveyard or library is its cards' owner's; exile has no
 *    owner, so leave it null there.
 *
 * It reads a resolving spell, a permanent that came from one (also under projection, so it can gate a
 * static ability), and a permanent that has left since through last-known information. A permanent
 * records the zones hand, graveyard, library and exile; any other [zone] never matches one.
 * [TriggeringEntityWasCast] asks the same of a triggering permanent.
 */
@SerialName("WasCast")
@Serializable
data class WasCast(
    val zone: Zone? = null,
    val caster: Player? = null,
    val zoneOwner: Player? = null
) : Condition {
    init {
        require(zoneOwner == null || zone?.hasOwner == true) { "zoneOwner needs a zone each player has their own of" }
    }

    override val description: String = describeCast(
        if (zone == null) "it" else "this spell", zone, caster, zoneOwner
    )
}

/** Whether each player has their own of this zone, so "your hand" names one. */
internal val Zone.hasOwner: Boolean
    get() = this == Zone.HAND || this == Zone.GRAVEYARD || this == Zone.LIBRARY

/** "you cast it from your hand", "this spell was cast from a graveyard", "it was cast". */
internal fun describeCast(subject: String, zone: Zone?, caster: Player?, zoneOwner: Player?): String = buildString {
    append(if (caster == null) "$subject was cast" else "${caster.description} cast it")
    if (zone != null) {
        append(" from ")
        append(
            when (zoneOwner) {
                null -> zone.displayName
                Player.You -> "your ${zone.noun}"
                else -> "their ${zone.noun}"
            }
        )
    }
}

/**
 * Condition: "if it wasn't cast or no mana was spent to cast it" — the standard
 * free-cast payoff clause (Freestrider Commando, Satoru, the Infiltrator, etc.).
 *
 * True iff **no mana at all** was spent to put the source onto the battlefield:
 * - it was put onto the battlefield without being cast (reanimation, token, "put onto
 *   the battlefield"), **or**
 * - it was cast but its total mana payment was zero (e.g. a plotted card cast for free,
 *   or a {0}-cost spell).
 *
 * False if any mana was spent — including mana paid for additional costs or cost
 * increases on an otherwise-free cast (per the Freestrider Commando ruling: a plotted
 * spell taxed by Aven Interrupter had mana spent, so it does *not* qualify).
 *
 * Implementation reads the source's cast-mana record: the engine only stamps that record
 * when the total mana spent to cast was greater than zero, so its absence (or a zero
 * total) is exactly "no mana was spent." This single condition covers the whole oracle
 * clause; compose `All(WasCast, NoManaSpentToCast)` for the narrower "cast for free"
 * sense that excludes uncast permanents.
 */
@SerialName("NoManaSpentToCast")
@Serializable
data object NoManaSpentToCast : Condition {
    override val description: String = "it wasn't cast or no mana was spent to cast it"
}

/**
 * Condition: "if none of them were cast or no mana was spent to cast them" — the batch-enters
 * variant of [NoManaSpentToCast], evaluated over the permanents a batch trigger captured
 * (the `PermanentsEnteredEvent` batch that caused the trigger, exposed at resolution as the
 * `trigger.captured` pipeline collection) rather than the ability's own source.
 *
 * True iff **every** captured permanent satisfies [NoManaSpentToCast] (was put onto the
 * battlefield without being cast, or was cast with zero total mana spent). An empty capture is
 * vacuously true. Use as a resolution-time gate ([Effects.If]) on a
 * `Triggers.oneOrMore(filter).enter()` payoff — Satoru, the Infiltrator
 * ("Whenever Satoru and/or one or more other nontoken creatures you control enter, if none of
 * them were cast or no mana was spent to cast them, draw a card.").
 */
@SerialName("NoManaSpentToCastEntered")
@Serializable
data object NoManaSpentToCastEntered : Condition {
    override val description: String = "none of them were cast or no mana was spent to cast them"
}

/**
 * Condition: "if one or more of them entered from [zone] or was cast from [zone]."
 *
 * The batch-enters, any-of counterpart of
 * [com.wingedsheep.sdk.scripting.conditions.TriggeringEntityEnteredOrWasCastFrom]:
 * evaluated over the permanents a batch-enters trigger captured (the
 * `Triggers.oneOrMore(filter).enter()` batch, exposed as the `trigger.captured` pipeline
 * collection), it is true iff **at least one** captured permanent came from [zone] — either put
 * onto the battlefield directly from it or cast from it. An empty capture is false.
 *
 * [zone] is any of [PROVENANCE_ZONES] (hand, library, graveyard, exile), the zones the engine
 * stamps entry and cast provenance for. Note the quantifier: [NoManaSpentToCastEntered] is an *every* over the batch
 * ("if **none** of them …"), this one is an *any* ("if **one or more** of them …").
 *
 * Works as a real intervening-"if" (CR 603.4) as well as a resolution-time gate, which matters
 * when the ability also carries `oncePerTurn`: a batch with no qualifying arrivals must not trigger
 * at all, or it would burn the turn's single firing.
 * - **Extraordinary Journey** — `AnyEnteredOrWasCastFrom(Zone.EXILE)`, once each turn.
 * - **Kotis, Sibsig Champion** — `AnyEnteredOrWasCastFrom(Zone.GRAVEYARD)`.
 */
@SerialName("AnyEnteredOrWasCastFrom")
@Serializable
data class AnyEnteredOrWasCastFrom(val zone: Zone) : Condition {
    init {
        require(zone in PROVENANCE_ZONES) {
            "AnyEnteredOrWasCastFrom tracks ${PROVENANCE_ZONES.joinToString()} provenance, not $zone"
        }
    }

    override val description: String =
        "one or more of them entered from ${provenanceZoneText(zone)} or was cast from ${provenanceZoneText(zone)}"
}

/**
 * The zones the engine stamps entry and cast provenance for — where a permanent can have come
 * from before it entered the battlefield, directly or by resolving as a spell.
 */
internal val PROVENANCE_ZONES: Set<Zone> = setOf(Zone.HAND, Zone.LIBRARY, Zone.GRAVEYARD, Zone.EXILE)

/** "a graveyard" / "exile" / "a library" / "a hand" — the Oracle wording of a provenance zone. */
internal fun provenanceZoneText(zone: Zone): String = when (zone) {
    Zone.EXILE -> "exile"
    Zone.GRAVEYARD -> "a graveyard"
    Zone.LIBRARY -> "a library"
    Zone.HAND -> "a hand"
    else -> zone.name.lowercase()
}

/**
 * Condition: "if this is in [zones]" — where the ability's source object sits *right now*.
 *
 * Distinct from [WasCast]'s zone, which asks where a spell came *from* at cast time and is frozen
 * for the rest of the spell's life. This one is a live lookup, so it answers differently before and
 * after the source moves.
 *
 * Its reason for existing is CR 603.4's second half. An eminence ability reads "Whenever you cast
 * another Vampire spell, **if Edgar is in the command zone or on the battlefield**, …": the zone
 * test is an intervening-"if", so it is checked both when the trigger fires and again as the ability
 * resolves, and the official Edgar Markov ruling spells out the consequence — if Edgar leaves that
 * zone in between, the ability does nothing. Trigger-time is already covered by
 * [com.wingedsheep.sdk.scripting.TriggeredAbility.activeZones]; gating the effect on this condition
 * is what supplies the resolution-time half.
 *
 * During projection it reads zone membership alone. At resolution the source must also still be the
 * **same object** (CR 400.7): one that left and came back, or went from one listed zone to another,
 * answers no, unless this same resolution moved it.
 */
@SerialName("SourceInZone")
@Serializable
data class SourceInZone(
    val zones: Set<Zone>,
    /** In an ordered graveyard, the card put there immediately after this one must match. */
    val directlyAbove: GameObjectFilter? = null
) : Condition {
    init {
        require(directlyAbove == null || zones == setOf(Zone.GRAVEYARD))
        require(zones.isNotEmpty()) { "SourceInZone needs at least one zone" }
    }

    override val description: String =
        "this is " + zones.sortedBy { it.ordinal }
            .joinToString(" or ") { if (it == Zone.BATTLEFIELD) "on the battlefield" else "in ${it.displayName}" } +
            (directlyAbove?.let { " with a ${it.description} card directly above it" } ?: "")

    override fun applyTextReplacement(replacer: TextReplacer): Condition {
        val changed = directlyAbove?.applyTextReplacement(replacer)
        return if (changed === directlyAbove) this else copy(directlyAbove = changed)
    }
}

/**
 * Condition: "If this spell was kicked"
 * Used for kicker spells like Shivan Fire where the effect changes based on
 * whether the kicker cost was paid.
 */
@SerialName("WasKicked")
@Serializable
data object WasKicked : Condition {
    override val description: String = "this spell was kicked"
}

/**
 * Condition: "If this spell's sneak cost was paid" (CR 702.190).
 *
 * True when the source spell/permanent was cast for its [Sneak][com.wingedsheep.sdk.scripting.KeywordAbility.Sneak]
 * cost (mana + returning an unblocked attacker). Pairs with the durable
 * [com.wingedsheep.sdk.scripting.ChoiceSlot.SNEAK] flag the engine stamps on a resolved
 * permanent and the `wasSneaked` flag carried in the resolution context for a non-permanent
 * spell. Used by riders such as Leonardo, Leader in Blue and The Last Ronin's Technique that
 * change behavior when the sneak cost was paid.
 */
@SerialName("SneakCostWasPaid")
@Serializable
data object SneakCostWasPaid : Condition {
    override val description: String = "its sneak cost was paid"
}

/**
 * Condition: "If this spell was cast using web-slinging" (CR 702.188).
 *
 * True when the source spell/permanent was cast for its
 * [WebSlinging][com.wingedsheep.sdk.scripting.KeywordAbility.WebSlinging] cost (mana + returning a
 * tapped creature you control to its owner's hand). Pairs with the durable
 * [com.wingedsheep.sdk.scripting.ChoiceSlot.WEB_SLUNG] flag the engine stamps on a resolved
 * permanent and the `wasWebSlung` flag carried in the resolution context for a non-permanent spell.
 * Used by riders such as Spiders-Man, Heroic Horde and Scarlet Spider, Ben Reilly that change
 * behavior when the web-slinging cost was paid.
 */
@SerialName("WebSlungCostWasPaid")
@Serializable
data object WebSlungCostWasPaid : Condition {
    override val description: String = "it was cast using web-slinging"
}

/**
 * Condition: "If this spell's Mayhem cost was paid" (CR 702.187, Marvel's Spider-Man).
 *
 * True when the source spell/permanent was cast from the graveyard for its
 * [Mayhem][com.wingedsheep.sdk.scripting.KeywordAbility.Mayhem] cost. Pairs with the durable
 * [com.wingedsheep.sdk.scripting.ChoiceSlot.MAYHEM_CAST] flag the engine stamps on a resolved
 * permanent and the `wasMayhem` flag carried in the resolution context for a non-permanent spell.
 * Used by riders such as Sandman's Quicksand that change behavior when the Mayhem cost was paid.
 */
@SerialName("MayhemCostWasPaid")
@Serializable
data object MayhemCostWasPaid : Condition {
    override val description: String = "this spell's mayhem cost was paid"
}

/**
 * Condition: "if it escaped" (CR 702.138b — a spell or permanent "escaped" if that spell, or the
 * spell that became that permanent as it resolved, was cast from a graveyard with an escape
 * ability).
 *
 * True for a permanent carrying the durable [com.wingedsheep.sdk.scripting.ChoiceSlot.ESCAPED]
 * flag the engine stamps when an escape-cast permanent spell resolves, and for a spell still on the
 * stack that was cast for its [Escape][com.wingedsheep.sdk.scripting.KeywordAbility.Escape] cost.
 * Reads identically at resolution and during projection, so it gates an enters trigger ("sacrifice
 * it unless it escaped" — Phlage), an enters-with-counters replacement ("escapes with a +1/+1
 * counter", CR 702.138c) and a conditional static ("escapes with [ability]", CR 702.138d) alike.
 */
@SerialName("Escaped")
@Serializable
data object Escaped : Condition {
    override val description: String = "it escaped"
}

/**
 * Condition: "If this spell's blight additional cost was paid"
 * Used for Lorwyn Eclipsed cards (e.g., Cinder Strike) where the effect changes
 * based on whether the optional Blight additional cost was actually paid.
 *
 * Pairs with [com.wingedsheep.sdk.scripting.AdditionalCost.BlightOrPay] — true when
 * the blight path was chosen during casting (a creature was selected and given
 * -1/-1 counters as part of the cost), false when the spell was cast without
 * paying blight.
 */
@SerialName("BlightWasPaid")
@Serializable
data object BlightWasPaid : Condition {
    override val description: String = "this spell's additional cost was paid"
}

/**
 * Condition: "If this spell's additional cost was paid" — for the optional spell-level
 * **waterbend** additional cost (Avatar: The Last Airbender).
 *
 * True when the source spell was cast with its optional `you may waterbend {N}` cost paid
 * (e.g. Ruinous Waterbending, Spirit Water Revival, Secret of Bloodbending). Pairs with
 * [com.wingedsheep.sdk.scripting.SpellWaterbendCost] (`optional = true`) and the durable
 * [com.wingedsheep.sdk.scripting.ChoiceSlot.WATERBEND_PAID] flag the engine stamps on a resolved
 * permanent, plus the `wasWaterbendPaid` flag carried in the resolution context for a non-permanent
 * spell.
 */
@SerialName("WaterbendWasPaid")
@Serializable
data object WaterbendWasPaid : Condition {
    override val description: String = "this spell's additional cost was paid"
}

/**
 * Condition: "If {W}{W} was spent to cast it" (mana-spent gating)
 * Used for Lorwyn Incarnation cycle (Catharsis, Deceit, Emptiness, etc.)
 * where ETB triggers are gated on specific mana colors spent to cast.
 *
 * Checks actual payment on the spell, resolved permanent, or self-cast trigger snapshot.
 * Each required pip must have been spent; colorless mana is distinct from colored mana.
 */
@SerialName("ManaSpentToCastIncludes")
@Serializable
data class ManaSpentToCastIncludes(
    val requiredWhite: Int = 0,
    val requiredBlue: Int = 0,
    val requiredBlack: Int = 0,
    val requiredRed: Int = 0,
    val requiredGreen: Int = 0,
    val requiredColorless: Int = 0
) : Condition {
    override val description: String = buildString {
        append("if ")
        val parts = mutableListOf<String>()
        repeat(requiredWhite) { parts.add("{W}") }
        repeat(requiredBlue) { parts.add("{U}") }
        repeat(requiredBlack) { parts.add("{B}") }
        repeat(requiredRed) { parts.add("{R}") }
        repeat(requiredGreen) { parts.add("{G}") }
        repeat(requiredColorless) { parts.add("{C}") }
        append(parts.joinToString(""))
        append(" was spent to cast it")
    }
}

/**
 * Condition: "If this permanent's impending cost was paid" (CR 702.176a).
 *
 * Reads the `CastForImpendingComponent` marker stamped on the permanent when it
 * resolved from an impending cast. Dual-mode: works in both static-ability
 * projection (gating the "isn't a creature" type-removing static) and resolution
 * (gating the end-step time-counter-removal trigger). Pair with
 * `SourceHasCounter(TIME)` via `AllConditions` to recover the printed
 * "impending cost was paid AND has a time counter" gate.
 */
@SerialName("SourceCastForImpending")
@Serializable
data object SourceCastForImpending : Condition {
    override val description: String = "this permanent's impending cost was paid"
}

/**
 * Condition: "this permanent returned via its Enduring ability" (Duskmourn Glimmer cycle).
 *
 * Reads the `EnduringReturnComponent` marker stamped on a permanent when its Enduring
 * triggered ability returns it from the graveyard to the battlefield. Used (like
 * [SourceCastForImpending]) to gate a [com.wingedsheep.sdk.scripting.ConditionalStaticAbility]
 * — here a [com.wingedsheep.sdk.scripting.TransformPermanent] that makes the returned
 * permanent an enchantment with no other card types or subtypes ("It's an enchantment. It's
 * not a creature."). The original creature instance has no marker, so the static doesn't apply
 * to it; only the returned enchantment instance is affected.
 */
@SerialName("SourceReturnedAsEnchantment")
@Serializable
data object SourceReturnedAsEnchantment : Condition {
    override val description: String = "this permanent returned with its Enduring ability"
}

/**
 * Condition: "If the chosen mode is [modeId]".
 *
 * Reads the `CastChoicesComponent` stored on the source permanent (set by an
 * `EntersWithChoice(ChoiceType.MODE,...)` replacement effect). Used to gate
 * triggered or static abilities on a card-defined named choice — e.g., a
 * Siege whose upkeep trigger only fires when "Khans" was chosen.
 *
 * @property modeId The mode id to match against the stored chosen mode.
 */
@SerialName("SourceChosenModeIs")
@Serializable
data class SourceChosenModeIs(
    val modeId: String,
    /** For a mode each player chose separately, whose answer to read. */
    val player: Player? = null,
) : Condition {
    override val description: String = if (player == null) "if the chosen mode is \"$modeId\""
        else "if ${player.description} chose \"$modeId\""
}

/**
 * Condition: a value was locked in for [slot] when the source was cast / as it entered.
 *
 * The generic "was this choice made" guard (mtgish's `AColorWasChosen`), reading the durable
 * cast-choices bag on the source. Works at both resolution and projection. Use for any
 * [com.wingedsheep.sdk.scripting.ChoiceSlot] — e.g. `CastChoiceMade(ChoiceSlot.COLOR)` gates an
 * effect on "a color was chosen", `CastChoiceMade(ChoiceSlot.KICKED)` is "this spell was kicked".
 *
 * @property slot Which cast-choice slot must hold a value.
 * @property spell Read the named spell's cost declarations at resolution instead of the source's.
 */
@SerialName("CastChoiceMade")
@Serializable
data class CastChoiceMade(
    val slot: com.wingedsheep.sdk.scripting.ChoiceSlot,
    val spell: EffectTarget.SingleEntity? = null
) : Condition {
    private val subject: String get() = if (spell == null) "this spell" else "that spell"

    // Flag-shaped slots record "this cost was paid / this thing was declared" rather than a chosen
    // value, so "if a bargained was chosen" would read as nonsense — phrase those the way the cards
    // do. Value slots keep the generic wording.
    override val description: String = when (slot) {
        com.wingedsheep.sdk.scripting.ChoiceSlot.KICKED -> "if $subject was kicked"
        // "Kicker [A] and/or [B]" (CR 702.33f) — the engine has no cost text here, so name the
        // kicker by its printed position; a card prints its own wording in `description`.
        com.wingedsheep.sdk.scripting.ChoiceSlot.FIRST_KICKER -> "if it was kicked with its first kicker"
        com.wingedsheep.sdk.scripting.ChoiceSlot.SECOND_KICKER -> "if it was kicked with its second kicker"
        com.wingedsheep.sdk.scripting.ChoiceSlot.BARGAINED -> "if it was bargained"
        com.wingedsheep.sdk.scripting.ChoiceSlot.ENTWINED -> "if $subject was entwined"
        com.wingedsheep.sdk.scripting.ChoiceSlot.EVIDENCE_COLLECTED -> "if evidence was collected"
        com.wingedsheep.sdk.scripting.ChoiceSlot.ADDITIONAL_COST_PAID -> "if $subject's additional cost was paid"
        com.wingedsheep.sdk.scripting.ChoiceSlot.SNEAK -> "if its sneak cost was paid"
        com.wingedsheep.sdk.scripting.ChoiceSlot.WEB_SLUNG -> "if it was cast using web-slinging"
        com.wingedsheep.sdk.scripting.ChoiceSlot.MAYHEM_CAST -> "if $subject's mayhem cost was paid"
        com.wingedsheep.sdk.scripting.ChoiceSlot.WATERBEND_PAID -> "if its waterbend cost was paid"
        com.wingedsheep.sdk.scripting.ChoiceSlot.GIFT_PROMISED -> "if the gift was promised"
        com.wingedsheep.sdk.scripting.ChoiceSlot.FORETOLD -> "if $subject was foretold"
        com.wingedsheep.sdk.scripting.ChoiceSlot.MADNESS_CAST -> "if $subject's madness cost was paid"
        com.wingedsheep.sdk.scripting.ChoiceSlot.SURGE_CAST -> "if its surge cost was paid"
        com.wingedsheep.sdk.scripting.ChoiceSlot.PROWL_CAST -> "if its prowl cost was paid"
        com.wingedsheep.sdk.scripting.ChoiceSlot.SELF_ZONE_COST_PAID -> "if it was cast this way"
        else -> "if a ${slot.name.lowercase().replace('_', ' ')} was chosen"
    }
}

/**
 * Condition: the value locked in for [slot] equals [value] (compared as text).
 *
 * The generic slot reader that subsumes per-slot conditions like [SourceChosenModeIs] for new
 * cards — `CastChoiceIs(ChoiceSlot.MODE, "Khans")`, `CastChoiceIs(ChoiceSlot.COLOR, "RED")`,
 * `CastChoiceIs(ChoiceSlot.CREATURE_TYPE, "Goblin")`. Color values compare against the color's
 * enum name. Works at both resolution and projection.
 *
 * @property slot Which cast-choice slot to read.
 * @property value The expected value, as text (mode id, creature/land type, or color enum name).
 */
@SerialName("CastChoiceIs")
@Serializable
data class CastChoiceIs(
    val slot: com.wingedsheep.sdk.scripting.ChoiceSlot,
    val value: String
) : Condition {
    override val description: String = "if the chosen ${slot.name.lowercase().replace('_', ' ')} is \"$value\""
}

/**
 * Condition: "If a [subtype] was sacrificed this way"
 * Checks whether any permanent sacrificed as part of the cost had the given subtype
 * (using projected subtypes snapshotted at time of sacrifice).
 *
 * Used for cards like Thallid Omnivore: "If a Saproling was sacrificed this way, you gain 2 life."
 *
 * @property fixedWord The text doesn't print [subtype], as "each of the land types of the sacrificed land" asked
 *   about type by type (Excavator), so a text change leaves it (CR 612.2).
 */
@SerialName("SacrificedPermanentHadSubtype")
@Serializable
data class SacrificedPermanentHadSubtype(val subtype: String, val fixedWord: Boolean = false) : Condition {
    override val description: String = "if a $subtype was sacrificed this way"
    override fun applyTextReplacement(replacer: TextReplacer): Condition {
        if (fixedWord) return this
        val newSubtype = replacer.replaceCreatureType(subtype)
        return if (newSubtype == subtype) this else copy(subtype = newSubtype)
    }
}

/**
 * True when the activated ability currently resolving has been activated at least [count] times
 * this turn, counting the activation that is resolving right now.
 *
 * Fallen Empires' burnout mana creatures — Farrelite Priest and Initiates of the Ebon Hand — print
 * "{1}: Add {W}. If this ability has been activated four or more times this turn, sacrifice this
 * creature at the beginning of the next end step." (the Initiates add {B} rather than {W}; the
 * burnout clause is identical). The clause reads a tally rather than imposing a limit, so the
 * ability must opt into bookkeeping with
 * [com.wingedsheep.sdk.scripting.ActivatedAbility.trackActivations]; without that the engine only
 * counts activations for abilities gated by OncePerTurn / MaxPerTurn and this reads zero.
 *
 * Scoped to the resolving ability on its own source: two copies of Farrelite Priest each burn out
 * on their own fourth activation.
 */
@SerialName("ThisAbilityActivatedThisTurnAtLeast")
@Serializable
data class ThisAbilityActivatedThisTurnAtLeast(val count: Int) : Condition {
    override val description: String = "if this ability has been activated $count or more times this turn"
}

/**
 * Condition: "if the exiled creature was a [subtype]" — reads what an **exile additional cost**
 * (`Costs.additional.ExileCards`) just ate, for either a spell (Soul Exchange's "Put a +2/+2
 * counter on that creature if the exiled creature was a Thrull") or an activated ability.
 *
 * The cost is paid as the spell is cast or the ability is activated (CR 601.2h), long before the
 * effect resolves, so the answer is recorded at payment time. For a cost exiling from the
 * battlefield the engine keeps a last-known-information snapshot (CR 113.7a), which is what makes
 * an exiled *token* — a Breeding Pit Thrull, say — still count.
 */
@SerialName("ExiledAsCostHadSubtype")
@Serializable
data class ExiledAsCostHadSubtype(val subtype: String) : Condition {
    override val description: String = "if a $subtype was exiled this way"
    override fun applyTextReplacement(replacer: TextReplacer): Condition {
        val newSubtype = replacer.replaceSubtype(Subtype(subtype))
        return if (newSubtype.value == subtype) this else ExiledAsCostHadSubtype(newSubtype.value)
    }
}

/**
 * Condition: "If the sacrificed permanent was legendary."
 *
 * Reads `EffectContext.sacrificedPermanents` (snapshots captured at cost-payment time
 * or by a same-spell sacrifice effect like a symmetric edict) and matches when at
 * least one snapshot's projected supertypes contain `LEGENDARY`. Snapshotting the
 * supertype set at sacrifice time means a "became legendary" continuous effect that
 * wore off between sacrifice and resolution still counts — the legendary fact is
 * frozen at the moment of payment.
 *
 * Used by LTR's sacrifice-rider cards:
 *  - Nasty End ("If the sacrificed creature was legendary, draw three cards instead.")
 *  - Gríma Wormtongue ("If the sacrificed creature was legendary, amass Orcs 2.")
 */
@SerialName("SacrificedPermanentWasLegendary")
@Serializable
data object SacrificedPermanentWasLegendary : Condition {
    override val description: String = "if the sacrificed creature was legendary"
}

/**
 * Condition: "If the sacrificed creature was suspected." (CR 701.60a)
 *
 * The suspect sibling of [SacrificedPermanentWasLegendary], reading the same
 * `EffectContext.sacrificedPermanents` snapshots — here the `wasSuspected` flag, frozen at
 * cost-payment time. It has to be last-known information (CR 608.2h): the suspected designation is
 * a floating effect keyed on the entity, and by the time the ability resolves the sacrificed
 * creature and its floating effects are both gone.
 *
 * Asks specifically "was it *suspected*", not "did it have menace" — the menace and can't-block
 * halves of `Effects.Suspect` are separate sub-effects that any number of other cards also grant.
 *
 * Used by MKM's Agency Coroner ("If the sacrificed creature was suspected, draw two cards instead").
 */
@SerialName("SacrificedPermanentWasSuspected")
@Serializable
data object SacrificedPermanentWasSuspected : Condition {
    override val description: String = "if the sacrificed creature was suspected"
}

/**
 * Condition: "as long as it's blocking or blocked by a creature of one of [subtypes]".
 *
 * Source-relative combat condition. The "it" is resolved through the source: when the source
 * is an Equipment/Aura the condition reads the attached creature (so it gates a
 * [com.wingedsheep.sdk.scripting.StaticAbility] granted to the equipped creature); otherwise it
 * reads the source permanent directly. The condition is true iff that creature is currently in a
 * combat pairing — i.e. it is blocking, or being blocked by, at least one creature whose projected
 * subtypes include any of [subtypes].
 *
 * Dual-direction by design ("blocking OR blocked by"): it checks both the creature's blockers (when
 * it is an attacker) and the attackers it is blocking (when it is a blocker). Subtypes are matched
 * against projected state, so type-changing effects on the partner are respected. Works under
 * static-ability projection (the typical use) — combat pairings are recorded on the entities by the
 * time projected state is computed for the combat-damage step, so a conditionally-granted keyword
 * (e.g. first strike) is honored when first-strike damage is assigned.
 *
 * Used by Sting, the Glinting Dagger (LTR): "Equipped creature has first strike as long as it's
 * blocking or blocked by a Goblin or Orc."
 *
 * @property subtypes The partner creature subtypes that satisfy the condition (matched any-of).
 */
@SerialName("SourceIsBlockingOrBlockedBySubtype")
@Serializable
data class SourceIsBlockingOrBlockedBySubtype(val subtypes: List<String>) : Condition {
    override val description: String =
        "it's blocking or blocked by a ${subtypes.joinToString(" or ")}"

    override fun applyTextReplacement(replacer: TextReplacer): Condition {
        val replaced = subtypes.map { replacer.replaceSubtype(Subtype(it)).value }
        return if (replaced == subtypes) this else copy(subtypes = replaced)
    }
}

/**
 * Condition: "If you sacrificed a permanent this way."
 *
 * Reads `EffectContext.sacrificedPermanents` and matches when at least one snapshot
 * was controlled by the source's controller at the moment of sacrifice. Used for
 * symmetric edict riders where each player sacrifices and the controller's branch
 * has a follow-up effect.
 *
 * Used by LTR's Rise of the Witch-king: "Each player sacrifices a creature of their
 * choice. If you sacrificed a creature this way, you may return another permanent
 * card from your graveyard to the battlefield."
 */
@SerialName("YouSacrificedPermanentThisWay")
@Serializable
data object YouSacrificedPermanentThisWay : Condition {
    override val description: String = "if you sacrificed a creature this way"
}
