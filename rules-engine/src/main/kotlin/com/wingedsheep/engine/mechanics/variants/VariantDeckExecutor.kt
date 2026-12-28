package com.wingedsheep.engine.mechanics.variants

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.VariantDeckEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.AttractionService
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.playerModes
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.VariantEventKind
import com.wingedsheep.sdk.scripting.effects.VariantDeckEffect
import com.wingedsheep.sdk.scripting.effects.VariantDeckEffect.Operation

internal class VariantDeckExecutor(private val zones: ZoneTransitionService) : EffectExecutor<VariantDeckEffect> {
    override val effectType = VariantDeckEffect::class

    override fun execute(state: GameState, effect: VariantDeckEffect, context: EffectContext): EffectResult {
        val player = context.controllerId
        val decks = state.variants ?: com.wingedsheep.engine.state.VariantDecks()
        if (state.variants == null && effect.operation != Operation.OPEN_ATTRACTION && effect.operation != Operation.CLAIM_PRIZE) {
            return EffectResult.success(state)
        }
        return when (effect.operation) {
            Operation.OPEN_ATTRACTION -> AttractionService.open(state, player, zones)
            Operation.CLAIM_PRIZE -> {
                val source = context.sourceId ?: return EffectResult.success(state)
                val name = state.getEntity(source)?.get<CardComponent>()?.name
                EffectResult.success(state, listOf(VariantDeckEvent(player, VariantEventKind.PRIZE, source, name)))
            }
            Operation.RECORD_MODE -> {
                val source = context.sourceId ?: return EffectResult.success(state)
                if (source !in decks.faceUp) return EffectResult.success(state)
                EffectResult.success(state.updateEntity(source) { entity ->
                    val answers = entity.playerModes() + (player to requireNotNull(effect.modeId))
                    entity.withCastChoice(ChoiceSlot.MODE, ChoiceValue.ModesByPlayer(answers))
                })
            }
            Operation.ROLL -> com.wingedsheep.engine.handlers.effects.composite.RollDiceExecutor(
                zones.predicateEvaluator.amounts, zones.cardRegistry
            ).rollPlanarAction(state, context)
            Operation.PLANESWALK -> {
                val rolled = context.resolvingTriggeredAbility?.trigger == EventPattern.Variant(VariantEventKind.PLANESWALK_SYMBOL)
                if (rolled && decks.replaceRollWalkUntil != null) VariantDeckService.chaos(state)
                else VariantDeckService.walk(state, zones)
            }
            Operation.CHAOS -> VariantDeckService.chaos(state)
            Operation.NEXT_CHAOS -> VariantDeckService.walk(state, zones, keep = true, onlyPlanes = true, chaosOnly = true, orderBottom = true)
            Operation.ADD_PLANE -> VariantDeckService.walk(state, zones, keep = true, onlyPlanes = true, orderBottom = true)
            Operation.MERGE -> VariantDeckService.walk(state, zones, count = 2, onlyPlanes = true, orderBottom = true)
            Operation.BLANKS_CHAOS -> EffectResult.success(state.copy(variants = decks.copy(blanksAreChaos = true)))
            Operation.WALK_CHAOS -> EffectResult.success(state.copy(variants = decks.copy(replaceRollWalkUntil = player)))
            Operation.TRIPLE -> EffectResult.success(state.copy(variants = decks.copy(pendingSchemeTriples = decks.pendingSchemeTriples + 1)))
            Operation.ABANDON -> VariantDeckService.abandon(state, context.sourceId ?: return EffectResult.success(state))
            Operation.REPEAT -> VariantDeckService.setInMotion(
                state, zones, context.triggeringEntityId ?: return EffectResult.success(state)
            )
        }
    }
}
