package com.wingedsheep.engine.handlers.effects.mana

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ManaAddedEvent
import com.wingedsheep.engine.core.ManaPoolChangedEvent
import com.wingedsheep.engine.core.applyManaLoss
import com.wingedsheep.engine.core.emptyingManaConversions
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.effects.LoseUnspentManaEffect
import kotlin.reflect.KClass

class LoseUnspentManaExecutor(
    private val cardRegistry: CardRegistry,
    private val predicates: PredicateEvaluator = PredicateEvaluator(cardRegistry),
) : EffectExecutor<LoseUnspentManaEffect> {
    override val effectType: KClass<LoseUnspentManaEffect> = LoseUnspentManaEffect::class

    override fun execute(state: GameState, effect: LoseUnspentManaEffect, context: EffectContext): EffectResult {
        val playerIds = context.resolvePlayerTargets(effect.target, state)
        if (playerIds.isEmpty()) return EffectResult.error(state, "No valid player for mana loss")

        val conversions = emptyingManaConversions(state, cardRegistry)
        var newState = state
        val events = mutableListOf<GameEvent>()
        var lost = ManaPoolComponent()
        for (playerId in playerIds.distinct()) {
            val pool = newState.getEntity(playerId)?.get<ManaPoolComponent>() ?: continue
            if (pool.isEmpty) continue
            // Step/phase retention does not apply, but unconditional conversion replaces any loss.
            val conversion = conversions[playerId]
            val updatedPool = if (conversion == null) pool.empty() else {
                val color = conversion.color
                val plainMana = pool.white + pool.blue + pool.black + pool.red + pool.green + pool.colorless
                pool.copy(
                    white = 0, blue = 0, black = 0, red = 0, green = 0, colorless = 0,
                    snowMana = emptyMap(), snowColorless = 0,
                    manaUnits = pool.manaUnits.map { it.copy(color = color) },
                    restrictedMana = pool.restrictedMana.map { it.copy(color = color) }
                ).addOf(color, plainMana).markSnow(color, pool.snowTotal)
            }
            if (updatedPool == pool) continue
            // A converted pool lost nothing: the mana became another colour instead (CR 614.1a).
            if (conversion == null) lost = lost.plus(pool)
            newState = newState.updateEntity(playerId) { it.with(updatedPool) }
            events.add(ManaPoolChangedEvent(playerId))
        }

        // Apply the loss before adding transferred mana, even if the recipient also lost mana.
        if (lost.total > 0) newState = applyManaLoss(state, newState, cardRegistry, predicates, events)
        val recipientId = effect.transferTo?.let { context.resolvePlayerTargets(it, newState).firstOrNull() }
        if (recipientId != null && lost.total > 0) {
            val recipientPool = newState.getEntity(recipientId)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
            val added = newState.projectedState.coloredManaReplacement(context.effectControllerId ?: context.controllerId)
                ?.let(lost::withColoredManaAs) ?: lost
            newState = newState.updateEntity(recipientId) { it.with(recipientPool.plus(added)) }
            events.add(manaAddedEvent(newState, recipientId, added, context))
            if (ManaPoolChangedEvent(recipientId) !in events) events.add(ManaPoolChangedEvent(recipientId))
        }
        return EffectResult(
            newState, events,
            updatedStoredNumbers = effect.storeAmountAs?.let { mapOf(it to lost.total) }.orEmpty()
        )
    }

    private fun manaAddedEvent(
        state: GameState,
        recipientId: com.wingedsheep.sdk.model.EntityId,
        mana: ManaPoolComponent,
        context: EffectContext
    ): ManaAddedEvent {
        fun count(color: Color?) = mana.restrictedMana.count { it.color == color } +
            (color?.let { mana.getAmount(it) } ?: mana.colorless)
        return ManaAddedEvent(
            playerId = recipientId,
            sourceId = context.sourceId,
            sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
            white = count(Color.WHITE),
            blue = count(Color.BLUE),
            black = count(Color.BLACK),
            red = count(Color.RED),
            green = count(Color.GREEN),
            colorless = count(null)
        )
    }
}
