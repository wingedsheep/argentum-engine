package com.wingedsheep.rules.support

import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.event.TriggerContext
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.rules.coverage.Vocabulary
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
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
 * The same words read by the other readers they have: a static ability picking its group while
 * characteristics are still being worked out, what such spells cost, an ability looking back at a
 * permanent that left, and abilities that trigger as such a permanent enters or leaves.
 */
private fun Game.requireEveryReaderAgrees(filter: GameObjectFilter, by: Seat, direct: Set<Obj>) {
    if (notReadByStatics.none { it in filter.toString() }) aStaticGroupAgrees(filter, by, direct)
    if (filter.statePredicates.isEmpty() && filter.controllerPredicate == null) spellCostsAgree(filter, by, direct)
    departuresAndArrivalsAgree(filter, by, direct)
}

private fun Game.aStaticGroupAgrees(filter: GameObjectFilter, by: Seat, direct: Set<Obj>) {
    val before = state
    val free = battlefield.filterNot { before.projectedState.cantBlock(it.id) }
    by.controls(static(CantBlock(GroupFilter(filter))))
    val grouped = free.filterTo(mutableSetOf()) { state.projectedState.cantBlock(it.id) }
    driver.replaceState(before)
    check(grouped == free.filterTo(mutableSetOf()) { it in direct }) {
        "As the group of a static ability, $filter is $grouped instead of $direct"
    }
}

private fun Game.spellCostsAgree(filter: GameObjectFilter, by: Seat, direct: Set<Obj>) {
    val before = state
    fun costs() = by.hand.filterNot { state.getEntity(it.id)!!.get<CardComponent>()!!.typeLine.isLand }.associateWith {
        driver.services.costCalculator.calculateEffectiveCost(state, driver.services.cardRegistry.requireCard(it.name!!), by.id, spellId = it.id)
    }
    val normally = costs()
    by.controls(static(ModifySpellCost(SpellCostTarget.YouCast(filter), CostModification.IncreaseGeneric(1))))
    costs().forEach { (spell, cost) ->
        check((cost != normally[spell]) == spell in direct) { "\"$filter spells cost {1} more\" is wrong about ${spell.name}" }
    }
    driver.replaceState(before)
}

private fun Game.departuresAndArrivalsAgree(filter: GameObjectFilter, by: Seat, direct: Set<Obj>) {
    val before = state
    val answerable = mutableSetOf<Obj>()
    for (permanent in battlefield) {
        val left = driver.services.zones.moveToZone(before, permanent.id, Zone.GRAVEYARD)
        val lastKnown = left.events.filterIsInstance<ZoneChangeEvent>().firstOrNull()?.lastKnown ?: continue
        val answer = driver.services.predicateEvaluator.matchesSnapshotOrNull(
            left.state, lastKnown, filter, PredicateContext(controllerId = by.id), Zone.BATTLEFIELD,
        )
        if (answer != null) answerable += permanent
        check(answer != null || filter.statePredicates.isEmpty() || notRememberedAfterLeaving.any { it in filter.toString() }) {
            "Once ${permanent.name} has left, nobody knows whether it was $filter"
        }
        check(answer == null || answer == permanent in direct) {
            "Once ${permanent.name} has left, whether it was $filter reads $answer"
        }
    }
    val watcher = by.controls(enchantment {
        countsEach(Triggers.a(filter).leaves())
        countsEach(Triggers.a(filter).enters())
    })
    val watched = state
    fun triggersOn(state: GameState, events: List<GameEvent>) =
        driver.services.triggerDetector.detectTriggers(state, events).any { it.sourceId == watcher.id }
    for (permanent in battlefield - watcher) {
        val left = driver.services.zones.moveToZone(watched, permanent.id, Zone.GRAVEYARD)
        check(permanent !in answerable || triggersOn(left.state, left.events) == permanent in direct) {
            "\"Whenever $filter leaves the battlefield\" is wrong about ${permanent.name}"
        }
        val entered = ZoneChangeEvent(permanent.id, permanent.name.orEmpty(), Zone.HAND, Zone.BATTLEFIELD, permanent.owner.id)
        check(triggersOn(watched, listOf(entered)) == permanent in direct) {
            "\"Whenever $filter enters\" is wrong about ${permanent.name}"
        }
    }
    driver.replaceState(before)
}

/** Words no static ability uses to pick its group: they are only read directly. */
/**
 * Words that compare a permanent with others, or with whoever asks. Its last-known information
 * doesn't settle them, so they aren't asked of a permanent that left.
 */
private val notRememberedAfterLeaving = listOf(
    "Greatest", "Least", "IsAttackingAlone", "IsAttackingAnOpponent", "IsAttackingPlayer(", "IsAttackingABattle", "IsAttackingYouOrYourPlaneswalkers",
    "AttackedYouThisTurn", "BlockedOrWasBlockedSinceLastUpkeep", "BlockPaired", "ControllerMeets", "HasAttached", "AttachedTo(",
    "AttachedToCardType", "IsProtectedBy", "IsPaired", "underYourControl=true", "ReceivedCounterThisTurn", "ControlledContinuouslySince",
    "HasManaAbility", "HasActivatedAbilities",
)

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
