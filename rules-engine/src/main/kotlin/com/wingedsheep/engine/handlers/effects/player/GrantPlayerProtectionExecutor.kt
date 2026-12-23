package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.KeywordGrantedEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.PlayerEffectRemoval
import com.wingedsheep.engine.state.components.player.PlayerProtectionComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.effects.GrantPlayerProtectionEffect
import com.wingedsheep.sdk.scripting.effects.protectionDescription
import kotlin.reflect.KClass

/**
 * Executor for [GrantPlayerProtectionEffect] — grants a player protection from a
 * [com.wingedsheep.sdk.scripting.ProtectionScope] for a duration (The One Ring's
 * "you gain protection from everything until your next turn", CR 702.16).
 *
 * Adds (or merges into) a [PlayerProtectionComponent] on the target player. Multiple
 * grants append to the existing scope list. The targeting/damage systems consult the
 * component via [com.wingedsheep.engine.mechanics.targeting.PlayerProtectionRules]. Each grant keeps
 * its own duration.
 */
class GrantPlayerProtectionExecutor(
    private val predicateEvaluator: com.wingedsheep.engine.handlers.PredicateEvaluator,
) : EffectExecutor<GrantPlayerProtectionEffect> {

    override val effectType: KClass<GrantPlayerProtectionEffect> = GrantPlayerProtectionEffect::class

    override fun execute(
        state: GameState,
        effect: GrantPlayerProtectionEffect,
        context: EffectContext
    ): EffectResult {
        val targetId = context.resolveTarget(effect.target)
            ?: return EffectResult.error(state, "No valid target for player protection grant")

        if (!state.turnOrder.contains(targetId)) {
            return EffectResult.error(state, "GrantPlayerProtection target must be a player")
        }
        val sourcePlayer = effect.fromPlayer?.let {
            context.resolvePlayerTarget(it, state) ?: return EffectResult.success(state)
        }
        val protected = effect.alsoProtect?.let {
            com.wingedsheep.engine.handlers.effects.BattlefieldFilterUtils
                .resolveGroup(state, it, context, predicateEvaluator)
                .mapNotNull { id -> state.objectRef(id) }.toSet()
        } ?: setOfNotNull(effect.alsoProtectTarget?.let { context.resolveTarget(it, state) }?.let(state::objectRef))
        return grantPlayerProtection(state, targetId, effect.scope, effect.duration, context, sourcePlayer, protected)
    }
}

/**
 * Give player [playerId] protection from [scope] for [duration] — adds (or merges into) its
 * [PlayerProtectionComponent] and emits the [KeywordGrantedEvent]. Shared by
 * [GrantPlayerProtectionExecutor] and the chosen-colour grant when its target is a player
 * (Faith's Shield's "you … gain protection from the color of your choice").
 */
internal fun grantPlayerProtection(
    state: GameState,
    playerId: EntityId,
    scope: ProtectionScope,
    duration: Duration,
    context: EffectContext,
    fromPlayer: EntityId? = null,
    alsoProtected: Set<com.wingedsheep.engine.state.ObjectRef> = emptySet(),
): EffectResult {
    val removeOn = when (duration) {
        is Duration.Permanent -> PlayerEffectRemoval.Permanent
        is Duration.EndOfTurn -> PlayerEffectRemoval.EndOfTurn
        else -> PlayerEffectRemoval.UntilYourNextTurn
    }

    val newState = state.updateEntity(playerId) { container ->
        val existing = container.get<PlayerProtectionComponent>()?.grants.orEmpty()
        val grant = PlayerProtectionComponent.Grant(scope, removeOn, fromPlayer, alsoProtected)
        container.with(PlayerProtectionComponent(if (grant in existing) existing else existing + grant))
    }

    val playerName = state.getEntity(playerId)?.get<CardComponent>()?.name ?: "Player"
    val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name } ?: "Unknown"
    val events = (listOf(playerId) + alsoProtected.map { it.entityId }).map { recipient ->
        KeywordGrantedEvent(
            targetId = recipient,
            targetName = state.getEntity(recipient)?.get<CardComponent>()?.name ?: playerName,
            keyword = "Protection from ${fromPlayer?.let { "player $it" } ?: scope.protectionDescription()}",
            sourceName = sourceName
        )
    }
    return EffectResult.success(newState, events)
}
