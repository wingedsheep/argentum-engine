package com.wingedsheep.engine.replacement

import com.wingedsheep.engine.handlers.effects.ZoneChangeRedirectResult
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/**
 * CR 903.9b: if a commander would be put into its owner's hand or library from anywhere, its owner
 * may put it into the command zone instead. The card never reaches the hand or library, so what
 * triggers on the move sees it go to the command zone. A commander put into a graveyard or exile
 * does get there; that choice is a state-based action (CR 903.9a, `CommanderZoneChoiceCheck`).
 *
 * The owner is asked the way every optional replacement is ([OptionalReplacements]).
 */
object CommanderReplacement {
    private const val INSTEAD = "put it into the command zone"
    private val ZONES = setOf(Zone.HAND, Zone.LIBRARY)

    /**
     * [move], the result of the other zone-change replacements on [entityId], with this one applied.
     * It comes last, and so covers a destination another replacement chose.
     */
    fun apply(state: GameState, entityId: EntityId, fromZone: Zone?, move: ZoneChangeRedirectResult): ZoneChangeRedirectResult {
        if (move.destinationZone !in ZONES || fromZone == move.destinationZone || !state.format.usesCommanders) return move
        val commander = state.getEntity(entityId)?.get<CommanderComponent>() ?: return move
        if (state.format.alwaysDivertToCommand) return ZoneChangeRedirectResult(Zone.COMMAND)
        val ref = state.objectRef(entityId) ?: return move
        return when (state.replacementChoices.answerFor(ref, INSTEAD)) {
            true -> ZoneChangeRedirectResult(Zone.COMMAND, acceptedOptional = true)
            false -> move
            null -> if (move.unaskedOptional != null) move else move.copy(
                unaskedOptional = OptionalReplacementQuestion(ref, commander.ownerId, null, move.destinationZone, INSTEAD)
            )
        }
    }

    /**
     * Where [entityId], leaving [fromZone], really goes when it would be put into [toZone], for the
     * movers that place a card themselves; the returned state has the question on record if it is
     * still to be asked.
     */
    fun destination(state: GameState, entityId: EntityId, fromZone: Zone, toZone: Zone): Pair<GameState, Zone> {
        val result = apply(state, entityId, fromZone, ZoneChangeRedirectResult(toZone))
        return OptionalReplacements.note(state, entityId, result, state.nextObjectGeneration) to result.destinationZone
    }
}
