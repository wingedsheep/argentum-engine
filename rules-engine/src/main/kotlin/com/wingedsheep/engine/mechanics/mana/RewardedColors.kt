package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.handlers.effects.mana.ManaProvenanceTracker
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.model.EntityId

/**
 * This cost with as much of its generic mana as possible asked for in one of [colors], then with one
 * unit less, down to the cost itself. The first variant a player can pay spends the most mana of
 * [colors], and paying any variant is a legal way to pay this cost.
 */
internal fun ManaCost.rewardingVariants(colors: Set<Color>): Sequence<ManaCost> {
    val pip = when (colors.size) {
        0 -> return sequenceOf(this)
        1 -> ManaSymbol.Colored(colors.single())
        2 -> colors.toList().let { (first, second) -> ManaSymbol.Hybrid(first, second) }
        else -> error("At most two rewarded colors")
    }
    val generic = symbols.filterIsInstance<ManaSymbol.Generic>().sumOf { it.amount }
    val fixed = symbols.filter { it !is ManaSymbol.Generic }
    return (generic downTo 1).asSequence().map { colored ->
        ManaCost(fixed + List(colored) { pip } +
            if (generic > colored) listOf(ManaSymbol.Generic(generic - colored)) else emptyList())
    } + this
}

/** [ManaPool.payPartial], spending [colors] first on generic mana when this pool covers all of [cost]. */
internal fun ManaPool.payPartialRewarding(
    cost: ManaCost,
    context: SpellPaymentContext?,
    colors: Set<Color>,
): ManaPool.PartialPaymentResult {
    val plain = payPartial(cost, context)
    if (colors.isEmpty() || !plain.remainingCost.isEmpty()) return plain
    // A variant's colored pips stand for generic mana, which some restricted mana can't pay.
    val (kept, usable) = restrictedMana.partition { !it.restriction.paysGeneric }
    val pool = copy(restrictedMana = usable)
    return cost.rewardingVariants(colors).takeWhile { it !== cost }
        .map { pool.payPartial(it, context) }
        .firstOrNull { it.remainingCost.isEmpty() }
        ?.let { it.copy(newPool = it.newPool.copy(restrictedMana = it.newPool.restrictedMana + kept)) }
        ?: plain
}

/** [ManaSolver.solve], preferring sources that make [colors] for generic mana. */
internal fun ManaSolver.solveRewarding(
    state: GameState,
    playerId: EntityId,
    cost: ManaCost,
    context: SpellPaymentContext?,
    colors: Set<Color>,
    excludeSources: Set<EntityId> = emptySet(),
): ManaSolution? {
    if (colors.isNotEmpty()) {
        val sources = findAvailableManaSources(state, playerId, context)
        val cannotPayGeneric = sources
            .filter { source ->
                source.restriction?.paysGeneric == false || source.colorRestrictions.values.any { !it.paysGeneric }
            }
            .map { it.entityId }
        cost.rewardingVariants(colors).takeWhile { it !== cost }
            .firstNotNullOfOrNull {
                // The context-filtered list omits taps whose unrestricted copies can pay this color.
                solve(state, playerId, it, excludeSources = excludeSources + cannotPayGeneric, spellContext = context)
            }
            ?.let { return it }
    }
    return solve(state, playerId, cost, excludeSources = excludeSources, spellContext = context)
}

/** The mana this solution spent on its cost, leaving out what floats. [beforeTaps] still has the sources. */
internal fun ManaSolution.spentMana(beforeTaps: GameState): SpentMana {
    // Activating a filter already removed those units from the solver's production.
    // Only the unused part of the recorded primary output still needs to be subtracted.
    val unspent = remainingBonusMana.filterNot { it.countsTowardSpent }
    var spent = SpentMana()
    val units = mutableListOf<com.wingedsheep.engine.state.components.player.ManaSourceTag>()
    for ((sourceId, production) in manaProduced) {
        if (production.color == null) spent = spent.plus(null, production.colorless)
        for ((color, amount) in production.coloredAmounts) spent = spent.plus(color, amount)
        val used = production.total - unspent.filter { it.sourceId == sourceId }.sumOf { it.amount }
        if (used > 0) units += List(used) { ManaProvenanceTracker.sourceTag(beforeTaps, sourceId) }
    }
    for (entry in unspent) spent = spent.plus(if (entry.colorless) null else entry.color, -entry.amount)
    for (entry in spentBonuses) {
        spent = spent.plus(entry.color.takeUnless { entry.colorless }, entry.amount)
        if (entry.ofSource && entry.sourceId != null) {
            units += List(entry.amount) { ManaProvenanceTracker.sourceTag(beforeTaps, entry.sourceId) }
        }
    }
    return spent.nonNegative().copy(provenance = SpentManaProvenance.ofUnits(units))
}
