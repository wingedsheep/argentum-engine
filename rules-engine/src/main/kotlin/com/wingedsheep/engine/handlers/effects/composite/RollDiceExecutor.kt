package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.engine.core.DiceRolledEvent
import com.wingedsheep.engine.core.DieRolledEvent
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.DiceRollModifiers
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.effects.RollDiceEffect
import kotlin.reflect.KClass

/**
 * Pure seeded dice; the settle boundary detects observers after the entire effect finishes.
 *
 * A [com.wingedsheep.sdk.scripting.RollAdditionalDice] replacement (Pixie Guide) adds dice to each
 * roller's instruction and ignores that many of the lowest. Ignored rolls are reported flagged
 * [DieRolledEvent.ignored] so the log shows them, but they never happened (CR 706.6): no trigger,
 * tally or batch summary sees them. Which roll is lowest is decided on natural results: the
 * instruction's [RollDiceEffect.modifier] is uniform across its dice, so it never changes the order.
 *
 * The modifier is evaluated once, before any die is rolled, and added to every kept natural result
 * (CR 706.2); [DieRolledEvent.result] is that final result and [DieRolledEvent.natural] the top
 * face. Tallies, observers and [RollDiceEffect.storeTotalAs] read results only.
 */
class RollDiceExecutor(
    private val amountEvaluator: DynamicAmountEvaluator,
    private val cardRegistry: CardRegistry,
) : EffectExecutor<RollDiceEffect> {
    override val effectType: KClass<RollDiceEffect> = RollDiceEffect::class
    override fun execute(state: GameState, effect: RollDiceEffect, context: EffectContext): EffectResult {
        // The planar die exists only in Planechase. None of the supported formats supplies
        // one, so the activated ability resolves without a numeric roll or a die-roll trigger.
        if (effect.planar) return EffectResult(state, emptyList())
        val count = amountEvaluator.evaluate(state, effect.count, context).coerceAtLeast(0)
        val players = context.resolvePlayerTargets(effect.player, state)
        var current = state
        val events = mutableListOf<GameEvent>()
        val modifier = amountEvaluator.evaluate(state, effect.modifier, context)
        val counts = effect.resultCounts.mapValues { 0 }.toMutableMap()
        var total = 0
        var kept = 0
        var highest = Int.MIN_VALUE
        val winners = mutableListOf<com.wingedsheep.sdk.model.EntityId>()
        val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name } ?: "Ability"
        for (player in players) {
            if (count == 0) continue
            val extra = DiceRollModifiers.extraDice(current, cardRegistry, player)
            val rolled = List(count + extra) {
                val (natural, next) = current.nextRandom { nextInt(effect.sides) }
                current = next
                natural + 1
            }
            // Ties for lowest are interchangeable, so the earliest of them is ignored.
            val ignoredCount = if (effect.keepHighestOnly) rolled.size - 1 else extra + effect.ignoreLowest
            val ignored = rolled.indices.sortedBy { rolled[it] }.take(ignoredCount).toSet()
            val results = mutableListOf<Int>()
            rolled.forEachIndexed { index, natural ->
                val isIgnored = index in ignored
                val result = natural + modifier
                events.add(DieRolledEvent(player, effect.sides, result, context.sourceId, sourceName, ignored = isIgnored, natural = natural))
                if (isIgnored) return@forEachIndexed
                results.add(result)
                if (effect.storeHighestPlayersAs != null && result >= highest) {
                    if (result > highest) winners.clear()
                    highest = result
                    if (player !in winners) winners.add(player)
                }
                effect.storeResultsAs.getOrNull(kept++)?.let { counts[it] = result }
                total += result
                for ((key, values) in effect.resultCounts) if (result in values) counts[key] = counts.getValue(key) + 1
            }
            // "Whenever you roll one or more dice" sees the instruction once, after its dice.
            events.add(DiceRolledEvent(player, effect.sides, results, context.sourceId))
        }
        effect.storeTotalAs?.let { counts[it] = total }
        val leaders = effect.storeHighestPlayersAs?.let { mapOf(it to winners.toList()) }.orEmpty()
        return EffectResult(current, events, updatedStoredNumbers = counts, updatedCollections = leaders)
    }
}
