package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.chosenPlayer
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId

/** Protection from a player applies to targeting, attachments, blocking and damage alike. */
object ControllerProtection {
    const val PLAYER_KEYWORD_PREFIX = "PROTECTION_FROM_PLAYER_"

    /** The projected keyword a permanent has while it has protection from [player]. */
    fun keywordFor(player: EntityId): String = PLAYER_KEYWORD_PREFIX + player.value

    fun matchedQuality(
        state: GameState,
        projected: ProjectedState,
        protectedId: EntityId,
        sourceController: EntityId?,
    ): String? {
        if (sourceController == null) return null
        if (keywordFor(sourceController) in projected.getKeywords(protectedId)) {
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
