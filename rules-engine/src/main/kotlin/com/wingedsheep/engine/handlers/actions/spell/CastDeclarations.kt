package com.wingedsheep.engine.handlers.actions.spell

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility

/** Replicate buys copies. Paying it never selects an alternate effect or set of targets. */
internal val ChoiceSlot?.usesOptionalSpellText: Boolean
    get() = this != null && this != ChoiceSlot.REPLICATED

/** Bound optional-cost menu growth at the engine's token-materialization safety limit. */
internal const val MAX_OPTIONAL_COST_REPEATS = com.wingedsheep.engine.core.GameLimits.MAX_TOKENS_PER_EFFECT

/*
 * Readings of what a [CastSpell] action declared (CR 601.2b) — which alternative cost, which optional
 * cost slot — shared by every stage of the casting pipeline.
 */

/**
 * True if this cast's [CastSpell.alternativeCostType] permits the given alternative cost [type] —
 * either because the player explicitly chose it, or because no choice was recorded (`null`, the
 * legacy path) and the handler should fall back to its priority chain. Used to gate each branch of
 * the alternative-cost resolution so an explicit choice (e.g. evoke) isn't overridden by a
 * higher-priority cost that also happens to be available (e.g. a granted warp).
 */
internal fun CastSpell.altAllows(type: AlternativeCostType): Boolean =
    alternativeCostType == null || alternativeCostType == type

/**
 * True if this cast is paying the card's cleave cost (CR 702.148). Cleave is an alternative cost,
 * so it's driven by [CastSpell.useAlternativeCost] gated on the chosen [AlternativeCostType.CLEAVE]
 * (never by `declaredCostSlot`, which names an *additional* cost). When true, the resolver swaps in the
 * brackets-removed effect / target-requirement variant (`cleaveSpellEffect` /
 * `cleaveTargetRequirements`).
 */
internal fun isCleaveCast(action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition): Boolean =
    action.useAlternativeCost &&
        action.altAllows(AlternativeCostType.CLEAVE) &&
        cardDef.keywordAbilities.any { it is KeywordAbility.Cleave }

/**
 * True if this cast is paying the card's overload cost (CR 702.96). Like cleave, an alternative cost
 * chosen by [AlternativeCostType.OVERLOAD]. When true the spell has no targets (CR 702.96b) and
 * resolves with its "each" variant (`overloadSpellEffect`).
 */
internal fun isOverloadCast(action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition): Boolean =
    action.useAlternativeCost &&
        action.altAllows(AlternativeCostType.OVERLOAD) &&
        cardDef.keywordAbilities.any { it is KeywordAbility.Overload }

/**
 * The card's awaken ability when this cast is paying its awaken cost (CR 702.113a), else null. Like
 * cleave, an alternative cost chosen by [AlternativeCostType.AWAKEN]; unlike cleave it adds text, so
 * the cast's target requirements gain [KeywordAbility.Awaken.landTarget] after the spell's own
 * (CR 702.113b — the land is targeted only when the awaken cost is paid).
 */
internal fun awakenOf(action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition): KeywordAbility.Awaken? =
    // Only an explicit, paid awaken cast: the resolver awakens off the recorded alternative cost,
    // which a free cast (CR 118.9 — one alternative cost) never records, so the land target must
    // not be added for one either.
    if (action.useAlternativeCost && action.alternativeCostType == AlternativeCostType.AWAKEN &&
        !action.useWithoutPayingManaCost
    ) {
        cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Awaken>().firstOrNull()
    } else null

/**
 * Every optional-additional-cost keyword the spell has under the slot this cast declared, in printed
 * order — the costs [CastSpell.declaredCostIndices] indexes into. [optionalCosts] is the spell's
 * whole effective list, printed plus granted
 * ([com.wingedsheep.engine.mechanics.OffspringGrants.effectiveOptionalCosts]). Empty when the cast
 * declared no slot or the spell has no keyword for it.
 */
internal fun slotOptionalCosts(
    action: CastSpell,
    optionalCosts: List<KeywordAbility.OptionalAdditionalCost>,
): List<KeywordAbility.OptionalAdditionalCost> {
    val slot = action.declaredCostSlot ?: return emptyList()
    return optionalCosts.filter { it.declaredSlot == slot }
}

/**
 * The card's optional-additional-cost keywords this cast declared it pays (CR 601.2b) — the costs
 * under [CastSpell.declaredCostSlot], narrowed to [CastSpell.declaredCostIndices] when the cast
 * picked among several ("Kicker [A] and/or [B]", CR 702.33b). Empty when the cast declared none, or
 * when the card has no keyword for the declared slot (which `validate` turns into a rejection).
 * Every stage that charges the declaration — mana total, non-mana half — sums over this list, so
 * kicking with both kickers pays both.
 */
internal fun declaredOptionalCosts(
    action: CastSpell,
    optionalCosts: List<KeywordAbility.OptionalAdditionalCost>,
): List<KeywordAbility.OptionalAdditionalCost> {
    val costs = slotOptionalCosts(action, optionalCosts)
    if (action.declaredCostIndices.isEmpty()) return costs
    return costs.filterIndexed { index, _ -> index in action.declaredCostIndices }
}

/**
 * The per-kicker facts this cast stamps for a card with two kicker costs (CR 702.33f) —
 * [ChoiceSlot.FIRST_KICKER] / [ChoiceSlot.SECOND_KICKER] for each kicker paid, recorded alongside
 * the cast's other cast-choice slots so "if it was kicked with its [A] kicker" reads them on the
 * stack, from a self-cast trigger, and durably on the permanent. Empty for every other cast: a
 * single kicker (or any other slot) has no per-cost identity to record.
 */
internal fun linkedKickerChoices(
    action: CastSpell,
    optionalCosts: List<KeywordAbility.OptionalAdditionalCost>,
): Map<ChoiceSlot, Int> {
    if (action.declaredCostSlot != ChoiceSlot.KICKED) return emptyMap()
    val costs = slotOptionalCosts(action, optionalCosts)
    if (costs.size < 2) return emptyMap()
    val paid = action.declaredCostIndices.ifEmpty { costs.indices.toSet() }
    return buildMap {
        if (0 in paid) put(ChoiceSlot.FIRST_KICKER, 0)
        if (1 in paid) put(ChoiceSlot.SECOND_KICKER, 1)
    }
}

/**
 * One way a caster can declare a card's optional costs (CR 601.2b) — the [slot] declared, the
 * [costs] it pays, and the [indices] the [CastSpell] carries as `declaredCostIndices` (empty when
 * the slot's costs aren't chosen among).
 */
internal data class OptionalCostDeclaration(
    val slot: ChoiceSlot,
    val costs: List<KeywordAbility.OptionalAdditionalCost>,
    val indices: Set<Int>,
)

/**
 * Every declaration the legal-action enumerators offer for a card's optional costs: one per slot
 * (kicker vs. bargain vs. teamwork, never conflated), except that a card listing several kicker
 * costs — "Kicker [A] and/or [B]" (CR 702.33b) — offers each non-empty combination, because each
 * kicker may be paid independently and the spell is kicked if any is (CR 702.33d). For two kickers
 * that is `{A}`, `{B}`, `{A, B}`, in that order.
 */
internal fun optionalCostDeclarations(
    optionalCosts: List<KeywordAbility.OptionalAdditionalCost>,
): List<OptionalCostDeclaration> =
    optionalCosts.groupBy { it.declaredSlot }.flatMap { (slot, slotCosts) ->
        if (slot != ChoiceSlot.KICKED || slotCosts.size < 2) {
            listOf(OptionalCostDeclaration(slot, slotCosts, emptySet()))
        } else {
            (1 until (1 shl slotCosts.size))
                .map { mask -> slotCosts.indices.filter { mask and (1 shl it) != 0 }.toSet() }
                .sortedWith(compareBy({ it.size }, { it.min() }))
                .map { indices ->
                    OptionalCostDeclaration(slot, slotCosts.filterIndexed { i, _ -> i in indices }, indices)
                }
        }
    }

/** Repeatable costs that can be paid independently, such as a printed and a granted replicate. */
internal fun List<KeywordAbility.OptionalAdditionalCost>.hasSplitRepeatableCost(): Boolean =
    size > 1 && all { it.multi } && (
        all { it.declaredSlot == ChoiceSlot.REPLICATED } ||
            (size == 2 && all { it.declaredSlot == ChoiceSlot.ADDITIONAL_COST_PAID && it.manaCost != null && it.additionalCost == null })
        )

private fun List<KeywordAbility.OptionalAdditionalCost>.payments(index: Int, times: Int, second: Int, counts: List<Int>): Int =
    when {
        !hasSplitRepeatableCost() -> times
        counts.isNotEmpty() -> counts.getOrNull(index)?.takeIf { it in 0..MAX_OPTIONAL_COST_REPEATS } ?: 0
        index == 0 -> times - second
        index == 1 -> second
        else -> 0
    }

/**
 * The mana half of [costs] each paid [times] times over, summed — "kicked with both" pays both
 * kickers' mana (CR 702.33b). Null when none of them has a mana half.
 */
internal fun optionalCostsManaPaid(
    costs: List<KeywordAbility.OptionalAdditionalCost>,
    times: Int,
    second: Int = 0,
    counts: List<Int> = emptyList(),
): com.wingedsheep.sdk.core.ManaCost? =
    costs.mapIndexedNotNull { index, cost ->
        val count = costs.payments(index, times, second, counts)
        if (count > 0) cost.manaCostPaid(count) else null
    }
        .reduceOrNull { a, b -> com.wingedsheep.sdk.core.ManaCost(a.symbols + b.symbols) }

/**
 * The non-mana half of [costs] each paid [times] times over — "kicked with both" owes both
 * (CR 702.33b). A single half stays a bare cost rather than a one-step composite; null when none
 * of them has one.
 */
internal fun optionalCostsAdditionalPaid(
    costs: List<KeywordAbility.OptionalAdditionalCost>,
    times: Int,
    second: Int,
    counts: List<Int>,
): com.wingedsheep.sdk.scripting.AdditionalCost? {
    val halves = costs.mapIndexedNotNull { index, cost ->
        val count = costs.payments(index, times, second, counts)
        if (count > 0) cost.additionalCostPaid(count) else null
    }
    return if (halves.size <= 1) halves.firstOrNull() else com.wingedsheep.sdk.scripting.AdditionalCost.Composite(halves)
}

/**
 * The cast-variant label for a chosen subset of a two-kicker card's kickers — "Kicked {G}",
 * "Kicked {1}{U}", "Kicked {G} + {1}{U}" — so the player sees which kicker each option pays.
 */
internal fun chosenKickersLabel(costs: List<KeywordAbility.OptionalAdditionalCost>): String =
    "Kicked " + costs.joinToString(" + ") { it.manaCost?.toString() ?: it.additionalCost?.description.orEmpty() }

/**
 * The targets a non-modal cast's own text names (CR 601.2c), for the face, kicker, cleave or
 * overload it was announced with. A target "of an opponent's choice they control" is bound to the
 * opponent once they have chosen it ([CastSpell.opponentTargetChooserId]).
 */
internal fun ownTargetRequirements(
    action: CastSpell,
    cardDef: com.wingedsheep.sdk.model.CardDefinition,
    transformedFace: com.wingedsheep.sdk.model.CardDefinition?,
): List<com.wingedsheep.sdk.scripting.targets.TargetRequirement> {
    val script = cardDef.script
    val printed = when {
        action.declaredCostSlot.usesOptionalSpellText && script.kickerTargetRequirements.isNotEmpty() -> script.kickerTargetRequirements
        // Cleave (CR 702.148): removing bracketed text can change the legal target set (e.g.
        // Fierce Retribution's "target [attacking] creature" → "target creature").
        isCleaveCast(action, cardDef) && script.cleaveTargetRequirements.isNotEmpty() -> script.cleaveTargetRequirements
        // Overload (CR 702.96b): "target" became "each", so the spell takes no targets.
        isOverloadCast(action, cardDef) -> emptyList()
        // Adventure / split face cast (CR 715 / 709) — the face's script; a disturb cast reads the
        // back face's (CR 712.8c).
        else -> (action.faceIndex?.let { cardDef.cardFaces.getOrNull(it)?.script } ?: transformedFace?.script ?: script)
            .targetRequirements
    }
    val deciderId = action.opponentTargetChooserId ?: return printed
    return printed.map { com.wingedsheep.engine.mechanics.targeting.ControllingOpponentTargets.bind(it, deciderId) }
}
