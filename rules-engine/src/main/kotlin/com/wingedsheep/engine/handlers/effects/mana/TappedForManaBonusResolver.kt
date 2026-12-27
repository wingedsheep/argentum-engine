package com.wingedsheep.engine.handlers.effects.mana

import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.core.AnyColorTapBonus
import com.wingedsheep.engine.core.ChooseAnyColorTapBonusContinuation
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.sdk.scripting.effects.AddColorlessManaEffect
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
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.engine.core.Outcome

/**
 * Resolves "additional mana of any color" tap bonuses from [AdditionalManaOnTap] auras with
 * `anyColor = true` — Fertile Ground's one mana of any color, Market Festival's two mana in any
 * combination of colors. These are triggered mana abilities that resolve off the stack, but unlike
 * fixed-color bonuses they require a per-tap color choice for each unit. The resolver drives the
 * pending bonuses one unit at a time, pausing for a [ChooseAnyColorTapBonusContinuation] when a
 * color choice is needed and resuming with the rest of that bonus, then the remaining bonuses.
 *
 * Bonuses with only one possible type are handled directly earlier in
 * [ManaAbilityResolutionPipeline.finishTapBonuses], which drives this resolver last; this
 * resolver handles color choices and optional fixed-color bonuses. The shared [AddManaOfChoiceExecutor] keeps the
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
            val cardDef = state.functioningCardDefinition(entityId, cardRegistry) ?: continue
            for (staticAbility in cardDef.script.staticAbilities.withTextChangesOf(state, entityId)) {
                val bonus = staticAbility as? AdditionalManaOnTap ?: continue
                if (!bonus.anyColor) continue
                val amount = dynamicAmountEvaluator.evaluate(state, bonus.amount, contextFor(state, entityId, landController))
                if (amount <= 0) continue
                result.add(AnyColorTapBonus(auraId = entityId, controllerId = landController, amount = amount))
            }
        }
        return result
    }

    private fun AnyColorTapBonus.availableColors(state: GameState): Set<Color> =
        if (producedTypes.isNotEmpty()) producedTypes.filterNotNullTo(mutableSetOf())
        else ManaColorSetResolver.resolve(
            ManaColorSet.AnyColor, state, state.projectedState, auraId, controllerId, cardRegistry,
            predicateEvaluator = dynamicAmountEvaluator.predicates
        )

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
            val decision = decisionHandler.createYesNoDecision(
                state = state,
                playerId = item.controllerId,
                sourceId = item.auraId,
                sourceName = state.getEntity(item.auraId)?.get<CardComponent>()?.name,
                prompt = "Add an additional ${"{${item.fixedColor.symbol}}".repeat(item.amount)}? " +
                    item.restriction?.description.orEmpty(),
                answer = ChooseAnyColorTapBonusContinuation(item, remaining)
            )
            return ExecutionResult.propagatePause(decision.state, accumulatedEvents + decision.events)
        }
        // The color picker has no colorless button. Offer the actual mana types as options.
        if (null in item.producedTypes) {
            val name = state.getEntity(item.auraId)?.get<CardComponent>()?.name
            return state.suspendForDecision(
                question = { id -> ChooseOptionDecision(
                    id, item.controllerId, "Choose a type for the additional mana",
                    DecisionContext(sourceId = item.auraId, sourceName = name, phase = DecisionPhase.RESOLUTION),
                    options = item.producedTypes.map { it?.displayName ?: "Colorless" }
                ) },
                answer = ChooseAnyColorTapBonusContinuation(item, remaining),
                events = accumulatedEvents
            )
        }
        val available = item.availableColors(state)
        if (available.isEmpty()) return drive(state, remaining, accumulatedEvents)

        // A single legal color needs no choice. Add the whole bonus directly.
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

    /** Resume after the controller picks the color of, or accepts, [continuation]'s current bonus. */
    fun resume(
        state: GameState,
        continuation: ChooseAnyColorTapBonusContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val fixed = continuation.current.fixedColor
        if (fixed != null) {
            val item = continuation.current
            if (response !is YesNoResponse) {
                return ExecutionResult.error(state, "Expected a yes/no answer for the optional bonus mana")
            }
            val added = if (!response.choice) ExecutionResult.success(state) else AddManaExecutor(dynamicAmountEvaluator).execute(
                state, AddManaEffect(fixed, DynamicAmount.Fixed(item.amount), item.restriction),
                contextFor(state, item.auraId, item.controllerId)
            ).toExecutionResult()
            val rest = drive(added.state, continuation.remaining, added.events)
            if (rest.outcome is Outcome.Paused) return rest
            return checkForMore(rest.state, rest.events)
        }
        val item = continuation.current
        val available = item.availableColors(state)
        val color = when {
            null in item.producedTypes -> {
                if (response !is OptionChosenResponse || response.optionIndex !in item.producedTypes.indices)
                    return ExecutionResult.error(state, "Expected a type of mana the source produced")
                item.producedTypes[response.optionIndex]
            }
            response is ColorChosenResponse && response.color in available -> response.color
            else -> return ExecutionResult.error(state, "Expected a legal color for the additional mana")
        }
        // Choose one unit at a time, before proceeding to any other tap bonuses.
        val added = addBonus(state, item, 1, color, available)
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
    private fun addBonus(state: GameState, item: AnyColorTapBonus, units: Int, color: Color?, available: Set<Color>): com.wingedsheep.engine.core.EffectResult {
        val context = contextFor(state, item.auraId, item.controllerId)
        val added = if (color == null) AddColorlessManaExecutor(dynamicAmountEvaluator).execute(
            state, AddColorlessManaEffect(DynamicAmount.Fixed(units)), context
        ) else manaExecutor.addManaToPool(state, bonusEffect(units), context, color, available)
        return added.copy(state = ManaProvenanceTracker.markSnowProduction(state, added.state, item.auraId, item.controllerId))
    }

    private fun bonusEffect(amount: Int): AddManaOfChoiceEffect =
        AddManaOfChoiceEffect(colorSet = ManaColorSet.AnyColor, amount = DynamicAmount.Fixed(amount))

    private fun contextFor(state: GameState, auraId: EntityId, controllerId: EntityId): EffectContext =
        EffectContext(
            sourceId = auraId,
            controllerId = controllerId,
            effectControllerId = state.projectedState.getController(auraId) ?: auraId.takeIf { it in state.turnOrder },
            targets = emptyList(),
            xValue = null,
        )
}
