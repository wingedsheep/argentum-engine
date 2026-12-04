package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicCountersEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.serialization.CardSerialization
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.util.Collections
import java.util.IdentityHashMap

/**
 * Counters a permanent reads **only as thresholds** — "at 6+ it's an artifact creature with
 * flying" — and the activations that do nothing but add them.
 *
 * Station is the shape (CR 702.184a: "Tap another untapped creature you control: Put a number of
 * charge counters on this permanent equal to the tapped creature's power"), and the reason this
 * exists. A charge counter moves no number the evaluator reads, so the AI had no idea what one was
 * worth: it charged a Warmaker Gunship that was already past 6, and to reach 6 on a fresh one it
 * tapped whichever creatures came first rather than the ones that add up (player report,
 * 2026-12-01).
 *
 * Two things follow from the thresholds alone, with no pricing:
 *  - a counter added **past the last threshold** buys nothing ([idle]);
 *  - the creature to tap is the one that reaches the **next** threshold, not the cheapest
 *    ([shortfall], read by `SelectionCostPayment`).
 *
 * "Only as thresholds" is the whole claim, so it is checked rather than assumed: the card's
 * serialized script is walked, and any mention of the counter type outside a
 * `counters on this ≥ N` comparison and the adding effect itself — a trigger on the counter being
 * placed, a cost that removes it, an amount that counts it (The Eternity Elevator's mana) — means
 * the counter is worth something this cannot see, and the card is left to the search. Of the 46
 * Station cards in the corpus when this was written, 42 read charge by thresholds alone.
 *
 * Level up (CR 702.87a, "put a level counter on this permanent") is the same shape: a leveler's
 * level counters mean nothing but which `{LEVEL N1-N2}` striation applies (CR 711.2), so a
 * Student of Warfare at level 7 stops levelling.
 */
internal object CounterThresholds {

    /** The thresholds [counterType] is compared against on one card, ascending. */
    data class Reading(val counterType: CounterType, val thresholds: List<Int>)

    /** How far a permanent is from its next threshold and from its last; neither is ever negative. */
    data class Shortfall(val toNext: Int, val toLast: Int)

    /** Per definition, by identity: counter type (serialized) to its thresholds, or null when read otherwise. */
    private val readings: MutableMap<CardDefinition, MutableMap<String, List<Int>?>> =
        Collections.synchronizedMap(IdentityHashMap())

    /**
     * The reading for [ability] on [definition], when the ability does nothing but put counters on
     * its own source and the card reads those counters by thresholds alone.
     */
    fun reading(definition: CardDefinition, ability: ActivatedAbility): Reading? {
        val counterType = addedToSelf(ability) ?: return null
        val thresholds = thresholdsOf(definition, counterType) ?: return null
        return Reading(counterType, thresholds)
    }

    /** [reading] for the ability [action] activates, with how far its source still has to go. */
    fun shortfall(state: GameState, action: GameAction, intents: IntentCatalog): Shortfall? {
        val activation = action as? ActivateAbility ?: return null
        val name = state.getEntity(activation.sourceId)?.get<CardComponent>()?.name ?: return null
        val definition = intents.definition(name) ?: return null
        val ability = intents.activatedAbility(name, activation.abilityId) ?: return null
        val reading = reading(definition, ability) ?: return null
        return shortfall(state, activation.sourceId, reading)
    }

    fun shortfall(state: GameState, sourceId: EntityId, reading: Reading): Shortfall {
        val held = state.getEntity(sourceId)?.get<CountersComponent>()?.getCount(reading.counterType) ?: 0
        val next = reading.thresholds.firstOrNull { it > held }
        return Shortfall(
            toNext = (next ?: held) - held,
            toLast = (reading.thresholds.last() - held).coerceAtLeast(0),
        )
    }

    /**
     * Whether [action] only adds counters to a permanent already at its last threshold.
     *
     * Not when something of ours triggers on counters being placed — then the placing is the
     * point, whatever the count — and not with the catalog off, where the card can't be read.
     */
    fun idle(state: GameState, action: GameAction, intents: IntentCatalog): Boolean {
        val shortfall = shortfall(state, action, intents) ?: return false
        if (shortfall.toLast > 0) return false
        return state.projectedState.getBattlefieldControlledBy(action.playerId).none { id ->
            val name = state.getEntity(id)?.get<CardComponent>()?.name ?: return@none false
            intents.definition(name)?.script?.triggeredAbilities.orEmpty().any {
                it.trigger is EventPattern.CountersPlacedEvent || it.trigger is EventPattern.CounterPlacementEvent
            }
        }
    }

    /** Whether [ability] charges by "the tapped creature's power" (Station), the amount a tap pick decides. */
    fun chargesByTappedPower(ability: ActivatedAbility): Boolean =
        (ability.effect as? AddDynamicCountersEffect)?.amount == DynamicAmount.StationCharge

    private fun addedToSelf(ability: ActivatedAbility): CounterType? = when (val effect = ability.effect) {
        is AddDynamicCountersEffect -> effect.counterType.takeIf { effect.target == EffectTarget.Self }
        is AddCountersEffect -> effect.counterType.takeIf { effect.target == EffectTarget.Self }
        else -> null
    }

    private fun thresholdsOf(definition: CardDefinition, counterType: CounterType): List<Int>? {
        val key = serialized(counterType) ?: return null
        val perCard = readings.getOrPut(definition) { Collections.synchronizedMap(HashMap()) }
        if (perCard.containsKey(key)) return perCard[key]
        val found = sortedSetOf<Int>()
        val onlyThresholds = try {
            (listOf(definition.script) + definition.cardFaces.map { it.script }).all { script ->
                scan(CardSerialization.json.encodeToJsonElement(CardScript.serializer(), script), key, found)
            }
        } catch (_: kotlinx.serialization.SerializationException) {
            false
        }
        val thresholds = found.toList().takeIf { onlyThresholds && it.isNotEmpty() }
        perCard[key] = thresholds
        return thresholds
    }

    private fun serialized(counterType: CounterType): String? =
        (CardSerialization.json.encodeToJsonElement(CounterType.serializer(), counterType) as? JsonPrimitive)?.contentOrNull

    /** Collects [key]'s thresholds into [out]; false as soon as [key] is mentioned any other way. */
    private fun scan(element: JsonElement, key: String, out: MutableSet<Int>): Boolean = when (element) {
        is JsonArray -> element.all { scan(it, key, out) }
        is JsonObject -> {
            val type = element.string("type")
            val threshold = if (type == "Compare") thresholdIn(element, key) else null
            when {
                threshold != null -> { out += threshold; true }
                // The adding effect names the counter without reading it; its amount may still.
                (type == "AddDynamicCounters" || type == "AddCounters") &&
                    element.string("counterType") == key && element.isSelf("target") ->
                    element.entries.all { (field, value) -> field == "counterType" || scan(value, key, out) }
                else -> element.values.all { scan(it, key, out) }
            }
        }
        is JsonPrimitive -> element.contentOrNull != key
    }

    /**
     * The count at which [compare] changes, when it is "counters of [key] on this permanent ≥ N"
     * (`Conditions.SourceCounterCountAtLeast`, N) or "≤ N" (`SourceCounterCountAtMost`, N + 1 — the
     * upper end of a leveler's `{LEVEL N1-N2}` range, CR 711.2a, which the next range's lower end
     * repeats).
     */
    private fun thresholdIn(compare: JsonObject, key: String): Int? {
        val left = compare["left"] as? JsonObject ?: return null
        val right = compare["right"] as? JsonObject ?: return null
        val property = left["numericProperty"] as? JsonObject ?: return null
        val step = when (compare.string("operator")) {
            "GTE" -> 0
            "LTE" -> 1
            else -> return null
        }
        if (left.string("type") != "EntityProperty" || !left.isSelf("entity")) return null
        if (property.string("type") != "CounterCount" || property.string("counterType") != key) return null
        if (right.string("type") != "Fixed") return null
        return right.string("amount")?.toIntOrNull()?.plus(step)
    }

    private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull

    /** `EffectTarget.Self` under [key], in either spelling the serializer uses: `"Self"` or `{"type":"Self"}`. */
    private fun JsonObject.isSelf(key: String): Boolean =
        string(key) == "Self" || (this[key] as? JsonObject)?.string("type") == "Self"
}
