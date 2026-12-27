package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.mechanics.matchesStaticGroup
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.SuppressesHexproofForGroupComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.SuppressTargetingKeywordForGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Shared check for "creatures matching filter F can be targeted as though they didn't have
 * hexproof" effects (e.g. Nowhere to Run, or Detection Tower's until-end-of-turn grant), and its player half — "your opponents … can be the
 * targets … as though they didn't have hexproof" (Kaya, Bane of the Dead), read by
 * [ControllerHexproof.appliesAgainst]. Consulted at three points:
 *  - cast-time legal-action enumeration ([com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils])
 *  - cast-time target validation ([TargetValidator])
 *  - resolution-time target legality ([com.wingedsheep.engine.mechanics.stack.StackResolver])
 *
 * Hexproof bypass is per-caster: only suppressors controlled by [casterId] grant the bypass.
 */
object HexproofSuppression {

    /**
     * Whether shroud on [targetId] stops [casterId]'s spells and abilities: it stops every player
     * (CR 702.18a) but one a live suppressor frees — Autumn Willow's until-end-of-turn permission.
     */
    fun shroudStops(
        state: GameState,
        projected: ProjectedState,
        targetId: EntityId,
        casterId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): Boolean = projected.hasKeyword(targetId, Keyword.SHROUD) &&
        !isSuppressedForCaster(state, projected, targetId, casterId, predicateEvaluator, Keyword.SHROUD)

    /**
     * Whether hexproof on [targetId], plain or "from [quality]", stops [casterId]'s spells and
     * abilities: only an opponent of its controller is stopped (CR 702.11b), so neither that player nor
     * their teammates are, and a suppressor [casterId] controls lifts it. The caller checks that
     * [targetId] has the hexproof; every permanent-targeting reader asks this for the rest.
     */
    fun hexproofStops(
        state: GameState,
        projected: ProjectedState,
        targetId: EntityId,
        casterId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): Boolean {
        val controller = projected.getController(targetId)
            ?: state.getEntity(targetId)?.get<ControllerComponent>()?.playerId
            ?: return false
        return state.isOpponentOf(casterId, controller) &&
            !isSuppressedForCaster(state, projected, targetId, casterId, predicateEvaluator, Keyword.HEXPROOF)
    }

    /**
     * One live "as though they didn't have hexproof" (or shroud) grant: whose spells and abilities it frees
     * ([youId]), the object it is read from ([holderId], the predicate context's source), and what
     * it reaches.
     */
    private class Suppressor(
        val holderId: EntityId,
        val youId: EntityId,
        val filters: List<GroupFilter>,
        val players: List<Player>
    )

    /**
     * Every live suppressor of [keyword] controlled by [casterId]: the printed [SuppressTargetingKeywordForGroup] statics
     * baked onto battlefield permanents, plus the ones a resolving effect handed out through
     * [GameState.grantedStaticAbilities] — Detection Tower's "until end of turn, your opponents and
     * creatures your opponents control with hexproof can be the targets …", which is granted to
     * the activating *player* so it outlives the land (CR 611.2a). A player-held grant frees its
     * holder's spells; a permanent-held one frees the permanent's controller's. Lazy, so a hit on
     * the first suppressor skips the rest.
     */
    private fun suppressorsFor(state: GameState, projected: ProjectedState, casterId: EntityId, keyword: Keyword): Sequence<Suppressor> {
        val battlefield = state.getBattlefield()
        val printed = battlefield.asSequence().mapNotNull { suppressorId ->
            if (projected.getController(suppressorId) != casterId ||
                projected.hasNoPrintedAbilities(suppressorId)) return@mapNotNull null
            val component = state.getEntity(suppressorId)
                ?.get<SuppressesHexproofForGroupComponent>() ?: return@mapNotNull null
            if (keyword == Keyword.SHROUD) Suppressor(suppressorId, casterId, component.shroudFilters.withTextChangesOf(state, suppressorId), emptyList())
            else Suppressor(suppressorId, casterId, component.filters.withTextChangesOf(state, suppressorId), component.players)
        }
        if (projected.liveStaticGrants.isEmpty()) return printed
        val granted = projected.liveStaticGrants.asSequence().mapNotNull { grant ->
            val ability = grant.ability as? SuppressTargetingKeywordForGroup ?: return@mapNotNull null
            if (ability.keyword != keyword) return@mapNotNull null
            val holder = grant.entityId
            val isPlayer = holder in state.turnOrder
            if (!isPlayer && holder !in battlefield) return@mapNotNull null
            val you = if (isPlayer) holder else projected.getController(holder)
            if (you != casterId) return@mapNotNull null
            Suppressor(holder, you, listOf(ability.filter), listOfNotNull(ability.players))
        }
        return printed + granted
    }

    private fun isSuppressedForCaster(
        state: GameState,
        projected: ProjectedState,
        targetId: EntityId,
        casterId: EntityId,
        predicateEvaluator: PredicateEvaluator,
        keyword: Keyword
    ): Boolean = suppressorsFor(state, projected, casterId, keyword).any { suppressor ->
        suppressor.filters.any { group ->
            predicateEvaluator.matchesStaticGroup(state, projected, suppressor.holderId, targetId, group, suppressor.youId)
        }
    }

    /**
     * Whether a suppressor controlled by [casterId] lets [casterId]'s spells and abilities target
     * [playerId] as though that player didn't have hexproof ([SuppressTargetingKeywordForGroup.players]).
     */
    fun isPlayerSuppressedForCaster(
        state: GameState,
        playerId: EntityId,
        casterId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): Boolean {
        val projected = state.projectedState
        return suppressorsFor(state, projected, casterId, Keyword.HEXPROOF).any { suppressor ->
            val ctx = PredicateContext(controllerId = suppressor.youId, sourceId = suppressor.holderId)
            suppressor.players.any { predicateEvaluator.matchesPlayer(state, projected, it, playerId, ctx) }
        }
    }
}
