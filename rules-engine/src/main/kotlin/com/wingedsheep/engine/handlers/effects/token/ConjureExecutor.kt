package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.CardEntityFactory
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.BattlefieldEntry
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.predicates.EnchantRestriction
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.ConjureEffect

/** Conjured cards neither use token multipliers nor count as draws. */
class ConjureExecutor(
    private val zones: ZoneTransitionService,
    private val registry: CardRegistry,
    private val statics: StaticAbilityHandler?
) : EffectExecutor<ConjureEffect> {
    override val effectType = ConjureEffect::class

    override fun execute(state: GameState, effect: ConjureEffect, context: EffectContext): EffectResult {
        val definition = registry.getCard(effect.cardName)
            ?: return EffectResult.error(state, "Unknown card to conjure: ${effect.cardName}")
        val owner = context.resolvePlayerTarget(effect.player, state) ?: return EffectResult.success(state)
        val host = effect.attachedTo?.let { target ->
            context.resolveTarget(target, state)?.takeIf { it in state.getBattlefield() }
                ?: return EffectResult.success(state)
        }
        var current = state
        val events = mutableListOf<ZoneChangeEvent>()
        repeat(effect.count) {
            val (id, allocated) = current.newEntity()
            var card = CardEntityFactory.create(definition, ownerId = owner)
            if (effect.destination == Zone.BATTLEFIELD) {
                card = card.with(ControllerComponent(owner)).with(SummoningSicknessComponent)
                if (statics != null) {
                    card = statics.addContinuousEffectComponent(card, definition)
                    card = statics.addReplacementEffectComponent(card, definition)
                }
                if (host != null) {
                    val probe = allocated.withEntity(id, card)
                    if (!EnchantRestriction.couldAttach(
                        probe, probe.projectedState, zones.predicateEvaluator, registry,
                        id, requireNotNull(card.get<CardComponent>()), host, owner
                    )) return@repeat
                    card = card.with(AttachedToComponent(host))
                }
                current = BattlefieldEntry.place(allocated.withEntity(id, card), owner, id)
                if (host != null) current = current.updateEntity(host) {
                    it.with(AttachmentsComponent(it.get<AttachmentsComponent>()?.attachedIds.orEmpty() + id))
                }
            } else {
                current = allocated.withEntity(id, card).addToZone(ZoneKey(owner, effect.destination), id)
            }
            events += ZoneChangeEvent(
                entityId = id, entityName = definition.name, ownerId = owner,
                fromZone = null, toZone = effect.destination, oldObject = null, newObject = current.objectRef(id)
            )
        }
        return EffectResult.success(current, events)
    }
}
