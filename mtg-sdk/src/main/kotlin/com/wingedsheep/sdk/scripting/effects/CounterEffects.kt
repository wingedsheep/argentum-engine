package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Counter Manipulation Effects
// =============================================================================

/**
 * Add counters effect.
 * "Put X +1/+1 counters on target creature"
 *
 * @property asCost The counters pay a cost ("Cumulative upkeep—Put a +1/+1 counter on …"), so
 *   "if an effect would put counters" replacements (Doubling Season) don't apply.
 */
@SerialName("AddCounters")
@Serializable
data class AddCountersEffect(
    val counterType: CounterType,
    val count: Int,
    val target: EffectTarget,
    val asCost: Boolean = false
) : Effect {
    override val description: String =
        "Put ${if (count == 1) counterArticle(counterType.printed) else "$count"} ${counterType.printed} " +
            "counter${if (count != 1) "s" else ""} on ${target.description}"
}

/** "a +1/+1 counter", "an oil counter" — Oracle's article for a single counter. */
private fun counterArticle(printed: String): String =
    if (printed.firstOrNull()?.lowercaseChar() in setOf('a', 'e', 'i', 'o', 'u')) "an" else "a"

/**
 * Add counters with a dynamic amount.
 * "Put N +1/+1 counters on target creature, where N is [amount]"
 *
 * @property asCost As [AddCountersEffect.asCost].
 */
@SerialName("AddDynamicCounters")
@Serializable
data class AddDynamicCountersEffect(
    val counterType: CounterType,
    val amount: DynamicAmount,
    val target: EffectTarget,
    val asCost: Boolean = false,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val fromKeyword: com.wingedsheep.sdk.core.Keyword? = null
) : Effect {
    override val description: String =
        "Put ${amount.description} ${counterType.printed} counters on ${target.description}"

    /** The resolved count on the stack ("Put 2 +1/+1 counters on …"); an undeterminable amount keeps its wording. */
    override fun runtimeDescription(resolver: (DynamicAmount) -> Int?): String {
        val n = resolver(amount) ?: return description
        val count = if (n == 1) "a ${counterType.printed} counter" else "$n ${counterType.printed} counters"
        return "Put $count on ${target.description}"
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount === amount) this else copy(amount = newAmount)
    }
}

/**
 * Place [amount] counters without this instruction raising their total above [totalLimit].
 * The limit applies after placement replacements and does not remove existing counters or
 * restrict other instructions. Compose with ChooseNumberThen for an optional placement.
 */
@SerialName("AddCountersWithLimit")
@Serializable
data class AddCountersWithLimitEffect(
    val counterType: CounterType,
    val amount: DynamicAmount,
    val totalLimit: DynamicAmount,
    val target: EffectTarget
) : Effect {
    override val description: String =
        "Put ${amount.description} ${counterType.printed} counters on ${target.description}, " +
            "without raising their total above ${totalLimit.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        val newLimit = totalLimit.applyTextReplacement(replacer)
        return if (newAmount != amount || newLimit != totalLimit)
            copy(amount = newAmount, totalLimit = newLimit) else this
    }

}

/**
 * Put a player-chosen number (0 up to [max]) of a single kind of counter on a target.
 * "Put up to three lore counters on it." (Esper Terra) — "Put up to two +1/+1 counters on
 * target creature."
 *
 * The additive, single-kind mirror of [RemoveAnyNumberOfCountersEffect]: at resolution the
 * executor prompts the effect's controller with one `ChooseNumberDecision` (0..[max], evaluated
 * once at resolution) and then places that many [counterType] counters on the target through the
 * standard counter-placement chokepoint — so counter-placement replacement effects (Hardened
 * Scales) and downstream triggers (Saga chapter abilities off lore counters) fire normally.
 * No-op when the target can't receive counters or [max] resolves to <= 0. Choosing 0 places none.
 *
 * @property counterType Which counter kind to place (e.g. [com.wingedsheep.sdk.core.CounterType.LORE]).
 * @property max Ceiling on the controller's choice (a [DynamicAmount] so "up to X" is expressible).
 * @property target The permanent to put counters on.
 */
@SerialName("AddCountersUpTo")
@Serializable
data class AddCountersUpToEffect(
    val counterType: CounterType,
    val max: DynamicAmount,
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String =
        "Put up to ${max.description} ${counterType.printed} counter${if (max is DynamicAmount.Fixed && max.amount == 1) "" else "s"} on ${target.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newMax = max.applyTextReplacement(replacer)
        return if (newMax === max) this else copy(max = newMax)
    }
}

/**
 * "Choose a kind of counter on [target]. Put [count] additional counter(s) of that kind on it."
 * (Ichormoon Gauntlet.) The single-kind, player-chosen sibling of the targeted
 * `Proliferate(target)` — which adds one of *every* kind — and of [AddCountersEffect], whose kind
 * is fixed by the card instead of read off the recipient.
 *
 * With [kindFrom] = [CounterKindSource.RECIPIENT] (the default) the executor reads the kinds
 * currently on the target at resolution: none is a no-op, exactly one is placed without a prompt,
 * and two or more ask the effect's controller to pick one through a `ChooseOptionDecision`.
 * With [CounterKindSource.ITERATION] the kind is the one an enclosing
 * `ForEachEffect(IterationSpace.CounterKindsAmong / CounterKindsOn)` is visiting — "put a counter of that kind on
 * either of those tokens" (Exotic Pets) — and no choice is asked; outside such a loop it is a
 * no-op. Either way the counters are placed through the standard [AddCountersEffect] path, so
 * counter-placement replacements (Hardened Scales) and counter-placed triggers apply. A recipient
 * that can't have counters put on it gets none. Works on a permanent or a player target.
 *
 * With [CounterKindSource.LISTED_ABSENT] the candidates are the printed [kinds] the recipient
 * doesn't already have a counter of — "choose a kind of counter at random that Crystalline Giant
 * doesn't have on it from among flying, first strike, … and +1/+1" — read at resolution; none left
 * is a no-op. [atRandom] has the engine draw the kind uniformly from the candidates instead of
 * asking the controller (RECIPIENT or LISTED_ABSENT; ITERATION has no choice to randomise).
 *
 * @property target The permanent (or player) that receives the counters.
 * @property count How many counters of the kind to add.
 * @property kindFrom Where the kind comes from: the recipient's own, the loop's, or the printed list.
 * @property kinds The printed candidate kinds for [CounterKindSource.LISTED_ABSENT]; empty otherwise.
 * @property atRandom The kind is chosen at random rather than by the controller.
 */
@SerialName("AddCountersOfChosenKind")
@Serializable
data class AddCountersOfChosenKindEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val count: Int = 1,
    val kindFrom: CounterKindSource = CounterKindSource.RECIPIENT,
    val kinds: List<CounterType> = emptyList(),
    val atRandom: Boolean = false,
    /** For an iterated kind, record the recipient once per counter actually placed. */
    val storePlacementsAs: String? = null,
    /** Choose a kind present on another permanent instead of the recipient. */
    val chooseFrom: EffectTarget? = null,
    /** Check after the choice, so a kind already present is still a legal choice. */
    val onlyIfMissing: Boolean = false,
    /** Apply the single choice to all creatures you control except the one supplying the counter. */
    val putOnOtherCreatures: Boolean = false,
) : Effect {
    init {
        require((kindFrom == CounterKindSource.LISTED_ABSENT) == kinds.isNotEmpty()) {
            "kinds lists the candidates of LISTED_ABSENT, and only of it"
        }
        require(storePlacementsAs == null || kindFrom == CounterKindSource.ITERATION) {
            "Only an iterated counter kind can record its placements"
        }
        require(!atRandom || kindFrom != CounterKindSource.ITERATION) {
            "ITERATION places the loop's kind; there is no choice to make at random"
        }
    }

    override val description: String = when (kindFrom) {
        CounterKindSource.RECIPIENT ->
            "Choose a kind of counter on ${target.description}${if (atRandom) " at random" else ""}. Put " +
                (if (count == 1) "an additional counter" else "$count additional counters") +
                " of that kind on it"
        CounterKindSource.ITERATION ->
            "Put " + (if (count == 1) "a counter" else "$count counters") +
                " of that kind on ${target.description}"
        CounterKindSource.LISTED_ABSENT ->
            "Choose a kind of counter${if (atRandom) " at random" else ""} that ${target.description} " +
                "doesn't have on it from among ${listedKinds()}. Put " +
                (if (count == 1) "a counter" else "$count counters") + " of that kind on it"
    }

    private fun listedKinds(): String {
        val names = kinds.map { it.printed }
        return if (names.size <= 2) names.joinToString(" and ")
        else names.dropLast(1).joinToString(", ") + ", and " + names.last()
    }
}

/**
 * "Remove [count] counter(s) of that kind from [target]", where the kind is the one an enclosing
 * counter-kind loop (`IterationSpace.CounterKindsOn` / `CounterKindsAmong`) is visiting — "for each
 * kind of counter on target permanent, put another counter of that kind on it or remove one from
 * it" (Dramatist's Puppet). The removing counterpart of
 * `AddCountersOfChosenKindEffect(kindFrom = ITERATION)`; outside such a loop it removes nothing.
 * A player-chosen kind ("remove a counter from target permanent") is already
 * `Effects.RemoveCounterOfAnyKind`. Removal goes through [RemoveCountersEffect], so it removes only
 * what is there (never below zero) and emits the usual counter-removed event.
 *
 * @property target The permanent (or player) losing the counters.
 * @property count How many counters of the kind to remove.
 */
@SerialName("RemoveCountersOfIteratedKind")
@Serializable
data class RemoveCountersOfIteratedKindEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val count: Int = 1
) : Effect {
    override val description: String =
        "Remove " + (if (count == 1) "a counter" else "$count counters") + " of that kind from ${target.description}"
}

/** Where [AddCountersOfChosenKindEffect] takes its counter kind from. */
@Serializable
enum class CounterKindSource {
    /** The controller chooses among the kinds already on the recipient (Ichormoon Gauntlet). */
    RECIPIENT,

    /**
     * The kind an enclosing `IterationSpace.CounterKindsAmong` (Exotic Pets) or
     * `IterationSpace.CounterKindsOn` (Dramatist's Puppet) loop is visiting.
     */
    ITERATION,

    /**
     * One of the effect's printed `kinds` that the recipient doesn't already have a counter of
     * (Crystalline Giant) — read at resolution.
     */
    LISTED_ABSENT
}

/**
 * Put all counters that were on the triggering source onto a target.
 * "When this creature dies, put its counters on target creature you control."
 *
 * At resolution, the executor reads the last-known counter map captured when the
 * source left the battlefield (every counter type, not just +1/+1) and places one
 * of each kind on the target.
 */
@SerialName("PutSameCounters")
@Serializable
data class PutSameCountersEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val fromPlacement: Boolean = false,
    /** Copy this object's live counter map instead of a previous placement or departure. */
    val copyFrom: EffectTarget? = null,
) : Effect {
    override val description: String = if (fromPlacement)
        "Put the same number and kind of counters on ${target.description}"
    else "Put its counters on ${target.description}"
}

/**
 * Double the number of counters already on a target (one-shot).
 * "Double the number of +1/+1 counters on that creature."
 *
 * Distinct from the `ScaleCounterPlacement` replacement effect, which doubles
 * counters as they are *placed* in the future. This is an immediate doubling of
 * the counters present at resolution: the executor reads the current count of
 * [counterType] on the target and puts that many more on it (so the total
 * doubles). Putting those counters still triggers counter-placement replacement
 * effects (e.g., Hardened Scales), matching the rules treatment of doubling as
 * additional counter placement.
 *
 * When [counterType] is null, *every* kind of counter currently on the target is
 * doubled independently — "double the number of each kind of counter on it"
 * (Vorel of the Hull Clade, Zimone, Paradox Sculptor). Each kind is placed as its
 * own counter-placement, so per-kind replacements apply as normal.
 *
 * No-op when the target has no counters of the relevant kind(s).
 */
@SerialName("DoubleCounters")
@Serializable
data class DoubleCountersEffect(
    val counterType: CounterType? = CounterType.PLUS_ONE_PLUS_ONE,
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String =
        if (counterType == null) "Double the number of each kind of counter on ${target.description}"
        else "Double the number of ${counterType.printed} counters on ${target.description}"
}

/**
 * Remove counters effect.
 * "Remove X -1/-1 counters from target creature"
 *
 * [count] is a [DynamicAmount], like [RemoveAnyNumberOfCountersEffect]'s bounds and
 * [AddDynamicCountersEffect.amount]: "remove that many reprieve counters from this creature"
 * (Magnanimous Magistrate) is evaluated at resolution. On its own the effect removes as many as
 * the permanent carries, up to [count]; as the cost of a `MayPay` gate it is all-or-nothing — the
 * "yes" is only offered when the full amount is there.
 */
@SerialName("RemoveCounters")
@Serializable
data class RemoveCountersEffect(
    val counterType: CounterType,
    val count: DynamicAmount,
    val target: EffectTarget
) : Effect {
    override val description: String = when (count) {
        is DynamicAmount.Fixed ->
            "Remove ${count.amount} ${counterType.printed} counter${if (count.amount != 1) "s" else ""} from ${target.description}"
        else -> "Remove ${count.description} ${counterType.printed} counters from ${target.description}"
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCount = count.applyTextReplacement(replacer)
        return if (newCount === count) this else copy(count = newCount)
    }
}

/**
 * Remove counters from a target permanent. The controller chooses how many counters of each kind
 * to remove. [maxTotal] caps the total across all kinds ("remove up to N counters"); left null,
 * there is no cap ("remove any number of counters"). [minTotal] is the matching *floor* — the
 * number the controller must remove in total once the effect resolves at all.
 *
 * "Remove any number of counters from target creature you control." ([maxTotal] = null.)
 * "Remove up to three counters from target creature." (Heartless Act, [maxTotal] = 3.)
 * "Remove a counter from it." ([minTotal] = [maxTotal] = 1 — the kind is the player's choice, the
 * count is not.)
 * "Remove X counters from target permanent, where X is the mana value of the exiled card."
 * (Cemetery Desecrator, [minTotal] = [maxTotal] = `StoredCardManaValue`.)
 *
 * Both bounds are [DynamicAmount]s, matching the additive mirror [AddCountersUpToEffect.max]:
 * the printed count is as often a resolution-time value ("X counters, where X is …") as a literal,
 * and the two effects had no reason to spell the same thing differently. `DynamicAmount.Fixed`
 * covers the literal case.
 *
 * The floor matters because a bare ceiling silently makes every such removal optional: "remove a
 * counter" modelled as `maxTotal = 1` alone lets the controller answer 0 to every prompt and still
 * report success, which hands a free payoff to any "if you do" / "when you do" clause hanging off
 * it (CR 603.12 — the reflexive ability triggers only when the action is actually taken).
 *
 * At resolution time, the executor enumerates each counter kind currently on the target and
 * presents a sequence of `ChooseNumberDecision`s — one per kind. Each prompt's maximum is the
 * smaller of that kind's count and the remaining budget, and prompting stops once the budget is
 * spent. Each prompt's *minimum* is whatever of [minTotal] the kinds still to come can't cover, so
 * the player keeps a free choice for as long as the floor is still reachable and is held to it on
 * the last kind that can pay it. With one kind present and `minTotal == maxTotal` the prompt
 * collapses to a single legal answer and is auto-resolved rather than asked.
 *
 * @property target The permanent to remove counters from.
 * @property maxTotal The total budget across all kinds, or null for no cap.
 * @property minTotal The total that must be removed across all kinds; a literal 0 makes the
 *   removal optional. A *dynamic* floor is never treated as optional up front — it can only be
 *   evaluated at resolution — so a card whose count may legitimately come out as 0 should say so
 *   with `DynamicAmount.Fixed(0)` rather than a computed zero.
 */
@SerialName("RemoveAnyNumberOfCounters")
@Serializable
data class RemoveAnyNumberOfCountersEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val maxTotal: DynamicAmount? = null,
    val minTotal: DynamicAmount = DynamicAmount.Fixed(0)
) : Effect {
    override val description: String = when {
        !isLiteralZero(minTotal) && minTotal == maxTotal ->
            "Remove ${minTotal.description} ${counterWord(minTotal)} from ${target.description}"
        !isLiteralZero(minTotal) && maxTotal != null ->
            "Remove ${minTotal.description} to ${maxTotal.description} counters from ${target.description}"
        !isLiteralZero(minTotal) ->
            "Remove at least ${minTotal.description} ${counterWord(minTotal)} from ${target.description}"
        maxTotal != null ->
            "Remove up to ${maxTotal.description} ${counterWord(maxTotal)} from ${target.description}"
        else ->
            "Remove any number of counters from ${target.description}"
    }

    private companion object {
        /** Only a printed literal 0 makes a removal optional; a computed one isn't known yet. */
        fun isLiteralZero(amount: DynamicAmount): Boolean =
            amount is DynamicAmount.Fixed && amount.amount == 0

        /** Singular only for a literal 1 — every dynamic count reads as a plural. */
        fun counterWord(amount: DynamicAmount): String =
            if (amount is DynamicAmount.Fixed && amount.amount == 1) "counter" else "counters"
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newMaxTotal = maxTotal?.applyTextReplacement(replacer)
        val newMinTotal = minTotal.applyTextReplacement(replacer)
        return if (newMaxTotal === maxTotal && newMinTotal === minTotal) this
        else copy(maxTotal = newMaxTotal, minTotal = newMinTotal)
    }
}

/**
 * A player pays any amount of [counterType] counters they currently have (0..their current
 * total) — CR 107.14's "pay {E}" generalized to a player-chosen amount rather than a fixed one,
 * and to any player-scoped counter kind (energy today; poison/rad share the same on-player
 * `CountersComponent` shape). The paid amount is removed from [player] and stored in the pipeline
 * under [storeAmountAs], readable downstream via `DynamicAmount.VariableReference(storeAmountAs)`
 * — the same "store a resolution-time number, read it in a later composed effect" convention
 * `DrawUpToEffect.storeAs` uses.
 *
 * "You get {E}{E}{E} (three energy counters), then you may pay any amount of {E}. [~] deals that
 * much damage to that permanent." (Galvanic Discharge) composes as:
 * `Effects.GetEnergy(3) then PayCountersEffect(CounterType.ENERGY, storeAmountAs = "paid") then Effects.DealDamage(VariableReference("paid"), target)`.
 *
 * Paying 0 is always legal (a `ChooseNumberDecision` with `minValue = 0`) — "may pay" is
 * honored by the player being free to choose 0, not by a separate opt-out step. No prompt at all
 * when the player currently has zero of [counterType] (nothing to choose).
 *
 * @property counterType Which player-scoped counter kind to pay (e.g. [CounterType.ENERGY]).
 * @property player Whose counters are paid. Defaults to the effect's controller.
 * @property storeAmountAs Pipeline variable name the chosen/paid amount is stored under.
 */
@SerialName("PayCounters")
@Serializable
data class PayCountersEffect(
    val counterType: CounterType,
    val player: Player = Player.You,
    val storeAmountAs: String
) : Effect {
    override val description: String =
        "${player.possessive} may pay any amount of ${counterType.printed} counters"
}

/**
 * Pay an exact number of player counters, evaluated from the resolving effect's context.
 * This action has no decision: compose with MayPay for "if you do" or ReflexiveTrigger for
 * "when you do". Payment is all-or-nothing; a nonpositive computed amount costs zero.
 */
@SerialName("PayExactCounters")
@Serializable
data class PayExactCountersEffect(
    val counterType: CounterType,
    val amount: DynamicAmount,
    val player: Player = Player.You
) : Effect {
    override val description: String =
        "Pay ${amount.description} ${counterType.printed} counters"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount === amount) this else copy(amount = newAmount)
    }
}

/**
 * "Remove any number of [counterType] counters from [the source]. For each counter removed this
 * way, create one token described by [tokenFactory]." The controller is prompted for a number in
 * `0..(count of [counterType] on the source)`; that many counters are removed from the source and
 * that many tokens are minted (the [tokenFactory]'s own `count` is ignored — one token per counter
 * removed). Set [tokenFactory].stampCreator to recognize the minted tokens later (Tetravus reabsorbs
 * them via [com.wingedsheep.sdk.scripting.predicates.StatePredicate.CreatedBySource]).
 *
 * The counters-to-tokens half of Tetravus's upkeep. The reverse half — exile any number of those
 * tokens, add that many counters back — composes from existing atoms (gather
 * `CardSource.BattlefieldMatching(CreatedBySource)` → `SelectFromCollection(ChooseAnyNumber)` →
 * `MoveCollection` to exile → `AddDynamicCounters(VariableReference("<collection>_count"))`), so no
 * dedicated token-to-counters effect is needed.
 *
 * @property counterType Which counter kind to remove from the source.
 * @property tokenFactory Template for each minted token (its `count` is overridden to the number removed).
 */
@SerialName("ConvertCountersToTokens")
@Serializable
data class ConvertCountersToTokensEffect(
    val counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
    val tokenFactory: CreateTokenEffect
) : Effect {
    override val description: String =
        "Remove any number of ${counterType.printed} counters from this permanent. " +
            "For each counter removed this way, ${tokenFactory.description.replaceFirstChar { it.lowercase() }}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFactory = tokenFactory.applyTextReplacement(replacer) as CreateTokenEffect
        return if (newFactory !== tokenFactory) copy(tokenFactory = newFactory) else this
    }
}

/**
 * Remove every counter (of any kind) from a target permanent or player.
 *
 * "Remove all counters from target creature." / "Target opponent loses all counters." (Suncleanser
 * — a player's poison, energy and experience counters).
 *
 * Mandatory and non-interactive — the executor clears every counter kind currently
 * on the target. No-op when the target has no counters.
 */
@SerialName("RemoveAllCounters")
@Serializable
data class RemoveAllCountersEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String =
        "Remove all counters from ${target.description}"
}

/**
 * Remove every counter of one specified kind from a target permanent.
 * Other counter kinds on that permanent are left unchanged.
 */
@SerialName("RemoveAllCountersOfType")
@Serializable
data class RemoveAllCountersOfTypeEffect(
    val counterType: CounterType,
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String =
        "Remove all ${counterType.printed} counters from ${target.description}"
}

/**
 * Add counters to all entities in a named collection.
 * Used for non-targeting "choose" effects that place counters on multiple permanents.
 * "Put an aim counter on each of them"
 */
@SerialName("AddCountersToCollection")
@Serializable
data class AddCountersToCollectionEffect(
    val collectionName: String,
    val counterType: CounterType,
    val count: Int = 1,
    /**
     * Optional resolution-time count. When non-null it overrides [count] — the executor
     * evaluates it once and places that many counters on each permanent in the collection.
     * Used for "create a token, then put X +1/+1 counters on it, where X is …" shapes
     * (Emil, Vastlands Roamer) over the well-known `CREATED_TOKENS` collection.
     */
    val amount: DynamicAmount? = null,
) : Effect {
    override val description: String =
        if (amount != null) {
            "Put ${amount.description} ${counterType.printed} counters on each of those permanents"
        } else {
            "Put ${if (count == 1) "a" else "$count"} ${counterType.printed} counter${if (count != 1) "s" else ""} on each of those permanents"
        }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount?.applyTextReplacement(replacer)
        return if (newAmount === amount) this else copy(amount = newAmount)
    }
}

/**
 * Move one counter of each kind present on a [source] permanent that is *not* already
 * on the [destination] permanent, from the source onto the destination.
 *
 * "Move a counter of each kind not on Goldberry from another target permanent you control
 * onto Goldberry." (Goldberry, River-Daughter — ability A.)
 *
 * Deterministic, no player decision: the executor inspects every counter kind on the
 * source; for each kind the destination does *not* currently have, it removes one of that
 * kind from the source and adds one to the destination (emitting proper counter events and
 * honoring counter-placement replacement effects). Kinds the destination already has are
 * left untouched. No-op when source/destination is missing or the destination can't receive
 * counters.
 *
 * @property source The permanent counters are moved *from*
 * @property destination The permanent counters are moved *onto*
 */
@SerialName("MoveCountersEachKindMissing")
@Serializable
data class MoveCountersEachKindMissingEffect(
    val source: EffectTarget,
    val destination: EffectTarget
) : Effect {
    override val description: String =
        "Move a counter of each kind not on ${destination.description} from ${source.description} onto ${destination.description}"
}

/**
 * Move a player-chosen set (one or more) of counters from a [source] permanent onto a
 * [destination] permanent, then optionally draw a card if any counters were moved.
 *
 * "Move one or more counters from Goldberry onto another target permanent you control.
 * If you do, draw a card." (Goldberry, River-Daughter — ability B.)
 *
 * At resolution the executor enumerates each counter kind on the source and prompts the
 * controller (one [ChooseNumberDecision][com.wingedsheep.engine.core.ChooseNumberDecision]
 * per kind, 0..count) for how many of that kind to move; chosen counters are removed from
 * the source and added to the destination (honoring counter-placement replacement effects).
 * If [drawCardOnMove] is set and at least one counter was moved, the controller draws a card.
 *
 * [maxTotal] caps the total moved across all kinds and [minTotal] floors it, with the same
 * arithmetic as [RemoveAnyNumberOfCountersEffect]: each prompt's minimum is the share of the floor
 * the later kinds can't cover, and a prompt whose bounds coincide is applied without asking.
 * "Move a counter from target permanent you control onto a second target permanent" (Nesting
 * Grounds) is `minTotal = maxTotal = 1` — the player picks which *kind* moves, not whether one
 * does. The floor is clamped to what the source actually carries.
 *
 * A floor of [Int.MAX_VALUE] therefore moves everything without asking — "move all +1/+1 counters"
 * (Spike Cannibal).
 *
 * [counterType] narrows the walk to one kind, leaving the others untouched. [source] may be an
 * [EffectTarget.GroupRef]: the counters then come from every member of the group, one prompt per
 * member and kind, and are put on [destination] in one placement per kind once every answer is in —
 * so Hardened Scales adds one counter to the move, not one per member. "Move any number of +1/+1
 * counters from other permanents you control onto this creature" (Aetherborn Marauder) is
 * `source = GroupRef(other permanents you control with a +1/+1 counter)`,
 * `counterType = PLUS_ONE_PLUS_ONE`.
 *
 * @property source The permanent counters are moved *from*, or a [EffectTarget.GroupRef] of them
 * @property destination The permanent counters are moved *onto*
 * @property drawCardOnMove When true, the controller draws a card if any counter was moved
 * @property maxTotal Most counters moved in total across all kinds, or null for no cap
 * @property minTotal Fewest counters that must be moved in total (0 = the move is optional)
 * @property counterType The only kind that may move, or null for every kind on the source
 */
@SerialName("MoveChosenCountersToTarget")
@Serializable
data class MoveChosenCountersToTargetEffect(
    val source: EffectTarget,
    val destination: EffectTarget,
    val drawCardOnMove: Boolean = false,
    val maxTotal: Int? = null,
    val minTotal: Int = 0,
    val counterType: CounterType? = null
) : Effect {
    init {
        require(minTotal >= 0) { "minTotal must be non-negative" }
        require(maxTotal == null || maxTotal >= minTotal) { "maxTotal must be at least minTotal" }
    }

    override val description: String = buildString {
        val kind = counterType?.let { "${it.printed} " } ?: ""
        val what = when {
            minTotal == 1 && maxTotal == 1 -> "a ${kind}counter"
            minTotal == Int.MAX_VALUE -> "all ${kind}counters"
            minTotal > 0 && minTotal == maxTotal -> "$minTotal ${kind}counters"
            maxTotal != null -> "up to $maxTotal ${kind}counters"
            counterType != null -> "any number of ${kind}counters"
            else -> "one or more counters"
        }
        val from = (source as? EffectTarget.GroupRef)?.filter?.description?.removePrefix("all ") ?: source.description
        append("Move $what from $from onto ${destination.description}")
        if (drawCardOnMove) append(". If you do, draw a card")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSource = source.applyTextReplacement(replacer)
        return if (newSource !== source) copy(source = newSource) else this
    }
}

/**
 * Move a dynamic number of counters of a single kind from a [source] permanent onto a
 * [destination] permanent.
 *
 * "Move X +1/+1 counters from this creature onto another target creature." (Tester of the
 * Tangential — where X is paid via a may-pay-{X} reflexive.)
 *
 * The deterministic, count-carrying counterpart to the interactive [MoveChosenCountersToTargetEffect]
 * (player chooses per kind) and the each-kind [MoveCountersEachKindMissingEffect]: this one moves a
 * fixed-at-resolution [amount] of exactly one [counterType], so the count can come from a
 * [DynamicAmount] (e.g. [com.wingedsheep.sdk.scripting.values.DynamicAmount.XValue]). The executor
 * caps the moved count at the number actually present on the source (you can't move more counters
 * than are there), removes that many from the source, and adds them to the destination — honoring
 * counter-placement replacement effects on the destination. No-op when source/destination is
 * missing, they're the same permanent, the amount resolves to <= 0, or the source has none of
 * [counterType].
 *
 * @property counterType The kind of counter to move (e.g. "+1/+1")
 * @property amount How many to move (resolved at execution; capped at the source's current count)
 * @property source The permanent counters are moved *from*
 * @property destination The permanent counters are moved *onto*
 */
@SerialName("MoveCounters")
@Serializable
data class MoveCountersEffect(
    val counterType: CounterType,
    val amount: DynamicAmount,
    val source: EffectTarget,
    val destination: EffectTarget
) : Effect {
    override val description: String =
        "Move ${amount.description} ${counterType.printed} counters from ${source.description} onto ${destination.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount === amount) this else copy(amount = newAmount)
    }
}

/**
 * Move every counter, of every kind, from a [source] permanent onto a [destination] permanent.
 *
 * "You may move all counters from The Ozolith onto target creature." (The Ozolith.)
 *
 * The all-kinds, all-of-them sibling of [MoveCountersEffect] (one kind, a counted amount) and the
 * live-source counterpart to [PutSameCountersEffect] (which reads a permanent that already
 * left the battlefield). Deterministic — no per-kind prompt, so "you may" wraps the whole move in
 * `Effects.May`, never a partial one. Each kind is added to the destination as its own placement,
 * honoring counter-placement replacement effects (Hardened Scales). No-op when source/destination
 * is missing, they're the same permanent, the source has no counters, or the destination can't
 * receive counters (in which case none leave the source).
 */
@SerialName("MoveAllCounters")
@Serializable
data class MoveAllCountersEffect(
    val source: EffectTarget,
    val destination: EffectTarget
) : Effect {
    override val description: String =
        "Move all counters from ${source.description} onto ${destination.description}"
}

/**
 * Distribute any number of counters from this creature onto other creatures.
 * "At the beginning of your upkeep, you may move any number of +1/+1 counters
 * from Forgotten Ancient onto other creatures."
 *
 * At resolution time, the executor:
 * 1. Checks how many counters of the given type are on the source creature
 * 2. Finds all other creatures on the battlefield
 * 3. If 0 counters or no other creatures, does nothing
 * 4. Presents a DistributeDecision with total = counter count, targets = other creatures
 * 5. On response, removes distributed counters from self and adds them per the distribution
 *
 * Does not target — the recipient creatures are chosen at resolution time.
 *
 * @property counterType The type of counter to move (e.g., "+1/+1")
 */
@SerialName("DistributeCountersFromSelf")
@Serializable
data class DistributeCountersFromSelfEffect(
    val counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE
) : Effect {
    override val description: String =
        "Move any number of ${counterType.printed} counters from this creature onto other creatures"
}

/**
 * Give one additional counter of each kind already there to any number of permanents and/or players.
 *
 * [target] selects *who* receives them, and is the only difference between the two shapes this
 * effect covers:
 *
 * - **`target == null` — proliferate (CR 701.34a).** The recipients are chosen when the effect
 *   resolves: the engine gathers every permanent and player that has at least one counter, asks the
 *   controller to pick any subset (including none), and adds one counter of every kind each picked
 *   entity already has. Nothing is targeted, so hexproof/shroud don't apply and there is no
 *   announcement-time choice to respond to.
 * - **`target != null` — the targeted, single-object form.** "For each kind of counter on target
 *   permanent or player, give that permanent or player another counter of that kind" (Powerful
 *   Broker). The recipient is a real target: chosen on announcement (CR 601.2c), respondable,
 *   subject to hexproof/shroud/protection, and re-checked on resolution (CR 608.2b) — so the
 *   ability is countered outright if its only target has become illegal. There is no
 *   resolution-time decision. Any [com.wingedsheep.sdk.scripting.targets.EffectTarget] works
 *   (`ContextTarget`/`BoundVariable` for a declared target, `Self`, a `PlayerRef`, …).
 *
 * The counters added are identical in both shapes: one of each kind the recipient currently has,
 * honoring counter-placement replacement effects, and attributed to the effect's controller so
 * counter-history predicates see the placement.
 *
 * [storeAs] publishes the **permanents that had a counter put on them this way** to that pipeline
 * collection, for a follow-up that acts on them — "proliferate, then choose any number of
 * permanents you control that had a counter put on them this way" (Ripples of Potential). Only
 * permanents still on the battlefield whose placement actually happened are recorded: a chosen
 * recipient that can't have counters put on it, or whose every counter a replacement reduced to
 * zero, is left out, and players are never recorded (the follow-ups all choose permanents). Under
 * "proliferate twice instead" the collection is the union of every proliferate in the run.
 */
@SerialName("Proliferate")
@Serializable
data class ProliferateEffect(
    val target: EffectTarget? = null,
    val storeAs: String? = null
) : Effect {
    override val description: String = if (target == null) {
        "Proliferate. (Choose any number of permanents and/or players, then give each another counter of each kind already there.)"
    } else {
        "For each kind of counter on ${target.description}, give it another counter of that kind."
    }
}

/**
 * Distribute a number of counters among the targets from context.
 * "Distribute N counters among one or more target creatures you control."
 *
 * The controller chooses the division, each target getting at least [minPerTarget]; a lone
 * target takes the whole pool (unless the pool is [upTo]).
 *
 * [totalCounters] is a [DynamicAmount] so the pool can come from the spell's X
 * ("Distribute X +1/+1 counters among any number of target creatures you control" —
 * Grove's Bounty), a cast-time capture (`DynamicAmount.CapturedAtCast` — Undercity Upheaval) or a
 * literal (`DynamicAmount.Fixed(2)` — Armament Corps). It is evaluated when the division is
 * announced as the spell or ability is put on the stack (CR 601.2d), or at resolution when it isn't. Pair an X-scaled pool with
 * `TargetObject(unlimited = true, dynamicMaxCount = DynamicAmount.XValue)` so the caster
 * can't declare more targets than there are counters to go around (CR 601.2d).
 *
 * [upTo] is "distribute **up to** N counters" (Lathiel, the Bounteous Dawn): the controller may
 * place fewer than [totalCounters] in all, each target still getting at least [minPerTarget]. The
 * division is announced the same way, as a partial one — even with a single target, which then
 * takes any number from [minPerTarget] up to the pool.
 *
 * @property totalCounters Total number of counters to distribute
 * @property counterType The type of counter (e.g., "+1/+1")
 * @property minPerTarget Minimum counters each target must receive (per MTG rules, typically 1)
 * @property upTo When true the pool is a cap ("up to N"), not an exact total
 */
@SerialName("DistributeCountersAmongTargets")
@Serializable
data class DistributeCountersAmongTargetsEffect(
    val totalCounters: DynamicAmount,
    val counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
    val minPerTarget: Int = 1,
    val upTo: Boolean = false,
    /** Remove as many counters of this kind as were actually placed, at this next step. */
    val removeAtStep: com.wingedsheep.sdk.core.Step? = null,
    /** The target group sharing the counters, when other targets have unrelated instructions. */
    val among: String? = null
) : Effect {
    override val description: String =
        "Distribute ${if (upTo) "up to " else ""}${totalCounters.description} ${counterType.printed} counters among targets" +
            (removeAtStep?.let { ". Remove that many at the beginning of the next ${it.name.lowercase()} step" } ?: "")

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newTotalCounters = totalCounters.applyTextReplacement(replacer)
        return if (newTotalCounters === totalCounters) this else copy(totalCounters = newTotalCounters)
    }
}

/**
 * Distribute a resolution-evaluated number of *new* counters among permanents matching [filter], chosen at
 * resolution (NOT the spell's declared targets). The eligible group is resolved when the effect
 * resolves, then the controller picks how to split [totalCounters] among them (each chosen recipient
 * gets at least [minPerTarget] — 0 models "among any number of"). No-op when nothing matches.
 *
 * Distinct from [DistributeCountersAmongTargetsEffect] (which uses the spell's targets) and from
 * [DistributeCountersFromSelfEffect] (which *moves* existing counters off the source). Used by
 * Crashing Wave: "distribute three stun counters among any number of tapped creatures your opponents
 * control" — `DistributeCountersAmongFilteredEffect(Fixed(3), CounterType.STUN, Creature.tapped().opponentControls())`.
 * The pool is a [DynamicAmount] evaluated once at resolution, like [DistributeCountersAmongTargetsEffect]'s:
 * Feast of the Victorious Dead distributes "that many" counters, one per creature that died this turn.
 *
 * @property totalCounters How many counters to place in total, evaluated at resolution.
 * @property counterType The counter to place (e.g. [CounterType.STUN]).
 * @property filter Which permanents are eligible to receive counters (resolved at execution).
 * @property minPerTarget Minimum counters a chosen recipient must receive (0 = "any number of").
 */
@SerialName("DistributeCountersAmongFiltered")
@Serializable
data class DistributeCountersAmongFilteredEffect(
    val totalCounters: DynamicAmount,
    val counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
    val filter: GameObjectFilter = GameObjectFilter.Creature,
    val minPerTarget: Int = 0,
) : Effect {
    override val description: String =
        "Distribute ${totalCounters.description} ${counterType.printed} " +
            "counter${if (totalCounters != DynamicAmount.Fixed(1)) "s" else ""} among ${filter.description}s"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newTotalCounters = totalCounters.applyTextReplacement(replacer)
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newTotalCounters === totalCounters && newFilter === filter) this
        else copy(totalCounters = newTotalCounters, filter = newFilter)
    }
}

/**
 * "You may remove any number of [counterType] counters from among [filter]" — the controller picks,
 * at resolution, how many of each matching permanent's [counterType] counters to take off (0 up to
 * what it carries, any total including none), and the total actually removed is stored in the
 * pipeline under [storeAmountAs] for a composed follow-up to read through
 * `DynamicAmount.VariableReference(storeAmountAs)`. The eligible group is the battlefield
 * permanents matching [filter] (projected state) that carry at least one such counter. No-op that
 * stores 0 when none does.
 *
 * Galloping Lizrog: "you may remove any number of +1/+1 counters from among creatures you
 * control. If you do, put twice that many +1/+1 counters on this creature." —
 * `Composite(RemoveCountersFromAmong(PLUS_ONE_PLUS_ONE, Creature.youControl(), "removed"),
 * AddDynamicCounters(PLUS_ONE_PLUS_ONE, Multiply(VariableReference("removed"), 2), Self))`.
 *
 * Closest existing types, and why neither takes the axis:
 * - [RemoveAnyNumberOfCountersEffect] removes from ONE resolved target, one `ChooseNumber` prompt per
 *   counter *kind*; "from among" is a group of permanents of one kind — a distribution across
 *   objects, not a walk over kinds — and that effect records no count.
 * - [DistributeCountersAmongFilteredEffect] resolves the same filtered group and asks the same
 *   `DistributeDecision`, but it *creates* a fixed pool of counters; here the pool is what the
 *   permanents carry, each one's share is capped by its own count, the total is the player's choice,
 *   and the result is a recorded number.
 *
 * @property counterType The kind of counter removed.
 * @property filter Which permanents counters may be removed from (resolved at execution).
 * @property storeAmountAs Pipeline name the total removed is stored under.
 */
@SerialName("RemoveCountersFromAmong")
@Serializable
data class RemoveCountersFromAmongEffect(
    val counterType: CounterType,
    val filter: GameObjectFilter,
    val storeAmountAs: String,
    /** Optional limit shared by all chosen permanents. */
    val maxTotal: Int? = null,
) : Effect {
    init {
        require(maxTotal == null || maxTotal > 0)
    }

    override val description: String =
        "Remove " + (maxTotal?.let { "up to $it" } ?: "any number of") +
            " ${counterType.printed} counters from among " +
            com.wingedsheep.sdk.scripting.describeObjectsForEvent(filter)

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * Install a temporary, duration-scoped counter-placement-*modifier* replacement effect,
 * controlled by the resolving ability's controller.
 *
 * This is the activated/spell-granted, time-bounded analogue of the static
 * [com.wingedsheep.sdk.scripting.ModifyCounterPlacement] replacement (Hardened Scales,
 * Winding Constrictor). Where `ModifyCounterPlacement` lives on a permanent for as long as
 * that permanent is on the battlefield, this effect records a modifier in a turn-scoped store
 * on the game state, controller-scoped exactly like the static version: while it is active, if
 * a player matching [placer] (default: the controller) would put counters matching [counterType]
 * on a recipient matching [recipient] (resolved relative to that controller — e.g. "a creature
 * you control" means a creature the controller controls), [modifier] additional counters are
 * placed instead. A null [counterType] covers every kind, each kind placed counting as its own
 * placement — "that many plus one of each of those kinds of counters".
 *
 * The store is consulted from the single counter-placement chokepoint, so every counter-adding
 * effect (AddCounters, AddDynamicCounters, Explore, enters-with-counters, proliferate-driven,
 * move-counters, …) honors it automatically. The modifier expires per [duration]
 * (typically [Duration.EndOfTurn]) via the normal end-of-turn cleanup.
 *
 * General by construction — parameterized over [modifier] (positive or negative), [duration],
 * [counterType], [recipient] and [placer]. The defaults reproduce the most common case ("if you
 * would put +1/+1 counters on a creature you control, until end of turn").
 *
 * Examples:
 * - Prairie Dog (OTJ): `GrantCounterPlacementModifierEffect()` — +1, EndOfTurn, +1/+1, creature you control.
 * - Brad Boimler, Eager Ensign (TRK): "until end of turn, if one or more counters would be put on
 *   a permanent you control, that many plus one of each of those kinds of counters are put on that
 *   permanent instead" — `counterType = null`, `recipient = Recipient.PermanentYouControl`,
 *   `placer = Player.Any`.
 *
 * @property modifier Additional counters placed (negative reduces; the chokepoint floors the
 *        resulting count at 0).
 * @property duration How long the modifier stays active (default [Duration.EndOfTurn]).
 * @property counterType Which counter kind the modifier applies to (default +1/+1; null = every kind).
 * @property recipient Which recipients the modifier applies to, resolved relative to the
 *        controller (default "a creature you control").
 * @property placer Whose placements it modifies, relative to the controller: [Player.You]
 *        (default, "if you would put"), [Player.Any] ("if one or more counters would be put") or
 *        [Player.EachOpponent].
 */
@SerialName("GrantCounterPlacementModifier")
@Serializable
data class GrantCounterPlacementModifierEffect(
    val modifier: Int = 1,
    val duration: Duration = Duration.EndOfTurn,
    val counterType: CounterType? = CounterType.PLUS_ONE_PLUS_ONE,
    val recipient: Recipient = Recipient.CreatureYouControl,
    val placer: Player = Player.You
) : Effect {
    init {
        require(placer == Player.Any || placer == Player.You || placer == Player.EachOpponent) {
            "GrantCounterPlacementModifierEffect.placer is a relation to the controller: Any, You or EachOpponent"
        }
    }

    override val description: String = buildString {
        val durationText = if (duration == Duration.Permanent) "" else "${duration.description.replaceFirstChar { it.uppercase() }}, "
        append(durationText)
        val kind = counterType?.let { "${it.printed} " } ?: ""
        val amount = kotlin.math.abs(modifier)
        val sign = if (modifier >= 0) "plus" else "minus"
        val extra = if (counterType == null) "$amount of each of those kinds of counters"
        else "$amount $kind" + "counter${if (amount != 1) "s" else ""}"
        when (placer) {
            Player.You -> append("if you would put one or more ${kind}counters on ${recipient.description}, put that many $sign $extra on it instead")
            Player.EachOpponent -> append("if an opponent would put one or more ${kind}counters on ${recipient.description}, they put that many $sign $extra on it instead")
            else -> append("if one or more ${kind}counters would be put on ${recipient.description}, that many $sign $extra are put on it instead")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newRecipient = recipient.applyTextReplacement(replacer)
        return if (newRecipient === recipient) this
        else copy(recipient = newRecipient)
    }
}

/**
 * Emit the keyword-action event of a self-growing keyword ability after that ability's +1/+1 counter
 * placement resolves — the training/evolve twin of [EmitExploitedEventEffect] / `EmitScriedEventEffect`.
 * Appended internally as the tail of the keyword's triggered ability, immediately after its
 * [AddCountersEffect], so "when this creature [trains/evolves]" payoffs fire:
 *  - [com.wingedsheep.sdk.core.Keyword.TRAINING] → `TrainedEvent` (CR 702.149c, Savior of Ollenbock),
 *    wired by [com.wingedsheep.sdk.dsl.training];
 *  - [com.wingedsheep.sdk.core.Keyword.EVOLVE] → `EvolvedEvent` (CR 702.100b, Watchful Radstag),
 *    wired by [com.wingedsheep.sdk.dsl.evolve].
 *
 * Both rules define the action as "a resolving [keyword] ability puts one or more +1/+1 counters on
 * this creature". The executor honours the "puts one or more" clause: it emits the event **only if**
 * the source is still on the battlefield and can actually receive counters — a Solemnity-type "can't
 * have counters put on it" prohibition places zero and fires no event. This gating is what
 * distinguishes it from a raw [com.wingedsheep.sdk.scripting.EventPattern.CountersPlacedEvent]
 * watcher, which would fire for a +1/+1 counter from any source; the emit only ever runs inside the
 * keyword ability's own resolution.
 *
 * The growing creature is the ability's source; the event's subject is selected by the watching
 * ability's `TriggerBinding` (SELF for "this creature"). Card authors should not use this directly.
 *
 * @property keyword The keyword whose action the event marks — [com.wingedsheep.sdk.core.Keyword.TRAINING]
 *   or [com.wingedsheep.sdk.core.Keyword.EVOLVE].
 */
@SerialName("EmitKeywordCounterEvent")
@Serializable
data class EmitKeywordCounterEventEffect(val keyword: Keyword) : Effect {
    init {
        require(keyword == Keyword.TRAINING || keyword == Keyword.EVOLVE) {
            "EmitKeywordCounterEventEffect supports TRAINING and EVOLVE, not $keyword"
        }
    }

    // Intentionally blank: this is an internal keyword-ability tail with no player-facing text.
    override val description: String = ""
}

/**
 * Adapt [amount] (CR 701.46a): "If this permanent has no +1/+1 counters on it, put [amount] +1/+1
 * counters on it." The check happens as the effect resolves; a permanent that already has a +1/+1
 * counter for any reason gets none.
 *
 * Named rather than composed from `If(Not(SourceHasCounter), AddCounters)` because "adapts" is an
 * event other cards key to: [AdaptAsThoughNoCountersEffect] ("the next time target creature adapts
 * this turn, it adapts as though it had no +1/+1 counters on it" — Biomancer's Familiar) is
 * consumed by the next adapt of its creature, and only an adapt can consume it.
 *
 * @property amount How many +1/+1 counters to put.
 * @property target The permanent that adapts — almost always the ability's source.
 */
@SerialName("Adapt")
@Serializable
data class AdaptEffect(
    val amount: Int,
    val target: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String =
        if (target == EffectTarget.Self) "Adapt $amount" else "${target.description} adapts $amount"
}

/**
 * "The next time [target] adapts this turn, it adapts as though it had no +1/+1 counters on it."
 * (Biomancer's Familiar.) A one-shot shield on the creature that expires at end of turn: the next
 * [AdaptEffect] of that creature ignores its existing +1/+1 counters and uses the shield up — even
 * when it had none, since that adapt was still "the next time". It adds and removes no counters
 * itself.
 */
@SerialName("AdaptAsThoughNoCounters")
@Serializable
data class AdaptAsThoughNoCountersEffect(
    val target: EffectTarget
) : Effect {
    override val description: String =
        "The next time ${target.description} adapts this turn, it adapts as though it had no +1/+1 counters on it"
}
