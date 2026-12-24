package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.KeywordGrantedEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.mechanics.targeting.ControllerProtection
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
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
class GrantPlayerProtectionExecutor : EffectExecutor<GrantPlayerProtectionEffect> {

    override val effectType: KClass<GrantPlayerProtectionEffect> = GrantPlayerProtectionEffect::class

    override fun execute(
        state: GameState,
        effect: GrantPlayerProtectionEffect,
        context: EffectContext
    ): EffectResult {
        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.error(state, "No valid target for player protection grant")
        val sourcePlayer = effect.fromPlayer?.let {
            context.resolvePlayerTarget(it, state) ?: return EffectResult.success(state)
        }
        if (targetId in state.turnOrder) {
            return grantPlayerProtection(state, targetId, effect.scope, effect.duration, context, sourcePlayer)
        }
        // On a permanent, protection from a player is an ability it gains (CR 613.1f), so losing all
        // abilities takes it away.
        if (sourcePlayer == null || targetId !in state.getBattlefield()) return EffectResult.success(state)
        val granted = state.addFloatingEffect(
            layer = Layer.ABILITY,
            modification = SerializableModification.GrantKeyword(ControllerProtection.keywordFor(sourcePlayer)),
            affectedEntities = setOf(targetId),
            duration = effect.duration,
            context = context,
        )
        return EffectResult.success(granted, listOf(grantedEvent(state, targetId, protectionFromPlayer(state, sourcePlayer), context)))
    }
}

private fun protectionFromPlayer(state: GameState, player: EntityId) =
    "Protection from ${state.getEntity(player)?.get<PlayerComponent>()?.name ?: "that player"}"

private fun grantedEvent(state: GameState, recipient: EntityId, keyword: String, context: EffectContext) = KeywordGrantedEvent(
    targetId = recipient,
    targetName = state.getEntity(recipient)?.let { it.get<CardComponent>()?.name ?: it.get<PlayerComponent>()?.name } ?: "Player",
    keyword = keyword,
    sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name } ?: "Unknown",
)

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
): EffectResult {
    val removeOn = when (duration) {
        is Duration.Permanent -> PlayerEffectRemoval.Permanent
        is Duration.EndOfTurn -> PlayerEffectRemoval.EndOfTurn
        else -> PlayerEffectRemoval.UntilYourNextTurn
    }

    val newState = state.updateEntity(playerId) { container ->
        val existing = container.get<PlayerProtectionComponent>()?.grants.orEmpty()
        val grant = PlayerProtectionComponent.Grant(scope, removeOn, fromPlayer)
        container.with(PlayerProtectionComponent(if (grant in existing) existing else existing + grant))
    }

    val keyword = fromPlayer?.let { protectionFromPlayer(state, it) } ?: "Protection from ${scope.protectionDescription()}"
    return EffectResult.success(newState, listOf(grantedEvent(state, playerId, keyword, context)))
}
