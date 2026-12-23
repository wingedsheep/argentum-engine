package com.wingedsheep.engine.handlers.effects.mana

import com.wingedsheep.engine.core.AnyColorTapBonus
import com.wingedsheep.engine.core.ChooseAnyColorTapBonusContinuation
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.DecisionResponse
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.continuations.CheckForMore
import com.wingedsheep.engine.mechanics.mana.ManaColorSetResolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalManaOnTap
import com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.ManaColorSet
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition

/**
 * Resolves "additional mana of any color" tap bonuses from [AdditionalManaOnTap] auras with
 * `anyColor = true` — Fertile Ground's one mana of any color, Market Festival's two mana in any
 * combination of colors. These are triggered mana abilities that resolve off the stack, but unlike
 * fixed-color bonuses they require a per-tap color choice for each unit. The resolver drives the
 * pending bonuses one unit at a time, pausing for a [ChooseAnyColorTapBonusContinuation] when a
 * color choice is needed and resuming with the rest of that bonus, then the remaining bonuses.
 *
 * Fixed-color and mirror-color tap bonuses are handled directly (no decision) earlier in
 * [ManaAbilityResolutionPipeline.finishTapBonuses], which drives this resolver last; this
 * resolver handles color choices and optional fixed-color amounts. The shared [AddManaOfChoiceExecutor] keeps the
 * actual mana addition (and its events) consistent with normal "add one mana of any color".
 */
class TappedForManaBonusResolver(
    private val cardRegistry: CardRegistry,
    private val dynamicAmountEvaluator: DynamicAmountEvaluator,
    private val decisionHandler: DecisionHandler = DecisionHandler()
) {
    private val manaExecutor = AddManaOfChoiceExecutor(cardRegistry, amountEvaluator = dynamicAmountEvaluator)

    /**
     * Collect the any-color tap bonuses owed when the land [landId] (controlled by [landController])
     * is tapped for mana — one per attached [AdditionalManaOnTap] aura with `anyColor = true`,
     * with its bonus amount already evaluated.
     */
    fun collect(state: GameState, landId: EntityId, landController: EntityId): List<AnyColorTapBonus> {
        val result = mutableListOf<AnyColorTapBonus>()
        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            if (container.get<AttachedToComponent>()?.targetId != landId) continue
            val cardDef = container.faceUpCardDefinition(cardRegistry) ?: continue
            for (staticAbility in cardDef.script.staticAbilities) {
                val bonus = staticAbility as? AdditionalManaOnTap ?: continue
                if (!bonus.anyColor) continue
                val amount = dynamicAmountEvaluator.evaluate(state, bonus.amount, contextFor(state, entityId, landController))
                if (amount <= 0) continue
                result.add(AnyColorTapBonus(auraId = entityId, controllerId = landController, amount = amount))
            }
        }
        return result
    }

    /**
     * Resolve [items] in order, carrying [accumulatedEvents] through. Returns success once all
     * bonuses are added, or a paused result (with a [ChooseAnyColorTapBonusContinuation] pushed)
     * when the head bonus needs a color choice.
     */
    fun drive(
        state: GameState,
        items: List<AnyColorTapBonus>,
        accumulatedEvents: List<GameEvent>,
    ): ExecutionResult {
        if (items.isEmpty()) return ExecutionResult.success(state, accumulatedEvents)

        val item = items.first()
        val remaining = items.drop(1)
        if (item.fixedColor != null) {
            val decision = decisionHandler.createNumberDecision(
                state = state,
                playerId = item.controllerId,
                sourceId = item.auraId,
                sourceName = state.getEntity(item.auraId)?.get<CardComponent>()?.name,
                prompt = "How much additional {${item.fixedColor.symbol}}? ${item.restriction?.description.orEmpty()}",
                minValue = 0,
                maxValue = item.amount,
                answer = ChooseAnyColorTapBonusContinuation(item, remaining)
            )
            return ExecutionResult.propagatePause(decision.state, accumulatedEvents + decision.events)
        }
        val available = ManaColorSetResolver.resolve(
            ManaColorSet.AnyColor, state, state.projectedState, item.auraId, item.controllerId, cardRegistry,
            predicateEvaluator = dynamicAmountEvaluator.predicates
        )
        if (available.isEmpty()) return drive(state, remaining, accumulatedEvents)

        // A single legal color needs no choice; add the whole bonus in it directly. (Plain
        // any-color always offers five, so this only short-circuits if a future colorSet
        // narrowing is introduced.)
        val singleColor = available.singleOrNull()
        if (singleColor != null) {
            val added = addBonus(state, item, item.amount, singleColor, available)
            return drive(added.state, remaining, accumulatedEvents + added.events)
        }

        val sourceName = state.getEntity(item.auraId)?.get<CardComponent>()?.name
        val continuation = ChooseAnyColorTapBonusContinuation(
            current = item,
            remaining = remaining,
        )

        val decision = decisionHandler.createColorDecision(
            state = state,
            playerId = item.controllerId,
            sourceId = item.auraId,
            sourceName = sourceName,
            prompt = if (item.total > 1) "Choose a color for the additional mana (${item.total - item.amount + 1} of ${item.total})"
                else "Choose a color for the additional mana",
            phase = DecisionPhase.RESOLUTION,
            availableColors = available,
            answer = continuation
        )

        return ExecutionResult.propagatePause(
            decision.state,
            accumulatedEvents + decision.events,
        )
    }

    /** Resume after the controller picks the color or amount for [continuation]'s current bonus. */
    fun resume(
        state: GameState,
        continuation: ChooseAnyColorTapBonusContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val fixed = continuation.current.fixedColor
        if (fixed != null) {
            val item = continuation.current
            if (response !is NumberChosenResponse || response.number !in 0..item.amount) {
                return ExecutionResult.error(state, "Expected a bonus mana amount between 0 and ${item.amount}")
            }
            val bonus = AddManaEffect(fixed, DynamicAmount.Fixed(response.number), item.restriction)
            val added = AddManaExecutor(dynamicAmountEvaluator).execute(
                state, bonus, contextFor(state, item.auraId, item.controllerId)
            )
            val rest = drive(added.state, continuation.remaining, added.events)
            if (rest.outcome is Outcome.Paused) return rest
            return checkForMore(rest.state, rest.events)
        }
        if (response !is ColorChosenResponse) {
            return ExecutionResult.error(state, "Expected color choice for tapped-for-mana bonus")
        }
        val item = continuation.current
        val available = ManaColorSetResolver.resolve(
            ManaColorSet.AnyColor, state, state.projectedState, item.auraId, item.controllerId, cardRegistry,
            predicateEvaluator = dynamicAmountEvaluator.predicates
        )
        // Each unit of the bonus is colored independently ("in any combination of colors"): add
        // one unit, then the rest of this bonus is chosen next, ahead of the remaining bonuses.
        val added = addBonus(state, item, 1, response.color, available)
        val rest = if (item.amount > 1) listOf(item.copy(amount = item.amount - 1)) + continuation.remaining
            else continuation.remaining
        val driveResult = drive(added.state, rest, added.events.toList())
        if (driveResult.outcome is Outcome.Paused) return driveResult
        return checkForMore(driveResult.state, driveResult.events)
    }

    /**
     * Add [units] of [item]'s bonus in [color]. The aura is the source of this mana (CR 106.3), so a snow
     * aura's bonus is snow mana and pays `{S}` (Glittering Frost).
     */
    private fun addBonus(state: GameState, item: AnyColorTapBonus, units: Int, color: Color, available: Set<Color>): com.wingedsheep.engine.core.EffectResult {
        val added = manaExecutor.addManaToPool(state, bonusEffect(units), contextFor(state, item.auraId, item.controllerId), color, available)
        return added.copy(state = ManaProvenanceTracker.markSnowProduction(state, added.state, item.auraId, item.controllerId))
    }

    private fun bonusEffect(amount: Int): AddManaOfChoiceEffect =
        AddManaOfChoiceEffect(colorSet = ManaColorSet.AnyColor, amount = DynamicAmount.Fixed(amount))

    private fun contextFor(state: GameState, auraId: EntityId, controllerId: EntityId): EffectContext =
        EffectContext(
            sourceId = auraId,
            controllerId = controllerId,
            targets = emptyList(),
            xValue = null,
        )
}
