package com.wingedsheep.engine.handlers.effects.mana

import com.wingedsheep.engine.mechanics.mana.ChosenTypeManaRestriction
import com.wingedsheep.engine.core.ChooseManaColorContinuation
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.ManaAddedEvent
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.mana.ManaColorSetResolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.ManaExpiry
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for [AddManaOfChoiceEffect] — the unified "add mana of a chosen color from
 * a constrained set" primitive. Replaces the five legacy mana-choice executors
 * (AnyColor / Among / LandsCouldProduce / ChosenColor / CommanderIdentity).
 *
 * Resolution order:
 *   1. Resolve the effect's [com.wingedsheep.sdk.scripting.values.ManaColorSet] to a
 *      concrete `Set<Color>` via [ManaColorSetResolver]. If empty → no mana, success.
 *   2. If only one color is available, pick it directly (no choice needed).
 *   3. Otherwise consult [EffectContext.manaColorChoice] (set by activated mana
 *      abilities at activation time) and [EffectContext.chosenColor] (inherited from
 *      a wrapping `ChooseColorThenEffect`).
 *   4. If still ambiguous, pause for a [ChooseManaColorContinuation] scoped to the
 *      resolved colors so the player only sees legal options.
 *   5. Add the chosen color [amount] times, honoring restrictions.
 *
 * Treasure-mana tagging stays consistent with the legacy any-color executor — only
 * unrestricted mana production gets the tag, so cost solvers can identify treasure
 * payments downstream.
 */
class AddManaOfChoiceExecutor(
    private val cardRegistry: CardRegistry,
    private val amountEvaluator: DynamicAmountEvaluator,
    private val decisionHandler: DecisionHandler = DecisionHandler()
) : EffectExecutor<AddManaOfChoiceEffect> {

    override val effectType: KClass<AddManaOfChoiceEffect> = AddManaOfChoiceEffect::class

    override fun execute(
        state: GameState,
        effect: AddManaOfChoiceEffect,
        context: EffectContext,
    ): EffectResult {
        val availableColors = ManaColorSetResolver.resolve(
            colorSet = effect.colorSet,
            state = state,
            projected = state.projectedState,
            sourceId = context.sourceId,
            controllerId = context.controllerId,
            cardRegistry = cardRegistry,
            predicateEvaluator = amountEvaluator.predicates,
            resolveEntity = { context.resolveTarget(it, state) },
            chosenColor = context.chosenColor,
        )
        if (availableColors.isEmpty()) return EffectResult.success(state)

        // If the player already picked a color at activation time, honor it when legal.
        // For constrained color sets (commander identity, lands could produce, ...) an
        // illegal pick falls back to the first available color rather than pausing — the
        // mana-ability fast path doesn't go on the stack, so we can't bounce back to the
        // player. This mirrors the legacy any-color executor's "?: first()" fallback.
        val preselected = context.manaColorChoice?.takeIf { it in availableColors }
            ?: context.chosenColor?.takeIf { it in availableColors }
        val color = preselected
            ?: availableColors.singleOrNull()
            ?: if (context.manaColorChoice != null) availableColors.first() else null
        if (color != null) return addManaToPool(state, effect, context, color, availableColors)

        // Who picks the color: the controller, or — "that player adds one mana of any color they
        // choose" (Spectral Searchlight) — the recipient. A recipient who can no longer be
        // resolved gets no mana, so there is nothing to choose.
        val chooserId = if (effect.colorChosenByRecipient && effect.recipient != EffectTarget.Controller) {
            context.resolvePlayerTarget(effect.recipient, state) ?: return EffectResult.success(state)
        } else {
            context.controllerId
        }

        val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }
        val continuation = ChooseManaColorContinuation(
            controllerId = context.controllerId,
            sourceId = context.sourceId,
            sourceName = sourceName,
            effect = effect,
            baseContext = context,
        )

        val decisionResult = decisionHandler.createColorDecision(
            state = state,
            playerId = chooserId,
            sourceId = context.sourceId,
            sourceName = sourceName,
            prompt = "Choose a color of mana to add",
            phase = DecisionPhase.RESOLUTION,
            availableColors = availableColors,
            answer = continuation
        )

        return EffectResult.propagatePause(
            decisionResult.state,
            decisionResult.events,
        )
    }

    /**
     * Add [color] mana to the recipient's pool. Exposed for the
     * `ChooseManaColorContinuation` resumer to call after a color decision.
     *
     * The recipient is the controller for every mana ability (CR 605.1a) and for the default
     * [AddManaOfChoiceEffect.recipient]; a targeted "target player adds …" ability (Radiant Lotus)
     * resolves it to that player instead. A recipient that can no longer be resolved — a targeted
     * player who has left the game — produces no mana rather than silently paying the controller.
     *
     * @param availableColors The resolved color set at decision time; passed back here so
     *   a stale `manaColorChoice` from another path can't slip an illegal color through.
     */
    fun addManaToPool(
        state: GameState,
        effect: AddManaOfChoiceEffect,
        context: EffectContext,
        color: Color,
        availableColors: Set<Color>,
    ): EffectResult {
        if (color !in availableColors) return EffectResult.success(state)
        val recipientId = if (effect.recipient == EffectTarget.Controller) context.controllerId
            else context.resolvePlayerTarget(effect.recipient, state) ?: return EffectResult.success(state)
        // The amount is sized for the color just picked: "add an amount of mana of that color
        // equal to your devotion to that color" (Nykthos) reads it as the context's chosen color.
        // The mana color takes precedence over a color an outer ChooseColorThen chose.
        val amount = amountEvaluator.evaluate(state, effect.amount, context.copy(chosenColor = color))
        if (amount <= 0) return EffectResult.success(state)

        val produced: Color? = when (val output = effect.output) {
            null -> color
            is ManaSymbol.Colored -> output.color
            else -> null
        }?.let { state.projectedState.coloredManaReplacement(context.effectControllerId ?: context.controllerId) ?: it }
        // When riders are attached but no restriction is specified, store the mana as
        // restricted entries under [ManaRestriction.AnySpend] so riders are preserved
        // through the pool while the mana itself remains spendable on anything.
        val effectiveRestriction: ManaRestriction? = ChosenTypeManaRestriction.bind(effect.restriction, state, context.sourceId)
            ?: if (effect.riders.isNotEmpty() || effect.expiry != ManaExpiry.END_OF_TURN) ManaRestriction.AnySpend else null

        var newState = state.updateEntity(recipientId) { container ->
            val pool = container.get<ManaPoolComponent>() ?: ManaPoolComponent()
            val updated = if (effectiveRestriction != null) {
                pool.addRestricted(produced, amount, effectiveRestriction, effect.riders, effect.expiry)
            } else {
                if (produced == null) pool.addColorless(amount) else pool.add(produced, amount)
            }
            container.with(updated)
        }

        newState = if (effectiveRestriction == null) {
            ManaProvenanceTracker.tagAddedMana(newState, recipientId, context.sourceId, amount, produced, context)
        } else {
            ManaProvenanceTracker.tagAddedRestrictedMana(newState, recipientId, context.sourceId, amount, context)
        }

        val sourceName = context.sourceId?.let { newState.getEntity(it)?.get<CardComponent>()?.name }
        val event = ManaAddedEvent(
            playerId = recipientId,
            sourceId = context.sourceId,
            sourceName = sourceName,
            white = if (produced == Color.WHITE) amount else 0,
            blue = if (produced == Color.BLUE) amount else 0,
            black = if (produced == Color.BLACK) amount else 0,
            red = if (produced == Color.RED) amount else 0,
            green = if (produced == Color.GREEN) amount else 0,
            colorless = if (produced == null) amount else 0,
        )
        return EffectResult.success(newState, listOf(event))
    }
}
