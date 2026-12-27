package com.wingedsheep.engine.event

import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.RoomFaceStatics
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.StateTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.text.applyTextReplacement

/**
 * Polls [StateTriggeredAbility] instances on every battlefield permanent (CR 603.8): each time a
 * player would receive priority, and between the instructions of a resolving effect, because such
 * an ability triggers as soon as the state matches even if the state matches only for a moment.
 *
 * A source object's ability is suppressed while its original trigger is waiting or on the
 * stack, even if the condition becomes false meanwhile. Once that trigger leaves the stack,
 * a still-true condition may fire again. Copies do not extend the original trigger's lifetime.
 *
 * State-triggered abilities go on the stack as ordinary triggered abilities. The synthetic
 * [EventPattern.StateConditionMetEvent] is used only to satisfy [TriggeredAbility]'s
 * `trigger` slot; it is never matched against real events ([TriggerMatcher] returns
 * `false` for it).
 */
class StateTriggerPoller(
    private val cardRegistry: CardRegistry,
    private val conditionEvaluator: ConditionEvaluator
) {

    /**
     * Result of one poll pass.
     *
     * @property newState the unchanged input state; lifecycle occupancy lives on pending and stack objects.
     * @property pendingTriggers triggers to enqueue (already in APNAP order: the engine's
     *   battlefield iteration is already APNAP-stable within a single pass for our purposes;
     *   downstream [TriggerProcessor] re-orders by controller if necessary).
     */
    data class Result(
        val newState: GameState,
        val pendingTriggers: List<PendingTrigger>
    )

    /** [state] with every state trigger it sets off waiting in [GameState.pendingTriggers]. */
    fun queueTriggered(state: GameState): GameState {
        val triggered = poll(state).pendingTriggers
        if (triggered.isEmpty()) return state
        return state.copy(pendingTriggers = state.pendingTriggers + triggered)
    }

    fun poll(state: GameState): Result {
        // Build once per poll, rather than scanning the stack for each permanent/ability.
        // "Whenever a creature has ..." binds each such creature independently. A waiting
        // trigger for one creature must neither suppress another nor fire again for the same one.
        val occupied = mutableSetOf<Triple<ObjectRef?, AbilityId, ObjectRef?>>()
        for (trigger in state.waitingTriggers) {
            if (trigger.ability.trigger == EventPattern.StateConditionMetEvent) {
                occupied += Triple(trigger.objectReferences.origin, trigger.ability.id, trigger.objectReferences.triggering)
            }
        }
        for (stackId in state.stack) {
            val trigger = state.getEntity(stackId)?.get<TriggeredAbilityOnStackComponent>() ?: continue
            val abilityId = trigger.stateTriggerAbilityId ?: continue
            occupied += Triple(trigger.objectReferences.origin, abilityId, trigger.objectReferences.triggering)
        }
        val newTriggers = mutableListOf<PendingTrigger>()

        for (permanentId in state.getBattlefield()) {
            val container = state.getEntity(permanentId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            // Fold in unlocked Room-face state triggers (CR 709.5) so a locked door's state
            // trigger stays inert until its door is unlocked (Promising Stairs).
            // A face-down permanent has no printed ability (CR 708.2), only what it was granted.
            val definedHere = if (container.has<FaceDownComponent>()) emptyList()
                else RoomFaceStatics.activeStateTriggeredAbilities(container, cardDef)
            val grantedHere = if (state.grantedStateTriggeredAbilities.isEmpty()) emptyList()
                else state.grantedStateTriggeredAbilities.filter { it.entityId == permanentId }
            // This runs after every instruction of every resolution, so a permanent with no state
            // trigger is passed over before anything asks for the projection.
            if (definedHere.isEmpty() && grantedHere.isEmpty()) continue
            val projected = state.projectedState
            val controllerId = projected.getController(permanentId) ?: continue
            val printed = if (projected.hasLostAllAbilities(permanentId)) emptyList() else definedHere
            // A granted ability has its own id, so it has an independent lifecycle.
            val granted = grantedHere
                .filter { !projected.abilityGrantLost(permanentId, it.timestamp) }
                .map { it.ability }
            val textReplacement = TextChanges.of(state, permanentId)
            val effectivePrinted = printed.applyTextReplacement(textReplacement)
            val abilities = if (granted.isEmpty()) effectivePrinted else effectivePrinted + granted
            if (abilities.isEmpty()) continue

            val effectContext = EffectContext(
                sourceId = permanentId,
                controllerId = controllerId,
            )

            val sourceObject = state.objectRef(permanentId)
            for (ability in abilities) {
                fun pollObject(watched: ObjectRef?) {
                    val key = Triple(sourceObject, ability.id, watched)
                    if (key in occupied) return
                    val context = if (watched == null) effectContext else effectContext.copy(
                        triggeringEntityId = watched.entityId
                    )
                    if (!conditionEvaluator.evaluate(state, ability.condition, context)) return
                    occupied += key
                    newTriggers += PendingTrigger(
                        ability = ability.asTriggeredAbility(),
                        sourceId = permanentId,
                        sourceName = nameVisibleToAll(state, permanentId, card.name),
                        controllerId = controllerId,
                        triggerContext = TriggerContext(
                            triggeringEntityId = watched?.entityId,
                            triggeringObject = watched,
                            triggeringLastKnownSnapshot = watched?.let { EntitySnapshot.fromProjection(it.entityId, state) }
                        ),
                        objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(
                            captured = true, origin = sourceObject, source = sourceObject, triggering = watched
                        )
                    )
                }
                if ((ability.condition as? EntityMatches)?.entity == EffectTarget.TriggeringEntity) {
                    for (id in state.getBattlefield()) pollObject(state.objectRef(id))
                } else {
                    pollObject(null)
                }
            }
        }

        return Result(state, newTriggers)
    }

    private fun StateTriggeredAbility.asTriggeredAbility(): TriggeredAbility =
        TriggeredAbility(
            id = id,
            trigger = EventPattern.StateConditionMetEvent,
            binding = TriggerBinding.SELF,
            effect = effect,
            activeZones = setOf(activeZone),
            targetRequirement = targetRequirements.firstOrNull(),
            additionalTargetRequirements = targetRequirements.drop(1),
            descriptionOverride = descriptionOverride ?: description
        )
}
