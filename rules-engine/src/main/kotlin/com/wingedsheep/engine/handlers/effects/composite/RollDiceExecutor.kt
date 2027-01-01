package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.AttractionService
import com.wingedsheep.engine.handlers.effects.DiceRollModifiers
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.variants.VariantDeckService
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.LifePaymentPurpose
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.StoredDiceComponent
import com.wingedsheep.engine.state.components.battlefield.StoredDie
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.DieAdjustment
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.effects.RollDiceEffect
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * A roll is one instruction. Choose ignored dice and rerolls before applying adjustments
 * (CR 706.2b, 706.6). Only the final results reach observers, stored slots and visit abilities.
 */
class RollDiceExecutor(
    private val amounts: DynamicAmountEvaluator,
    private val cards: CardRegistry,
) : EffectExecutor<RollDiceEffect> {
    override val effectType = RollDiceEffect::class

    internal fun rollPlanarAction(state: GameState, context: EffectContext): EffectResult =
        start(state, RollDiceEffect(planar = true), context, planarAction = true)

    override fun execute(state: GameState, effect: RollDiceEffect, context: EffectContext): EffectResult =
        start(state, effect, context, planarAction = false)

    internal fun rollActivationCost(state: GameState, context: EffectContext, sides: Int, stackId: EntityId): EffectResult =
        start(state, RollDiceEffect(sides = sides), context, planarAction = false, activationOnStack = stackId)

    private fun start(
        state: GameState, effect: RollDiceEffect, context: EffectContext, planarAction: Boolean,
        activationOnStack: EntityId? = null,
    ): EffectResult {
        if (effect.planar && state.variants?.let { it.planes.isNotEmpty() || it.planarDeck.isNotEmpty() } != true) {
            return EffectResult.success(state)
        }
        val count = amounts.evaluate(state, effect.count, context).coerceAtLeast(0)
        val groups = context.resolvePlayerTargets(effect.player, state).map { RollGroup(it, count, effect.sides) }
        val stored = if (effect.storeOnSource || effect.rerollStored) context.sourceId?.let { id ->
            state.getEntity(id)?.get<StoredDiceComponent>()?.takeIf { state.isCurrentObject(it.source) }?.results
        }.orEmpty() else emptyList()
        if (effect.rerollStored && (stored.isEmpty() || !canStore(state, context))) return EffectResult.success(state)
        return run(state, DiceRollContinuation(
            effect, context, groups, amounts.evaluate(state, effect.modifier, context), planarAction, activationOnStack,
            step = if (effect.rerollStored) DiceStep.STORED else DiceStep.DRAW, stored = stored
        ))
    }

    private fun canStore(state: GameState, context: EffectContext): Boolean =
        context.sourceId in state.getBattlefield() && !context.sourceReferenceLost &&
            context.objectReferences.isCurrent(context.objectReferences.source, state)

    private fun run(initial: GameState, start: DiceRollContinuation): EffectResult {
        var state = initial
        var cursor = start
        val events = mutableListOf<GameEvent>()
        while (cursor.groups.isNotEmpty()) {
            val frame = cursor
            val effect = frame.effect
            val group = frame.groups.first()
            val player = group.player
            val source = frame.context.sourceId
            fun publicName(id: EntityId): String? {
                val entity = state.getEntity(id) ?: return null
                return if (entity.has<FaceDownComponent>()) "Face-down permanent" else entity.get<CardComponent>()?.name
            }
            val name = source?.let(::publicName)
            val kept = frame.dice.indices.filterNot { frame.dice[it].ignored }
            fun label(i: Int): String {
                val face = if (!effect.planar) frame.dice[i].result.toString() else when (frame.dice[i].natural) {
                    1 -> "Planeswalk"
                    2 -> "Chaos"
                    else -> "Blank"
                }
                return "#${i + 1} ($face)"
            }
            fun ask(prompt: String, options: List<DieChoice>, decider: EntityId = player): EffectResult {
                val result = state.suspendForDecision({ id ->
                    ChooseOptionDecision(id, decider, prompt, DecisionContext(
                        sourceId = source, sourceName = name, phase = DecisionPhase.RESOLUTION
                    ), options.map { it.label })
                }, frame.copy(choices = options))
                return EffectResult.from(result).copy(events = events + result.events)
            }
            when (frame.step) {
                DiceStep.STORED -> return ask("Choose stored dice to reroll", buildList {
                    add(DieChoice(if (frame.selected.isEmpty()) "Keep all results" else "Reroll selected dice"))
                    frame.stored.forEachIndexed { i, die ->
                        val label = if (i in frame.selected) "Deselect" else "Select"
                        add(DieChoice("$label #${i + 1} (d${die.sides} showing ${die.value})", die = i))
                    }
                })
                DiceStep.DRAW -> {
                    if (group.count == 0) {
                        cursor = frame.copy(groups = frame.groups.drop(1))
                        continue
                    }
                    // The engine has installed the entrant so Self can be set during OnEnterRun.
                    // Its own replacement and those of simultaneously entering permanents are not live yet.
                    val entering = if (frame.context.withinReplacedEvent)
                        frame.context.simultaneousEntrants + setOfNotNull(source) else emptySet()
                    val modifiers = DiceRollModifiers.gather(state, cards, player, group.sides, effect.planar, entering)
                    state = modifiers.state
                    cursor = frame.copy(
                        step = DiceStep.ORDER, changes = modifiers.changes,
                        unordered = modifiers.ignoring + List(modifiers.lowest) { null }
                    )
                }
                DiceStep.ORDER -> {
                    // Competing replacements wrap the roll (CR 616.1). Order their ignore
                    // instructions before rolling, from innermost to outermost.
                    val distinct = frame.unordered.distinct()
                    if (distinct.size > 1) {
                        return ask("Which extra die instruction should resolve next after rolling?", distinct.map { chooser ->
                            val title = when (chooser) {
                                null -> "Ignore the lowest roll"
                                player -> "You choose a roll to ignore"
                                else -> {
                                    val who = state.getEntity(chooser)?.get<PlayerComponent>()?.name ?: "Another player"
                                    "$who chooses a roll to ignore"
                                }
                            }
                            DieChoice(title, change = frame.unordered.indexOf(chooser))
                        })
                    }
                    val extra = frame.ignoring + frame.unordered
                    val dice = List(group.count + extra.size) {
                        val (face, next) = state.nextRandom { nextInt(group.sides) }
                        state = next
                        RolledDie(face + 1, face + 1 + frame.modifier)
                    }
                    val printed = if (effect.keepHighestOnly) group.count - 1 else effect.ignoreLowest
                    cursor = frame.copy(
                        step = DiceStep.IGNORE, unordered = emptyList(), dice = dice,
                        ignoring = extra + List(printed.coerceIn(0, group.count)) { null }
                    )
                }
                DiceStep.IGNORE -> {
                    if (frame.ignoring.isEmpty() || kept.isEmpty()) {
                        cursor = frame.copy(step = DiceStep.REROLL, ignoring = emptyList())
                        continue
                    }
                    val chooser = frame.ignoring.first()
                    if (chooser != null) {
                        return ask("Choose a roll to ignore", kept.map { DieChoice("Ignore ${label(it)}", it) }, chooser)
                    }
                    // Ignore the forced portion in one pass. Choosing between tied dice (CR 706.6)
                    // matters only when another kept die lies between them: it changes the order
                    // of the kept results. Side by side they are interchangeable, so don't ask.
                    val amount = frame.ignoring.takeWhile { it == null }.size.coerceAtMost(kept.size)
                    val cutoff = kept.map { frame.dice[it].natural }.sorted()[amount - 1]
                    val tied = kept.filter { frame.dice[it].natural == cutoff }
                    val below = kept.filter { frame.dice[it].natural < cutoff }
                    val rest = kept - below.toSet()
                    val first = rest.indexOf(tied.first())
                    val interchangeable = rest.subList(first, first + tied.size) == tied
                    val forced = if (interchangeable) below + tied.takeLast(amount - below.size) else below
                    if (forced.isEmpty()) {
                        return ask("Choose a lowest roll to ignore", tied.map { DieChoice("Ignore ${label(it)}", it) })
                    }
                    val dice = frame.dice.toMutableList()
                    for (i in forced) dice[i] = dice[i].copy(ignored = true)
                    cursor = frame.copy(dice = dice, ignoring = frame.ignoring.drop(forced.size))
                }
                DiceStep.REROLL, DiceStep.ADJUST -> {
                    val reroll = frame.step == DiceStep.REROLL
                    val options = mutableListOf<DieChoice>()
                    val confirm = if (frame.selected.isEmpty()) {
                        if (reroll) "Keep rolls" else "Keep results"
                    } else "Pay and reroll selected dice"
                    options += DieChoice(confirm)
                    for ((index, change) in frame.changes.withIndex()) {
                        if (reroll != (change.ability.adjustment == DieAdjustment.REROLL)) continue
                        if (frame.reroller != null && frame.reroller != index) continue
                        if (!canPay(state, player, change)) continue
                        val title = publicName(change.source) ?: "Ability"
                        val cost = change.ability.cost?.let { " (${it.description})" }.orEmpty()
                        for (i in kept) {
                            if (i in change.used) continue
                            val die = label(i)
                            fun add(text: String, delta: Int = 0) {
                                options += DieChoice("$title$cost — $text", i, index, delta)
                            }
                            when (change.ability.adjustment) {
                                DieAdjustment.REROLL -> add(if (i in frame.selected) "Deselect $die" else "Reroll $die")
                                DieAdjustment.SHIFT -> if (effect.planar) add("Pay anyway (no numerical result)")
                                    else {
                                        add("$die +1", 1)
                                        add("$die −1", -1)
                                    }
                                DieAdjustment.EXCHANGE -> {
                                    val projected = state.projectedState
                                    projected.getBasePower(change.source)?.let { add("Exchange $die with base power $it", 1) }
                                    projected.getBaseToughness(change.source)?.let { add("Exchange $die with base toughness $it", -1) }
                                }
                            }
                        }
                    }
                    if (options.size > 1) return ask(
                        (if (reroll) "Choose dice to reroll" else "Adjust results") +
                            " — " + kept.joinToString { label(it) }, options
                    )
                    cursor = frame.copy(step = if (reroll) DiceStep.ADJUST else DiceStep.FINISH)
                }
                DiceStep.FINISH -> {
                    if (effect.planar) {
                        val roll = VariantDeckService.resolveRoll(state, player, frame.dice[kept.single()].natural - 1, frame.planarAction)
                        return roll.copy(events = events + roll.events)
                    }
                    val previous = state.dieResultsThisTurn[player].orEmpty()
                    val offset = previous.size + state.planarRollsThisTurn.getOrDefault(player, 0)
                    val values = mutableListOf<Int>()
                    for (die in frame.dice) {
                        val visited = if (!die.ignored && effect.visitAttractions)
                            AttractionService.matching(state, player, die.result) else null
                        events += DieRolledEvent(
                            player, group.sides, die.result, source, name ?: "Ability", ignored = die.ignored,
                            natural = die.natural, ordinalThisTurn = if (die.ignored) 0 else offset + values.size + 1,
                            visitedAttractions = visited
                        )
                        if (die.ignored) continue
                        values += die.result
                        if (visited != null) {
                            state = AttractionService.recordVisit(state, player, visited)
                            events += AttractionService.visitEvents(state, player, visited)
                        }
                        val expired = AttractionService.expireAfterRoll(
                            state, player, die.result, effect.visitAttractions, cards, amounts.predicates)
                        state = expired.state
                        events += expired.events
                    }
                    if (values.isNotEmpty()) state = state.copy(
                        dieResultsThisTurn = state.dieResultsThisTurn + (player to (previous + values))
                    )
                    events += DiceRolledEvent(player, group.sides, values, source)
                    val stored = if (effect.storeOnSource || effect.rerollStored) {
                        val fresh = values.map { StoredDie(group.sides, it) }
                        if (group.replace.isEmpty()) frame.stored + fresh
                        else frame.stored.toMutableList().apply {
                            group.replace.zip(fresh).forEach { (i, die) -> this[i] = die }
                        }
                    } else emptyList()
                    cursor = frame.copy(
                        groups = frame.groups.drop(1), step = DiceStep.DRAW, dice = emptyList(),
                        kept = frame.kept + (player to (frame.kept[player].orEmpty() + values)), stored = stored
                    )
                }
            }
        }
        val effect = cursor.effect
        val values = cursor.kept.values.flatten()
        cursor.activationOnStack?.let { stackId ->
            state = state.updateEntity(stackId) { container ->
                val ability = container.get<ActivatedAbilityOnStackComponent>() ?: return@updateEntity container
                container.with(ability.copy(xValue = values.sum()))
            }
        }
        val counts = effect.resultCounts.mapValues { (_, allowed) -> values.count { it in allowed } }.toMutableMap()
        for ((slot, parity) in effect.parityCounts) counts[slot] = values.count(parity::matches)
        effect.storeDistinctAs?.let { counts[it] = values.distinct().size }
        effect.storeTotalAs?.let { counts[it] = values.sum() }
        effect.storeResultsAs.zip(values).forEach { (slot, value) -> counts[slot] = value }
        val leaders = effect.storeHighestPlayersAs?.let { key ->
            val highest = values.maxOrNull()
            mapOf(key to cursor.kept.filterValues { highest != null && highest in it }.keys.toList())
        }.orEmpty()
        val source = cursor.context.sourceId
        if (cursor.stored.isNotEmpty() && source != null && canStore(state, cursor.context)) {
            val stored = StoredDiceComponent(requireNotNull(state.objectRef(source)), cursor.stored)
            state = state.updateEntity(source) { it.with(stored) }
        }
        return EffectResult(state, events, updatedStoredNumbers = counts, updatedCollections = leaders)
    }

    private fun canPay(state: GameState, player: EntityId, change: DieChange): Boolean {
        val source = change.source
        if (source !in state.getBattlefield() || state.projectedState.hasLostAllAbilities(source)) return false
        if (change.ability.onceEachTurn && state.objectRef(source) in state.usedDieModifiers) return false
        val context = EffectContext(source, player)
        return when (val cost = (change.ability.cost as? AbilityCost.Atom)?.atom) {
            null -> true
            is CostAtom.Mana -> canAutoPayManaCost(state, player, cost.cost, cards, predicateEvaluator = amounts.predicates)
            is CostAtom.PayLife -> state.canPayLife(player, amounts.evaluate(state, cost.amount, context), LifePaymentPurpose.OTHER)
            is CostAtom.RemoveCounters -> (state.getEntity(source)?.get<CountersComponent>()
                ?.getCount(requireNotNull(cost.counterType)) ?: 0) >= amounts.evaluate(state, cost.count, context)
            else -> false
        }
    }

    internal fun resume(
        state: GameState,
        frame: DiceRollContinuation,
        choice: DieChoice,
        execute: (GameState, Effect, EffectContext) -> EffectResult,
    ): EffectResult {
        val i = choice.die
        val player = frame.groups.first().player
        val next = frame.copy(choices = emptyList())
        val selected = if (i == null) frame.selected else if (i in frame.selected) frame.selected - i else frame.selected + i
        if (frame.step == DiceStep.STORED) {
            if (i != null) return run(state, next.copy(selected = selected))
            val groups = selected.sorted().groupBy { frame.stored[it].sides }.map { (sides, indexes) ->
                RollGroup(player, indexes.size, sides, indexes)
            }
            return run(state, next.copy(groups = groups, step = DiceStep.DRAW, selected = emptySet()))
        }
        if (frame.step == DiceStep.ORDER) {
            val remaining = frame.unordered.toMutableList()
            val chooser = remaining.removeAt(requireNotNull(choice.change))
            return run(state, next.copy(unordered = remaining, ignoring = frame.ignoring + chooser))
        }
        val dice = frame.dice.toMutableList()
        if (frame.step == DiceStep.IGNORE && i != null) {
            dice[i] = dice[i].copy(ignored = true)
            return run(state, next.copy(dice = dice, ignoring = frame.ignoring.drop(1)))
        }
        val reroll = frame.step == DiceStep.REROLL
        if (reroll && i != null && dice.count { !it.ignored } > 1) {
            return run(state, next.copy(selected = selected, reroller = choice.change.takeIf { selected.isNotEmpty() }))
        }
        val index = choice.change ?: frame.reroller
            ?: return run(state, next.copy(step = if (reroll) DiceStep.ADJUST else DiceStep.FINISH))
        val change = frame.changes[index]
        val source = change.source
        val context = EffectContext(source, player)
        if (!canPay(state, player, change)) return EffectResult.error(state, "Cannot pay to modify this roll")
        val paid = when (val cost = (change.ability.cost as? AbilityCost.Atom)?.atom) {
            is CostAtom.Mana -> payManaCostFromPool(state, player, cost.cost, cards, amounts.predicates, execute)
            is CostAtom.PayLife -> execute(state, Effects.PayLife(amounts.evaluate(state, cost.amount, context)), context)
            is CostAtom.RemoveCounters -> execute(
                state, Effects.RemoveCounters(requireNotNull(cost.counterType), cost.count, com.wingedsheep.sdk.scripting.targets.EffectTarget.Self), context
            )
            else -> EffectResult.success(state)
        }
        if (paid.outcome !is Outcome.Done) return paid
        var current = paid.state
        val events = paid.events.toMutableList()
        if (change.ability.onceEachTurn) {
            current = current.copy(usedDieModifiers = current.usedDieModifiers + requireNotNull(state.objectRef(source)))
        }
        when (change.ability.adjustment) {
            DieAdjustment.REROLL -> for (die in selected.sorted()) {
                val (face, after) = current.nextRandom { nextInt(frame.groups.first().sides) }
                current = after
                dice[die] = RolledDie(face + 1, face + 1 + frame.modifier)
            }
            DieAdjustment.SHIFT -> {
                val die = requireNotNull(i)
                dice[die] = dice[die].copy(result = dice[die].result + choice.delta)
            }
            DieAdjustment.EXCHANGE -> {
                val die = requireNotNull(i)
                val power = choice.delta > 0
                val old = if (power) state.projectedState.getBasePower(source) else state.projectedState.getBaseToughness(source)
                val rolled = DynamicAmount.Fixed(dice[die].result)
                val set = if (power) Effects.SetBasePower(power = rolled) else Effects.SetBaseToughness(toughness = rolled)
                val exchange = execute(current, set, context)
                if (exchange.outcome !is Outcome.Done) return exchange
                current = exchange.state
                events += exchange.events
                dice[die] = dice[die].copy(result = requireNotNull(old))
            }
        }
        val changes = frame.changes.toMutableList()
        if (change.ability.adjustment == DieAdjustment.SHIFT && !change.ability.onceEachTurn) {
            changes[index] = change.copy(used = change.used + requireNotNull(i))
        } else changes.removeAt(index)
        val result = run(current, next.copy(dice = dice, changes = changes, selected = emptySet(), reroller = null))
        return result.copy(events = events + result.events)
    }
}
