package com.wingedsheep.rules.support

import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.event.TriggerContext
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.rules.coverage.Vocabulary
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/*
 * Asking the game a question directly. Filters, conditions and amounts are read by hundreds of
 * abilities through one evaluator each, so one question per word of that vocabulary covers them all.
 * The game around the question is played for real; only the asking is a shortcut.
 */

/** Fills in what an ability would know as it resolves: its targets, its trigger, its chosen values. */
typealias Knowing = EffectContext.() -> EffectContext

private val nothingMore: Knowing = { this }

private fun Seat.context(source: Obj?, knowing: Knowing) =
    EffectContext(sourceId = source?.id, controllerId = id).knowing()

/** Every object matching [filter], in any zone, as an ability of [source] controlled by [by] sees it. */
fun Game.matching(
    filter: GameObjectFilter,
    source: Obj? = null,
    by: Seat = you,
    knowing: Knowing = nothingMore,
): Set<Obj> {
    Vocabulary.record(filter)
    val context = PredicateContext.fromEffectContext(by.context(source, knowing))
    val everything = seats.flatMap { seat -> Zone.entries.filter { it != Zone.STACK }.flatMap { seat.zone(it) } }
    return (everything + state.stack.map(::obj)).filterTo(mutableSetOf()) {
        it.name != Game.filler.name &&
            driver.services.predicateEvaluator.matches(state, state.projectedState, it.id, filter, context)
    }.also { if (source == null && knowing === nothingMore) requireEveryReaderAgrees(filter, by, it) }
}

/**
 * The same words read by the two other readers they have: a static ability picking its group while
 * characteristics are still being worked out, and an ability looking back at a permanent that left.
 */
private fun Game.requireEveryReaderAgrees(filter: GameObjectFilter, by: Seat, direct: Set<Obj>) {
    val before = state
    if (notReadByStatics.none { it in filter.toString() }) {
        val free = battlefield.filterNot { before.projectedState.cantBlock(it.id) }
        by.controls(static(CantBlock(GroupFilter(filter))))
        val grouped = free.filterTo(mutableSetOf()) { state.projectedState.cantBlock(it.id) }
        driver.replaceState(before)
        check(grouped == free.filterTo(mutableSetOf()) { it in direct }) {
            "As the group of a static ability, $filter is $grouped instead of $direct"
        }
    }
    for (permanent in battlefield) {
        val left = driver.services.zones.moveToZone(before, permanent.id, Zone.GRAVEYARD)
        val lastKnown = left.events.filterIsInstance<ZoneChangeEvent>().firstOrNull()?.lastKnown ?: continue
        val answer = driver.services.predicateEvaluator.matchesSnapshotOrNull(
            left.state, lastKnown, filter, PredicateContext(controllerId = by.id), Zone.BATTLEFIELD,
        )
        check(answer == null || answer == permanent in direct) {
            "Once ${permanent.name} has left, whether it was $filter reads $answer"
        }
    }
}

/** Words no static ability uses to pick its group: they are only read directly. */
private val notReadByStatics = listOf(
    "WithPermanentYouControl", "SharesNameWithYourCard", "HasLeastManaValueAmong", "HasManaAbility", "HasActivatedAbilities",
    "ControllerMeets", "BlockPairedWithMatchingThisTurn", "WasDealtDamageThisTurnBy", "IsPairedWith",
)

fun Game.matching(
    predicate: CardPredicate, source: Obj? = null, by: Seat = you, knowing: Knowing = nothingMore,
) = matching(GameObjectFilter(cardPredicates = listOf(predicate)), source, by, knowing)

fun Game.matching(
    predicate: StatePredicate, source: Obj? = null, by: Seat = you, knowing: Knowing = nothingMore,
) = matching(GameObjectFilter(statePredicates = listOf(predicate)), source, by, knowing)

fun Game.matching(
    predicate: ControllerPredicate, source: Obj? = null, by: Seat = you, knowing: Knowing = nothingMore,
) = matching(GameObjectFilter(controllerPredicate = predicate), source, by, knowing)

/** Whether [condition] is true for an ability of [source] controlled by [by]. */
fun Game.holds(condition: Condition, source: Obj? = null, by: Seat = you, knowing: Knowing = nothingMore): Boolean {
    Vocabulary.record(condition)
    return driver.services.conditionEvaluator.evaluate(state, condition, by.context(source, knowing))
}

/** What [amount] comes to for an ability of [source] controlled by [by]. */
fun Game.count(amount: DynamicAmount, source: Obj? = null, by: Seat = you, knowing: Knowing = nothingMore): Int {
    Vocabulary.record(amount)
    return driver.services.dynamicAmountEvaluator.evaluate(state, amount, by.context(source, knowing))
}

/** What a triggered ability knows about the object and the player it triggered on. */
fun about(obj: Obj? = null, player: Seat? = null, more: TriggerContext.() -> TriggerContext = { this }): Knowing = {
    copy(
        triggeringEntityId = obj?.id,
        triggeringPlayerId = player?.id,
        triggerContext = TriggerContext(triggeringEntityId = obj?.id, triggeringPlayerId = player?.id).more(),
    )
}

/** What a spell or ability with [targets] knows. */
fun targeting(vararg targets: Target): Knowing = {
    copy(targets = targets.map { (it as? Obj)?.game?.chosenTarget(it) ?: (it as Seat).game.chosenTarget(it) })
}

/** What an effect knows of the values chosen and stored by the steps before it. */
fun chosen(vararg values: Pair<String, String>): Knowing =
    { copy(pipeline = pipeline.copy(chosenValues = values.toMap())) }
