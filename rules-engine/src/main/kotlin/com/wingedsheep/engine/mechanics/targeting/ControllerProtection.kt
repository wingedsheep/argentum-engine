package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.chosenPlayer
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId

/** Protection from a player applies to targeting, attachments, blocking and damage alike. */
object ControllerProtection {
    fun matchedQuality(
        state: GameState,
        projected: ProjectedState,
        protectedId: EntityId,
        sourceController: EntityId?,
    ): String? {
        if (sourceController == null) return null
        // The group gains protection at resolution. A later controller change does not
        // remove it, while leaving and returning creates a different object.
        for (player in state.turnOrder) {
            val protection = state.getEntity(player)
                ?.get<com.wingedsheep.engine.state.components.player.PlayerProtectionComponent>() ?: continue
            if (protection.grants.any { grant ->
                    grant.fromPlayer == sourceController && grant.alsoProtected.isNotEmpty() &&
                        state.objectRef(protectedId) in grant.alsoProtected
                }) return "that player"
        }
        if ("PROTECTION_FROM_PLAYER_${sourceController.value}" in projected.getKeywords(protectedId)) {
            return "that player"
        }
        if (projected.hasKeyword(protectedId, Keyword.PROTECTION_FROM_CHOSEN_PLAYER) &&
            state.getEntity(protectedId)?.chosenPlayer() == sourceController
        ) return "the chosen player"
        if (projected.hasKeyword(protectedId, Keyword.PROTECTION_FROM_EACH_OPPONENT) &&
            projected.getController(protectedId)?.let { state.isOpponentOf(sourceController, it) } == true
        ) return "each of its controller's opponents"
        return null
    }
}
