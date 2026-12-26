package com.wingedsheep.engine.state

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import kotlinx.serialization.Serializable

/**
 * The [players] that [ability], from one battlefield visit of [sourceId], targeted: what
 * [com.wingedsheep.sdk.scripting.references.Player.TargetedByLinkedAbility] reads (CR 607.1).
 */
@Serializable
data class LinkedTargetPlayers(
    val sourceId: EntityId,
    val sourceBattlefieldTimestamp: Long,
    val ability: AbilityId,
    val players: List<EntityId>,
) {
    companion object {
        /**
         * Remember whom the ability [stackAbilityId] targets, in place of whom it targeted before.
         * Called whenever an ability on the stack gets its targets, not as it resolves: the linked
         * ability also names the target of an ability that is still on the stack or was countered.
         */
        fun record(state: GameState, stackAbilityId: EntityId): GameState {
            val container = state.getEntity(stackAbilityId) ?: return state
            val onStack = container.get<TriggeredAbilityOnStackComponent>() ?: return state
            val ability = onStack.resolvingTriggeredAbility?.takeIf { it.linksTargetedPlayer } ?: return state
            val visit = onStack.sourceBattlefieldTimestamp ?: return state
            val players = container.get<TargetsComponent>()?.targets.orEmpty()
                .filterIsInstance<ChosenTarget.Player>().map { it.playerId }
            val record = LinkedTargetPlayers(onStack.sourceId, visit, ability.id, players)
            return state.copy(linkedTargetPlayers = state.linkedTargetPlayers + (stackAbilityId to record))
        }

        /**
         * The players the resolving ability's linked ability targeted, each once and in APNAP order,
         * without those who have left the game. Several only when the linked ability was copied or
         * triggered more than once. Abilities of another card's text the source had for a while, as
         * a copy, aren't linked to this one, and an ability no card's text has ([AbilityId.printedOn]
         * is null) is linked to none.
         *
         * Two abilities are taken to be linked when they are from the same card's text, so a card can
         * have one such pair: one ability with
         * [com.wingedsheep.sdk.scripting.TriggeredAbility.linksTargetedPlayer].
         */
        fun of(state: GameState, context: EffectContext): List<EntityId> {
            if (state.linkedTargetPlayers.isEmpty()) return emptyList()
            val reader = context.resolvingTriggeredAbility?.id ?: context.abilityIdentity?.abilityId ?: return emptyList()
            val card = reader.printedOn ?: return emptyList()
            val named = state.linkedTargetPlayers.values.filter {
                it.sourceId == context.sourceId && it.sourceBattlefieldTimestamp == context.sourceBattlefieldTimestamp &&
                    it.ability.printedOn == card
            }.flatMapTo(HashSet()) { it.players }
            return state.apnapOrder.filter { it in named }
        }
    }
}
