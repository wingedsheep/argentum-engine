package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutorRegistry
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/** CR 702.33h. The printed kicker and each instance of sticker kicker are independent.
 * The spell counts as kicked to observers, while only its own kicker changes its text. */
internal object StickerKicker {
    fun instances(state: GameState, caster: EntityId): Int = state.projectedState.stickerKickerGrants[caster] ?: 0

    /** Reprice each declaration before reductions, including casts from other zones. */
    fun offers(context: EnumerationContext, enumerate: (EnumerationContext) -> List<LegalAction>): List<LegalAction> {
        val standard = enumerate(context)
        val copies = instances(context.state, context.playerId)
        if (copies == 0) return standard
        return buildList {
            addAll(standard)
            for (count in 1..copies) {
                val priced = with(context) {
                    EnumerationContext(state, playerId, cardRegistry, manaSolver, costCalculator.withStickerKicks(count),
                        predicateEvaluator, conditionEvaluator, turnManager, mode, repriced = this)
                }
                for (offer in enumerate(priced)) {
                    val cast = offer.action as? CastSpell ?: continue
                    if (BestowCasts.selected(cast)) continue
                    val card = context.state.getEntity(cast.cardId)?.get<CardComponent>() ?: continue
                    val face = cast.faceIndex?.let { context.cardRegistry.getCard(card.cardDefinitionId)?.cardFaces?.getOrNull(it) }
                    if (!cast.castFaceDown && !(face?.typeLine ?: card.typeLine).isCreature) continue
                    val label = if (count == 1) "Sticker kicker" else "Sticker kicker ×$count"
                    // The face-down and alternate-cost menus expose a single base option.
                    // Route each additional kicker price through the client's kicker list.
                    add(offer.copy(
                        action = cast.copy(stickerKicks = count),
                        actionType = "CastWithKicker",
                        description = "${offer.description} ($label)",
                    ))
                }
            }
        }
    }

    /** A sticker may change the spell's name or abilities. Let the normal placement choice
     * finish before any cast triggers inspect that spell, including on a resumed decision. */
    fun applyCost(cast: ExecutionResult, action: CastSpell, executors: EffectExecutorRegistry): ExecutionResult {
        val event = cast.events.filterIsInstance<SpellCastEvent>().first { it.spellEntityId == action.cardId }
        val continuation = AnnounceStickerKickedSpell(event, action.stickerKicks)
        val price = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller) then
            Effects.PutSticker(recipient = EffectTarget.SpecificEntity(action.cardId), zone = Zone.STACK)
        val kicked = cast.state.updateEntity(action.cardId) { spell ->
            spell.get<SpellOnStackComponent>()?.let { spell.with(it.copy(stickerKicks = action.stickerKicks)) } ?: spell
        }
        val result = executors.execute(kicked.pushContinuation(continuation),
            List(action.stickerKicks) { price }.reduce { a, b -> a then b },
            EffectContext(sourceId = action.cardId, controllerId = action.playerId))
        val events = cast.events.filterNot { it === event } + result.events
        if (result.outcome is Outcome.Paused) return ExecutionResult.propagatePause(result.state, events)
        val (_, next) = result.state.popContinuation()
        return ExecutionResult.success(next, events + announce(next, continuation))
    }

    fun announce(state: GameState, continuation: AnnounceStickerKickedSpell): SpellCastEvent {
        val event = continuation.cast
        return event.copy(
            declaredCostSlot = ChoiceSlot.KICKED,
            timesKicked = event.timesKicked + continuation.times,
            spellName = state.getEntity(event.spellEntityId)?.let { ObjectNames.of(it) } ?: event.spellName,
        )
    }
}
