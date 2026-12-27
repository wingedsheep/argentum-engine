package com.wingedsheep.engine.state.components.battlefield

import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.StaticAbility

/**
 * The printed static abilities live on the permanent [entityId]: the card's base statics plus, for a
 * Class, those of every level it has reached (CR 716.2a). A scan that reads `script.staticAbilities`
 * directly sees only the base statics, so a level-gated permission (Fortune Teller's Talent's level 2
 * "play cards from the top of your library") silently never applies. None while the permanent is face
 * down (CR 708.2) or has lost all abilities. They read as its text does now (CR 612.1); don't change them again.
 */
fun CardDefinition.liveStaticAbilities(state: GameState, entityId: EntityId): List<StaticAbility> =
    if (state.projectedState.hasNoPrintedAbilities(entityId)) emptyList()
    else script.effectiveStaticAbilities(state.getEntity(entityId)?.get<ClassLevelComponent>()?.currentLevel)
        .withTextChangesOf(state, entityId)

/**
 * Every live static ability on the battlefield permanents [playerId] controls, paired with its
 * source: [liveStaticAbilities] per permanent, skipping a face-down permanent and one that has lost
 * all its abilities — neither has the printed statics to grant. For battlefield-wide grant scans
 * that aren't continuous effects (foretell grants, special-action cost modifiers).
 */
fun GameState.controlledLiveStaticAbilities(
    playerId: EntityId,
    cardRegistry: com.wingedsheep.engine.registry.CardRegistry,
): Sequence<Pair<EntityId, StaticAbility>> =
    projectedState.staticAbilityHolders(this, cardRegistry).asSequence().flatMap { permanentId ->
        val container = getEntity(permanentId)
        if (container == null || projectedState.getController(permanentId) != playerId ||
            container.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>() ||
            projectedState.hasLostAllAbilities(permanentId)
        ) return@flatMap emptySequence()
        val def = container.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId) } ?: return@flatMap emptySequence()
        def.liveStaticAbilities(this, permanentId).asSequence().map { permanentId to it }
    }

/**
 * [controlledLiveStaticAbilities] with every [ConditionalStaticAbility] resolved against its own
 * permanent: the wrapped ability while the condition holds, nothing while it doesn't. For grant scans
 * that match on a static's type, where a still-wrapped grant (`staticAbility { condition = … }`)
 * would otherwise never match and be silently inert.
 *
 * [wanted] names the statics the scan is after, so that only their conditions are evaluated.
 */
fun GameState.controlledActiveStaticAbilities(
    playerId: EntityId,
    cardRegistry: com.wingedsheep.engine.registry.CardRegistry,
    conditionEvaluator: ConditionEvaluator,
    wanted: (StaticAbility) -> Boolean,
): Sequence<Pair<EntityId, StaticAbility>> =
    controlledLiveStaticAbilities(playerId, cardRegistry).mapNotNull { (sourceId, ability) ->
        when {
            ability !is ConditionalStaticAbility -> if (wanted(ability)) sourceId to ability else null
            !wanted(ability.ability) -> null
            conditionEvaluator.evaluate(this, ability.condition, EffectContext(sourceId = sourceId, controllerId = playerId)) ->
                sourceId to ability.ability
            else -> null
        }
    }
