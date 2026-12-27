package com.wingedsheep.engine.state

import com.wingedsheep.sdk.scripting.predicates.CombatDeed
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonTransformingSerializer

/** A snapshot uses execution fields that this reader cannot safely restore. */
class UnsupportedGameStateFormatException(message: String) : SerializationException(message)

/**
 * Reject obsolete execution fields before permissive JSON decoding can discard them, lift the
 * pre-record flat trigger facts into their `triggerContext` record ([LegacyTriggerContextLift]),
 * convert retired `EffectContinuation` frames to effect programs ([LegacyEffectContinuationLift]),
 * rewrite retired SDK types to their current shape ([RetiredSdkTypeLift]), and move a trigger wave
 * parked on the continuation stack into [GameState.triggersBeingPlaced] ([PendingTriggersFrameLift]),
 * expand a counted `ExtraTurnsComponent.pending` into one entry per turn ([ExtraTurnsPendingLift]),
 * and turn the old free-first-mulligan flag into an allowance ([FreeMulligansLift]).
 */
@OptIn(ExperimentalSerializationApi::class)
object GameStateSerializer : JsonTransformingSerializer<GameState>(GameState.generatedSerializer()) {
    override fun transformDeserialize(element: JsonElement): JsonElement {
        val state = element as? JsonObject ?: return element
        if ("pendingDecision" in state) {
            throw UnsupportedGameStateFormatException("Unsupported GameState format: root pendingDecision")
        }
        val stack = state["continuationStack"] as? JsonArray
        if (stack?.any { it is JsonObject && "decisionId" in it } == true) {
            throw UnsupportedGameStateFormatException("Unsupported GameState format: continuation decisionId")
        }
        // The pending can't-be-countered riders became general next-spell riders; an entry without
        // a `rider` decodes as the can't-be-countered stamp (the field's default).
        val renamed = state["pendingUncounterableSpells"]?.let { old ->
            JsonObject(state - "pendingUncounterableSpells" + ("pendingNextSpellRiders" to old))
        } ?: state
        // Blocks were kept as bare object references before the record covered attacks too.
        val combat = renamed["blocksSinceUpkeep"]?.let { old ->
            JsonObject(renamed - "blocksSinceUpkeep" + ("combatSinceUpkeep" to blocksAsCombatDeeds(old)))
        } ?: renamed
        // Answers to optional damage redirections are part of the damage event's own choices now.
        val current = JsonObject(combat - "optionalDamageRedirectChoices")
        // Trigger facts used to be flat fields on each carrier; move them into the nested record
        // before permissive decoding (ignoreUnknownKeys) can discard them.
        return FreeMulligansLift.lift(ExtraTurnsPendingLift.lift(PendingTriggersFrameLift.lift(RetiredSdkTypeLift.lift(LegacyEffectContinuationLift.lift(LegacyTriggerContextLift.lift(current))))))
    }

    /** The old record didn't tell blocking from being blocked, and its one reader asked for either. */
    private fun blocksAsCombatDeeds(old: JsonElement): JsonElement = JsonObject((old as JsonObject).mapValues { (_, visits) ->
        JsonObject((visits as JsonObject).mapValues { (_, objectRef) ->
            JsonObject(mapOf(
                "objectRef" to objectRef,
                "deeds" to JsonArray(listOf(CombatDeed.BLOCKED, CombatDeed.WAS_BLOCKED).map { JsonPrimitive(it.name) }),
            ))
        })
    })
}
