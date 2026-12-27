package com.wingedsheep.engine.handlers.effects.damage

import com.wingedsheep.engine.mechanics.targeting.ControllerProtection
import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.handlers.CapturedObjectBinding
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.AbsorbInstances
import com.wingedsheep.engine.mechanics.FaceUpInstead
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.targeting.*
import com.wingedsheep.engine.event.GrantedReplacementEffect
import com.wingedsheep.engine.replacement.ActiveReplacements
import com.wingedsheep.engine.replacement.PendingReplacementRider
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.engine.state.components.battlefield.*
import com.wingedsheep.engine.state.components.identity.*
import com.wingedsheep.engine.state.components.player.DamageBonusComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import kotlinx.serialization.Serializable

/**
 * The replacement/prevention boundary shared by combat and effect damage. Re-evaluates every
 * remaining replacement after each application and lets the affected player choose the next one.
 * A question returns the original transaction state: no shields, counters, cards, life or damage
 * have been committed. Answers replay the pure transaction until all its damage can be committed.
 */
object DamageReplacementChain {
    @Serializable
    data class Instance(
        val sourceId: EntityId?, val targetId: EntityId, val amount: Int,
        val isCombatDamage: Boolean = false, val cantBePrevented: Boolean = false,
        val sourceRef: ObjectRef? = null,
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val sourceSnapshot: EntitySnapshot? = null,
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val cantBeRedirected: Boolean = false
    )
    sealed interface Result {
        data class Ask(val state: GameState, val question: (String) -> PendingDecision,
                       val choiceKey: String, val optionKeys: List<String>,
                       val numberMax: Int? = null, val numberPrefix: String? = null, val numberMin: Int = 0,
                       val events: List<GameEvent> = emptyList()) : Result
        data class Done(val state: GameState, val instances: List<Instance>, val events: List<GameEvent>,
                        val lifeGains: Map<PreventionGain, Int>) : Result
    }
    /** Who gains life for the damage a prevention effect prevented, and who controls that effect. */
    data class PreventionGain(val playerId: EntityId, val causeControllerId: EntityId)
    fun record(state: GameState, choiceKey: String, option: String): GameState {
        val index = choiceKey.toInt()
        require(index == state.damageReplacementChoices.size)
        return state.copy(damageReplacementChoices = state.damageReplacementChoices + option)
    }
    /**
     * Resolve and apply one effect's complete simultaneous damage instruction. [causeControllerId] is
     * the controller of the spell or ability dealing it, which also causes lifelink's gain (CR 120.3f
     * makes that a result of the damage); null when none does.
     */
    fun deal(
        zones: ZoneTransitionService, state: GameState, instances: List<Instance>, causeControllerId: EntityId?,
        effect: com.wingedsheep.sdk.scripting.effects.Effect? = null,
        context: EffectContext? = null, excessToController: Boolean = false
    ): EffectResult {
        // Determine excess from the announced amount before replacement/prevention effects.
        // The creature and its controller then receive their shares simultaneously.
        val announced = if (!excessToController) instances else instances.flatMap { damage ->
            val projected = state.projectedState
            val controller = projected.getController(damage.targetId)
            if (!projected.isCreature(damage.targetId) || controller == null) listOf(damage)
            else {
                val deathtouch = damage.sourceId?.let { DamageUtils.sourceHasDeathtouch(zones.cardRegistry, state, projected, it, sourceSnapshot = damage.sourceSnapshot) } == true
                val marked = state.getEntity(damage.targetId)?.get<DamageComponent>()?.amount ?: 0
                val lethal = if (deathtouch) 1 else (projected.lethalDamageThreshold(damage.targetId) - marked).coerceAtLeast(0)
                val retained = minOf(damage.amount, lethal)
                listOf(damage.copy(amount = retained), damage.copy(targetId = controller, amount = damage.amount - retained))
            }
        }
        return when (val result = resolve(zones, state, announced, inBatch = announced.size > 1)) {
            is Result.Ask -> {
                val paused = EffectResult.from(result.state.suspendForDecision(result.question,
                    DamageReplacementContinuation(result.choiceKey, result.optionKeys, instances, effect, context, excessToController, result.numberMax, result.numberPrefix, result.numberMin, causeControllerId)))
                paused.copy(events = result.events + paused.events)
            }
            is Result.Done -> {
                var working = result.state
                val events = result.events.toMutableList()
                // One damage event is simultaneous: Phyrexian Unlife's gate is read once, before any of it.
                val damagedAsThoughInfect = working.turnOrder.filterTo(HashSet()) {
                    DamageUtils.playerDealtDamageAsThoughInfect(working, it, zones.predicateEvaluator)
                }
                val lifeBefore = SimultaneousDamage.lifeTotals(working)
                val ridersBefore = working.pendingReplacementRiders.size
                val dealtFrom = events.size
                // Read before any of the damage, like the rest of its sources' characteristics.
                val lifelinkGains = DamageUtils.lifelinkGains(zones.cardRegistry, working, result.instances)
                for (damage in result.instances) {
                    val dealt = DamageUtils.applyReplacedDamage(zones, working, damage.targetId, damage.amount, damage.sourceId,
                        damage.cantBePrevented, damage.isCombatDamage, false, damage.sourceRef, sourceSnapshot = damage.sourceSnapshot,
                        damagedAsThoughInfect = damagedAsThoughInfect)
                    working = dealt.state
                    events += dealt.events
                }
                working = SimultaneousDamage.undoReplacedLifeReductions(working, lifeBefore, ridersBefore, events, dealtFrom)
                SimultaneousDamage.markOneInstruction(events, dealtFrom)
                SimultaneousDamage.coalesceCounterRemovals(events)
                val gains = lifelinkGains.map { (controller, amount) -> Triple(controller, amount, causeControllerId) } +
                    result.lifeGains.map { (gain, amount) -> Triple(gain.playerId, amount, gain.causeControllerId) }
                for ((controller, amount, cause) in gains) {
                    val (gained, event) = DamageUtils.gainLife(working, controller, amount, cause, predicateEvaluator = zones.predicateEvaluator)
                    working = gained; event?.let(events::add)
                }
                EffectResult.success(working, events)
            }
        }
    }

    private data class Pending(val damage: Instance, val applied: Set<String> = emptySet())
    private data class Step(val state: GameState, val damage: List<Instance>, val events: List<GameEvent> = emptyList(),
                            val gains: Map<PreventionGain, Int> = emptyMap())
    /** With [once], the resource gets one opportunity per event (CR 614.5) and never sees damage redirected later. */
    private data class Allocation(val key: String, val capacity: Int, val verb: String, val once: Boolean = false,
                                  val apply: (GameState, Int) -> Step)
    private data class Batch(val key: String, val apply: (List<Instance>) -> BatchStep)
    private data class BatchStep(val step: Step, val outputs: List<List<Instance>>)
    /**
     * One replacement that could apply to a pending damage instance. With [optionalController] it is a
     * "you may" — that player is asked yes/no before it applies, the buttons reading [optionalYes] /
     * [optionalNo]; declining leaves the instance as it was and marks this replacement applied.
     */
    private data class Candidate(val key: String, val label: String, val host: EntityId? = null,
                                 val commute: String? = null, val optionalController: EntityId? = null,
                                 val allocation: Allocation? = null, val batch: Batch? = null,
                                 val optionalYes: String = "Redirect it", val optionalNo: String = "Let it through",
                                 val apply: () -> Step)

    fun resolve(zones: ZoneTransitionService, state: GameState, instances: List<Instance>, inBatch: Boolean = false): Result {
        @Suppress("NAME_SHADOWING")
        val state = DamageReplacementReveals.begin(state)
        var working = state
        val activeIndex = state.turnOrder.indexOf(state.activePlayerId).coerceAtLeast(0)
        val apnap = state.turnOrder.drop(activeIndex) + state.turnOrder.take(activeIndex)
        val pending = ArrayDeque(instances.filter { it.amount > 0 }.sortedBy {
            val player = if (it.targetId in state.turnOrder) it.targetId else state.projectedState.getController(it.targetId)
            apnap.indexOf(player).let { index -> if (index < 0) Int.MAX_VALUE else index }
        }.map(::Pending))
        val final = mutableListOf<Pending>()
        val candidateCache = java.util.IdentityHashMap<Pending, List<Candidate>>()
        val events = mutableListOf<GameEvent>()
        val gains = linkedMapOf<PreventionGain, Int>()
        var matchingState = state
        val batchShieldTargets = mutableSetOf<EntityId>()
        val batchRedirects = mutableSetOf<EntityId>()
        val spentAllocations = mutableSetOf<String>()
        var choiceIndex = 0
        fun publish(ask: Result.Ask): Result.Ask {
            val (publicState, revealed) = DamageReplacementReveals.pause(state, working, events)
            return ask.copy(state = publicState, events = revealed)
        }
        fun ask(damage: Instance, options: List<Candidate>, decider: EntityId, prompt: String): Result.Ask {
            val sourceName = sourceName(working, damage)
            val targetName = if (damage.targetId == decider) "you" else name(working, damage.targetId)
            return publish(Result.Ask(state, { id -> ChooseOptionDecision(
                id = id, playerId = decider,
                prompt = "$sourceName would deal ${damage.amount} damage to $targetName. $prompt",
                context = DecisionContext(sourceId = options.firstOrNull()?.host, phase = DecisionPhase.RESOLUTION),
                options = options.map { it.label }
            ) }, choiceIndex.toString(), options.map { it.key }))
        }
        while (pending.isNotEmpty()) {
            if (pending.first().damage.amount <= 0) { pending.removeFirst(); continue }
            fun decider(incoming: Instance): EntityId =
                if (incoming.targetId in working.turnOrder) incoming.targetId
                else working.projectedState.getController(incoming.targetId)
                    ?: working.getEntity(incoming.targetId)?.get<OwnerComponent>()?.playerId ?: working.activePlayerId!!
            fun available(item: Pending): List<Candidate> = candidateCache.getOrPut(item) {
                if (item.damage.amount <= 0) emptyList() else candidates(zones, working, item.damage, inBatch, batchShieldTargets, batchRedirects,
                    { pending.asSequence().filter { it !== item }.map { it.damage } }, matchingState)
                    .filter { identity(it.key) !in item.applied && it.allocation?.key !in spentAllocations }
            }
            val first = pending.first()
            val firstChoices = available(first)
            // No replacement can affect this instance until a reveal changes the matching state.
            // In ordinary combat this avoids scanning all the other assignments for every source.
            if (firstChoices.isEmpty()) { final += pending.removeFirst(); continue }
            // Shared resources and noncommuting replacements may span simultaneous sources.
            // Let the affected player choose across them before committing any one source.
            val samePlayer = pending.withIndex().filter { decider(it.value.damage) == decider(first.damage) }
            val allChoices = if (samePlayer.size > 1) samePlayer.map { it.index to available(it.value) } else emptyList()
            val sharedResource = allChoices.flatMap { (_, options) -> options.mapNotNull { it.allocation?.key ?: it.batch?.key } }
                .groupingBy { it }.eachCount().any { it.value > 1 }
            val sharedNoncommuting = allChoices.flatMap { (_, options) ->
                options.filter { it.commute == null }.map { it.key }
            }.groupingBy { it }.eachCount().any { it.value > 1 } &&
                allChoices.flatMap { it.second }.map { it.key }.distinct().size > 1
            val sharedShield = sharedResource || sharedNoncommuting
            val actions = if (sharedShield) {
                val seenShields = mutableSetOf<String>()
                allChoices.flatMap { (index, options) -> options.mapNotNull { option ->
                    val batchKey = option.allocation?.key ?: option.batch?.key
                    if (batchKey != null && !seenShields.add(batchKey)) null else index to option
                } }
            } else firstChoices.map { 0 to it }
            if (actions.isEmpty()) { final += pending.removeFirst(); continue }
            val settled = if (sharedShield) settledPool(actions, allChoices.map { it.second }) { available(pending[it]) } else null
            val picked = if (settled != null) settled else if (actions.size == 1 || !sharedShield && actions.first().second.commute != null &&
                actions.all { commutes(it.second.commute, actions.first().second.commute) }) actions.first() else {
                val options = actions.map { (index, option) ->
                    if (!sharedShield) option else {
                        val incoming = pending[index].damage
                        val source = sourceName(working, incoming)
                        val recipient = if (incoming.targetId == decider(incoming)) "you" else name(working, incoming.targetId)
                        option.copy(key = "instance:$index:${option.key}", label = if (option.allocation != null || option.batch != null)
                            option.label else "${option.label} — $source's ${incoming.amount} damage to $recipient")
                    }
                }
                val answer = state.damageReplacementChoices.getOrNull(choiceIndex)
                    ?: return ask(first.damage, options, decider(first.damage), "Choose which damage replacement applies next")
                choiceIndex++
                val index = options.indexOfFirst { it.key == answer }
                require(index >= 0) { "The recorded damage replacement is no longer applicable" }
                actions[index]
            }
            val current = pending.removeAt(picked.first)
            val damage = current.damage
            val selected = picked.second
            val eventStart = events.size
            if (selected.batch != null) {
                val whole = listOf(current) + pending.toList()
                val eligible = whole.indices.filter { index ->
                    whole[index].damage.amount > 0 && available(whole[index]).any { it.batch?.key == selected.batch.key }
                }
                val applied = selected.batch.apply(eligible.map { whole[it].damage })
                working = applied.step.state; events += applied.step.events
                applied.step.gains.forEach { (gain, amount) -> gains.merge(gain, amount, Int::plus) }
                val transformed = eligible.zip(applied.outputs).toMap()
                pending.clear()
                for ((index, item) in whole.withIndex()) {
                    val outputs = transformed[index]
                    if (outputs == null) pending.addLast(item) else outputs.forEach {
                        pending.addLast(Pending(it, item.applied + selected.key))
                    }
                }
            } else if (selected.allocation != null) {
                // Allocate a shared finite resource against the whole current event before any
                // other replacement can alter its capacities. Each recipient chooses its sources.
                val resource = selected.allocation
                val batch = listOf(current) + pending.toList()
                val declined = mutableMapOf<Int, String>()
                val eligible = batch.indices.mapNotNull { i ->
                    val item = batch[i]
                    if (item.damage.amount <= 0) null else {
                        val candidate = available(item).firstOrNull { it.allocation?.key == resource.key }
                        if (candidate?.optionalController != null) {
                            val yes = "${candidate.key}:consent:$i:yes"
                            val no = "${candidate.key}:consent:$i:no"
                            val answer = state.damageReplacementChoices.getOrNull(choiceIndex)
                            if (answer == null) return publish(Result.Ask(state, { id -> YesNoDecision(
                                id = id, playerId = candidate.optionalController,
                                prompt = "${sourceName(working, item.damage)} would deal ${item.damage.amount} damage to ${name(working, item.damage.targetId)}. ${candidate.label}?",
                                context = DecisionContext(sourceId = candidate.host, phase = DecisionPhase.RESOLUTION),
                                yesText = "Redirect it", noText = "Let it through"
                            ) }, choiceIndex.toString(), listOf(yes, no)))
                            choiceIndex++
                            require(answer == yes || answer == no)
                            if (answer == no) { declined[i] = candidate.key; null } else i to candidate
                        } else candidate?.let { i to it }
                    }
                }.toMap()
                val slots = eligible.keys.toList()
                val division = divide(state, working, selected, resource, batch.map { it.damage }, slots, decider(damage), choiceIndex)
                division.question?.let { return publish(it) }
                val allocations = division.shares
                choiceIndex = division.choiceIndex
                if (resource.once) spentAllocations += resource.key
                pending.clear()
                for ((index, item) in batch.withIndex()) {
                    val allocated = allocations[index]
                    if (allocated == null) {
                        pending.addLast(if (index in declined) item.copy(applied = item.applied + declined.getValue(index)) else item)
                        continue
                    }
                    val candidate = eligible.getValue(index)
                    val result = candidate.allocation!!.apply(working, allocated)
                    working = result.state; events += result.events
                    result.gains.forEach { (gain, amount) -> gains.merge(gain, amount, Int::plus) }
                    result.damage.forEach { pending.addLast(Pending(it, item.applied + candidate.key)) }
                }
            } else if (selected.optionalController != null) {
                val yes = selected.copy(key = selected.key + ":yes", optionalController = null)
                val no = selected.copy(key = selected.key + ":no", label = selected.optionalNo, optionalController = null,
                    apply = { Step(working, listOf(damage)) })
                val answer = state.damageReplacementChoices.getOrNull(choiceIndex)
                if (answer == null) {
                    val asked = selected.optionalController
                    val recipient = when {
                        damage.targetId == asked -> "you"
                        damage.targetId in working.turnOrder -> working.getEntity(damage.targetId)?.get<PlayerComponent>()?.name ?: "that player"
                        else -> name(working, damage.targetId)
                    }
                    return publish(Result.Ask(state, { id -> YesNoDecision(
                        id = id, playerId = asked,
                        prompt = "${sourceName(working, damage)} would deal ${damage.amount} damage to $recipient. ${selected.label}?",
                        context = DecisionContext(sourceId = selected.host, phase = DecisionPhase.RESOLUTION),
                        yesText = selected.optionalYes, noText = selected.optionalNo
                    ) }, choiceIndex.toString(), listOf(yes.key, no.key)))
                }
                choiceIndex++
                val result = if (answer == yes.key) yes.apply() else no.apply()
                working = result.state; events += result.events
                result.gains.forEach { (gain, amount) -> gains.merge(gain, amount, Int::plus) }
                result.damage.asReversed().forEach { pending.addFirst(Pending(it, current.applied + identity(selected.key))) }
            } else {
                val result = selected.apply()
                working = result.state; events += result.events
                result.gains.forEach { (gain, amount) -> gains.merge(gain, amount, Int::plus) }
                result.damage.asReversed().forEach { pending.addFirst(Pending(it, current.applied + identity(selected.key))) }
            }
            val revealed = events.subList(eventStart, events.size).filterIsInstance<TurnFaceUpEvent>()
            if (revealed.isNotEmpty()) {
                matchingState = FaceUpInstead.turnFaceUpAll(matchingState, revealed.map { it.entityId }).first
                // All surviving damage is still one pending event. A newly visible global effect
                // must see earlier instances too, without reapplying their previous replacements.
                final.asReversed().forEach(pending::addFirst)
                final.clear()
            }
            // Candidate closures capture the resource state and amounts for this application.
            candidateCache.clear()
        }
        if (batchRedirects.isNotEmpty()) working = working.copy(floatingEffects = working.floatingEffects.filterNot { it.id in batchRedirects })
        working = ActiveReplacements.purgeSpentOnDamage(working)
        val (finished, finalEvents) = DamageReplacementReveals.finish(working.copy(damageReplacementChoices = emptyList()), events)
        return Result.Done(finished, final.map { it.damage }, finalEvents, gains)
    }

    /**
     * Whether two replacements give the same result in either order, so the player isn't asked:
     * multipliers with multipliers, bonuses with bonuses, and preventions (all or a fixed amount)
     * with each other.
     */
    private fun commutes(a: String?, b: String?): Boolean =
        a != null && b != null && (a == b || a in PREVENTIONS && b in PREVENTIONS)

    /**
     * Whether a pooled prevention can apply next without asking, given everything that applies to
     * each instance it covers. Against a fixed prevention on just one of several recipients the
     * order does matter: the pool may be wasted on damage the other would have prevented.
     */
    private fun orderIsIrrelevant(covered: List<List<Candidate>>): Boolean =
        covered.all { it.size == 1 } || covered.size == 1 && covered.single().all { it.commute in PREVENTIONS } ||
            covered.all { options -> options.all { it.commute == PREVENT_POOLED } } ||
            covered.all { options -> options.any { it.commute == PREVENT_ALL } &&
                options.all { it.commute == PREVENT_POOLED || it.commute in PREVENTIONS } }

    /**
     * The pooled prevention that can apply next without asking, if any. It touches only one source's
     * damage, so several sources don't make its order a choice unless something else applies to the
     * same damage. Damage prevented in full anyway goes first and needs no division.
     */
    private fun settledPool(
        actions: List<Pair<Int, Candidate>>, choices: List<List<Candidate>>, available: (Int) -> List<Candidate>
    ): Pair<Int, Candidate>? {
        val pool = actions.firstOrNull { (_, option) ->
            option.allocation?.once == true &&
                orderIsIrrelevant(choices.filter { options -> options.any { it.allocation?.key == option.allocation.key } })
        } ?: return null
        val key = pool.second.allocation!!.key
        return actions.firstOrNull { (index, option) ->
            option.commute == PREVENT_ALL && available(index).any { it.allocation?.key == key }
        } ?: pool
    }

    /** The [shares] of an allocation by instance index, or the [question] still open about one of them. */
    private class Division(val question: Result.Ask? = null, val shares: Map<Int, Int> = emptyMap(), val choiceIndex: Int = 0)

    /**
     * Divides [resource] among the instances of [batch] at [slots], replaying the recorded answers
     * from [firstChoice] on. [decider] is asked only where more than one share is possible.
     */
    private fun divide(
        state: GameState, working: GameState, selected: Candidate, resource: Allocation,
        batch: List<Instance>, slots: List<Int>, decider: EntityId, firstChoice: Int
    ): Division {
        var choiceIndex = firstChoice
        val capacity = slots.sumOf { batch[it].amount.toLong() }
        var remaining = minOf(resource.capacity.toLong(), capacity).toInt()
        val shares = mutableMapOf<Int, Int>()
        for ((position, slot) in slots.withIndex()) {
            val incoming = batch[slot]
            val laterCapacity = slots.drop(position + 1).sumOf { batch[it].amount.toLong() }
            val minimum = (remaining.toLong() - laterCapacity).coerceAtLeast(0).toInt()
            val maximum = minOf(remaining, incoming.amount)
            val share = if (minimum == maximum) minimum else {
                val prefix = selected.key + ":allocation:" + slot + ":"
                val answer = state.damageReplacementChoices.getOrNull(choiceIndex)
                if (answer == null) {
                    val left = remaining
                    val recipientName = if (incoming.targetId == decider) "you" else name(working, incoming.targetId)
                    return Division(Result.Ask(state, { id -> ChooseNumberDecision(
                        id = id, playerId = decider,
                        prompt = "${resource.verb} how much of ${sourceName(working, incoming)}'s ${incoming.amount} damage to $recipientName? $left remains to assign.",
                        context = DecisionContext(sourceId = selected.host, phase = DecisionPhase.RESOLUTION),
                        minValue = minimum, maxValue = maximum
                    ) }, choiceIndex.toString(), emptyList(), maximum, prefix, minimum))
                }
                choiceIndex++
                val value = answer.removePrefix(prefix).toInt()
                require(answer.startsWith(prefix) && value in minimum..maximum)
                value
            }
            shares[slot] = share
            remaining -= share
        }
        check(remaining == 0)
        return Division(shares = shares, choiceIndex = choiceIndex)
    }

    private const val PREVENT_ALL = "prevent-all"
    private const val PREVENT_FIXED = "prevent-fixed"
    /** One amount divided among several recipients of a source's damage. */
    private const val PREVENT_POOLED = "prevent-pooled"
    private val PREVENTIONS = setOf(PREVENT_ALL, PREVENT_FIXED)

    private fun identity(key: String): String = key.substringBefore(":amount:")

    private fun name(state: GameState, id: EntityId): String =
        state.getEntity(id)?.get<CardComponent>()?.name?.let { nameVisibleToAll(state, id, it) } ?: "Permanent"

    private fun sourceName(state: GameState, damage: Instance): String =
        if (damage.sourceSnapshot != null) damage.sourceSnapshot.name.takeUnless { damage.sourceSnapshot.wasFaceDown } ?: "A source"
        else damage.sourceId?.let { name(state, it) } ?: "A source"

    /** Only a prevention effect emits this event. A reduction, set amount or redirection does not. */
    private fun preventionEvents(state: GameState, d: Instance, amount: Int): List<GameEvent> =
        if (amount <= 0 || d.targetId !in state.turnOrder) emptyList() else listOf(
            DamagePreventedEvent(
                d.sourceId, d.targetId, amount,
                sourceName = sourceName(state, d), sourceControllerId = sourceController(state, d),
            )
        )

    private fun candidates(zones: ZoneTransitionService, state: GameState, d: Instance, inBatch: Boolean,
                           batchShields: MutableSet<EntityId>, batchRedirects: MutableSet<EntityId>, later: () -> Sequence<Instance>, viewState: GameState): List<Candidate> {
        val out = mutableListOf<Candidate>()
        val projected = viewState.projectedState
        val evaluator = zones.predicateEvaluator
        val disabled = d.cantBePrevented || DamageUtils.isDamagePreventionDisabled(viewState, d.targetId, d.sourceId, d.isCombatDamage, evaluator, sourceSnapshot = d.sourceSnapshot)
        val redirectDisabled = d.cantBeRedirected || state.getEntity(d.targetId)?.has<DamageUnpreventableThisTurnComponent>() == true
        fun matches(pattern: EventPattern.DamageEvent, host: EntityId, controller: EntityId, damage: Instance, hostRef: ObjectRef? = null): Boolean =
            (pattern.damageType == DamageType.Any || (pattern.damageType == DamageType.Combat) == damage.isCombatDamage) &&
                pattern.amount.matches(damage.amount) &&
                DamageUtils.damageSourceMatches(viewState, projected, pattern.source, damage.sourceId, host, controller, damage.targetId, evaluator, sourceSnapshot = damage.sourceSnapshot, hostRef = hostRef) &&
                DamageUtils.damageRecipientMatches(viewState, projected, pattern.recipient, damage.targetId, host, controller, evaluator, hostRef)
        fun matches(pattern: EventPattern.DamageEvent, host: EntityId, controller: EntityId): Boolean = matches(pattern, host, controller, d)
        fun amount(key: String, label: String, host: EntityId?, next: Int, commute: String? = null) {
            out += Candidate(key, label, host, commute = commute) {
                val events = if (commute in PREVENTIONS) preventionEvents(state, d, d.amount - next) else emptyList()
                Step(state, listOf(d.copy(amount = next.coerceAtLeast(0))), events)
            }
        }
        fun prevent(key: String, label: String, host: EntityId?) { if (!disabled) amount(key, label, host, 0, PREVENT_ALL) }

        for (id in listOfNotNull(d.sourceId.takeIf { d.sourceSnapshot == null }, d.targetId).distinct()) {
            if (FaceUpInstead.applies(viewState, id)) out += Candidate("face-up:$id", "Turn face-down permanent face up", id) {
                val turned = FaceUpInstead.turnFaceUp(state, id)
                Step(turned.first, listOf(d), listOfNotNull(turned.second))
            }
        }

        if (projected.hasKeyword(d.targetId, AbilityFlag.PREVENT_ALL_DAMAGE_TO_SELF)) {
            prevent("self-prevention:${d.targetId}", "${name(state, d.targetId)} — prevent all damage", d.targetId)
        }
        if (!disabled && d.sourceId != null) {
            val source = d.sourceId
            val colors = projected.damageColors(d.sourceSnapshot?.colors ?: if (d.sourceSnapshot == null) projected.colorsOf(source) else emptySet())
            val offBattlefield = when {
                d.sourceSnapshot != null -> null
                SourceKindProtection.isSpell(viewState, source) -> viewState.getEntity(source)?.get<CardComponent>()
                else -> DamageUtils.exiledSourceCard(state, source)
            }
            val types = when {
                d.sourceSnapshot != null -> d.sourceSnapshot.typeLine?.cardTypes.orEmpty().map { it.name }
                offBattlefield != null -> offBattlefield.typeLine.cardTypes.map { it.name } + projected.crossZoneGrantedCardTypes(source)
                else -> projected.getTypes(source)
            }
            val color = (d.sourceSnapshot != null || state.getEntity(source)?.get<CardComponent>() != null || colors.isNotEmpty()) && ColorProtection.isProtected(projected, d.targetId, colors)
            val quality = when {
                d.sourceSnapshot != null -> TypeQualityProtection.matchedQuality(
                    projected, d.targetId, d.sourceSnapshot.subtypes, d.sourceSnapshot.supertypes, types
                )
                offBattlefield != null -> TypeQualityProtection.matchedQuality(
                    projected, d.targetId, projected.subtypesOf(viewState, source), offBattlefield.typeLine.supertypes.map { it.name }, types
                )
                else -> TypeQualityProtection.matchedQuality(projected, d.targetId, source)
            } != null
            val type = types.any { projected.hasKeyword(d.targetId, "PROTECTION_FROM_CARDTYPE_${it.uppercase()}") }
            val sourceController = DamageUtils.damageSourceController(state, projected, source, sourceSnapshot = d.sourceSnapshot)
            val fromPlayer = ControllerProtection.matchedQuality(
                state, projected, d.targetId,
                sourceController ?: state.getEntity(source)?.get<CardComponent>()?.ownerId,
            ) != null
            val opponentType = OpponentCardTypeProtection.matchedType(
                state, projected, d.targetId, types, sourceController
            ) != null
            if (color || quality || type || fromPlayer || opponentType || SourceKindProtection.isProtectedFromObject(viewState, d.targetId, source, d.sourceSnapshot) ||
                PlayerProtectionRules.isProtectedFromSource(viewState, d.targetId, source, casterId = null, predicateEvaluator = evaluator, sourceSnapshot = d.sourceSnapshot)) {
                prevent("protection:${d.targetId}", "Protection — prevent all damage", d.targetId)
            }
        }
        val shieldCount = state.getEntity(d.targetId)?.get<CountersComponent>()?.getCount(CounterType.SHIELD) ?: 0
        if (d.targetId !in state.turnOrder && (shieldCount > 0 || inBatch && d.targetId in batchShields)) {
            out += Candidate("shield:${d.targetId}", "Shield counter — prevent damage and remove a shield counter", d.targetId) {
                if (inBatch && d.targetId in batchShields) Step(state, if (disabled) listOf(d) else emptyList())
                else {
                    val shield = applyShieldCounterToDamage(state, d.targetId, disabled)!!
                    if (inBatch) batchShields += d.targetId
                    Step(shield.state, if (disabled) listOf(d) else emptyList(), listOf(shield.event))
                }
            }
        }
        // Absorb N (CR 702.64a): each instance prevents N of this source's damage on its own.
        if (!disabled) AbsorbInstances.of(viewState, projected, d.targetId, zones.cardRegistry).forEachIndexed { index, n ->
            val prevented = minOf(n, d.amount)
            amount("absorb:${d.targetId}:$index", "Absorb $n — prevent $prevented damage", d.targetId, d.amount - prevented, PREVENT_FIXED)
        }
        data class Host(val id: EntityId, val controller: EntityId, val effects: List<ReplacementEffect>, val identity: String,
                        val oneShot: IndexedValue<GrantedReplacementEffect>? = null, val ref: ObjectRef? = null)
        val hosts = (viewState.abilitySources() + viewState.emblemReplacementHolders).mapNotNull { host ->
            val source = viewState.activeReplacementSource(host) ?: return@mapNotNull null
            val controller = projected.getController(host) ?: state.getEntity(host)?.get<ControllerComponent>()?.playerId ?: return@mapNotNull null
            Host(host, controller, source.replacementEffects, "static:$host")
        } + state.grantedReplacementEffects.mapIndexed { index, grant ->
            Host(grant.entityId, grant.controllerId, listOf(grant.replacement), "grant:$index",
                oneShot = IndexedValue(index, grant).takeIf { grant.duration is Duration.NextUse }, ref = grant.holderRef)
        }
        val offeredOneShots = mutableSetOf<GrantedReplacementEffect>()
        for (entry in hosts) {
            val firstOffered = out.size
            val host = entry.id
            val controller = entry.controller
            val hostName = name(state, host)
            for ((index, effect) in entry.effects.withIndex()) {
                val pattern = effect.appliesTo as? EventPattern.DamageEvent ?: continue
                if (!matches(pattern, host, controller, d, entry.ref)) continue
                if (effect is DoubleDamage && effect.betweenChosenPlayers &&
                    !DamageUtils.betweenChosenPlayers(viewState, host, d.sourceId, d.targetId, d.sourceSnapshot)
                ) continue
                val context = EffectContext(sourceId = host, controllerId = controller)
                if (effect.restrictions.any { !evaluator.conditions.evaluate(viewState, it, context) }) continue
                val key = "${entry.identity}:$index"
                when (effect) {
                    is DoubleDamage -> amount(key, "$hostName — ${if (effect.multiplier == 2) "double" else "multiply"} damage (${GameLimits.mulClamped(d.amount, effect.multiplier)})", host, GameLimits.mulClamped(d.amount, effect.multiplier), if (pattern.amount == com.wingedsheep.sdk.scripting.events.AmountFilter.Any) "multiply" else null)
                    is HalveDamage -> amount(key, "$hostName — halve damage (${d.amount / 2})", host, d.amount / 2)
                    is ModifyDamageAmount -> {
                        val bonus = effect.dynamicModifier?.let { evaluator.amounts.evaluate(viewState, it, context, projected) } ?: effect.modifier
                        amount(key, "$hostName — modify damage (${(d.amount + bonus).coerceAtLeast(0)})", host, d.amount + bonus, if (bonus >= 0 && pattern.amount == com.wingedsheep.sdk.scripting.events.AmountFilter.Any) "add" else null)
                    }
                    // Offered at an equal amount too: applying it uses it up before the effects still to come.
                    is SetDamageAmount -> amount(key, "$hostName — deal ${effect.amount} damage instead", host, effect.amount)
                    is SetMinimumDamage -> {
                        val minimum = effect.dynamicMinimum?.let { evaluator.amounts.evaluate(viewState, it, context, projected) } ?: effect.minAmount
                        if (d.amount < minimum) amount(key, "$hostName — raise damage to $minimum", host, minimum)
                    }
                    is PreventDamage -> if (!disabled || effect.onPrevented != null) {
                        val preventN = effect.amount?.let { evaluator.amounts.evaluate(viewState, it, context, projected).coerceAtLeast(0) }
                        val prevented = when {
                            disabled -> 0
                            effect.allBut != null -> (d.amount - effect.allBut!!).coerceAtLeast(0)
                            effect.half -> if (effect.roundUp) (d.amount + 1) / 2 else d.amount / 2
                            preventN == null -> d.amount
                            else -> minOf(d.amount, preventN)
                        }
                        // A "you may prevent" that would prevent nothing isn't worth a question.
                        if (effect.optional && prevented == 0) continue
                        if (effect.pooledPerSource) {
                            val pool = preventN ?: 0
                            if (prevented == 0) continue
                            val divided = later().any { it.sourceId == d.sourceId && it.amount > 0 && matches(pattern, host, controller, it, entry.ref) }
                            out += Candidate(key, "$hostName — prevent ${if (divided) "up to $pool" else prevented.toString()} of ${sourceName(state, d)}'s damage", host,
                                commute = if (divided) PREVENT_POOLED else PREVENT_FIXED,
                                allocation = Allocation("$key:from:${d.sourceId}", pool, "Prevent", once = true) { current, share ->
                                    Step(current, listOf(d.copy(amount = d.amount - share)), preventionEvents(current, d, share))
                                }) { error("Pooled prevention is allocated over the whole damage batch") }
                            continue
                        }
                        out += Candidate(key, "$hostName — prevent $prevented damage", host,
                            commute = if (effect.half || effect.allBut != null || effect.onPrevented != null || effect.optional) null
                                else if (effect.amount == null) PREVENT_ALL else PREVENT_FIXED,
                            optionalController = if (effect.optional) controller else null,
                            optionalYes = "Prevent $prevented", optionalNo = "Don't prevent") {
                            val next = if (effect.onPrevented == null || prevented == 0 && !disabled) state else state.copy(pendingReplacementRiders = state.pendingReplacementRiders +
                                PendingReplacementRider(effect.onPrevented!!, host, controller, d.targetId, amount = prevented, wouldBeAmount = d.amount,
                                    damageSourceId = d.sourceId, damageSourceControllerId = sourceController(state, d), damageSourceSnapshot = d.sourceSnapshot))
                            Step(next, listOf(d.copy(amount = d.amount - prevented)), preventionEvents(state, d, prevented))
                        }
                    }
                    is RedirectDamage -> if (!redirectDisabled && d.sourceId != null &&
                        (effect.condition == null || evaluator.conditions.evaluate(viewState, effect.condition!!, context))) {
                        val target = DamageUtils.resolveRedirectTarget(state, effect.redirectTo, d.sourceId, host, d.targetId)
                        if (target != null && target != d.targetId && (target in state.turnOrder || target in state.getBattlefield())) {
                            out += Candidate(key, "$hostName — redirect to ${name(state, target)}", host) { Step(state, listOf(d.copy(targetId = target))) }
                        }
                    }
                    // "Instead" (CR 614.1a), not prevention: it replaces unpreventable damage too, and
                    // its effect is the rest of the same replacement, run before state-based actions.
                    is ReplaceDamageWith -> if (entry.oneShot == null) {
                        out += Candidate(key, "$hostName — replace ${d.amount} damage instead", host) {
                            Step(oweInstead(state, effect.replacementEffect, host, controller, listOf(d)), emptyList())
                        }
                    } else {
                        // "The next time damage would be dealt" is one event however many sources deal
                        // it at once (CR 510.2), and the effect gets one opportunity in it (CR 614.5).
                        // Of several alike, one takes the whole event, so the others aren't a choice.
                        val grant = entry.oneShot.value
                        if (grant.spent || !offeredOneShots.add(grant)) continue
                        out += Candidate(key, "$hostName — instead of the damage, ${effect.replacementEffect.description.replaceFirstChar { it.lowercase() }}", host,
                            batch = Batch(key) { incoming ->
                                val owed = incoming.groupBy { it.targetId }.values.fold(state) { current, hits ->
                                    oweInstead(current, effect.replacementEffect, host, controller, hits)
                                }
                                BatchStep(Step(owed, emptyList()), incoming.map { emptyList() })
                            }) { error("A one-shot replacement applies to the simultaneous event") }
                    }
                    is PreventDamageByRemovingCounter -> {
                        val present = state.getEntity(d.targetId)?.get<CountersComponent>()?.getCount(effect.counterType) ?: 0
                        if (present > 0 || !effect.requiresCounter) out += Candidate(key, "$hostName — prevent damage and remove counters", host,
                            batch = Batch("$key:${d.targetId}") { incoming ->
                                val damage = incoming.fold(0) { total, item -> GameLimits.addClamped(total, item.amount) }
                                val count = when (effect.removalAmount) {
                                    CounterRemovalAmount.One -> minOf(present, 1)
                                    CounterRemovalAmount.EqualToDamage -> minOf(present, damage)
                                }
                                var next = state
                                val removedEvents = mutableListOf<GameEvent>()
                                if (count > 0) {
                                    next = next.updateEntity(d.targetId) { c -> c.with(c.get<CountersComponent>()!!.withRemoved(effect.counterType, count)) }
                                    removedEvents += CountersRemovedEvent(d.targetId, effect.counterType, count, name(state, d.targetId), remainingCount = present - count, byDamagePrevention = true)
                                }
                                effect.andThen?.let { rider ->
                                    next = next.copy(pendingReplacementRiders = next.pendingReplacementRiders +
                                        PendingReplacementRider(rider, host, controller, d.targetId,
                                            wouldBeAmount = damage, countersRemoved = count))
                                }
                                BatchStep(Step(next, emptyList(), removedEvents), incoming.map { item ->
                                    if (item.cantBePrevented || DamageUtils.isDamagePreventionDisabled(viewState, item.targetId, item.sourceId,
                                            item.isCombatDamage, evaluator, sourceSnapshot = item.sourceSnapshot)) listOf(item) else emptyList()
                                })
                            }) { error("Counter-removal prevention applies to the simultaneous event") }
                    }
                    is PreventDamagePerCounter -> {
                        val present = state.getEntity(d.targetId)?.get<CountersComponent>()?.getCount(effect.counterType) ?: 0
                        if (present > 0) out += Candidate(key, "$hostName — remove counters to prevent damage", host,
                            allocation = Allocation("$key:${d.targetId}", present, "Remove counters for") { current, removed ->
                                val counters = current.getEntity(d.targetId)!!.get<CountersComponent>()!!
                                val next = if (removed == 0) current else current.updateEntity(d.targetId) {
                                    it.with(counters.withRemoved(effect.counterType, removed))
                                }
                                Step(next, listOf(d.copy(amount = if (disabled) d.amount else d.amount - removed)),
                                    if (removed == 0) emptyList() else listOf(CountersRemovedEvent(d.targetId, effect.counterType, removed,
                                        name(current, d.targetId), remainingCount = counters.getCount(effect.counterType) - removed, byDamagePrevention = true)))
                            }) { error("Counter prevention is allocated over the whole damage batch") }
                    }
                    is HealOtherDamage -> if (state.getEntity(d.targetId)?.get<DamageComponent>() != null) {
                        out += Candidate(key, "$hostName — remove damage already marked", host) { Step(DamageUtils.healMarkedDamage(state, d.targetId), listOf(d)) }
                    }
                    else -> {}
                }
            }
            entry.oneShot?.let { (index, _) ->
                for (i in firstOffered until out.size) out[i] = out[i].spending(index)
            }
        }
        floatingCandidates(zones, state, d, disabled, redirectDisabled, inBatch, batchRedirects, out, later, viewState, ::matches)
        val thresholdSensitive = hosts.any { host -> host.effects.any {
            (it.appliesTo as? EventPattern.DamageEvent)?.amount?.let { amount -> amount != com.wingedsheep.sdk.scripting.events.AmountFilter.Any } == true
        } } || state.floatingEffects.any {
            (it.effect.modification as? SerializableModification.AmplifyDamage)?.appliesTo?.amount?.let { amount -> amount != com.wingedsheep.sdk.scripting.events.AmountFilter.Any } == true
        }
        // A minimum ("deals damage equal to … instead") starts applying once preventions take the
        // damage below it, so it can come between two of them.
        val hasFloor = hosts.any { host -> host.effects.any { effect ->
            effect is SetMinimumDamage && (effect.appliesTo as? EventPattern.DamageEvent)?.let { matches(it, host.id, host.controller, d, host.ref) } == true
        } }
        val orderMatters = buildSet {
            if (thresholdSensitive) { add("multiply"); add("add") }
            if (thresholdSensitive || hasFloor) { add(PREVENT_FIXED); add(PREVENT_POOLED) }
        }
        return if (orderMatters.isEmpty()) out else out.map { if (it.commute in orderMatters) it.copy(commute = null) else it }
    }

    /**
     * Queue the [effect] a replacement or prevention owes for [hits], the damage one recipient would
     * have been dealt in one event: "that many" is all of it, and "that source" its source when they
     * share one.
     */
    private fun oweInstead(state: GameState, effect: Effect, host: EntityId, controller: EntityId, hits: List<Instance>): GameState {
        val fromOneSource = hits.first().takeIf { first -> hits.all { it.sourceId == first.sourceId } }
        return state.copy(pendingReplacementRiders = state.pendingReplacementRiders + PendingReplacementRider(
            effect, host, controller, hits.first().targetId, amount = 0,
            wouldBeAmount = total(hits),
            damageSourceId = fromOneSource?.sourceId,
            damageSourceControllerId = fromOneSource?.let { sourceController(state, it) },
            damageSourceSnapshot = fromOneSource?.sourceSnapshot))
    }

    private fun total(hits: List<Instance>): Int = hits.fold(0) { total, hit -> GameLimits.addClamped(total, hit.amount) }

    /**
     * This candidate, using up the one-shot grant at [index] when it applies. The grant is marked, not
     * removed: it is part of this event until the event is settled, and the other grants keep their keys.
     */
    private fun Candidate.spending(index: Int): Candidate {
        fun Step.spent() = copy(state = ActiveReplacements.spend(state, index))
        return copy(
            apply = { apply().spent() },
            allocation = allocation?.let { it.copy(apply = { current, share -> it.apply(current, share).spent() }) },
            batch = batch?.let { it.copy(apply = { incoming -> it.apply(incoming).let { done -> done.copy(step = done.step.spent()) } }) },
        )
    }

    private fun floatingCandidates(zones: ZoneTransitionService, state: GameState, d: Instance, disabled: Boolean,
                                   redirectDisabled: Boolean, inBatch: Boolean, batchRedirects: MutableSet<EntityId>,
                                   out: MutableList<Candidate>, later: () -> Sequence<Instance>, viewState: GameState, matches: (EventPattern.DamageEvent, EntityId, EntityId) -> Boolean) {
        val evaluator = zones.predicateEvaluator
        val projected = viewState.projectedState
        fun sourceMatches(floating: ActiveFloatingEffect, filter: GameObjectFilter): Boolean =
            d.sourceId != null && DamageUtils.damageSourceMatches(
                viewState, projected, filter, d.sourceId, floating.sourceId, floating.controllerId,
                d.targetId, evaluator, d.sourceSnapshot
            )
        // A shield keyed to one source covers that *object* (CR 400.7): once the source has left
        // and returned it is a new object the shield never saw. The damage's own identity (its
        // source as it last existed, for a departed source) is compared with the one the shield
        // recorded; either side unknown falls back to the id.
        fun fromShieldSource(floating: ActiveFloatingEffect, sourceId: EntityId, damage: Instance = d): Boolean {
            if (damage.sourceId != sourceId) return false
            val shieldRef = floating.referencedObjects.firstOrNull { it.entityId == sourceId } ?: return true
            val damageRef = damage.sourceRef ?: state.objectRef(sourceId) ?: return true
            return damageRef == shieldRef
        }
        // A "prevent the next N" shield covers its affected entities, or — as a shared pool — every
        // recipient in its group, judged now with the shield's controller as "you".
        fun coversNext(floating: ActiveFloatingEffect, mod: SerializableModification.PreventNextDamage, recipient: EntityId): Boolean =
            if (!mod.isGroupShield) recipient in floating.effect.affectedEntities ||
                (mod.onlyFromSource != null && floating.effect.affectedEntities.isEmpty())
            else mod.groupIncludesController && recipient == floating.controllerId ||
                mod.recipientGroup != null && recipient in state.getBattlefield() &&
                evaluator.matches(viewState, projected, recipient, mod.recipientGroup!!, PredicateContext(controllerId = floating.controllerId))
        fun replace(floating: ActiveFloatingEffect, replacement: SerializableModification?): GameState = state.copy(
            floatingEffects = state.floatingEffects.mapNotNull { old ->
                if (old.id != floating.id) old else replacement?.let { old.copy(effect = old.effect.copy(modification = it)) }
            })
        val offeredReactions = mutableSetOf<Any>()
        /**
         * A prevent-all shield on one recipient that goes on to do something with what it prevented
         * (Brace for Impact). All the damage dealt to it at once is one event the shield applies to
         * once (CR 510.2, 615.13), so its rest is owed once, for the total. Prevention that can't
         * happen still has its additional effect, with 0 (CR 615.12).
         */
        fun preventAllAndReact(floating: ActiveFloatingEffect, mod: SerializableModification.PreventAllDamageTo, rest: Effect) {
            // Of several alike, one prevents the whole event, so the others aren't a choice.
            if (!disabled && !offeredReactions.add(Triple(floating.sourceName, floating.controllerId, mod))) return
            val key = "floating:${floating.id}"
            val label = if (disabled) "damage can't be prevented" else "prevent all damage"
            out += Candidate(key, "${floating.sourceName ?: "Damage prevention"} — $label", floating.sourceId,
                batch = Batch(key) { incoming ->
                    val unpreventable = incoming.map {
                        it.cantBePrevented || DamageUtils.isDamagePreventionDisabled(
                            viewState, it.targetId, it.sourceId, it.isCombatDamage, evaluator, sourceSnapshot = it.sourceSnapshot)
                    }
                    val prevented = incoming.filterIndexed { index, _ -> !unpreventable[index] }
                    val owed = oweInstead(state, rest, floating.sourceId ?: floating.controllerId, floating.controllerId, incoming)
                    val riders = owed.pendingReplacementRiders
                    BatchStep(
                        Step(owed.copy(pendingReplacementRiders = riders.dropLast(1) + riders.last().copy(
                            amount = total(prevented), targets = mod.onPreventedTargets,
                            namedTargets = mod.onPreventedNamedTargets, boundObjects = mod.onPreventedBound,
                        )), emptyList(), prevented.flatMap { preventionEvents(state, it, it.amount) }),
                        incoming.mapIndexed { index, it -> if (unpreventable[index]) listOf(it) else emptyList() },
                    )
                }) { error("The shield applies to all the damage dealt at once") }
        }
        for (floating in state.floatingEffects) {
            val mod = floating.effect.modification
            if (floating.eligibleSource != null && !sourceMatches(floating, floating.eligibleSource)) continue
            val key = "floating:${floating.id}"
            val hostName = floating.sourceName ?: "Damage prevention"
            val targetMatches = d.targetId in floating.effect.affectedEntities
            fun amount(label: String, next: Int, commute: String? = null) {
                out += Candidate(key, "$hostName — $label", floating.sourceId, commute) { Step(state, listOf(d.copy(amount = next.coerceAtLeast(0)))) }
            }
            fun preventAll(label: String = "prevent all damage", gainTo: EntityId? = null, consume: Boolean = false, onPrevented: Effect? = null,
                           riderTargets: List<ChosenTarget> = emptyList(),
                           riderNamedTargets: Map<String, ChosenTarget> = emptyMap(),
                           riderBound: List<CapturedObjectBinding> = emptyList()) {
                if (disabled) {
                    // CR 615.12: the prevention is still applied to unpreventable damage — it prevents
                    // nothing, but its additional effects take place ("for each 1 damage prevented").
                    if (onPrevented != null) out += Candidate(key, "$hostName — damage can't be prevented", floating.sourceId) {
                        Step(state.copy(pendingReplacementRiders = state.pendingReplacementRiders +
                            PendingReplacementRider(onPrevented, floating.sourceId ?: floating.controllerId, floating.controllerId, d.targetId, amount = 0, wouldBeAmount = d.amount,
                                damageSourceId = d.sourceId, damageSourceControllerId = sourceController(state, d), damageSourceSnapshot = d.sourceSnapshot,
                                targets = riderTargets, namedTargets = riderNamedTargets, boundObjects = riderBound)),
                            listOf(d))
                    }
                    return
                }
                out += Candidate(key, "$hostName — $label", floating.sourceId,
                    commute = if (gainTo == null && !consume && onPrevented == null) PREVENT_ALL else null) {
                    val base = if (consume) replace(floating, null) else state
                    // The rest of the shield ("for each 1 damage prevented this way …") is owed once
                    // per application, with what that application prevented.
                    val next = if (onPrevented == null || d.amount <= 0) base else base.copy(pendingReplacementRiders = base.pendingReplacementRiders +
                        PendingReplacementRider(onPrevented, floating.sourceId ?: floating.controllerId, floating.controllerId, d.targetId, amount = d.amount,
                            damageSourceId = d.sourceId, damageSourceControllerId = sourceController(state, d), damageSourceSnapshot = d.sourceSnapshot,
                            targets = riderTargets, namedTargets = riderNamedTargets, boundObjects = riderBound))
                    Step(next, emptyList(), preventionEvents(state, d, d.amount), gains = if (gainTo == null) emptyMap() else mapOf(PreventionGain(gainTo, floating.controllerId) to d.amount))
                }
            }
            when (mod) {
                is SerializableModification.AmplifyDamage -> if (matches(mod.appliesTo, floating.sourceId ?: floating.controllerId, floating.controllerId)) {
                    if (mod.onlyFromSource != null &&
                        mod.onlyFromSource != (d.sourceRef ?: d.sourceId?.let(state::objectRef))) continue
                    val next = mod.apply(d.amount)
                    if (mod.nextInstanceOf != null) {
                        if (mod.nextInstanceOf != (d.sourceRef ?: d.sourceId?.let(state::objectRef))) continue
                        // One simultaneous damage event can hit several recipients. Spend the
                        // replacement once and change every matching part of that event.
                        out += Candidate(key, "$hostName — multiply damage ($next)", floating.sourceId,
                            batch = Batch(key) { incoming ->
                                BatchStep(Step(replace(floating, null), emptyList()),
                                    incoming.map { listOf(it.copy(amount = mod.apply(it.amount))) })
                            }) {
                            Step(replace(floating, null), listOf(d.copy(amount = next)))
                        }
                    } else if (mod.multiplier == 1) amount("add ${mod.bonus} damage ($next)", next, "add")
                    else amount("${if (mod.multiplier == 2) "double" else "multiply"} damage ($next)", next, "multiply")
                }
                is SerializableModification.DoubleDamageToPlayer -> if (d.targetId == mod.playerId || projected.getController(d.targetId) == mod.playerId) {
                    amount("double damage (${d.amount * 2})", d.amount * 2, "multiply")
                }
                is SerializableModification.PreventNextDamage -> if (!disabled && coversNext(floating, mod, d.targetId) &&
                    (mod.onlyFromSource == null || fromShieldSource(floating, mod.onlyFromSource!!)) && (!mod.combatOnly || d.isCombatDamage) && mod.remainingAmount > 0) {
                    val maximum = minOf(mod.remainingAmount, d.amount)
                    val shared = later().any { it.amount > 0 && coversNext(floating, mod, it.targetId) &&
                        (mod.onlyFromSource == null || fromShieldSource(floating, mod.onlyFromSource!!, it)) && (!mod.combatOnly || it.isCombatDamage) }
                    out += Candidate(key, "$hostName — prevent ${if (shared) "up to ${mod.remainingAmount}" else maximum.toString()} damage", floating.sourceId,
                        allocation = Allocation(key, mod.remainingAmount, "Prevent") { current, prevented ->
                            val active = current.floatingEffects.firstOrNull { it.id == floating.id }
                            val remaining = (active?.effect?.modification as? SerializableModification.PreventNextDamage)?.remainingAmount ?: 0
                            val left = remaining - prevented
                            val shrunk = current.copy(floatingEffects = current.floatingEffects.mapNotNull {
                                if (it.id != floating.id) it else if (left == 0) null else it.copy(effect = it.effect.copy(modification = mod.copy(remainingAmount = left)))
                            })
                            val next = if (mod.onPrevented == null || prevented <= 0) shrunk else queuePreventedReaction(shrunk, floating, mod, d.targetId, prevented, d.amount)
                            Step(next, listOf(d.copy(amount = d.amount - prevented)), preventionEvents(state, d, prevented),
                                gains = if (mod.controllerGainsLife && prevented > 0) mapOf(PreventionGain(floating.controllerId, floating.controllerId) to prevented) else emptyMap())
                        }) { error("Finite prevention is allocated over the whole damage batch") }

                }
                is SerializableModification.PreventAllDamageTo -> if (targetMatches && (!mod.combatOnly || d.isCombatDamage) &&
                    (!mod.onlyCausedByObjectTargetingIt || DamageUtils.resolvingObjectTargets(state, d.targetId)) &&
                    (mod.sourceFilter == null || sourceMatches(floating, mod.sourceFilter!!))
                ) {
                    mod.onPrevented?.let { preventAllAndReact(floating, mod, it) } ?: preventAll()
                }
                is SerializableModification.PreventAllDamageToGroup -> if ((!mod.combatOnly || d.isCombatDamage) &&
                    (mod.includesController && d.targetId == floating.controllerId || mod.filter != null && d.targetId in state.getBattlefield() &&
                        evaluator.matches(viewState, projected, d.targetId, mod.filter!!, PredicateContext(controllerId = floating.controllerId))) &&
                    (mod.sourceFilter == null || sourceMatches(floating, mod.sourceFilter!!))) preventAll(onPrevented = mod.onPrevented,
                        riderTargets = mod.onPreventedTargets,
                        riderNamedTargets = mod.onPreventedNamedTargets, riderBound = mod.onPreventedBound)
                is SerializableModification.PreventNextDamageFromMatching -> if (targetMatches && sourceMatches(floating, mod.filter)) preventAll(consume = true)
                is SerializableModification.PreventAllDamageFromSource -> if (targetMatches && fromShieldSource(floating, mod.damageSourceId)) {
                    val gains = d.sourceId != null && projected.damageColors((d.sourceSnapshot?.colors ?: if (d.sourceSnapshot == null) projected.colorsOf(d.sourceId) else emptySet())).any { it in mod.gainLifeFromColors }
                    preventAll(gainTo = if (gains) d.targetId else null)
                }
                is SerializableModification.PreventAllDamageFromGroup -> if ((!mod.combatOnly || d.isCombatDamage) && sourceMatches(floating, mod.filter)) {
                    preventAll(gainTo = if (mod.controllerGainsLife) floating.controllerId else null)
                }
                is SerializableModification.PreventCombatDamageFromGroup -> if (d.isCombatDamage && sourceMatches(floating, mod.filter)) preventAll()
                SerializableModification.PreventAllCombatDamage -> if (d.isCombatDamage) preventAll()
                SerializableModification.PreventCombatDamageToAndBy -> if (d.isCombatDamage && (targetMatches || d.sourceId in floating.effect.affectedEntities)) preventAll()
                is SerializableModification.PreventAllDamageDealtBy -> if ((!mod.combatOnly || d.isCombatDamage) &&
                    d.sourceId != null && (d.sourceId in floating.effect.affectedEntities ||
                        floating.referencedObjects.any { it.entityId == d.sourceId }) && fromShieldSource(floating, d.sourceId)
                ) {
                    preventAll(gainTo = if (mod.controllerGainsLife) floating.controllerId else null)
                }
                is SerializableModification.PreventNextDamageInstanceFromSource -> if (!disabled && fromShieldSource(floating, mod.damageSourceId)) {
                    val group = mod.recipientGroup
                    if (group != null || mod.groupIncludesController) {
                        val matches = (mod.groupIncludesController && d.targetId == floating.controllerId) ||
                            (group != null && d.targetId in state.getBattlefield() &&
                                evaluator.matches(viewState, projected, d.targetId, group, PredicateContext(controllerId = floating.controllerId)))
                        if (!matches) continue
                        // "The next time ... to you and/or creatures you control" spends the
                        // shield once for the entire event, including trample damage to the player.
                        fun preventTogether(incoming: List<Instance>): Step {
                            val total = incoming.sumOf { damage ->
                                val colors = projected.damageColors(damage.sourceSnapshot?.colors ?: projected.colorsOf(mod.damageSourceId))
                                if (colors.any { it in mod.gainLifeFromColors }) damage.amount else 0
                            }
                            val gains = if (total == 0) emptyMap() else mapOf(PreventionGain(floating.controllerId, floating.controllerId) to total)
                            return Step(replace(floating, null), emptyList(),
                                incoming.flatMap { preventionEvents(state, it, it.amount) }, gains = gains)
                        }
                        out += Candidate(key, "$hostName — prevent damage", floating.sourceId,
                            batch = Batch(key) { incoming ->
                                BatchStep(preventTogether(incoming), incoming.map { emptyList() })
                            }) { preventTogether(listOf(d)) }
                        continue
                    }
                    if (!targetMatches) continue
                    val prevented = when { mod.halveRoundedDown -> d.amount / 2; mod.maxAmount != null -> minOf(d.amount, mod.maxAmount!!); else -> d.amount }
                    out += Candidate(key, "$hostName — prevent $prevented damage", floating.sourceId) {
                        val spent = replace(floating, null)
                        val rider = mod.onPrevented
                        val next = if (rider != null && prevented > 0) {
                            spent.copy(pendingReplacementRiders = spent.pendingReplacementRiders + PendingReplacementRider(
                                rider, floating.sourceId ?: floating.controllerId, floating.controllerId, d.targetId,
                                amount = prevented, wouldBeAmount = d.amount, damageSourceId = d.sourceId,
                                damageSourceControllerId = sourceController(state, d), damageSourceSnapshot = d.sourceSnapshot
                            ))
                        } else spent
                        Step(next, listOf(d.copy(amount = d.amount - prevented)), preventionEvents(state, d, prevented))
                    }
                }
                is SerializableModification.PreventNextDamageLeavingAmount -> if (!disabled && targetMatches && d.sourceId == mod.damageSourceId &&
                    (!mod.combatOnly || d.isCombatDamage) && floating.referencedObjects.all(state::isCurrentObject) &&
                    sourceMatches(floating, mod.eligibleSource) && d.amount > mod.amountToLeave) {
                    out += Candidate(key, "$hostName — prevent all but ${mod.amountToLeave} damage", floating.sourceId) {
                        Step(replace(floating, null), listOf(d.copy(amount = mod.amountToLeave)),
                            preventionEvents(state, d, d.amount - mod.amountToLeave))
                    }
                }
                is SerializableModification.PreventNextDamageFromSourceShield -> if (d.sourceId != null &&
                    (mod.chosenSourceRef == null || mod.chosenSourceRef == (d.sourceRef ?: state.objectRef(d.sourceId))) &&
                    (!mod.combatOnly || d.isCombatDamage) && (!mod.playersOnly || d.targetId in state.turnOrder) &&
                    (floating.effect.affectedEntities.isEmpty() || targetMatches) &&
                    (d.sourceId == mod.damageSourceId || originOf(state, d.sourceId) == mod.damageSourceId)) {
                    // The rider still happens when prevention is prohibited; the ordinary damage continues.
                    fun preventInstance(incoming: Instance): Pair<List<Instance>, List<GameEvent>> {
                        val prohibited = incoming.cantBePrevented || DamageUtils.isDamagePreventionDisabled(
                            viewState, incoming.targetId, incoming.sourceId, incoming.isCombatDamage, evaluator,
                            sourceSnapshot = incoming.sourceSnapshot)
                        val prevented = if (prohibited && mod.preventDamage) 0 else incoming.amount
                        val event = DamagePreventedEvent(requireNotNull(incoming.sourceId), incoming.targetId, prevented, mod.linkId,
                            prevented = mod.preventDamage,
                            sourceName = sourceName(state, incoming), sourceControllerId = DamageUtils.damageSourceController(
                                state, projected, requireNotNull(incoming.sourceId), sourceSnapshot = incoming.sourceSnapshot))
                        return (if (mod.preventDamage && !prohibited) emptyList() else listOf(incoming)) to
                            (if (prevented > 0) listOf(event) else emptyList())
                    }
                    out += Candidate(key, "$hostName — ${if (mod.preventDamage) "prevent" else "reflect"} damage", floating.sourceId,
                        batch = Batch(key) { incoming ->
                            val prevented = incoming.map(::preventInstance)
                            BatchStep(Step(replace(floating, null), emptyList(), prevented.flatMap { it.second }),
                                prevented.map { it.first })
                        }) {
                        val (remaining, events) = preventInstance(d)
                        Step(replace(floating, null), remaining, events)
                    }
                }
                is SerializableModification.RedirectNextDamage -> if (!redirectDisabled &&
                    (mod.chosenSource == null || mod.chosenSource!!.reference == (d.sourceRef ?: d.sourceId?.let(state::objectRef))) &&
                    when (mod.damageType) {
                        DamageType.Any -> true
                        DamageType.Combat -> d.isCombatDamage
                        DamageType.NonCombat -> !d.isCombatDamage
                    } &&
                    (mod.sourceFilter == null || sourceMatches(floating, mod.sourceFilter!!)) &&
                    redirectShieldCovers(
                        viewState, floating, mod, d.targetId, evaluator, DamageUtils.redirectRecipient(viewState, mod, d.sourceSnapshot, d.sourceId)
                    )) {
                    val recipient = DamageUtils.redirectRecipient(viewState, mod, d.sourceSnapshot, d.sourceId)
                    val redirected = minOf(mod.amount ?: d.amount, d.amount)
                    if (redirected > 0) out += Candidate(key, "$hostName — redirect $redirected damage to ${name(state, recipient)}", floating.sourceId,
                        optionalController = if (mod.optional) floating.controllerId else null,
                        batch = if (mod.optional || mod.amount != null || mod.scope == RedirectScope.NEXT_INSTANCE) null else Batch(key) { incoming ->
                            val next = if (mod.scope == RedirectScope.NEXT_BATCH) replace(floating, null) else state
                            BatchStep(Step(next, emptyList()), incoming.map { listOf(it.copy(targetId = recipient)) })
                        },
                        allocation = if (mod.amount == null) null else Allocation(key, mod.amount!!, "Redirect") { current, assigned ->
                            val active = current.floatingEffects.firstOrNull { it.id == floating.id }
                            val remaining = (active?.effect?.modification as? SerializableModification.RedirectNextDamage)?.amount ?: 0
                            val left = remaining - assigned
                            val next = current.copy(floatingEffects = current.floatingEffects.mapNotNull {
                                if (it.id != floating.id) it else if (left == 0) null else it.copy(effect = it.effect.copy(modification = mod.copy(amount = left)))
                            })
                            Step(next, (if (assigned > 0) listOf(d.copy(targetId = recipient, amount = assigned)) else emptyList()) +
                                (if (assigned < d.amount) listOf(d.copy(amount = d.amount - assigned)) else emptyList()))
                        }) {
                        val nextState = when {
                            mod.amount != null -> replace(floating, (mod.amount!! - redirected).takeIf { it > 0 }?.let { mod.copy(amount = it) })
                            mod.scope == RedirectScope.NEXT_INSTANCE -> replace(floating, null)
                            mod.scope == RedirectScope.NEXT_BATCH -> if (inBatch) { batchRedirects += floating.id; state } else replace(floating, null)
                            else -> state
                        }
                        Step(nextState, listOf(d.copy(targetId = recipient, amount = redirected)) +
                            if (redirected < d.amount) listOf(d.copy(amount = d.amount - redirected)) else emptyList())
                    }
                }
                SerializableModification.RedirectCombatDamageToController -> if (!redirectDisabled && d.isCombatDamage && d.sourceId in floating.effect.affectedEntities) {
                    val controller = d.sourceId?.let { DamageUtils.damageSourceController(state, projected, it, sourceSnapshot = d.sourceSnapshot) }
                    if (controller != null && controller != d.targetId) out += Candidate(key, "$hostName — redirect damage to its controller", floating.sourceId) {
                        if (inBatch) batchRedirects += floating.id
                        Step(if (inBatch) state else replace(floating, null), listOf(d.copy(targetId = controller)))
                    }
                }
                else -> {}
            }
        }
        // Legacy additive sources still participate as individual replacements.
        if (d.sourceId != null) {
            val controller = DamageUtils.damageSourceController(state, projected, d.sourceId, sourceSnapshot = d.sourceSnapshot)
            if (controller != null) {
                state.getEntity(controller)?.get<DamageBonusComponent>()?.let { bonus ->
                    if (DamageUtils.damageSourceMatches(
                            viewState, projected, bonus.sourceFilter, d.sourceId, null, controller,
                            d.targetId, evaluator, d.sourceSnapshot
                        )) {
                        out += Candidate("player-bonus:$controller", "Damage bonus — add ${bonus.bonusAmount} damage", commute = "add") {
                            Step(state, listOf(d.copy(amount = (d.amount + bonus.bonusAmount).coerceAtLeast(0))))
                        }
                    }
                }
                if (!d.isCombatDamage) for (host in state.controlledBattlefield(controller)) {
                    if (projected.hasLostAllAbilities(host) || projected.isFaceDown(host)) continue
                    val container = state.getEntity(host) ?: continue
                    val definition = container.faceUpCardDefinition(zones.cardRegistry) ?: continue
                    val level = container.get<ClassLevelComponent>()?.currentLevel
                    for ((index, ability) in definition.script.effectiveStaticAbilities(level).withIndex()) {
                        if (ability !is NoncombatDamageBonus) continue
                        val recipientController = if (d.targetId in state.turnOrder) d.targetId else projected.getController(d.targetId)
                        if (ability.excludeSelf && host == d.sourceId) continue
                        if (ability.opponentsOnly && (recipientController == null || !state.isOpponentOf(recipientController, controller))) continue
                        out += Candidate("static-bonus:$host:$index", "${name(state, host)} — add ${ability.bonusAmount} damage", host, "add") {
                            Step(state, listOf(d.copy(amount = (d.amount + ability.bonusAmount).coerceAtLeast(0))))
                        }
                    }
                }
            }
        }
    }

    /**
     * The controller of the prevented damage's source as the damage is prevented — "the source's
     * controller" in a prevention's rest (Swans of Bryn Argoll), kept on the rider so it still names
     * that player if the source has left by the time the rest runs (CR 608.2h).
     */
    private fun sourceController(state: GameState, d: Instance): EntityId? =
        d.sourceId?.let { TargetResolutionUtils.controllerOf(state, it) }

    /**
     * "If damage is prevented this way, Acolyte's Reward deals that much damage to any target": the
     * reaction is part of the prevention (no stack). Simultaneous damage is one event the shield
     * applies to once, so a batch's allocations add into the one rider this shield already queued
     * for its recipient rather than queuing a reaction per source. The merge spans
     * the riders not yet drained, i.e. the settling action, so two separate damage instructions of one
     * spell to the shielded creature also make one reaction of their total. A merged reaction has no
     * single damage source, so `DamageSource` / `ControllerOfDamageSource` name nothing in it.
     */
    private fun queuePreventedReaction(
        state: GameState,
        floating: ActiveFloatingEffect,
        mod: SerializableModification.PreventNextDamage,
        recipientId: EntityId,
        prevented: Int,
        reached: Int,
    ): GameState {
        val effect = requireNotNull(mod.onPrevented)
        val hostId = floating.sourceId ?: floating.controllerId
        // A shared pool reacts once for everything it prevented across its recipients.
        @Suppress("NAME_SHADOWING")
        val recipientId = if (mod.isGroupShield) floating.controllerId else recipientId
        val riders = state.pendingReplacementRiders
        val existing = riders.indexOfFirst {
            it.effect == effect && it.hostId == hostId && it.controllerId == floating.controllerId &&
                it.subjectId == recipientId && it.targets == mod.onPreventedTargets
        }
        val updated = if (existing >= 0) {
            riders.toMutableList().also { it[existing] = it[existing].copy(amount = it[existing].amount + prevented,
                wouldBeAmount = (it[existing].wouldBeAmount ?: it[existing].amount) + reached) }
        } else {
            riders + PendingReplacementRider(effect, hostId, floating.controllerId, recipientId, amount = prevented, wouldBeAmount = reached,
                targets = mod.onPreventedTargets, namedTargets = mod.onPreventedNamedTargets, boundObjects = mod.onPreventedBound)
        }
        return state.copy(pendingReplacementRiders = updated)
    }

    private fun originOf(state: GameState, sourceId: EntityId): EntityId? {
        val source = state.getEntity(sourceId) ?: return null
        return source.get<com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent>()?.sourceId
            ?: source.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>()?.sourceId
            ?: source.get<com.wingedsheep.engine.state.components.stack.AbilityOnStackComponent>()?.sourceId
    }
}
