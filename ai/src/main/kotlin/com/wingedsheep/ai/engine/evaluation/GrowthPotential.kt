package com.wingedsheep.ai.engine.evaluation

import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.serialization.CardSerialization
import java.lang.ref.WeakReference
import java.util.WeakHashMap
import java.util.concurrent.ConcurrentHashMap

/**
 * What a permanent's **recurring +1/+1-counter or token triggers, and repeatable mana- or tap-only
 * activations that do the same**, are still going to add to its controller's board — the part of
 * an Ouroboroid that its current 1/3 body does not show, and the stream of 5/5 Dragons behind
 * Kiora of Fire and Ashes' 2/2.
 *
 * `creatureValue` reads a creature as it stands: its projected stats, its keywords, the counters
 * already on it. That prices a fresh Ouroboroid exactly like a vanilla 1/3, though every one of its
 * controller's combats will put X +1/+1 counters on each creature they control. The AI therefore
 * spent its removal elsewhere, traded the card away cheaply, and never read "keep it alive" as
 * worth anything.
 *
 * ## The estimate is a simulation, not a reading
 *
 * Rather than a reader per effect shape ("X counters where X is its power", "a counter on each
 * other creature", "double the counters"), the trigger's own effect is **resolved by the engine's
 * executors on a copy of the state**, and the +1/+1 counters it put down are counted off the
 * [CountersAddedEvent]s it emitted. Whatever the effect does — a pipeline that snapshots the
 * source's power, a `ForEach` over the team, a replacement such as Hardened Scales adding one more
 * — the engine already knows, so the estimate cannot drift from the rules.
 *
 * It resolves **three times**, each on the state the last produced, because growth compounds: an
 * Ouroboroid that put one counter on itself puts two on everything next time, and four the time
 * after. The resolutions are weighted [NEXT_TRIGGER_WEIGHT], [SECOND_TRIGGER_WEIGHT] and
 * [THIRD_TRIGGER_WEIGHT] — the next one is likely, each later one needs the permanent to survive
 * another round of removal and combat.
 *
 * The horizon is three rather than two for the decision the estimate exists for. Killing the
 * creature *beside* an Ouroboroid also takes away the counters it would have received, so with
 * only two resolutions an opposing Ouroboroid + Hill Giant still read the 3/3 as the better
 * removal target — though the Giant alone is a 3/3 for the rest of the game, while the Ouroboroid
 * alone is a 4/6 after two combats and an 8/10 after three.
 *
 * Counters landing on an opponent's creature count against the estimate, so a symmetric "put a
 * +1/+1 counter on each creature" is worth what it nets.
 *
 * A permanent a resolution **makes** — a token, an amassed Army — is priced at the plain board value
 * [BoardPresence.permanentValue] gives it on the simulated board (no card knowledge, so the
 * simulation never recurses), against the estimate when it lands on the other side. Counters that
 * land on it in the same resolution are already in that value and are not counted again. The two
 * halves are capped apart: [GROWTH_VALUE_CAP] for counters, [PRODUCTION_VALUE_CAP] for permanents.
 *
 * ## Which triggers
 *
 * Only triggers that will fire again without anyone choosing to set them off, and that need no
 * target to be chosen (an untargeted resolution is the only kind a copy of the state can run
 * faithfully):
 *
 *  - "At the beginning of [step] on **your** turn" ([EventPattern.StepEvent] with [Player.You]) —
 *    fires every one of its controller's turns.
 *  - "Whenever **this creature** attacks" and "whenever you attack" — fire only on a turn its
 *    controller attacks, so they are weighted by [ATTACK_LIKELIHOOD].
 *
 * Those are read off the card definition once per card name and cached; an ability is a candidate
 * only if its effect *mentions* the +1/+1 counter type or a token-making effect anywhere in its data
 * (the serialized SDK form is the one traversal that reaches into pipelines, programs and `ForEach`
 * bodies alike), so a draw-a-card upkeep trigger is never simulated. Landfall and "whenever another
 * creature enters" are left out on purpose: each fires only when its controller does something,
 * which a static estimate cannot schedule.
 *
 * ## Which activations
 *
 * An activated ability is the one "does something" a static estimate *can* schedule, when nothing
 * but mana and a tap pays for it: its controller's lands say how often. A [Producer] is an untargeted
 * battlefield ability whose cost is mana (no X) and/or `{T}` and whose effect mentions the same
 * counters or tokens. Its [Producer.schedule] is the activations its controller can afford on each
 * of the next three turns — lands ÷ mana value, the lands growing by [LAND_GROWTH_PER_TURN] a turn,
 * at most [MAX_ACTIVATIONS_PER_TURN], and once for a tap ability or a restricted one. Kiora's {8} on
 * nine lands is a Dragon a turn; on four it is nothing (the third turn reaches five), so the 2/2 is
 * priced as a 2/2. An until-end-of-turn pump (firebreathing) leaves nothing on the board and is not
 * a producer; that is a combat question.
 *
 * A producer's resolution also follows through the **source's own** untargeted triggers it sets off
 * ([selfFollowUps]), once: Inspired Tethermage's "{6}: Empower Jace 2" only puts loyalty counters on
 * a Jace, and its "whenever you put one or more loyalty counters on a planeswalker" trigger is what
 * puts the +1/+1 counter on it. An activation that mentions no counter or token is a producer when
 * its card has such a trigger; the simulation says whether the trigger answers.
 *
 * A permanent whose abilities are gone (Humility, Turn to Frog — [ProjectedState.hasLostAllAbilities])
 * has no growth. A simulation that throws counts as none: an estimate must never take the evaluator
 * down with it.
 */
class GrowthPotential private constructor(private val registry: CardRegistry) {

    private val services: EngineServices by lazy { EngineServices(registry) }

    /** Recurring growth triggers of each card name, read once. */
    private val triggersByName = ConcurrentHashMap<String, List<GrowthTrigger>>()

    /** Repeatable producing activated abilities of each card name, read once. */
    private val producersByName = ConcurrentHashMap<String, List<Producer>>()

    /**
     * Board value of the growth and production still to come from the permanent [entityId], whose
     * card is called [cardName]. Zero when it has no recurring trigger or producing activation.
     */
    fun value(state: GameState, projected: ProjectedState, entityId: EntityId, cardName: String): Double {
        val triggers = triggersOf(cardName)
        val producers = producersOf(cardName)
        if (triggers.isEmpty() && producers.isEmpty()) return 0.0
        if (projected.hasLostAllAbilities(entityId)) return 0.0
        val controller = projected.getController(entityId) ?: return 0.0
        val fingerprint = boardFingerprint(state, projected)
        var counters = 0.0
        var made = 0.0
        fun add(index: Int, effect: Effect, schedule: List<Int>, likelihood: Double, followUps: List<TriggeredAbility> = emptyList()) {
            if (schedule.all { it == 0 }) return
            val key = SimulationKey(entityId, index, cardName, fingerprint)
            val simulated = simulations[key] ?: expectedYield(state, entityId, controller, effect, schedule, followUps).also {
                if (simulations.size >= MAX_CACHED_SIMULATIONS) simulations.clear()
                simulations[key] = it
            }
            counters += likelihood * simulated.counters
            made += likelihood * simulated.permanents
        }
        triggers.forEachIndexed { index, trigger -> add(index, trigger.effect, ONCE_A_TURN, trigger.likelihood) }
        if (producers.isNotEmpty()) {
            val mana = projected.getBattlefieldControlledBy(controller).count { projected.hasType(it, "LAND") }
            producers.forEachIndexed { index, producer ->
                add(triggers.size + index, producer.effect, producer.schedule(mana), 1.0, followUpsOf(cardName))
            }
        }
        return (counters * COUNTER_VALUE).coerceIn(-GROWTH_VALUE_CAP, GROWTH_VALUE_CAP) +
            made.coerceIn(-PRODUCTION_VALUE_CAP, PRODUCTION_VALUE_CAP)
    }

    /**
     * Simulations already run, by the board they ran on. The evaluator scores thousands of leaves
     * per decision and nearly all of them share the battlefield the growth reads — a leaf where
     * the AI tapped a land or cast an instant has the same Ouroboroid over the same team — so
     * resolving the trigger anew at each one (three executor runs and two re-projections, about a
     * millisecond on a dozen creatures) would make every leaf with a grower on it thirty times as
     * expensive as one without.
     */
    private val simulations = ConcurrentHashMap<SimulationKey, Yield>()

    /**
     * What one source's resolutions net its controller, weighted over the horizon: the +1/+1
     * counters they put on creatures that were already there, and the board value of the
     * permanents they made (a token's counters are part of the token, not counted twice).
     */
    internal data class Yield(val counters: Double, val permanents: Double)

    private data class SimulationKey(val sourceId: EntityId, val trigger: Int, val cardName: String, val board: Long)

    /**
     * A 64-bit digest of what a growth trigger's resolution can read: every permanent on the
     * battlefield with its controller, and each creature's projected power and toughness and
     * counters (the amount "X is its power" reads, and the targets "each creature you control"
     * reaches); plus each player's life total, hand and graveyard size, the counts a dynamic
     * "where X is…" amount reads in practice. A digest, not an equality: a collision costs one
     * stale estimate, never a wrong rule.
     */
    private fun boardFingerprint(state: GameState, projected: ProjectedState): Long {
        var h = FNV_OFFSET
        fun mix(value: Long) {
            h = (h xor value) * FNV_PRIME
        }
        for (id in state.getBattlefield()) {
            mix(id.value.hashCode().toLong())
            mix(projected.getController(id)?.value?.hashCode()?.toLong() ?: 0L)
            if (projected.isCreature(id)) {
                mix(projected.getPower(id)?.toLong() ?: 0L)
                mix(projected.getToughness(id)?.toLong() ?: 0L)
                mix(state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE)?.toLong() ?: 0L)
            }
        }
        for (player in state.turnOrder) {
            mix(state.lifeTotal(player).toLong())
            mix(state.getZone(player, Zone.HAND).size.toLong())
            mix(state.getZone(player, Zone.GRAVEYARD).size.toLong())
        }
        return h
    }

    /**
     * The +1/+1 counters [effect] nets [controller], weighted over the next three resolutions. Public
     * to the module so a test can pin the simulation without the value scaling around it.
     */
    internal fun expectedCounters(state: GameState, sourceId: EntityId, controller: EntityId, effect: Effect): Double =
        expectedYield(state, sourceId, controller, effect, ONCE_A_TURN).counters

    /**
     * Resolve [effect] [schedule]`[i]` times on the i-th of the next three turns, each resolution on
     * the state the last produced, and weigh turn i's yield by [TRIGGER_WEIGHTS]`[i]`.
     */
    internal fun expectedYield(
        state: GameState,
        sourceId: EntityId,
        controller: EntityId,
        effect: Effect,
        schedule: List<Int>,
        /**
         * The source's own triggers its resolution may set off ([selfFollowUps]); empty for a
         * recurring trigger, whose own resolution is what is being counted.
         */
        followUps: List<TriggeredAbility> = emptyList(),
    ): Yield =
        try {
            var current = state
            var counters = 0.0
            var permanents = 0.0
            run horizon@{
                schedule.forEachIndexed { turn, times ->
                    val weight = TRIGGER_WEIGHTS[turn]
                    repeat(times) {
                        val before = current.getBattlefield().toSet()
                        val result = services.effectExecutorRegistry.execute(
                            current,
                            effect,
                            EffectContext(sourceId = sourceId, controllerId = controller),
                        )
                        // A resolution that stopped for a decision or was refused has not finished; its
                        // state is not a board the next resolution would see.
                        val done = result.outcome is Outcome.Done
                        val (after, events) = if (done) {
                            followOwnTriggers(result.state, result.events, sourceId, controller, followUps)
                        } else {
                            result.state to result.events
                        }
                        val made = after.getBattlefield().filter { it !in before }.toSet()
                        counters += weight * netCounters(current.projectedState, events, controller, made)
                        permanents += weight * netPermanents(after, made, controller)
                        if (!done) return@horizon
                        if (after.getEntity(sourceId) == null) return@horizon
                        current = after
                    }
                }
            }
            Yield(counters, permanents)
        } catch (_: RuntimeException) {
            Yield(0.0, 0.0)
        }

    /**
     * Resolve the triggers of [sourceId] itself that [events] set off — once, and only the
     * untargeted ones in [followUps] — on top of [state], returning the board after them and every
     * event of the whole resolution.
     *
     * This is what lets an activation that grows its source *through* the source's own trigger be
     * counted: Inspired Tethermage's "{6}: Empower Jace 2" only puts loyalty counters on a Jace;
     * the +1/+1 counter is its "whenever you put loyalty counters on a planeswalker" trigger. Only
     * the source's own triggers are followed — another permanent's payoff is that permanent's
     * value — and only one level deep, so nothing loops.
     */
    private fun followOwnTriggers(
        state: GameState,
        events: List<com.wingedsheep.engine.core.GameEvent>,
        sourceId: EntityId,
        controller: EntityId,
        followUps: List<TriggeredAbility>,
    ): Pair<GameState, List<com.wingedsheep.engine.core.GameEvent>> {
        if (followUps.isEmpty() || events.isEmpty()) return state to events
        val fired = services.triggerDetector.detectTriggers(state, events)
            .filter { it.sourceId == sourceId && it.ability in followUps }
        var current = state
        val all = events.toMutableList()
        for (pending in fired) {
            val result = services.effectExecutorRegistry.execute(
                current,
                pending.ability.effect,
                EffectContext(sourceId = sourceId, controllerId = controller),
            )
            if (result.outcome !is Outcome.Done) break
            current = result.state
            all += result.events
        }
        return current to all
    }

    /** Board value of the permanents a resolution made: theirs against [controller], ours for. */
    private fun netPermanents(state: GameState, made: Set<EntityId>, controller: EntityId): Double {
        if (made.isEmpty()) return 0.0
        val projected = state.projectedState
        return made.sumOf { id ->
            val card = state.getEntity(id)?.get<CardComponent>() ?: return@sumOf 0.0
            // The plain body reading: no card knowledge, so a token that itself grows is not
            // simulated again from inside this simulation.
            val value = BoardPresence.permanentValue(state, projected, id, card)
            if (projected.getController(id) == controller) value else -value
        }
    }

    private fun netCounters(
        projected: ProjectedState,
        events: List<com.wingedsheep.engine.core.GameEvent>,
        controller: EntityId,
        made: Set<EntityId>,
    ): Int =
        events.sumOf { event ->
            if (event !is CountersAddedEvent || event.counterType != CounterType.PLUS_ONE_PLUS_ONE) return@sumOf 0
            // Counters on a permanent this resolution made (amass's Army) are in its value already.
            if (event.entityId in made) return@sumOf 0
            if (!projected.isCreature(event.entityId)) return@sumOf 0
            if (projected.getController(event.entityId) == controller) event.amount else -event.amount
        }

    internal fun triggersOf(cardName: String): List<GrowthTrigger> =
        triggersByName.getOrPut(cardName) {
            registry.getCard(cardName)?.let(::growthTriggers).orEmpty()
        }

    /** The source's own triggers a producer's resolution may set off, of each card name, read once. */
    private val followUpsByName = ConcurrentHashMap<String, List<TriggeredAbility>>()

    internal fun followUpsOf(cardName: String): List<TriggeredAbility> =
        followUpsByName.getOrPut(cardName) {
            registry.getCard(cardName)?.let(::selfFollowUps).orEmpty()
        }

    internal fun producersOf(cardName: String): List<Producer> =
        producersByName.getOrPut(cardName) {
            registry.getCard(cardName)?.let(::producers).orEmpty()
        }

    /** One recurring trigger worth simulating, and how likely it is to fire on a given turn. */
    internal data class GrowthTrigger(val effect: Effect, val likelihood: Double)

    /**
     * A repeatable activated ability that adds to its controller's board, paid for with nothing
     * but mana ([manaValue], 0 for none) and/or tapping its source ([taps]).
     */
    internal data class Producer(val effect: Effect, val manaValue: Int, val taps: Boolean, val oncePerTurn: Boolean) {
        /**
         * How many times its controller can activate it on each of the next three turns with
         * [lands] lands, growing by [LAND_GROWTH_PER_TURN] a turn. A tap ability, or one limited
         * by an activation restriction, goes at most once; a mana-only one as often as the mana
         * pays for, up to [MAX_ACTIVATIONS_PER_TURN] — its controller has other spells to cast.
         */
        fun schedule(lands: Int): List<Int> = TRIGGER_WEIGHTS.indices.map { turn ->
            val mana = lands + LAND_GROWTH_PER_TURN * turn
            val affordable = if (manaValue == 0) MAX_ACTIVATIONS_PER_TURN else (mana / manaValue).toInt()
            val cap = if (taps || oncePerTurn) 1 else MAX_ACTIVATIONS_PER_TURN
            affordable.coerceIn(0, cap)
        }
    }

    companion object {
        /**
         * What one +1/+1 counter adds to a creature's body — the 1.0 per power and 0.4 per
         * toughness `statBodyValue` pays, so a counter still to come is priced in the same units
         * as one already on the board.
         */
        internal const val COUNTER_VALUE = 1.4

        /** Weight of the next resolution of a recurring trigger. */
        internal const val NEXT_TRIGGER_WEIGHT = 0.75

        /** Weight of the resolution after that — it needs the permanent to survive another round. */
        internal const val SECOND_TRIGGER_WEIGHT = 0.5

        /** Weight of the third resolution — two more rounds of removal and combat survived. */
        internal const val THIRD_TRIGGER_WEIGHT = 0.25

        private val TRIGGER_WEIGHTS = doubleArrayOf(NEXT_TRIGGER_WEIGHT, SECOND_TRIGGER_WEIGHT, THIRD_TRIGGER_WEIGHT)

        /** A recurring trigger resolves once on each of the next three turns. */
        private val ONCE_A_TURN = listOf(1, 1, 1)

        /**
         * The most times a mana-only producer is credited with per turn. Its controller has a hand
         * to cast too; and every extra resolution is another executor run per evaluated board.
         */
        internal const val MAX_ACTIVATIONS_PER_TURN = 2

        /** Lands a late-game player adds a turn, on average — the {8} that is one land away. */
        internal const val LAND_GROWTH_PER_TURN = 0.5

        /**
         * The most the permanents one producer will make are credited with: about a 5/5 flier
         * made on each of the next two turns. Past that the board is decided by other terms.
         */
        internal const val PRODUCTION_VALUE_CAP = 16.0

        /** An attack trigger fires only on a turn its controller attacks. */
        internal const val ATTACK_LIKELIHOOD = 0.5

        /**
         * The most growth one permanent is credited with. An Ouroboroid at power 6 over a board of
         * six creatures simulates to over a hundred counters; past the point where the board is
         * winning anyway, more of it should not out-shout everything else the evaluator weighs.
         */
        internal const val GROWTH_VALUE_CAP = 10.0

        /** Past this many cached simulations the cache starts over; a decision needs a handful. */
        private const val MAX_CACHED_SIMULATIONS = 4096

        private const val FNV_OFFSET = -0x340d631b7bdddcdbL
        private const val FNV_PRIME = 0x100000001b3L

        private val PLUS_ONE_COUNTER_MENTION = "\"${CounterType.PLUS_ONE_PLUS_ONE.name}\""

        // The value is weak too: a reader holds its registry, so a strong one would keep its own
        // key, and with it a whole card corpus, alive for good. The catalogs using a reader hold it.
        private val byRegistry = WeakHashMap<CardRegistry, WeakReference<GrowthPotential>>()

        /** The reader for [registry], shared by every catalog over it. */
        fun of(registry: CardRegistry): GrowthPotential = synchronized(byRegistry) {
            byRegistry[registry]?.get()
                ?: GrowthPotential(registry).also { byRegistry[registry] = WeakReference(it) }
        }

        internal fun growthTriggers(definition: CardDefinition): List<GrowthTrigger> =
            definition.triggeredAbilities.mapNotNull { ability ->
                val likelihood = recurringLikelihood(ability) ?: return@mapNotNull null
                if (ability.targetRequirement != null || ability.additionalTargetRequirements.isNotEmpty()) {
                    return@mapNotNull null
                }
                if (!mentionsPlusOneCounters(ability.effect) && !mentionsNewPermanents(ability.effect)) {
                    return@mapNotNull null
                }
                GrowthTrigger(ability.effect, likelihood)
            }

        /** How often [ability] fires on its controller's turn, or null when it is not recurring. */
        private fun recurringLikelihood(ability: TriggeredAbility): Double? {
            // A trigger gated by a condition may never fire; it is not growth we can count on.
            if (ability.interveningIf != null || ability.triggerRestriction != null) return null
            // An Aura's or Equipment's trigger is about the permanent it is attached to.
            if (ability.binding == TriggerBinding.ATTACHED) return null
            return when (val pattern = ability.trigger) {
                // A step trigger is bound to no object (`ANY`): "on your turn" is the whole clause.
                is EventPattern.StepEvent -> if (pattern.player == Player.You) 1.0 else null
                // "Whenever this creature attacks" — bound to the permanent itself.
                is EventPattern.AttackEvent ->
                    if (ability.binding == TriggerBinding.SELF && pattern.filter == null && pattern.requires.isEmpty()) {
                        ATTACK_LIKELIHOOD
                    } else {
                        null
                    }
                is EventPattern.YouAttackEvent ->
                    if (pattern.player == Player.You && pattern.attackerFilter == null && pattern.minAttackers <= 1 &&
                        pattern.attackedPlayer == null
                    ) {
                        ATTACK_LIKELIHOOD
                    } else {
                        null
                    }
                else -> null
            }
        }

        /**
         * The activated abilities of [definition] that its controller can use again and again for
         * mana and/or a tap alone, that choose no target, and whose effect adds to the board — a
         * +1/+1 counter or a new permanent. An ability whose cost asks for anything else (a
         * sacrifice, a discard, counters, life, an X) is left out: its rate is not the mana's.
         */
        internal fun producers(definition: CardDefinition): List<Producer> {
            val feedsItsOwnTrigger = selfFollowUps(definition).isNotEmpty()
            return definition.script.activatedAbilities.mapNotNull { ability ->
                if (ability.isManaAbility || ability.isPlaneswalkerAbility || ability.isEquipAbility) return@mapNotNull null
                if (ability.activateFromZone != Zone.BATTLEFIELD) return@mapNotNull null
                if (ability.targetRequirements.isNotEmpty()) return@mapNotNull null
                val cost = repeatableCost(ability.cost) ?: return@mapNotNull null
                // Neither mana nor a tap: nothing bounds how often it goes, and no such free
                // engine is something a per-turn estimate can price.
                if (cost.manaValue == 0 && !cost.taps && ability.restrictions.isEmpty()) return@mapNotNull null
                // An activation that leaves nothing itself may still grow its source through the
                // source's own trigger (Inspired Tethermage); the simulation says whether it does.
                if (!feedsItsOwnTrigger && !mentionsPlusOneCounters(ability.effect) &&
                    !mentionsNewPermanents(ability.effect)
                ) {
                    return@mapNotNull null
                }
                Producer(ability.effect, cost.manaValue, cost.taps, oncePerTurn = ability.restrictions.isNotEmpty())
            }
        }

        /**
         * The triggered abilities of [definition] a producer's resolution might set off and that
         * add to the board themselves: untargeted, ungated, not an Aura's or Equipment's, and not a
         * recurring trigger ([growthTriggers] counts those on their own schedule) — their effect
         * mentions a +1/+1 counter or a new permanent.
         */
        internal fun selfFollowUps(definition: CardDefinition): List<TriggeredAbility> =
            definition.triggeredAbilities.filter { ability ->
                ability.targetRequirement == null && ability.additionalTargetRequirements.isEmpty() &&
                    ability.interveningIf == null && ability.binding != TriggerBinding.ATTACHED &&
                    recurringLikelihood(ability) == null &&
                    (mentionsPlusOneCounters(ability.effect) || mentionsNewPermanents(ability.effect))
            }

        private data class RepeatableCost(val manaValue: Int, val taps: Boolean)

        /** [cost] as mana plus an optional tap, or null when it asks for anything else. */
        private fun repeatableCost(cost: AbilityCost): RepeatableCost? = when (cost) {
            is AbilityCost.Tap -> RepeatableCost(0, taps = true)
            is AbilityCost.Free -> RepeatableCost(0, taps = false)
            is AbilityCost.Atom -> (cost.atom as? CostAtom.Mana)?.cost
                ?.takeUnless { it.hasX }
                ?.let { RepeatableCost(it.cmc, taps = false) }
            is AbilityCost.Composite -> cost.costs.fold(RepeatableCost(0, false) as RepeatableCost?) { acc, part ->
                val next = repeatableCost(part) ?: return@fold null
                acc?.let { RepeatableCost(it.manaValue + next.manaValue, it.taps || next.taps) }
            }
            else -> null
        }

        private val NEW_PERMANENT_MENTION = Regex("\"(Create[A-Za-z]*Token[A-Za-z]*|Amass|ConvertCountersToTokens)\"")

        private fun mentionsNewPermanents(effect: Effect): Boolean =
            try {
                NEW_PERMANENT_MENTION.containsMatchIn(CardSerialization.compactJson.encodeToString(Effect.serializer(), effect))
            } catch (_: kotlinx.serialization.SerializationException) {
                false
            }

        private fun mentionsPlusOneCounters(effect: Effect): Boolean =
            try {
                CardSerialization.compactJson.encodeToString(Effect.serializer(), effect)
                    .contains(PLUS_ONE_COUNTER_MENTION)
            } catch (_: kotlinx.serialization.SerializationException) {
                false
            }
    }
}
